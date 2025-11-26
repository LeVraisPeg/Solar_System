package fr.univtln.pegliasco.project;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Sphere;
import com.jme3.scene.shape.Torus;
import com.jme3.texture.Texture;
import com.jme3.util.TangentBinormalGenerator;






import java.util.HashMap;
import java.util.Map;

//Cette classe s'occupe de la gestion de la création des astres
public class SolarSystem {
    private final Map<String, Planet> planets = new HashMap<>();
    private final AssetManager assetManager;
    private AsteroidBelt asteroidBelt;

    public SolarSystem(AssetManager assetManager) {
        this.assetManager = assetManager;
        initialisePlanets();
        asteroidBelt = new AsteroidBelt(assetManager);
    }
    private void initialisePlanets() {
        // Création des planètes

        planets.put("Sun", new Planet(createPlanet("Sun", 14F, "Material/sun.jpg","Material/sun_normal.jpg"), 0.0f, 0.0f, 0.01f,0f,1.989e7f,0f,"Sun"));
        planets.put("Mercury", new Planet(createPlanet("Mercury", 0.5F, "Material/mercury.jpg","Material/mercury_normal.jpg"), 58.0f, 0.0047f, 0.01f,7.0f,3.3011f,0.2056f,"Mercury"));
        planets.put("Venus", new Planet(createPlanet("Venus", 1.2F, "Material/venus.jpg","Material/venus_normal.jpg"), 108.0f, 0.0035f, 0.02f,3.39f,48.67f,0.0068f,"Venus"));
        planets.put("Earth", new Planet(createPlanet("Earth", 1.2F, "Material/earth.jpg","Material/earth_normal.jpg"), 149.0f, 0.0029f, 0.03f,0f,59.72f,0.0167f,"Earth"));
        planets.put("Mars", new Planet(createPlanet("Mars", 0.67F, "Material/mars.jpg","Material/mars_normal.jpg"), 227.0f, 0.0024f, 0.04f,1.85f,6.417f,0.0935f,"Mars"));
        planets.put("Jupiter", new Planet(createPlanet("Jupiter", 13.98F, "Material/jupiter.jpg","Material/jupiter_normal.jpg"), 778.0f, 0.0013f, 0.05f,1.31f,18.98e3f,0.0484f,"Jupiter"));
        planets.put("Saturn", new Planet(createPlanet("Saturn", 11.64F, "Material/saturn.jpg","Material/saturn_normal.jpg"), 1427.0f, 0.0009f, 0.06f,2.48f,568.3f,0.0565f,"Saturn"));
        planets.put("Uranus", new Planet(createPlanet("Uranus", 5.07F, "Material/uranus.jpg","Material/uranus_normal.jpg"), 2870.0f, 0.00068f, 0.07f,0.77f,86.81f,0.0463f,"Uranus"));
        planets.put("Neptune", new Planet(createPlanet("Neptune", 4.92F, "Material/neptune.jpg","Material/neptune_normal.jpg"), 4498.0f, 0.00053f, 0.08f,1.77f,102.4f,0.0097f,"Neptune"));
        planets.put("Moon",new Planet(createPlanet("Moon",0.3F,"Material/moon.jpg","Material/moon_normal.jpg"), 7f,0.02f,0.05f,51.45f,0.7347f,0.0549f,"Moon"));
        planets.put("Phobos", new Planet(createPlanet("Phobos", 0.1F, "Material/phobos.jpg", "Material/phobos_normal.jpg"), 0.09f+3f, 0.007f, 0.15f, 10.9f,0.0000107f,0.0151f,"Phobos"));
        planets.put("Deimos", new Planet(createPlanet("Deimos", 0.2F, "Material/deimos.jpg", "Material/deimos_normal.jpg"), 0.235f+4.4f, 0.005f, 0.2f, 17.9f,0.0000015f,0.0006f,"Deimos"));
        planets.put("Io", new Planet(createPlanet("Io", 0.5F, "Material/io.jpg", "Material/io_normal.jpg"), 42.0f+3f, 0.00022f, 0.04f,0.4f,0.8932f,0.0041f, "Io"));
        planets.put("Europa", new Planet(createPlanet("Europa", 0.5F, "Material/europa.jpg", "Material/europa_normal.jpg"), 67.0f+3f, 0.00018f, 0.03f,04.7f,0.47998f, 0.0091f,"Europa"));

        // Ajout des nuages pour la Terre
        Geometry clouds = createCloudLayer("EarthClouds", 1.25F, "Material/earth_cloud.jpg");
        planets.get("Earth").getPlanetNode().attachChild(clouds);

        //Anneau de saturne
        addSaturnRing();
    }


