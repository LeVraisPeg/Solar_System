package fr.univtln.pegliasco.project;

import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;


public class CameraController {
    //passage des parametres
    private final Camera cam;
    private final SolarSystemApp app;

    //parametres pour les rotations de caméra autour des astres
    private float azimut = 0f;
    private float elevation = 0f;
    private float cameraDistance = 5f;
    public Vector2f previousMousePosition;


    //builder
    public CameraController(SolarSystemApp app, Camera cam) {
        this.app = app;
        this.cam = cam;
        this.previousMousePosition = new Vector2f(0, 0);


    }

    //fonction qui gère les mouvements de souris
    public void handleMouseMovement(float mouseDeltaX, float mouseDeltaY) {
        //On vérifie si on a slectionné une planete
        if (app.getTargetPlanet() == null) return;

        // Sensibilité de la rotation
        float sensitivity = 10f;

        // Mettre à jour l'azimut (rotation horizontale)
        azimut += mouseDeltaX * sensitivity;

        // Mettre à jour l'élévation (rotation verticale)
        elevation -= mouseDeltaY * sensitivity;

        // Limiter l'élévation pour empêcher la caméra de faire des mouvements étranges
        elevation = Math.max(-85f, Math.min(85f, elevation));

        // Mise à jour de la position de la caméra
        updateCameraPosition();
    }


    //Maj de la position de la cam
    public void updateCameraPosition() {
        if (app.getTargetPlanet() == null) return;

        Vector3f planetPosition = app.getTargetPlanet().geometry.getWorldTranslation();

        //Gestion de la position de la caméra en fonction de la taille de la planete
        float planetScale = app.getTargetPlanet().geometry.getLocalScale().x;
        cameraDistance = (planetScale * 10f)+5f;

        // Calculer la position de la caméra en coordonnées sphériques
        float x = planetPosition.x + cameraDistance * (float) Math.cos(Math.toRadians(elevation)) * (float) Math.sin(Math.toRadians(azimut));
        float y = planetPosition.y + cameraDistance * (float) Math.sin(Math.toRadians(elevation));
        float z = planetPosition.z + cameraDistance * (float) Math.cos(Math.toRadians(elevation)) * (float) Math.cos(Math.toRadians(azimut));

        // Définir la nouvelle position de la caméra
        cam.setLocation(new Vector3f(x, y, z));

        // La caméra regarde toujours la planète
        cam.lookAt(planetPosition, Vector3f.UNIT_Y);
    }


}


