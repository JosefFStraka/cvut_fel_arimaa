package dev.m4gicpi3.arimma.Controllers;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.MainApplication;
import dev.m4gicpi3.arimma.Settings;
import dev.m4gicpi3.arimma.Models.GamePiece;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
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

    private ArrayList<GamePiece> allGamePieces = new ArrayList<>(32);

    private GamePiece selectedGP = null;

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
                    GamePiece newGP = new GamePiece(color, type);
                    allGamePieces.add(newGP);

                    newGP.getStyleClass().add("game-piece");
                    newGP.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
                        @Override
                        public void handle(MouseEvent mouseEvent) {
                            GamePiece source = (GamePiece) mouseEvent.getSource();
                            logger.info("GamePiece clicked at X:" + mouseEvent.getX() + " Y:" + mouseEvent.getY());
                            if (source != null) {
                                if (selectedGP != null) {
                                    //reset old selected piece style
                                    selectedGP.getStyleClass().removeIf(s -> Objects.equals(s, "game-piece-selected"));
                                    logger.info("Removed GamePiece style");
                                }
                                if (selectedGP == source) {
                                    selectedGP = null;
                                    logger.info("Removed GamePiece selection");
                                } else {
                                    selectedGP = source;
                                    source.getStyleClass().add("game-piece-selected");
                                    logger.info("Selected new GamePiece");
                                }
                            }
                        }
                    });

                    fp.getChildren().add(newGP);
                }
            }
        }
    }

    private void boardPrepareLogic() {

    }

    private void gameLogic() {

    }

    public void gameLoop() {
        while (gameRunning) {
            gameLogic();
        }
    }
}
