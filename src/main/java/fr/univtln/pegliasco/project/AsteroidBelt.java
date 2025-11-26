package fr.univtln.pegliasco.project;

import com.jme3.asset.AssetManager;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;


import java.util.ArrayList;
import java.util.List;

public class AsteroidBelt {
    private List<Asteroid> asteroids = new ArrayList<>();
    private AssetManager assetManager;

    public AsteroidBelt(AssetManager assetManager) {
        this.assetManager = assetManager;
        initialiseAsteroids();
    }

    private void initialiseAsteroids() {
        // Charger le modèle de base une seule fois pour optimiser la mémoire
        Spatial baseAsteroidModel = assetManager.loadModel("Model/asteroid.obj");

        for (int i = 0; i < 900; i++) {
            // Cloner le modèle pour chaque astéroïde
            Spatial asteroidModel = baseAsteroidModel.clone();

            // Définir un nom unique
            String name = "Asteroid_" + i;

            float minScale = 0.001f; // Taille minimale
            float maxScale = 0.05f;  // Taille maximale
            float scale = minScale + (float) Math.random() * (maxScale - minScale);


            // Définir le chemin de la texture
            String texturePath = "Material/asteroid.jpg";

            // Créer l'astéroïde avec le scale et la texture
            Geometry geometry = createAsteroid(name, scale, texturePath, asteroidModel);

            // Générer une position orbitale aléatoire
            float distanceFromSun = 5000.0f + (float) Math.random() * 100.0f;
            float orbitSpeed = 0.001f + (float) Math.random() * 0.001f;
            float rotationSpeed = 0.01f + (float) Math.random() * 0.02f;

            // Créer et ajouter l'astéroïde à la liste
            asteroids.add(new Asteroid(geometry, distanceFromSun, orbitSpeed, rotationSpeed, name));
        }

        for (int i = 0; i < 400; i++) {
            // Cloner le modèle pour chaque astéroïde
            Spatial asteroidModel = baseAsteroidModel.clone();

            // Définir un nom unique
            String name = "Asteroid_" + i;

            float minScale = 0.001f; // Taille minimale
            float maxScale = 0.05f;  // Taille maximale
            float scale = minScale + (float) Math.random() * (maxScale - minScale);


            // Définir le chemin de la texture
            String texturePath = "Material/asteroid.jpg";

            // Créer l'astéroïde avec le scale et la texture
            Geometry geometry = createAsteroid(name, scale, texturePath, asteroidModel);

            // Générer une position orbitale aléatoire
            float distanceFromSun = 500.0f + (float) Math.random() * 100.0f;
            float orbitSpeed = 0.001f + (float) Math.random() * 0.001f;
            float rotationSpeed = 0.01f + (float) Math.random() * 0.02f;

            // Créer et ajouter l'astéroïde à la liste
            asteroids.add(new Asteroid(geometry, distanceFromSun, orbitSpeed, rotationSpeed, name));
        }

    }

    private Geometry createAsteroid(String name, float scale, String texturePath, Spatial asteroidModel) {
        // Appliquer le scale correctement
        asteroidModel.setLocalScale(scale);

        // Vérifier que c'est bien un Geometry
        if (asteroidModel instanceof Node) {
            // Si c'est un Node, récupérer le premier Geometry enfant
            return (Geometry) ((Node) asteroidModel).getChild(0);
        } else if (asteroidModel instanceof Geometry) {
            return (Geometry) asteroidModel;
        } else {
            throw new IllegalArgumentException("L'astéroïde cloné n'est ni un Node ni un Geometry !");
        }
    }

    public List<Asteroid> getAsteroids() {
        return asteroids;
    }

}

