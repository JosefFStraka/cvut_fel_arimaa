package dev.m4gicpi3.arimma.Controllers;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.GameState;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.MainApplication;
import dev.m4gicpi3.arimma.Models.GamePlayer;
import dev.m4gicpi3.arimma.Models.Position;
import dev.m4gicpi3.arimma.Settings;
import dev.m4gicpi3.arimma.Models.GamePiece;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameController {
    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    @FXML
    public Label gameStateLabel;
    @FXML
    public Label currentPlayerLabel;
    @FXML
    private BorderPane mainPane;
    @FXML
    private GridPane mainGameGridPane;
    @FXML
    public FlowPane leftPane;
    @FXML
    public FlowPane rightPane;

    private GamePiece[][] board;

    private GameState gameState;
    private GamePiece selectedGP = null;
    private Pane selectedGPPane = null;

    private GamePlayer[] players;

    private GamePlayer currentPlayer;

    private int remainingMoves = 0;

    //private final EventHandler<MouseEvent> pieceSelectionHandler;
    //private final EventHandler<MouseEvent> boardSelectionHandler;

    public GameController() {
        gameState = GameState.BOARD_SETUP;
        board = new GamePiece[Settings.FIELD_SIZE][Settings.FIELD_SIZE];
        players = new GamePlayer[2];
        players[0] = new GamePlayer(PlayerColor.GOLD, false);
        players[1] = new GamePlayer(PlayerColor.SILVER, false);
        currentPlayer = null;
    }

    public void initialize() {
        logger.info("Initializing");

        Stage stage = MainApplication.mainScemeManager.getMainStage();
        stage.setHeight(Settings.TILE_SIZE * Settings.FIELD_SIZE + 80);
        stage.setWidth(Settings.TILE_SIZE * (Settings.FIELD_SIZE + 4));

        redrawBoard();
        gameLogic();
    }

    private void updateNextPlayer() {
        logger.info("Switching player - current:" + currentPlayer.getColor().getLongString());
        if (currentPlayer == players[0]) {
            currentPlayer = players[1];
        } else {
            currentPlayer = players[0];
        }
    }

    private void removeAllEffects() {
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                final int k = i * Settings.FIELD_SIZE + j;
                Pane pane = (Pane) mainGameGridPane.getChildren().get(k);

                if (pane != null) {
                    pane.setStyle("");
                }
            }
        }
    }

    private void handleBoardSetupPieceClicked(GamePiece gp, Pane pane) {
        logger.info("Piece clicked");
        if (selectedGP != null) {
            selectedGPPane.getStyleClass().clear();
        }

        selectedGP = gp;
        selectedGPPane = pane;
        pane.getStyleClass().add("game-piece-selected");
    }

    private void handleBoardSetupTileClicked(Position pos) {
        logger.info("Tile clicked");
        if (selectedGP != null && board[pos.getY()][pos.getX()] == null) {
            board[pos.getY()][pos.getX()] = selectedGP;
            gamePiecesToPlace.remove(selectedGP);
            selectedGP = null;
            remainingMoves -= 1;
            gameLogic();
        }
    }

    private ArrayList<GamePiece> gamePiecesToPlace;

    private void initBoardSetupForCurrentPlayer() {
        logger.info("Preparing board for pieces setup");
        gamePiecesToPlace = new ArrayList<>(16);

        for (Map.Entry<GamePieceType, Integer> gamePieceTypeIntegerEntry : Settings.GamePiecesCounts.entrySet()) {
            GamePieceType type = gamePieceTypeIntegerEntry.getKey();
            int count = gamePieceTypeIntegerEntry.getValue();
            for (int j = 0; j < count; j++) {
                final GamePiece gp = new GamePiece(currentPlayer.getColor(), type);
                gamePiecesToPlace.add(gp);
            }
        }
    }

    private void prepareBoardSetupForCurrentPlayer() {
        logger.info("Preparing board for current player");
        rightPane.getChildren().clear();

        Pane firstPane = null;
        GamePiece firstGp = null;
        for (int i = 0; i < gamePiecesToPlace.size(); i++) {
            GamePiece gp = gamePiecesToPlace.get(i);

            Pane wrap = new Pane();
            Image img = fetchPieceImage(gp);
            ImageView iw = new ImageView(img);

            wrap.getChildren().add(iw);
            wrap.setOnMouseClicked(event -> {
                handleBoardSetupPieceClicked(gp, wrap);
            });

            rightPane.getChildren().add(wrap);

            if (firstPane == null) {
                firstPane = wrap;
                firstGp = gp;
            }
        }

        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                final int k = i * Settings.FIELD_SIZE + j;
                Pane pane = (Pane) mainGameGridPane.getChildren().get(k);
                if (pane != null) {
                    final int finalI = i;
                    final int finalJ = j;
                    pane.setOnMouseClicked(event -> {
                        handleBoardSetupTileClicked(new Position(finalJ, finalI));
                    });
                }
            }
        }

        handleBoardSetupPieceClicked(firstGp, firstPane);
    }

    private void prepareBoardForPlaying() {
        gameLogic();
    }

    private void gameLogic() {
        redrawBoard();

        switch (gameState) {
            case BOARD_SETUP:
                if (currentPlayer == null) {
                    logger.info("Preparing fresh board");
                    currentPlayer = players[0];
                    remainingMoves = 16;
                    initBoardSetupForCurrentPlayer();
                    prepareBoardSetupForCurrentPlayer();
                }

                if (remainingMoves == 0) {
                    logger.info("remainingMoves is zero");
                    if (currentPlayer == players[0]) {
                        remainingMoves = 16;
                        updateNextPlayer();
                        initBoardSetupForCurrentPlayer();
                    } else {
                        updateNextPlayer();
                        gameState = GameState.PLAYING;
                        logger.info("Game state changed to playing");
                        prepareBoardForPlaying();
                        return;
                    }
                }

                prepareBoardSetupForCurrentPlayer();

                break;
            case PLAYING:
                break;
        }

        logger.info("Current player remaining moves: " + remainingMoves);
    }

    private Image fetchPieceImage(GamePiece piece) {
        String imgPath = "/dev/m4gicpi3/arimma/assets/images/" + piece.getImageName() + ".png";
        try (InputStream is = getClass().getResourceAsStream(imgPath)) {
            if (is != null) {
                Image img = new Image(is);
                return img;
            } else {
                logger.log(Level.SEVERE, "Failed to get resource: " + imgPath);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "GamePiece.fetchImage", e);
        }
        return null;
    }

    private void redrawBoard() {
        logger.info("Redrawing board");

        mainGameGridPane.getChildren().clear();
        mainGameGridPane.setPrefSize(Settings.TILE_SIZE * Settings.FIELD_SIZE, Settings.TILE_SIZE * Settings.FIELD_SIZE);
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                GamePiece piece = board[i][j];
                Pane pane = new Pane();
                if (piece != null) {
                    Image img = fetchPieceImage(piece);
                    ImageView imgView = new ImageView(img);
                    pane.getChildren().add(imgView);
                } else {
                    pane.getChildren().add(new Label(i + "" + j));
                }
                pane.setPrefSize(Settings.TILE_SIZE, Settings.TILE_SIZE);
                pane.setMinHeight(Settings.TILE_SIZE);
                pane.setMinWidth(Settings.TILE_SIZE);

                mainGameGridPane.add(pane, j, i);
            }
        }

        if (currentPlayer != null) {
            currentPlayerLabel.setText("Current player:" + currentPlayer.getColor().getLongString());
        }
        gameStateLabel.setText(gameState.name());
    }


    private void setupPieces() {
        //for 2 players
        for (int i = 0; i < 2; i++) {
            final PlayerColor color = PlayerColor.values()[i];

            //select pane to which assign pieces to
            FlowPane fp = null;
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

                    //newGP.getStyleClass().add("game-piece");
                    //newGP.addEventHandler(MouseEvent.MOUSE_CLICKED, pieceSelectionHandler);

                    // fp.getChildren().add(newGP);
                }
            }
        }
    }
}
