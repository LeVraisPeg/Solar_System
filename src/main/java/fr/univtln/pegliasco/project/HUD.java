package fr.univtln.pegliasco.project;
import com.jme3.app.state.AbstractAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;


public class HUD extends AbstractAppState {
    private BitmapText planetInfo;
    private SolarSystemApp app;

    public HUD(SolarSystemApp app) {
        this.app = app;
    }



    public void updatePlanetInfo(String info) {
        BitmapFont font = app.getAssetManager().loadFont("Interface/Fonts/Default.fnt");
        planetInfo = new BitmapText(font, false);
        planetInfo.setSize(20);  // Taille du texteselectPlanet
        planetInfo.setColor(ColorRGBA.White);
        planetInfo.setText("Sélectionnez une planète...");
        planetInfo.setLocalTranslation(10, app.getCamera().getHeight() - 10, 0);
        app.getGuiNode().attachChild(planetInfo);
        planetInfo.setText(info);
    }


    public void hidePlanetInfo() {
        if (planetInfo != null) {
            app.getGuiNode().detachChild(planetInfo);
        }
    }
}
