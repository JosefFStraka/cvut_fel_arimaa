package dev.m4gicpi3.arimma.Controllers;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.GameState;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.Helpers.BoardMovementHelper;
import dev.m4gicpi3.arimma.MainApplication;
import dev.m4gicpi3.arimma.Models.*;
import dev.m4gicpi3.arimma.Settings;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.Node;
import java.io.*;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameController {
    private static final Logger logger = Logger.getLogger(GameController.class.getName());

    // === UI ELEMENTS ===
    @FXML
    public Label gameStateLabel;
    @FXML
    public Label goldPlayerTimeSpend;
    @FXML
    public Label silverPlayerTimeSpend;
    @FXML
    public Label currentPlayerLabel;
    @FXML
    public Label movesRemainingLabel;
//    @FXML
//    public Label currentTurnNotaionLabel;
    @FXML
    public Button endTurnButton;
    @FXML
    public Button saveGameButton;
    @FXML
    private GridPane mainGameGridPane;
    @FXML
    public FlowPane leftPane;
    @FXML
    public FlowPane rightPane;
    // === UI ELEMENTS ===

    private final GameBoard gameBoard;
    private final BoardMovementHelper boardMH;
    private GameState gameState;
    private final GamePlayer goldPlayer;
    private final GamePlayer silverPlayer;
    private GamePlayer currentPlayer;
    private final ArimmaNotationRecord notationRecord;

    private GamePiece selectedGP = null;
    private GamePiece selectedOtherGpToMove = null;
    private Pane selectedGPPane = null;
    private int remainingMoves = 0;

    private long oldTurnTimeNano = 0;

    private ArimmaTurn currentTurn = null;

    public GameController() {
        gameState = GameState.BOARD_SETUP;

        gameBoard = new GameBoard();
        boardMH = new BoardMovementHelper(gameBoard);

        goldPlayer = new GamePlayer(PlayerColor.GOLD, false);
        silverPlayer = new GamePlayer(PlayerColor.SILVER, false);
        currentPlayer = null;

        notationRecord = new ArimmaNotationRecord();
    }

    public void initialize() {
        logger.info("Initializing");

        Stage stage = MainApplication.mainScemeManager.getMainStage();
        stage.setHeight(Settings.TILE_SIZE * Settings.FIELD_SIZE + 60);
        stage.setWidth(Settings.TILE_SIZE * (Settings.FIELD_SIZE + 4) + 120);

        saveGameButton.setOnMouseClicked(event -> saveGame());

        redrawBoard();
        gameLogic();

        Task<Void> immidieteUpdateTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                DecimalFormat df = new DecimalFormat("#.#");
                while (gameState != GameState.ENDED) {
                    if (gameState == GameState.PLAYING) {
                        final long diffNano = System.nanoTime() - oldTurnTimeNano;
                        final double currentPlayerTime = TimeUnit.SECONDS.convert(currentPlayer.getTimeSpendNano() + diffNano, TimeUnit.NANOSECONDS);
                        String currentPlayerTimeString = df.format(currentPlayerTime);
                        Platform.runLater(() -> setPlayerTimeLabel(currentPlayer, currentPlayerTimeString));
                    }
                    Thread.sleep(20);
                }
                return null;
            }
        };
        new Thread(immidieteUpdateTask).start();
    }

    private void setPlayerTimeLabel(GamePlayer pl, String time) {
        if (pl == goldPlayer) {
            goldPlayerTimeSpend.setText("Gold time: " + time + "s");
        } else {
            silverPlayerTimeSpend.setText("Silver time: " + time + "s");
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < notationRecord.getTurnsCount(); i++) {
            ArimmaTurn turn = notationRecord.getTurn(i);
            sb.append(turn.getString()).append("\n");
        }
        //currentTurnNotaionLabel.setText(sb.toString());
    }

    private void updateNextPlayer() {
        currentPlayer.setTurnNumber(currentPlayer.getTurnNumber() + 1);
        notationRecord.addTurn(currentTurn);

        if (currentPlayer == goldPlayer) {
            currentPlayer = silverPlayer;
        } else {
            currentPlayer = goldPlayer;
        }
        currentTurn = new ArimmaTurn(currentPlayer);
        logger.info("Switched player - current:" + currentPlayer.getColor().getLongString());
    }

    private void clearHighlight(Node n) {
        n.getStyleClass().removeIf(s -> s.contains("highlight"));
    }

    private void clearAllHighlights() {
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                final int k = i * Settings.FIELD_SIZE + j;

                Pane pane = (Pane) mainGameGridPane.getChildren().get(k);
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
        int start = currentPlayer.getColor() == PlayerColor.GOLD ? Settings.FIELD_SIZE - 2 : 0;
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
                pane.getStyleClass().add("game-highlight-possible-move");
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
        pane.getStyleClass().add("game-highlight-possible-move");
        boardSetup_PossiblePiecePlacement();
    }

    private void boardSetup_HandleTileClicked(Position pos) {
        logger.info("Tile clicked");
        if (selectedGP != null && gameBoard.getPiece(pos) == null) {
            String notation = gameBoard.setPiece(pos, selectedGP);
            currentTurn.addStep(notation);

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
        currentTurn = new ArimmaTurn(currentPlayer);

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

    private boolean checkIfPlayerCanMove(GamePlayer player) {
        boolean playerCanMove = false;
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                Position pos = new Position(j, i);
                GamePiece gp = gameBoard.getPiece(pos);
                if (gp != null) {
                    if (gp.getColor() != player.getColor()) continue;
                    if (boardMH.checkIfMovable(pos)) {
                        playerCanMove = true;
                        break;
                    }
                }
            }
        }
        return playerCanMove;
    }

    private GamePlayer checkForWin() {
        //Enemy piece on the other side
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            GamePiece gp = gameBoard.getPiece(new Position(i, 0));
            if (gp != null && gp.getColor() == PlayerColor.GOLD && gp.getType().getStrength() == 1) {
                logger.info("Player " + goldPlayer + " won by reaching other side of board.");
                return goldPlayer;
            }
        }
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            GamePiece gp = gameBoard.getPiece(new Position(i, Settings.FIELD_SIZE - 1));
            if (gp != null && gp.getColor() == PlayerColor.SILVER && gp.getType().getStrength() == 1) {
                logger.info("Player " + silverPlayer + " won by reaching other side of board.");
                return silverPlayer;
            }
        }

        //Enemy cant move any piece
        if (!checkIfPlayerCanMove(goldPlayer)) {
            logger.info("Player " + silverPlayer + " won by immobilising enemy.");
            return silverPlayer;
        }
        if (!checkIfPlayerCanMove(silverPlayer)) {
            logger.info("Player " + goldPlayer + " won by immobilising enemy.");
            return goldPlayer;
        }

        return null;
    }

    private void prepareGameForPlaying() {
        remainingMoves = Settings.PLAYER_MAX_MOVES;
        oldTurnTimeNano = System.nanoTime();
        currentTurn = new ArimmaTurn(currentPlayer);
        endTurnButton.setOnMouseClicked(event -> playing_EndPlayerTurn());
        endTurnButton.setDisable(false);
        gameLogic();
    }

    private void playing_HandlePossibleMoveClicked(GamePieceMove gpm) {
        logger.fine("Moving piece - " + gpm);
        String notation = gameBoard.movePiece(gpm.getFrom(), gpm.getTo());
        currentTurn.addStep(notation);
        remainingMoves -= 1;
        selectedGP = null;
        gameLogic();
    }

    private void playing_HandlePullPieceClicked(GamePieceMove gpm) {
        final GamePiece owner = gpm.getOwner();
        clearAllHighlights();
        selectedGP = null;
        if (selectedOtherGpToMove == owner) {
            selectedOtherGpToMove = null;

            gameLogic();
            return;
        }
        selectedOtherGpToMove = owner;

        String notation = gameBoard.movePiece(gpm.getFrom(), gpm.getTo());
        currentTurn.addStep(notation);

        remainingMoves -= 1;
        gameLogic();
    }

    private void playing_HandlePossiblePushClicked(GamePieceMove gpm, GamePieceMove originalGPM) {
        logger.info("Pushing piece - " + gpm);
        String notation1 = gameBoard.movePiece(gpm.getFrom(), gpm.getTo());
        currentTurn.addStep(notation1);
        String notation2 = gameBoard.movePiece(originalGPM.getFrom(), originalGPM.getTo());
        currentTurn.addStep(notation2);

        remainingMoves -= 2;
        selectedGP = null;
        selectedOtherGpToMove = null;
        resetPiecesOldPosition();
        gameLogic();
    }

    private void playing_HandlePushPieceClicked(GamePieceMove gpm) {
        final GamePiece other = gpm.getOther();
        clearAllHighlights();
        if (selectedOtherGpToMove == other) {
            selectedOtherGpToMove = null;
            selectedGP = null;
            gameLogic();
            return;
        }
        selectedOtherGpToMove = other;

        Node selectedNode = getNodeFromBoardPos(gpm.getTo());
        if (selectedNode != null) {
            selectedNode.getStyleClass().add("game-highlight-possible-push");
        }

        ArrayList<GamePieceMove> possibleMoves = boardMH.getPossibleMoves(gpm.getTo(), false);
        for (GamePieceMove possibleGPM : possibleMoves) {

            Node possibleMoveNode = getNodeFromBoardPos(possibleGPM.getTo());
            if (possibleMoveNode != null) {
                possibleMoveNode.getStyleClass().add("game-highlight-possible-push");
                possibleMoveNode.setOnMouseClicked(event -> playing_HandlePossiblePushClicked(possibleGPM, gpm));
            }
        }

    }

    private void playing_HandlePieceClicked(GamePiece gp, Position pos) {
        clearAllHighlights();
        if (selectedGP == gp) {
            selectedGP = null;
            gameLogic();
            return;
        }
        selectedGP = gp;

        Node selectedNode = getNodeFromBoardPos(pos);
        if (selectedNode != null) {
            selectedNode.getStyleClass().add("game-highlight-possible-move");
        }

        ArrayList<GamePieceMove> movePositions = boardMH.getPossibleMoves(pos);

        for (GamePieceMove gpm : movePositions) {
            logger.finest("Adding " + gpm + " to possible moves of " + gp + " at " + pos);
            switch (gpm.getMoveType()) {
                case NORMAL_MOVE:
                    Pane gpPaneMove = (Pane) getNodeFromBoardPos(gpm.getTo());
                    if (gpPaneMove != null) {
                        gpPaneMove.getStyleClass().add("game-highlight-possible-move");
                        gpPaneMove.setOnMouseClicked(mouseEvent -> playing_HandlePossibleMoveClicked(gpm));
                    }
                    break;
                case PUSHING:
                    if (remainingMoves < 2) continue;

                    Pane gpPanePush = (Pane) getNodeFromBoardPos(gpm.getTo());
                    if (gpPanePush != null) {
                        if (!gpPanePush.getChildren().isEmpty()) {
                            Node n = gpPanePush.getChildren().get(0);
                            n.getStyleClass().add("game-highlight-possible-push");
                        }
                        gpPanePush.setOnMouseClicked(event -> playing_HandlePushPieceClicked(gpm));
                    }
                    break;

                case PULLING:
                    Pane gpPanePull = (Pane) getNodeFromBoardPos(gpm.getFrom());
                    gpPanePull.getStyleClass().add("game-highlight-possible-pull");
                    gpPanePull.setOnMouseClicked(event -> playing_HandlePullPieceClicked(gpm));
                    break;

            }
        }
    }

    private void playing_PrepareForCurrentPlayer() {
        logger.fine("PLAYING: Preparing board for current player");

        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                Position curPos = new Position(j, i);
                GamePiece gp = gameBoard.getPiece(curPos);
                if (gp != null && gp.getColor() == currentPlayer.getColor() && boardMH.checkIfMovable(curPos)) {

                    Pane pane = (Pane) mainGameGridPane.getChildren().get(i * Settings.FIELD_SIZE + j);
                    if (pane != null) {
                        Position pos = new Position(j, i);
                        pane.setOnMouseClicked(mouseEvent -> playing_HandlePieceClicked(gp, pos));

                        if (!pane.getChildren().isEmpty()) {
                            Node n = pane.getChildren().get(0);
                            n.getStyleClass().add("game-highlight-possible-move");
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

    private void playing_EndPlayerTurn() {
        remainingMoves = 0;
        gameLogic();
    }

    /// ======= PLAYING ========
    private void gameLogic() {
        switch (gameState) {
            case BOARD_SETUP:
                redrawBoard();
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
                addCurrentPlayerTime();
                trapsLogic();

                redrawBoard();

                GamePlayer winner = checkForWin();
                if (winner != null) {
                    currentPlayer = winner;
                    gameState = GameState.ENDED;
                    logger.info("Player " + winner + " won");
                    gameLogic();
                    return;
                }

                if (remainingMoves == 0) {

                    resetPiecesOldPosition();

                    updateNextPlayer();
                    remainingMoves = Settings.PLAYER_MAX_MOVES;
                }

                playing_PrepareForCurrentPlayer();
                break;
            case ENDED:
                endTurnButton.setVisible(false);
                break;
        }
        updateStatesUI();
        logger.fine("Current player remaining moves: " + remainingMoves);
    }

    private void addCurrentPlayerTime() {
        long currentTime = System.nanoTime();
        long turnTimeNanoDiff = currentTime - oldTurnTimeNano;
        currentPlayer.setTimeSpendNano(currentPlayer.getTimeSpendNano() + turnTimeNanoDiff);
        oldTurnTimeNano = currentTime;
    }

    private void trapsLogic() {
        String notation = boardMH.doTrapsLogic();
        if (currentTurn != null && !Objects.equals(notation, "")) {
            currentTurn.addStep(notation);
        }

    }

    private void updateStatesUI() {
        gameStateLabel.setText("Game " + gameState.name());
        if (currentPlayer != null) {
            currentPlayerLabel.setText("Curren player: " + currentPlayer.getColor().getLongString());
        } else {
            currentPlayerLabel.setText(null);
        }

        if (gameState == GameState.PLAYING) {
            movesRemainingLabel.setText("Moves remaining: " + remainingMoves);
        } else {
            movesRemainingLabel.setText(null);
        }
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

                if (boardMH.isTrap(currentPos)) {
                    pane.getStyleClass().add("trap");
                } else {
                    pane.getStyleClass().add((i + j) % 2 == 0 ? "odd" : "even");
                }


                mainGameGridPane.add(pane, j, i);
            }
        }
        updateStatesUI();
    }

    private void resetPiecesOldPosition() {
        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                Position pos = new Position(j, i);
                GamePiece gp = gameBoard.getPiece(pos);
                if (gp != null) {
                    gp.setLastPosition(null);
                }
            }
        }
    }

    private Node getNodeFromBoardPos(Position pos) {
        return mainGameGridPane.getChildren().get(pos.getY() * Settings.FIELD_SIZE + pos.getX());
    }

    private void saveGame() {
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showSaveDialog(MainApplication.mainScemeManager.getMainStage());
        logger.info("File chosen: " + file);
        if (file != null) {
            if (!Files.exists(file.toPath())) {
                try {
                    Files.createFile(file.toPath());
                } catch (IOException e) {
                    logger.log(Level.SEVERE, "Failed to create file", e);
                    return;
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Unexpected error occurred while creating file", e);
                    return;
                }
            }
            try {
                BufferedWriter out = new BufferedWriter(new FileWriter(file));
                for (int i = 0; i < notationRecord.getTurnsCount(); i++) {
                    final ArimmaTurn turn = notationRecord.getTurn(i);
                    out.write(turn.getString() + "\n");
                }
                out.close();
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Writing to file failed", e);
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Unexpected error occurred while writing file", e);
            }
            logger.info("File saved as " + file);
        }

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
