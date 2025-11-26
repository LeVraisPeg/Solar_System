package fr.univtln.pegliasco.project;


import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.effect.ParticleEmitter;
import com.jme3.effect.ParticleMesh;
import com.jme3.font.BitmapText;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.*;
import com.jme3.light.PointLight;
import com.jme3.math.*;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.BloomFilter;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;

import com.jme3.scene.shape.Sphere;
import com.jme3.system.AppSettings;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.texture.Texture;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;




/**
 * TODO:
 *
 *
 *
 */
public class SolarSystemApp extends SimpleApplication {

    //Variable de selection de planète
    private Planet targetPlanet;
    //Controller de la cam
    private CameraController cameraController;
    //Composition du système solaire
    private SolarSystem solarSystem;
    //gestionnaire de position de la souris
    private Vector2f previousMousePosition = new Vector2f(0, 0);
    //Mise en place d'un hud
    private HUD hud;


    private float globalSpeedFactor = 1.0f; // 1.0 = vitesse normale


    // Stocker les géométries des trajectoires pour les mettre à jour et éviter de les recréer à chaque frame.
    private Map<String, Geometry> trajectories = new HashMap<>();

    //navigation entre les planètes
    private List<Planet> planetList;  // Liste des planètes dans l'ordre de navigation
    private int currentPlanetIndex = 8;  // Indice de la planète actuellement vue

    private ParticleEmitter fire;

    public static void main(String[] args) {
        //Mise en place de l'application (parametres)
        AppSettings settings = new AppSettings(true);
        settings.setFullscreen(false);
        settings.setWidth(1600);
        settings.setHeight(900);
        settings.setTitle("Solar System Objects");
        SolarSystemApp app = new SolarSystemApp();
        app.setSettings(settings);
        app.start();

    }

