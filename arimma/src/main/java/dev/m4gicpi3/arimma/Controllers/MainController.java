package dev.m4gicpi3.arimma.Controllers;

import dev.m4gicpi3.arimma.MainApplication;
import dev.m4gicpi3.arimma.Settings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.logging.*;

public class MainController {
    private static final Logger logger = Logger.getLogger(MainController.class.getName());

    @FXML
    protected void onPlayButtonClick(ActionEvent event) {
        logger.info("onPlayButtonClick");
        MainApplication.mainScemeManager.setScane("game-view");
        Stage mainStage = MainApplication.mainScemeManager.getMainStage();

        mainStage.setTitle("Game Window");
        mainStage.setMinHeight(Settings.TILE_SIZE * Settings.FIELD_HEIGHT + 40);
        mainStage.setMinWidth(Settings.TILE_SIZE * (Settings.FIELD_WIDTH + 4));
    }

    @FXML
    protected void onViewerButtonClick() {
        logger.info("onViewerButtonClick");
    }

    @FXML
    protected void onExitButtonClick() {
        logger.info("onExitButtonClick called");

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Exit Application Dialog");
        alert.setHeaderText(null);
        alert.setContentText("Do you want to exit and close application?");

        ButtonType buttonTypeYes = new ButtonType("Exit", ButtonBar.ButtonData.YES);
        ButtonType buttonTypeNo = new ButtonType("No", ButtonBar.ButtonData.NO);

        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == buttonTypeYes) {
                logger.info("Exiting on user request");
                System.exit(0);
            }
        }
    }
}