    private Geometry createPlanet(String name, float scale, String texturePath, String normalMapPath) {
        //Mise en place des matériaux
        Sphere sphereMesh= new Sphere(128, 128, 2f);
        Geometry geometry = new Geometry(name, sphereMesh);
        sphereMesh.setTextureMode(Sphere.TextureMode.Projected);


        Material material;
        //On ne donne pas de normal map au soleil
        if(name.equals("Sun")){
            material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            material.setTexture("ColorMap", assetManager.loadTexture(texturePath));

        }
        else {
            if(name.equals("Phobos")){
                // Charger le modèle Phobos sans fichier MTL
                Spatial basePhobosModel = assetManager.loadModel("Model/phobos.obj");
                // Vérifier que le modèle est bien un Geometry
                if (basePhobosModel instanceof Geometry) {
                    geometry = (Geometry) basePhobosModel;

                    // Créer un matériau et appliquer la texture diffuse
                    material = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");

                    // Appliquer la texture diffuse
                    Texture diffuseTexture = assetManager.loadTexture(texturePath);
                    material.setTexture("DiffuseMap", diffuseTexture);

                    // Définir la couleur diffuse et speculaire
                    material.setColor("Diffuse", ColorRGBA.White);
                    material.setColor("Specular", ColorRGBA.White);
                    material.setFloat("Shininess", 32); // Réglage de la brillance de la surface

                    // Appliquer le matériau au modèle Phobos
                    geometry.setMaterial(material);

                    // Redimensionner le modèle selon l'échelle donnée
                    geometry.setLocalScale(scale*0.2f);
                    geometry.rotate(-(float) Math.PI / 2, 0, 0);

                    // Retourner directement le modèle de Phobos avec son matériau
                    return geometry;
                } else {
                    System.out.println("Le modèle Phobos n'est pas de type Geometry.");
                }

            }
            if(name.equals("Deimos")){

                // Charger le modèle Phobos sans fichier MTL
                Spatial baseDeimosModel = assetManager.loadModel("Model/deimos.obj");
                // Vérifier que le modèle est bien un Geometry
                if (baseDeimosModel instanceof Geometry) {
                    geometry = (Geometry) baseDeimosModel;

                    // Créer un matériau et appliquer la texture diffuse
                    material = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");

                    // Appliquer la texture diffuse
                    Texture diffuseTexture = assetManager.loadTexture(texturePath);
                    material.setTexture("DiffuseMap", diffuseTexture);

                    // Définir la couleur diffuse et speculaire
                    material.setColor("Diffuse", ColorRGBA.White);
                    material.setColor("Specular", ColorRGBA.White);
                    material.setFloat("Shininess", 32); // Réglage de la brillance de la surface

                    // Appliquer le matériau au modèle Deimos
                    geometry.setMaterial(material);

                    // Redimensionner le modèle selon l'échelle donnée
                    geometry.setLocalScale(scale*0.2f);
                    geometry.rotate(-(float) Math.PI / 2, 0, 0);
                    // Retourner directement le modèle de Deimos avec son matériau
                    return geometry;
                } else {
                    System.out.println("Le modèle Deimos n'est pas de type Geometry.");
                }
            }
            TangentBinormalGenerator.generate(sphereMesh);
            material = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
            material.setTexture("DiffuseMap", assetManager.loadTexture(texturePath));

            // Application de la texture Normal Map
            //Normal map produitent sur un logiciel de retouche d'image
            Texture normalMap = assetManager.loadTexture(normalMapPath);

            //gestion erreur
            if (normalMap == null) {
                System.out.println("La normal map n'a pas pu être chargée.");
            }


            if(name.equals("Earth")){
                geometry.setQueueBucket(RenderQueue.Bucket.Opaque);
            }
            material.setTexture("NormalMap", normalMap);  // Appliquer la normal map au matériel

            // Définition de la couleur Diffuse et Specular
            material.setColor("Diffuse", ColorRGBA.White);
            material.setColor("Specular", ColorRGBA.White);
            material.setFloat("Shininess", 32); // Réglage de la brillance de la surface

        }
        geometry.setMaterial(material);
        //on positionne correctement le modèle
        geometry.rotate(-(float) Math.PI / 2, 0, 0);
        geometry.scale(scale);
        geometry.updateModelBound();
        return geometry;
    }

