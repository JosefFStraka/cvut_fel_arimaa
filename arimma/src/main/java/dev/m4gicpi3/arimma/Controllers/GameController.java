package dev.m4gicpi3.arimma.Controllers;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.Settings;
import dev.m4gicpi3.arimma.Models.GamePiece;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;

import java.util.Map;
import java.util.logging.Logger;

public class GameController {
    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    @FXML
    private BorderPane mainPane;
    @FXML
    private GridPane mainGameGridPane;
    @FXML
    public FlowPane leftPane;
    @FXML
    public FlowPane rightPane;

    private final boolean gameRunning;

    public GameController() {
        gameRunning = true;
    }

    public void initialize() {
        logger.info("Initialize");
        setupBoard();
        setupPieces();

        Stage stage = MainApplication.mainScemeManager.getMainStage();
        stage.setHeight(Settings.TILE_SIZE * Settings.FIELD_HEIGHT + 80);
        stage.setWidth(Settings.TILE_SIZE * (Settings.FIELD_WIDTH + 4));
    }

    private void setupBoard() {
//        mainPane.getLeft().prefHeight(Settings.TILE_SIZE * Settings.FIELD_HEIGHT);
//        mainPane.getRight().prefHeight(Settings.TILE_SIZE * Settings.FIELD_HEIGHT);
        mainGameGridPane.setPrefSize(Settings.TILE_SIZE * Settings.FIELD_WIDTH, Settings.TILE_SIZE * Settings.FIELD_HEIGHT);
        for (int i = 0; i < Settings.FIELD_HEIGHT; i++) {
            for (int j = 0; j < Settings.FIELD_WIDTH; j++) {
                StackPane root = new StackPane();
                root.setPrefSize(Settings.TILE_SIZE, Settings.TILE_SIZE);

                root.minWidthProperty().bind(root.heightProperty());
                root.maxWidthProperty().bind(root.heightProperty());

                Label l = new Label(i + "" + j);
                root.getChildren().add(l);
                mainGameGridPane.add(root, i, j);
            }
        }
    }

    private void setupPieces() {
        //for 2 players
        for (int i = 0; i < 2; i++) {
            final PlayerColor color =  PlayerColor.values()[i];

            //select pane to which assign pieces to
            FlowPane fp =  null;
            if (color.equals(PlayerColor.GOLD)) {
                fp = leftPane;
            } else {
                fp = rightPane;
            }

            //add peaces to pane base on GameSettings
            for (Map.Entry<GamePieceType, Integer> gamePieceTypeIntegerEntry : Settings.GamePiecesCounts.entrySet()) {
                GamePieceType type = gamePieceTypeIntegerEntry.getKey();
                int count = gamePieceTypeIntegerEntry.getValue();
                for (int j = 0; j < count; j++) {
                    fp.getChildren().add(new GamePiece(color, type));
                }
            }
        }
    }

    private void gameLogic() {

    }

    public void gameLoop() {
        while (gameRunning) {
            gameLogic();
        }
    }
}