    @Override
    public void simpleInitApp() {

        setDisplayStatView(false);
        solarSystem = new SolarSystem(assetManager);
        //permet d'enlever l'affichage frame buffer
        getGuiNode().detachAllChildren();

        //Ajout de l'HUD
        hud = new HUD(this);
        stateManager.attach(hud);

        //liste de toutes les planetes
        planetList = new ArrayList<>(solarSystem.getPlanets().values());
        //Initialiser la vue de la première planète
        setTargetPlanet(null);

        //setup caméra
        cameraController = new CameraController(this, cam);

        //Ici on ajoute à la scene les éléments
        solarSystem.getPlanets().values().forEach(planet -> {
            rootNode.attachChild(planet.getGeometry());
            if ("Saturn".equals(planet.getName())) {
                // Ajouter l'anneau de Saturne
                rootNode.attachChild(planet.getPlanetNode().getChild("SaturnRing"));
            }
            if ("Earth".equals(planet.getName())) {
                rootNode.attachChild(planet.getPlanetNode().getChild("EarthClouds"));
            }

        });

        solarSystem.getAsteroidBelt().getAsteroids().forEach(asteroid -> {
            rootNode.attachChild(asteroid.getAsteroidNode());
        });


        //suppression du curseur
        inputManager.setCursorVisible(false);

        //mise en place d'un effet de bloom, pour accentuer la brillance du soleil
        FilterPostProcessor fpp = new FilterPostProcessor(assetManager);
        BloomFilter filter = new BloomFilter();
        filter.setBlurScale(0.5f);  // Ajuste l'intensité du flou
        filter.setExposurePower(0.5f);  // Ajuste l'exposition globale
        filter.setBloomIntensity(0.6f);  // Ajuste l'intensité du bloom global

        fpp.addFilter(filter);
        viewPort.addProcessor(fpp);


        //mise en place de la caméra
        flyCam.setMoveSpeed(250F);
        cam.setLocation(new Vector3f(0, 50, 200));
        cam.lookAt(new Vector3f(0, 0, 0), Vector3f.UNIT_Y);
        flyCam.setEnabled(true);
        updateCameraFarPlane();


        // Ajout de la lumière fixe
        PointLight sunLight = new PointLight();
        sunLight.setPosition(new Vector3f(0, 0, 0));
        sunLight.setRadius(500000f);
        sunLight.setColor(new ColorRGBA(1f, 1f, 0.9f, 1f));
        rootNode.addLight(sunLight);


        // Ajout du crosshair (pointeur au centre de l'écran)
        addCrosshair();

        //Config entrées
        setupInputMappings();


        //texture étoilé du fond
        Texture skyTexture = assetManager.loadTexture("Material/back.jpg");
        skyTexture.setWrap(Texture.WrapMode.MirroredRepeat); // Répétition de la texture
        skyTexture.setMinFilter(Texture.MinFilter.BilinearNearestMipMap);  // Filtrage pour les textures éloignées
        Material skyMaterial = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        skyMaterial.setTexture("ColorMap", skyTexture);
        Sphere sphere = new Sphere(128, 128, 10000); // Rayon de 90000
        Geometry sphereGeometry = new Geometry("skySphere", sphere);
        sphereGeometry.setMaterial(skyMaterial);
        sphereGeometry.scale(-1); // Négatif pour inverser les normales
        sphereGeometry.rotate(-(float) Math.PI / 2, 0, 0);
        sphereGeometry.setQueueBucket(RenderQueue.Bucket.Sky); // La sphère sera vue comme un ciel
        rootNode.attachChild(sphereGeometry);

        for (Planet planet : solarSystem.getPlanets().values()) {
            if (!trajectories.containsKey(planet.getName())) {
                createTrajectory(planet, assetManager);
            }
        }



        // Création de l'émetteur de particules
        fire = new ParticleEmitter("Emitter", ParticleMesh.Type.Triangle, 30);
        // Vérifier si l'émetteur a bien été créé
        if (fire == null) {
            System.out.println("Erreur : L'émetteur de particules n'a pas pu être créé.");
            return;
        }
        // Chargement de la texture pour l'émetteur de particules
        Texture flameTexture = assetManager.loadTexture("Effect/flame.png");
        if (flameTexture == null) {
            System.out.println("Erreur : La texture flame.png n'a pas pu être chargée.");
            return;
        }
        // Application du matériau à l'émetteur
        Material mat_red = new Material(assetManager, "Common/MatDefs/Misc/Particle.j3md");
        mat_red.setTexture("Texture", flameTexture);
        fire.setMaterial(mat_red);

        // Configuration des propriétés de l'émetteur
        fire.setImagesX(2);
        fire.setImagesY(2);  // Animation de texture 2x2
        fire.setStartColor(new ColorRGBA(1f, 0.6f, 0f, 1f));  // Début plus orange
        fire.setEndColor(new ColorRGBA(1f, 0.3f, 0f, 0.6f));    // Fin plus rouge
        fire.getParticleInfluencer().setInitialVelocity(new Vector3f(0, 0.5f, 0));  // Réduire la vitesse initiale
        fire.getParticleInfluencer().setVelocityVariation(0.1f);  // Diminuer la variation de vitesse
        fire.setStartSize(40f);
        fire.setEndSize(40f);

        fire.setLowLife(1f);
        fire.setHighLife(5f);



        fire.setLocalTranslation(0, 0, 0);  // Position de départ

        // Attacher l'émetteur au rootNode
        rootNode.attachChild(fire);

    }