    private void addSaturnRing() {
        // Créer une forme torus pour l'anneau de Saturne
        Torus ring = new Torus(100, 16, 0.5f, 2f);
        // Définir le rayon et l'épaisseur de l'anneau
        Geometry ringGeometry = new Geometry("SaturnRing", ring);


        // Charger la texture de l'anneau
        Material ringMaterial = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        ringMaterial.setTexture("ColorMap", assetManager.loadTexture("Material/saturn_ring.jpg"));
        ringMaterial.setColor("Color", ColorRGBA.White);


        ringGeometry.setMaterial(ringMaterial);

        // Récupérer le Node de Saturne
        Planet saturn = planets.get("Saturn");
        Node saturnNode = saturn.getPlanetNode();  // Le Node de Saturne


        // Attacher l'anneau au Node de l'anneau
        saturnNode.attachChild(ringGeometry);

        // Rendre l'anneau horizontal (ajuster la rotation)
        ringGeometry.rotate( -(float) Math.PI / 2, 0,(float) Math.PI );  // L'anneau doit être tourné pour être horizontal
        ringGeometry.scale(1f, 1f, 0.01f);  // Appliquer l'échelle pour l'anneau
        ringGeometry.scale(16f);
        // Assurez-vous que l'anneau soit dessiné après Saturne pour qu'il soit transparent si nécessaire
        ringGeometry.setQueueBucket(RenderQueue.Bucket.Transparent);
    }



    private Geometry createCloudLayer(String name, float scale, String texturePath) {
        Sphere sphereMesh = new Sphere(128, 128, 2f);
        Geometry geometry = new Geometry(name, sphereMesh);
        sphereMesh.setTextureMode(Sphere.TextureMode.Projected);

        // Utilisation de Lighting.j3md pour l'éclairage
        Material material = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        material.setTexture("DiffuseMap", assetManager.loadTexture(texturePath)); // Texture des nuages

        // Ajouter la transparence avec le bon alpha
        material.setColor("Diffuse", new ColorRGBA(1f, 1f, 1f, 0.4f)); // Ajuster la transparence ici
        material.setColor("Specular", new ColorRGBA(1f, 1f, 1f, 1f)); // Spéculaire, effet de réflexion de la lumière
        material.setFloat("Shininess", 16f); // Réglage de la brillance

        // Active la transparence tout en permettant de voir la Terre
        material.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);  // Mode de mélange pour la transparence
        material.getAdditionalRenderState().setDepthWrite(false); // Ne pas écrire dans le buffer de profondeur (utile pour la transparence)
        material.getAdditionalRenderState().setDepthTest(true); // Test de profondeur activé

        // Réagir à la lumière
        material.setBoolean("UseMaterialColors", true);  // Utilisation des couleurs du matériau pour l'éclairage

        geometry.setMaterial(material);

        // Appliquer la rotation et la mise à l'échelle
        geometry.rotate(-(float) Math.PI / 2, 0, 0);
        geometry.setLocalTranslation(0, 0, 0.1f);  // Décalage léger pour éviter d'être à la même position que la Terre
        geometry.scale(scale);

        // Mettre dans la file transparente pour qu'ils soient rendus après la Terre
        geometry.setQueueBucket(RenderQueue.Bucket.Transparent);

        return geometry;
    }





    //getter
    public Planet getPlanet(String name) {
        return planets.get(name);
    }
    public Map<String, Planet> getPlanets() {
        return planets;
    }

    public AsteroidBelt getAsteroidBelt() {
        return asteroidBelt;
    }
}
