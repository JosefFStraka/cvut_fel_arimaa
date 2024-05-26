package dev.m4gicpi3.arimma;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.*;

public class MainApplication extends Application {
    private static final Logger logger = Logger.getLogger(MainApplication.class.getName());
    public static SceneManager mainScemeManager;

    @Override
    public void start(Stage stage) throws IOException {
        mainScemeManager = new SceneManager(stage);
        loadScenes();

        logger.info("Showing scene");
        stage.setTitle("Main menu");
        mainScemeManager.setScane("main-view");
        stage.show();
    }

    public static void main(String[] args) {
        for (String arg : args) {
            if (arg.equals("-nolog")) {
                //https://stackoverflow.com/a/3363747 RAAAHHH
                LogManager.getLogManager().reset();
            }
        }


        logger.info("main");

        Logger.getGlobal().setLevel(Level.FINE);

        Settings.init();
        launch();
    }

    private void loadScenes() throws IOException{
        logger.info("Loading scenes");
        loadScene("main-view");
        loadScene("game-view");
    }
    private void loadScene(String name) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(name+".fxml"));
        Scene scene = new Scene(fxmlLoader.load(), Settings.WINDOW_WIDTH, Settings.WINDOW_HEIGHT);

        try {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("root.css")).toExternalForm());
        } catch (NullPointerException e) {
            logger.log(Level.WARNING, "Failed to load scene css", e);
        }

        mainScemeManager.addScene(name, scene);

    }
}