    private void setupInputMappings() {
        inputManager.addMapping("MoveForward", new KeyTrigger(KeyInput.KEY_W));
        inputManager.addMapping("MoveLeft", new KeyTrigger(KeyInput.KEY_A));
        inputManager.addMapping("MoveBackward", new KeyTrigger(KeyInput.KEY_S));
        inputManager.addMapping("MoveRight", new KeyTrigger(KeyInput.KEY_D));
        inputManager.addListener(movementListener, "MoveForward", "MoveLeft", "MoveBackward", "MoveRight");

        inputManager.addMapping("Select", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addListener(getClickListener(), "Select");

        inputManager.addMapping("SpeedUp", new KeyTrigger(KeyInput.KEY_P));
        inputManager.addMapping("SlowDown", new KeyTrigger(KeyInput.KEY_SEMICOLON));
        inputManager.addMapping("Inverse", new KeyTrigger(KeyInput.KEY_I));
        inputManager.addListener(speedControlListener, "SpeedUp", "SlowDown","Inverse");

        inputManager.addMapping("MouseX+", new MouseAxisTrigger(MouseInput.AXIS_X, true));
        inputManager.addMapping("MouseX-", new MouseAxisTrigger(MouseInput.AXIS_X, false));
        inputManager.addMapping("MouseY+", new MouseAxisTrigger(MouseInput.AXIS_Y, true));
        inputManager.addMapping("MouseY-", new MouseAxisTrigger(MouseInput.AXIS_Y, false));

        inputManager.addListener(mouseMoveListener, "MouseX+", "MouseX-", "MouseY+", "MouseY-");

        inputManager.addMapping("NextPlanet", new KeyTrigger(KeyInput.KEY_RIGHT)); // Flèche droite
        inputManager.addMapping("PreviousPlanet", new KeyTrigger(KeyInput.KEY_LEFT)); // Flèche gauche
        inputManager.addListener(changeViewListener, "NextPlanet", "PreviousPlanet");


    }

    //Fonction recupérant la planète selectionné
    public CollisionResult getClickedPlanet() {
        hud.hidePlanetInfo();
        Vector3f cameraPosition = cam.getLocation();
        Vector3f rayDirection = cam.getDirection().normalize();
        //On lance un rayon dans la trajectoire de la caméra
        Ray ray = new Ray(cameraPosition, rayDirection);
        CollisionResults results = new CollisionResults();
        rootNode.collideWith(ray, results);
        //si on détecte plusieurs résultats on récupère le plus proche
        if (results.size() > 0) {
            CollisionResult closest = results.getClosestCollision();
            System.out.println("Planète détectée : " + closest.getGeometry().getName());
            return closest;
        }
        return null;
    }

    //Gestion des mise à jour
    @Override
    public void simpleUpdate(float tpf) {
        // Appliquer le facteur de vitesse globale
        float adjustedTpf = tpf * globalSpeedFactor;

        //Rotations des planètes autour du soleil
        // Mise à jour des planètes
        for (Planet planet : solarSystem.getPlanets().values()) {
            if (isMoon(planet)) {
                // Mise à jour de la lune autour de la terre
                updateMoonOrbit(adjustedTpf);
            } else {
                planet.updateOrbit(adjustedTpf, planet.getMass());
            }


            if (planet.getName() == "Saturn") {
                planet.updateRingPosition(adjustedTpf, (Geometry) rootNode.getChild("SaturnRing"));
            }
            if (planet.getName() == "Earth") {
                planet.updateCloud(adjustedTpf, (Geometry) rootNode.getChild("EarthClouds"));
            }


            if (planet.getName() == "Phobos") {
                planet.updateTrajectory(trajectories.get(planet.getName() + "_trajectory"), getPlanetMother(planet));
            }
            if (planet.getName() == "Deimos") {
                planet.updateTrajectory(trajectories.get(planet.getName() + "_trajectory"), getPlanetMother(planet));
            }
            if (planet.getName() == "Io") {
                planet.updateTrajectory(trajectories.get(planet.getName() + "_trajectory"), getPlanetMother(planet));
            }
            if (planet.getName() == "Europa") {
                planet.updateTrajectory(trajectories.get(planet.getName() + "_trajectory"), getPlanetMother(planet));
            }
            if (planet.getName() == "Moon") {
                planet.updateTrajectory(trajectories.get(planet.getName() + "_trajectory"), getPlanetMother(planet));
            }
        }


        //Maj asteroides
        solarSystem.getAsteroidBelt().getAsteroids().forEach(asteroid -> {
            asteroid.updateOrbit(adjustedTpf);
        });

        //Gestion de la caméra si l'on selectionne une planète
        if (targetPlanet != null && cameraController != null) {
            cameraController.updateCameraPosition();
        }

        // Mise à jour des coordonnées de la souris
        Vector2f currentMousePosition = inputManager.getCursorPosition();
        Vector2f mouseDelta = currentMousePosition.subtract(previousMousePosition);

        if (mouseDelta.lengthSquared() > 0) {
            //System.out.println("Mouse Delta X: " + mouseDelta.x + ", Mouse Delta Y: " + mouseDelta.y);
            cameraController.handleMouseMovement(mouseDelta.x, mouseDelta.y);
        }


        if (fire != null) {
            // Émettre toutes les particules, ou tu peux aussi appeler emitParticle() pour émettre une seule particule
            fire.emitAllParticles();  // Cette méthode déclenche l'émission de toutes les particules
        } else {
            System.out.println("Erreur : L'émetteur de particules n'a pas été initialisé.");
        }

        previousMousePosition = currentMousePosition;

    }

    //Listener des mouvements de souris afin d'effectuer une rotation autour d'un astre
    private final AnalogListener mouseMoveListener = new AnalogListener() {
        @Override
        public void onAnalog(String name, float value, float tpf) {
            float sensitivity = 10f;  // Sensibilité du mouvement

            float deltaX = 0, deltaY = 0;
            if (name.equals("MouseX+")) deltaX = sensitivity * value;
            if (name.equals("MouseX-")) deltaX = -sensitivity * value;
            if (name.equals("MouseY+")) deltaY = -sensitivity * value;
            if (name.equals("MouseY-")) deltaY = sensitivity * value;

            if (deltaX != 0 || deltaY != 0) {
                //System.out.println("Mouse Moved! Delta X: " + deltaX + ", Delta Y: " + deltaY);
                cameraController.handleMouseMovement(deltaX, deltaY);
            }
        }
    };

    private void updateMoonOrbit(float tpf) {
        Planet earth = solarSystem.getPlanet("Earth");
        Planet moon = solarSystem.getPlanet("Moon");
        if (earth != null && moon != null) {
            moon.updateOrbitAroundPlanet(tpf, earth.geometry.getWorldTranslation(), moon.getMass());
        }
        Planet mars = solarSystem.getPlanet("Mars");
        Planet phobos = solarSystem.getPlanet("Phobos");
        Planet deimos = solarSystem.getPlanet("Deimos");
        if (mars != null && phobos != null && deimos != null) {
            phobos.updateOrbitAroundPlanet(tpf, mars.geometry.getWorldTranslation(), phobos.getMass());
            deimos.updateOrbitAroundPlanet(tpf, mars.geometry.getWorldTranslation(), deimos.getMass());
        }
        Planet jupiter = solarSystem.getPlanet("Jupiter");
        Planet io = solarSystem.getPlanet("Io");
        Planet europa = solarSystem.getPlanet("Europa");
        if (jupiter != null && io != null && europa != null) {
            io.updateOrbitAroundPlanet(tpf, jupiter.geometry.getWorldTranslation(), io.getMass());
            europa.updateOrbitAroundPlanet(tpf, jupiter.geometry.getWorldTranslation(), europa.getMass());
        }

    }


    private boolean isMoon(Planet planet) {
        // Vérifie si la planète fait partie des lunes connues (Lune, Phobos, Deimos...)
        return planet.getName().equals("Moon") || planet.getName().equals("Phobos") || planet.getName().equals("Deimos") || planet.getName().equals("Europa") || planet.getName().equals("Io");
    }

    private Planet getPlanetMother(Planet moon) {
        // Retourne la planète mère en fonction du nom de la lune
        switch (moon.getName()) {
            case "Moon":
                return solarSystem.getPlanet("Earth");
            case "Phobos":
                return solarSystem.getPlanet("Mars");
            case "Deimos":
                return solarSystem.getPlanet("Mars");
            case "Europa":
                return solarSystem.getPlanet("Jupiter");
            case "Io":
                return solarSystem.getPlanet("Jupiter");
            default:
                throw new IllegalArgumentException("Planète mère inconnue pour la lune : " + moon.getName());
        }
    }


    //Fonction calcul les trajectoire des planets
    private void createTrajectory(Planet planet, AssetManager assetManager) {
        if (trajectories.containsKey(planet.getName() + "_trajectory")) {
            // Supprimer l'ancienne trajectoire pour la planète
            Geometry oldTrajectory = trajectories.get(planet.getName() + "_trajectory");
            rootNode.detachChild(oldTrajectory);  // Détache l'ancienne trajectoire du rootNode
            trajectories.remove(planet.getName() + "_trajectory");  // Retire l'ancienne trajectoire du mappage
        }

        if (isMoon(planet)) {
            // Si la planète est une lune, créer une trajectoire pour elle, mais sans recalculer la trajectoire à chaque fois
            Planet planetMother = getPlanetMother(planet);
            createMoonTrajectory(planet, planetMother, assetManager);
        } else {
            // Trajectoire pour les planètes classiques
            float distanceFromSun = planet.getDistanceFromSun();
            int numPoints = 500;
            Vector3f[] points = new Vector3f[numPoints];
            float eccentricity = planet.getEccentricity();

            // Crée un ensemble de points pour représenter l'orbite
            for (int i = 0; i < numPoints; i++) {
                float angle = (i / (float) numPoints) * FastMath.TWO_PI;
                float a = distanceFromSun;
                float e = eccentricity;
                float r = (a * (1 - e * e)) / (1 + e * FastMath.cos(angle));
                float x = r * FastMath.cos(angle);
                float y = r * FastMath.sin(angle) * FastMath.sin(planet.getInclinationAngle())*0.1f; // Inclinaison sur Y
                float z = r * FastMath.sin(angle) ; // Appliquer aussi sur Z
                points[i] = new Vector3f(x, y, z).add(planet.getOrbitOffset());

            }
            points[points.length - 1] = points[0]; // Ferme l'orbite

            // Mesh pour la trajectoire
            Mesh trajectoryMesh = new Mesh();
            trajectoryMesh.setMode(Mesh.Mode.LineStrip);

            // Interpolation pour rendre la trajectoire plus fluide
            Vector3f[] smoothedPoints = interpolatePoints(points, 20);

            trajectoryMesh.setBuffer(VertexBuffer.Type.Position, 3, convertToFloatArray(smoothedPoints));
            trajectoryMesh.updateBound();

            // Création de la géométrie pour la trajectoire
            Geometry trajectory = new Geometry(planet.getName() + "_trajectory", trajectoryMesh);

            Material trajectoryMat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            trajectoryMat.setColor("Color", ColorRGBA.White);  // Couleur vive pour la trajectoire
            trajectory.setMaterial(trajectoryMat);

            // Assurer que la trajectoire est rendue à la fin du rendu, après les planètes
            trajectory.setQueueBucket(RenderQueue.Bucket.Transparent);

            // Ajouter la géométrie au rootNode pour l'affichage
            rootNode.attachChild(trajectory);

            // Ajouter la trajectoire dans un mappage pour pouvoir y accéder plus tard
            trajectories.put(planet.getName(), trajectory);
        }
    }

    private void createMoonTrajectory(Planet moon, Planet planetMother, AssetManager assetManager) {
        //System.out.println("test");
        float distanceFromMother = moon.getDistanceFromSun();  // Distance de la lune à sa planète mère
        int numPoints = 500;
        Vector3f[] points = new Vector3f[numPoints];

        // Crée la trajectoire de la lune autour de sa planète mère
        for (int i = 0; i < numPoints; i++) {
            float angle = (i / (float) numPoints) * FastMath.TWO_PI;
            float a = distanceFromMother; // Demi-grand axe de l'orbite de la lune autour de la planète
            float e = moon.getEccentricity(); // Excentricité de l'orbite de la lune
            // Calcul de la distance r en utilisant la formule de Kepler
            float r = (a * (1 - e * e)) / (1 + e * FastMath.cos(angle));


            float x = r * FastMath.cos(angle);
            float y = r * FastMath.sin(angle) * FastMath.sin(moon.getInclinationAngle())*0.1f; // Inclinaison réelle
            float z = r * FastMath.sin(angle);
            Vector3f localPosition = new Vector3f(x, y, z);
            points[i] = planetMother.getGeometry().getWorldTranslation().add(localPosition);

        }




        points[points.length - 1] = points[0]; // Ferme l'orbite

        // Créer un Mesh pour la trajectoire de la lune
        Mesh trajectoryMesh = new Mesh();
        trajectoryMesh.setMode(Mesh.Mode.LineStrip);

        // Interpolation pour rendre la trajectoire plus fluide
        Vector3f[] smoothedPoints = interpolatePoints(points, 50);

        trajectoryMesh.setBuffer(VertexBuffer.Type.Position, 3, convertToFloatArray(smoothedPoints));
        trajectoryMesh.updateBound();

        // Création de la géométrie pour la trajectoire
        Geometry trajectory = new Geometry(moon.getName() + "_trajectory", trajectoryMesh);

        Material trajectoryMat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        trajectoryMat.setColor("Color", ColorRGBA.White);  // Couleur vive pour la trajectoire
        trajectory.setMaterial(trajectoryMat);

        // Assurer que la trajectoire soit rendue à la fin
        trajectory.setQueueBucket(RenderQueue.Bucket.Transparent);

        // Ajouter la géométrie au rootNode pour l'affichage
        rootNode.attachChild(trajectory);

        // Ajouter la trajectoire dans un mappage pour pouvoir y accéder plus tard
        trajectories.put(moon.getName() + "_trajectory", trajectory);

        // Initialisation de la position de la lune sur la trajectoire
        moon.setOrbitAngle(0);  // Position initiale de la lune à t = 0

    }


    private Vector3f[] interpolatePoints(Vector3f[] points, int numIntermediatePoints) {
        List<Vector3f> interpolatedList = new ArrayList<>();
        for (int i = 0; i < points.length - 1; i++) {
            Vector3f start = points[i];
            Vector3f end = points[i + 1];
            interpolatedList.add(start);

            // Lissage plus avancé pour une interpolation plus fine
            for (int j = 1; j <= numIntermediatePoints; j++) {
                float t = j / (float) (numIntermediatePoints + 1);
                interpolatedList.add(start.interpolateLocal(end, t));
            }
        }
        interpolatedList.add(points[points.length - 1]);
        return interpolatedList.toArray(new Vector3f[0]);
    }


    private float[] convertToFloatArray(Vector3f[] points) {
        float[] floatArray = new float[points.length * 3];
        int idx = 0;
        for (Vector3f point : points) {
            floatArray[idx++] = point.x;
            floatArray[idx++] = point.y;
            floatArray[idx++] = point.z;
        }
        return floatArray;
    }





    private void addCrosshair() {
        BitmapText crosshair = new BitmapText(guiFont, false);
        crosshair.setText("+");
        crosshair.setSize(30);
        crosshair.setColor(ColorRGBA.White);

        // Calculer la position pour centrer le crosshair
        float x = settings.getWidth() / 2 - crosshair.getLineWidth() / 2;
        float y = settings.getHeight() / 2 + crosshair.getLineHeight() / 4;
        crosshair.setLocalTranslation(x, y, 0);

        guiNode.attachChild(crosshair);  // Ajouter le crosshair à l'interface graphique
    }
    // Cette méthode met à jour le far plane de la caméra pour pouvoir voir des objets éloignés.
    private void updateCameraFarPlane() {
        float farPlaneDistance = 100000f;  // Distance du far plane
        cam.setFrustumPerspective(45f, (float) settings.getWidth() / (float) settings.getHeight(), 1f, farPlaneDistance);
    }

    //Listener des mouvements avec zqsd -> afin de désactiver la selection sur une planète
    private final ActionListener movementListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (isPressed) {
                hud.hidePlanetInfo();
                if (name.equals("MoveForward") || name.equals("MoveLeft") || name.equals("MoveBackward") || name.equals("MoveRight")) {
                    setTargetPlanet(null);
                    flyCam.setEnabled(true);

                }
            }
        }
    };

    //ce listener permet de changer la vitesse de rotation des astres
    private final ActionListener speedControlListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (isPressed) {
                if (name.equals("SpeedUp")) {
                    globalSpeedFactor *= 1.2f; // Augmente de 20%
                } else if (name.equals("SlowDown")) {
                    globalSpeedFactor *= 0.8f; // Réduit de 20%
                } else if (name.equals("Inverse")) {
                    globalSpeedFactor *=-1f;
                }
                System.out.println("Vitesse actuelle des rotations : " + globalSpeedFactor);
            }
        }
    };

    // Listener pour les flèches gauche et droite
    private final ActionListener changeViewListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (isPressed) {
                hud.hidePlanetInfo();
                if (name.equals("NextPlanet")) {
                    // Passer à la planète suivante
                    currentPlanetIndex = (currentPlanetIndex + 1) % planetList.size();
                    setTargetPlanet(planetList.get(currentPlanetIndex));
                } else if (name.equals("PreviousPlanet")) {
                    // Passer à la planète précédente
                    currentPlanetIndex = (currentPlanetIndex - 1 + planetList.size()) % planetList.size();
                    setTargetPlanet(planetList.get(currentPlanetIndex));

                }
            }
        }
    };


    //Getter/Setter
    public CameraController getCameraController() {
        return cameraController;
    }

    public Planet getTargetPlanet() {
        return targetPlanet;
    }

    // Fonction pour changer de planète et déplacer la caméra
    public void setTargetPlanet(Planet planet) {
        targetPlanet = planet;
        if (planet != null) {
            // Déplacer la caméra vers la planète
            Vector3f planetPosition = planet.getGeometry().getWorldTranslation();
            cam.setLocation(planetPosition.add(0, 50, 100)); // Placer la caméra à une distance de la planète
            cam.lookAt(planetPosition, Vector3f.UNIT_Y); // Faire en sorte que la caméra regarde la planète
            hud.updatePlanetInfo("Planète : " + targetPlanet.getName() +
                    "\nDistance du soleil : " + targetPlanet.distanceFromSun + " millions de km" +
                    "\nVitesse orbitale : " + targetPlanet.orbitSpeed + " AU/jour"+
                    "\nMasse planète : " + targetPlanet.mass + "*10^23");
        }

    }


    //Listener qui détecte si on clique sur une planète afin de bloquer la caméra sur un astre
    public AnalogListener getClickListener() {
        return new AnalogListener() {
            @Override
            public void onAnalog(String name, float value, float tpf) {
                if ("Select".equals(name)) {
                    //appel de la fonction collision
                    CollisionResult closest = getClickedPlanet();
                    if (closest != null) {
                        String clickedPlanetName = closest.getGeometry().getName();
                        Planet newTargetPlanet = solarSystem.getPlanet(clickedPlanetName);
                        if (clickedPlanetName.equals("EarthClouds")){
                            clickedPlanetName = "Earth";
                            newTargetPlanet = solarSystem.getPlanet(clickedPlanetName);
                        }
                        if (newTargetPlanet != null) {
                            //mise en place de la section de planete
                            setTargetPlanet(newTargetPlanet);
                            getInputManager().setCursorVisible(false);

                            hud.hidePlanetInfo();
                            // Met à jour l'HUD avec les informations de la planète
                            hud.updatePlanetInfo("Planète : " + clickedPlanetName +
                                    "\nDistance du soleil : " + newTargetPlanet.distanceFromSun + " millions de km" +
                                    "\nVitesse orbitale : " + newTargetPlanet.orbitSpeed + " UA/jour"+// UA =unité astronomique
                                    "\nMasse planète : " +newTargetPlanet.mass + "*10^23");
                        }
                        System.out.println("isPlanetSelected: " + getTargetPlanet());
                        getCameraController().previousMousePosition = getInputManager().getCursorPosition();

                    }
                }
            }
        };
    };





}