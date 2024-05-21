package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Controllers.GameController;
import dev.m4gicpi3.arimma.Settings;
import javafx.geometry.Pos;

import java.util.logging.Logger;

public class GameBoard {

    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    private GamePiece[][] board;

    public GameBoard() {
        this.board = new GamePiece[Settings.FIELD_SIZE][Settings.FIELD_SIZE];
    }

    public boolean isPositionInbound(Position pos) {
        return pos.getX() >= 0 && pos.getX() < Settings.FIELD_SIZE && pos.getY() >= 0 && pos.getY() < Settings.FIELD_SIZE;
    }

    public String movePiece(Position oldPosition, Position newPosition) {
        GamePiece gp = getPiece(oldPosition);
        setPiece(oldPosition, null);
        setPiece(newPosition, gp);
        return "";
    }

    public GamePiece getPiece(Position pos) {
        //TODO: change to exception
        if (!isPositionInbound(pos)) {
            return null;
        }

        GamePiece p = board[pos.getY()][pos.getX()];
        logger.finest("Getting piece at " + pos + " > " + (p == null ? "null" : p));
        return p;
    }
    public String setPiece(Position pos, GamePiece piece) {
        logger.finest("Setting piece " + piece + " at " + pos);
        if (isPositionInbound(pos)) {
            board[pos.getY()][pos.getX()] = piece;
        }
        return "";
    }

    public Position getPiecePosition(GamePiece gp) {

        for (int i = 0; i < Settings.FIELD_SIZE; i++) {
            for (int j = 0; j < Settings.FIELD_SIZE; j++) {
                if (board[i][j] == gp) {
                    return new Position(j, i);
                }
            }
        }

        return null;
    }
}
