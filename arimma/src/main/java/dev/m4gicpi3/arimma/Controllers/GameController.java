package dev.m4gicpi3.arimma.Controllers;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.GameState;
import dev.m4gicpi3.arimma.Enums.MoveType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.MainApplication;
import dev.m4gicpi3.arimma.Models.*;
import dev.m4gicpi3.arimma.Settings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.Node;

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
    private GridPane mainGameGridPane;
    @FXML
    public FlowPane leftPane;
    @FXML
    public FlowPane rightPane;

    private final GameBoard gameBoard;

    private GameState gameState;
    private GamePiece selectedGP = null;
    private Pane selectedGPPane = null;

    private final GamePlayer goldPlayer;
    private final GamePlayer silverPlayer;

    private GamePlayer currentPlayer;

    private int remainingMoves = 0;
    private final ArrayList<Position> moveDirections;
    public GameController() {
        gameState = GameState.BOARD_SETUP;

        gameBoard = new GameBoard();

        goldPlayer = new GamePlayer(PlayerColor.GOLD, false);
        silverPlayer = new GamePlayer(PlayerColor.SILVER, false);
        currentPlayer = null;

        moveDirections = new ArrayList<>(4);
        moveDirections.add(new Position( 0, -1));
        moveDirections.add(new Position(-1, 0));
        moveDirections.add(new Position( 1, 0));
        moveDirections.add(new Position( 0, 1));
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
        if (currentPlayer == goldPlayer) {
            currentPlayer = silverPlayer;
        } else {
            currentPlayer = goldPlayer;
        }
    }

    private void clearHighlight(Node n) {
        n.getStyleClass().removeIf(s -> s.contains("possible-move"));
        n.getStyleClass().removeIf(s -> s.contains("piece-selected"));
    }

    private void clearAllHighlights() {
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                final int k = i * Settings.FIELD_SIZE + j;

                Pane pane = (Pane)mainGameGridPane.getChildren().get(k);
                if (pane != null && !pane.getChildren().isEmpty()) {
                    for (Node n : pane.getChildren()) {
                        clearHighlight(n);
                    }
                }
                Node n = mainGameGridPane.getChildren().get(k);
                clearHighlight(n);
            }
        }
    }

    /// ======= PIECES SETUP ========
    private ArrayList<Position> boardSetup_GetPossiblePlacement() {
        ArrayList<Position> positions = new ArrayList<>();
        int start = currentPlayer.getColor() == PlayerColor.GOLD ? Settings.FIELD_SIZE-2 : 0;
        int end = currentPlayer.getColor() == PlayerColor.GOLD ? Settings.FIELD_SIZE : 2;
        for (int i = start; i < end; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                Position pos = new Position(j, i);
                if (gameBoard.getPiece(pos) == null) {
                    positions.add(pos);
                }
            }
        }
        return positions;
    }
    private void boardSetup_PossiblePiecePlacement() {
        ArrayList<Position> positions = boardSetup_GetPossiblePlacement();
        for (Position pos : positions) {
            final int k = pos.getY() * Settings.FIELD_SIZE + pos.getX();
            Pane pane = (Pane) mainGameGridPane.getChildren().get(k);
            if (pane != null) {
                pane.setOnMouseClicked(event -> boardSetup_HandleTileClicked(pos));
                pane.getStyleClass().add("game-tile-possible-move-normal");
            }
        }
    }
    private void boardSetup_HandlePieceClicked(GamePiece gp, Pane pane) {
        logger.info("Piece clicked");
        if (selectedGP != null) {
            selectedGPPane.getStyleClass().clear();
        }

        selectedGP = gp;
        selectedGPPane = pane;
        pane.getStyleClass().add("game-piece-selected");
        boardSetup_PossiblePiecePlacement();
    }
    private void boardSetup_HandleTileClicked(Position pos) {
        logger.info("Tile clicked");
        if (selectedGP != null && gameBoard.getPiece(pos) == null) {
            gameBoard.setPiece(pos, selectedGP);
            gamePiecesToPlace.remove(selectedGP);
            selectedGP = null;
            remainingMoves -= 1;
            gameLogic();
        }
    }
    private ArrayList<GamePiece> gamePiecesToPlace;
    private void boardSetup_InitForCurrentPlayer() {
        logger.info("Preparing board for pieces setup");
        gamePiecesToPlace = new ArrayList<>(16);

        for (GamePieceType gpt : Settings.gamePieceTypes) {
            int count = Settings.getGamePiecesInitCount(gpt);
            for (int j = 0; j < count; j++) {
                final GamePiece gp = new GamePiece(currentPlayer.getColor(), gpt);
                gamePiecesToPlace.add(gp);
            }
        }
    }
    private void boardSetup_PrepareForCurrentPlayer() {
        logger.info("Preparing board for current player");
        rightPane.getChildren().clear();

        Pane firstPane = null;
        GamePiece firstGp = null;
        for (GamePiece gp : gamePiecesToPlace) {
            Pane wrap = new Pane();
            Image img = fetchPieceImage(gp);
            ImageView iw = new ImageView(img);

            wrap.getChildren().add(iw);
            wrap.setOnMouseClicked(event -> boardSetup_HandlePieceClicked(gp, wrap));

            rightPane.getChildren().add(wrap);

            if (firstPane == null) {
                firstPane = wrap;
                firstGp = gp;
            }
        }

        if (firstGp != null) {
            boardSetup_HandlePieceClicked(firstGp, firstPane);
        }
    }
    /// ======= PIECES SETUP END ========


    /// ======= PLAYING ========
    private GamePlayer checkForWin() {
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            GamePiece gp = gameBoard.getPiece(new Position(i, 0));
            if (gp != null && gp.getColor() == PlayerColor.GOLD && gp.getType().getStrength() == 1) {
                return goldPlayer;
            }
        }
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            GamePiece gp = gameBoard.getPiece(new Position(i, Settings.FIELD_SIZE-1));
            if (gp != null && gp.getColor() == PlayerColor.SILVER && gp.getType().getStrength() == 1) {
                return silverPlayer;
            }
        }

        return null;
    }
    private void prepareGameForPlaying() {
        remainingMoves = Settings.PLAYER_MAX_MOVES;
        gameLogic();
    }



    private void playing_HandlePossibleMoveClicked(GamePieceMove gpm) {
        logger.fine("Moving piece - "+ gpm);
        gameBoard.movePiece(gpm.getFrom(), gpm.getTo());
        remainingMoves -= 1;
        selectedGP = null;
        gameLogic();
    }
    private ArrayList<GamePieceMove> playing_GetPossibleMoves(Position pos) {
        ArrayList<GamePieceMove> movePositions = new ArrayList<>();
        GamePiece gp = gameBoard.getPiece(pos);
        //TODO: arimma frozen rules

        int dirStart = gp.getColor() == PlayerColor.GOLD ? 0 : 1;
        int dirEnd = gp.getColor() == PlayerColor.GOLD ? 3 : 4;

        for (int i = dirStart; i < dirEnd; i++) {
            Position direction = moveDirections.get(i);
            Position movePos = new Position(pos.getX() + direction.getX(), pos.getY() + direction.getY());

            if (gameBoard.isPositionInbound(movePos)) {
                GamePiece gpInDir = gameBoard.getPiece(movePos);
                if (gpInDir == null) {
                    GamePieceMove gpm = new GamePieceMove(gp, pos, movePos, MoveType.NORMAL_MOVE);

                    movePositions.add(gpm);
                }
            }
        }

        logger.info("found " + movePositions.size() + " possible moves");
        return movePositions;
    }

    private void playing_HandlePieceClicked(GamePiece gp, Position pos) {
        clearAllHighlights();
        if (selectedGP == gp) {
            selectedGP = null;
            return;
        }
        selectedGP = gp;

        Node selectedNode = getNodeFromBoardPos(pos);
        if (selectedNode != null) {
            selectedNode.getStyleClass().add("game-piece-selected");
        }

        ArrayList<GamePieceMove> movePositions = playing_GetPossibleMoves(pos);

        for (GamePieceMove gpm : movePositions) {
            logger.finest("Adding " + gpm + " to possible moves of " + gp + " at " + pos);
            switch (gpm.getMoveType()) {
                case NORMAL_MOVE:
                    final int k = gpm.getTo().getY() * Settings.FIELD_SIZE + gpm.getTo().getX();
                    Node currentNode = mainGameGridPane.getChildren().get(k);
                    currentNode.getStyleClass().add("game-tile-possible-move-normal");
                    currentNode.setOnMouseClicked(mouseEvent -> playing_HandlePossibleMoveClicked(gpm));
                    break;
                case PULLING:
                    break;
                case PUSHING:
                    break;
            }
        }
    }

    private void playing_PrepareForCurrentPlayer() {
        logger.fine("PLAYING: Preparing board for current player");

        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                GamePiece gp = gameBoard.getPiece(new Position(j,i));
                if (gp != null && gp.getColor() == currentPlayer.getColor()) {
                    //TODO: other arimma checks
                    Pane pane = (Pane)mainGameGridPane.getChildren().get(i * Settings.FIELD_SIZE + j);
                    if (pane != null) {
                        Position pos = new Position(j, i);
                        pane.setOnMouseClicked(mouseEvent -> playing_HandlePieceClicked(gp, pos));

                        if (!pane.getChildren().isEmpty()) {
                            Node n = pane.getChildren().get(0);
                            n.getStyleClass().add("game-piece-selected");
                        }
                    }
                }
            }
        }

        for (GamePiece gp : gamePiecesToPlace) {
            Pane wrap = new Pane();
            Image img = fetchPieceImage(gp);
            ImageView iw = new ImageView(img);

            wrap.getChildren().add(iw);
            wrap.setOnMouseClicked(event -> boardSetup_HandlePieceClicked(gp, wrap));
        }


    }


    /// ======= PLAYING ========

    private void gameLogic() {
        redrawBoard();

        switch (gameState) {
            case BOARD_SETUP:
                if (currentPlayer == null) {
                    logger.info("Preparing fresh board");
                    currentPlayer = goldPlayer;
                    remainingMoves = 16;
                    boardSetup_InitForCurrentPlayer();
                    boardSetup_PrepareForCurrentPlayer();
                }

                if (remainingMoves == 0) {
                    logger.fine("remainingMoves is zero");
                    if (currentPlayer == goldPlayer) {
                        remainingMoves = 16;
                        updateNextPlayer();
                        boardSetup_InitForCurrentPlayer();
                    } else {
                        boardSetup_PrepareForCurrentPlayer();
                        updateNextPlayer();
                        gameState = GameState.PLAYING;
                        logger.info("GAME STATE changed to PLAYING");
                        redrawBoard();
                        prepareGameForPlaying();
                        return;
                    }
                }

                boardSetup_PrepareForCurrentPlayer();

                break;
            case PLAYING:
                GamePlayer winner = checkForWin();
                if (winner != null) {
                    gameState = GameState.ENDED;
                    logger.info("Player " + winner + " won");
                }

                if (remainingMoves == 0) {
                    updateNextPlayer();
                    remainingMoves = Settings.PLAYER_MAX_MOVES;
                }

                playing_PrepareForCurrentPlayer();

                break;
            case ENDED:
                break;
        }
        updateVisualStates();
        logger.fine("Current player remaining moves: " + remainingMoves);
    }

    private void updateVisualStates() {
        if (currentPlayer != null) {
            currentPlayerLabel.setText("Current player:" + currentPlayer.getColor().getLongString());
        }
        gameStateLabel.setText(gameState.name());
    }

    private void redrawBoard() {
        logger.info("Redrawing board");

        mainGameGridPane.getChildren().clear();
        mainGameGridPane.setPrefSize(Settings.TILE_SIZE * Settings.FIELD_SIZE, Settings.TILE_SIZE * Settings.FIELD_SIZE);
        mainGameGridPane.setHgap(1);
        mainGameGridPane.setVgap(1);
        mainGameGridPane.setGridLinesVisible(true);
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                Position currentPos = new Position(j, i);
                GamePiece piece = gameBoard.getPiece(currentPos);
                Pane pane = new Pane();
                if (piece != null) {
                    Image img = fetchPieceImage(piece);
                    ImageView imgView = new ImageView(img);
                    pane.getChildren().add(imgView);
                }

                pane.setPrefSize(Settings.TILE_SIZE, Settings.TILE_SIZE);
                pane.setMinHeight(Settings.TILE_SIZE);
                pane.setMinWidth(Settings.TILE_SIZE);

                pane.getStyleClass().add( (i + j) % 2 == 0 ? "odd" : "even");

                mainGameGridPane.add(pane, j, i);
            }
        }
        updateVisualStates();
    }

    private Node getNodeFromBoardPos(Position pos) {
        return mainGameGridPane.getChildren().get(pos.getY() * Settings.FIELD_SIZE + pos.getX());
    }

    private Image fetchPieceImage(GamePiece piece) {
        String imgPath = "/dev/m4gicpi3/arimma/assets/images/" + piece.getImageName() + ".png";
        try (InputStream is = getClass().getResourceAsStream(imgPath)) {
            if (is != null) {
                return new Image(is);
            } else {
                logger.log(Level.SEVERE, "Failed to get resource: " + imgPath);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "GamePiece.fetchImage", e);
        }
        return null;
    }
}
