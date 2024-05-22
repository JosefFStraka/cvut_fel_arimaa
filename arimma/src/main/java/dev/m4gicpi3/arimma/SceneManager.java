package dev.m4gicpi3.arimma;

import dev.m4gicpi3.arimma.Controllers.MainController;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Manages different scenes within a JavaFX application.
 * Allows adding, removing, and setting scenes by name.
 */
public class SceneManager {
    private static final Logger logger = Logger.getLogger(SceneManager.class.getName());
    private final HashMap<String, Scene> sceneMap = new HashMap<>();

    private final Stage mainStage;

    /**
     * Constructs a SceneManager with the specified main stage.
     *
     * @param mainStage the primary stage for this application
     */
    public SceneManager(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Gets the main stage.
     *
     * @return the main stage
     */
    public Stage getMainStage() {
        return mainStage;
    }

    /**
     * Adds a scene to the scene manager.
     *
     * @param name  the name of the scene
     * @param scene the scene to be added
     */
    public void addScene(String name, Scene scene) {
        sceneMap.put(name, scene);
    }

    /**
     * Removes a scene from the scene manager.
     *
     * @param name the name of the scene to be removed
     */
    public void removeScene(String name) {
        sceneMap.remove(name);
    }

    /**
     * Sets the current scene to the specified scene.
     *
     * @param name the name of the scene to set
     */
    public void setScane(String name) {
        logger.info("setting scene to " + name);
        Scene scene = sceneMap.get(name);
        mainStage.setScene(scene);
    }
}
