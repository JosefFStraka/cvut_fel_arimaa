package dev.m4gicpi3.arimma;

import dev.m4gicpi3.arimma.Controllers.MainController;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.logging.Logger;

public class SceneManager {
    private static final Logger logger = Logger.getLogger(SceneManager.class.getName());
    private final HashMap<String, Scene> sceneMap = new HashMap<>();

    public Stage getMainStage() {
        return mainStage;
    }
    private final Stage mainStage;
    public SceneManager(Stage mainStage) {
        this.mainStage = mainStage;
    }
    public void addScene(String name, Scene scene) {
        sceneMap.put(name, scene);
    }
    public void removeScene(String name) {
        sceneMap.remove(name);
    }
    public void setScane(String name) {
        logger.info("setting scene to "+name);
        Scene scene = sceneMap.get(name);
        this.mainStage.setScene(scene);
    }
}
