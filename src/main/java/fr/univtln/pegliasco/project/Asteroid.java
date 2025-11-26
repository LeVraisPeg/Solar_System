package fr.univtln.pegliasco.project;

import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import java.util.Random;


public class Asteroid {
    private Geometry geometry;
    private float distanceFromSun;
    private float orbitSpeed;
    private float rotationSpeed;
    private float orbitAngle ;
    private String name;
    private Node asteroidNode;
    private Random random;

    public Asteroid(Geometry geometry, float distanceFromSun, float orbitSpeed, float rotationSpeed, String name) {
        this.geometry = geometry;
        this.distanceFromSun = distanceFromSun;
        this.orbitSpeed = orbitSpeed;
        this.rotationSpeed = rotationSpeed;
        this.name = name;
        this.asteroidNode = new Node(name);
        this.asteroidNode.attachChild(geometry);
        this.random = new Random();
        this.orbitAngle = random.nextFloat() * (float) (2 * Math.PI);
    }

    public void updateOrbit(float tpf) {
        // Mise à jour de l'angle orbital pour l'astéroïde
        orbitAngle += orbitSpeed * tpf;
        if (orbitAngle > 2 * Math.PI) {
            orbitAngle -= 2 * Math.PI;
        }

        geometry.setLocalTranslation(
                distanceFromSun * (float) Math.cos(orbitAngle),  // Position en X sur l'orbite
                0,  // Peut être ajusté si on veut de l'inclinaison
                distanceFromSun * (float) Math.sin(orbitAngle)   // Position en Z sur l'orbite
        );

        geometry.rotate(0, 0, rotationSpeed * tpf);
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

    public Node getAsteroidNode() {
        return asteroidNode;
    }
}



