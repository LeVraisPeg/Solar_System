package fr.univtln.pegliasco.project;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import java.util.Random;

//classe permet la gestion des calculs des orbits, et des rotations des astres ainsi que leur position
public class Planet {
    public Geometry geometry;
    public float distanceFromSun;
    public float orbitSpeed;
    public float rotationSpeed;
    private float orbitAngle;
    private String name;
    private Node planetNode;
    private Vector3f orbitOffset = new Vector3f(0.0f, 0.0f, 0.0f);
    private float inclinationAngle;
    public float mass;
    public float eccentricity;
    private Random random;


    // Constante gravitationnelle
    private static final float G = 6.67430e-11f;


    public Planet(Geometry geometry, float distanceFromSun, float orbitSpeed, float rotationSpeed,float inclinationAngle,float mass,float eccentricity, String name) {
        this.geometry = geometry;
        this.distanceFromSun = distanceFromSun;
        this.orbitSpeed = orbitSpeed;
        this.rotationSpeed = rotationSpeed;
        this.name =name;
        this.planetNode = new Node(name);
        this.planetNode.attachChild(geometry);
        this.inclinationAngle = inclinationAngle;
        this.mass = mass;
        this.eccentricity = eccentricity;
        this.random = new Random();
        this.orbitAngle = random.nextFloat() * (float) (2 * Math.PI);
    }

    // Calcul de la vitesse orbitale basée sur la loi de Newton
    public float calculateOrbitalSpeed(float massOfCentralBody) {
        // Vitesse orbitale v = sqrt(G * M / r)
        return (float) Math.sqrt(G * massOfCentralBody / distanceFromSun);
    }

    public Vector3f calculateOrbitPosition(float tpf,float orbitalSpeed) {
        // Mise à jour de l'angle orbital
        orbitAngle += Math.min(orbitSpeed * tpf*0.1, Math.PI * 2);


        // Si l'angle dépasse un tour complet, on le ramène entre 0 et 2π
        if (orbitAngle > 2 * Math.PI) {
            orbitAngle -= 2 * Math.PI;
        }
        float r = (distanceFromSun * (1 - eccentricity * eccentricity)) / (1 + eccentricity * FastMath.cos(orbitAngle));


        float x = r * FastMath.cos(orbitAngle);
        float y = r * FastMath.sin(orbitAngle) * FastMath.sin(inclinationAngle)*0.1f; // Inclinaison en Y
        float z = r * FastMath.sin(orbitAngle) ;
        return new Vector3f(x, y, z).add(orbitOffset);


    }

    public void updateOrbit(float tpf,float massOfCentralBody) {
        float orbitalSpeed = calculateOrbitalSpeed(massOfCentralBody);

        // Calcul de la nouvelle position orbitale
        Vector3f newPosition = calculateOrbitPosition(tpf, orbitalSpeed);


        // Application de la nouvelle position
        geometry.setLocalTranslation(newPosition);

        // Rotation de la planète sur elle-même
        geometry.rotate(0, 0, rotationSpeed * tpf);
    }

    public void updateOrbitAroundPlanet(float tpf, Vector3f planetPosition,float massOfCentralBody) {
        // Calcul de la nouvelle position orbitale
        float orbitalSpeed = calculateOrbitalSpeed(massOfCentralBody);

        Vector3f newPosition = calculateOrbitPosition(tpf, orbitalSpeed);

        // Définition de la position de la lune relative à la planète
        geometry.setLocalTranslation(planetPosition.add(newPosition));

        // Rotation de la lune
        geometry.rotate(0, 0, rotationSpeed * tpf);
    }


    public void updateRingPosition(float tpf, Geometry saturnRing) {
        if (saturnRing != null) {
            // Placer l'anneau à la même position que Saturne
            saturnRing.setLocalTranslation(geometry.getLocalTranslation());

            // Appliquer la même rotation à l'anneau
            saturnRing.rotate(0,0, rotationSpeed * tpf);  // L'anneau tourne avec Saturne
        }
    }

    public void updateCloud(float tpf, Geometry earthCloud) {
        if (earthCloud != null) {
            earthCloud.setLocalTranslation(geometry.getLocalTranslation());
            earthCloud.rotate(0, 0, rotationSpeed * tpf);
        }
    }

    public void updateTrajectory(Geometry trajectory,Planet planetMother) {
        if (trajectory != null) {
            Vector3f planetPosition = planetMother.getGeometry().getLocalTranslation();
            trajectory.setLocalTranslation(planetPosition);
        }
    }


    public Geometry getGeometry() {
        return geometry;
    }

    public float getDistanceFromSun() {
        return distanceFromSun;
    }


    public String getName() {
        return name;
    }

    public Node getPlanetNode() {
        return planetNode;
    }

    public Vector3f getOrbitOffset() {
        return orbitOffset;
    }

    public float getOrbitAngle() {
        return orbitAngle;
    }

    public float getOrbitSpeed() {
        return orbitSpeed;
    }

    public void setOrbitOffset(Vector3f offset) {
        this.orbitOffset = offset;
    }

    public void setOrbitAngle(float orbitAngle) {
        this.orbitAngle = orbitAngle;
    }

    public float getMass() {
        return mass;
    }


    public float getEccentricity() {
        return eccentricity;
    }

    public float getInclinationAngle() {
        return inclinationAngle;
    }
}
