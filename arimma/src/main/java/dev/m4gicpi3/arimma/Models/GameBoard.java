package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Controllers.GameController;
import dev.m4gicpi3.arimma.Settings;

import java.util.logging.Logger;

public class GameBoard {

    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    private final GamePiece[][] board;

    public GameBoard() {
        this.board = new GamePiece[Settings.FIELD_SIZE][Settings.FIELD_SIZE];
    }

    public boolean isPositionInbound(Position pos) {
        return pos.getX() >= 0 && pos.getX() < Settings.FIELD_SIZE && pos.getY() >= 0 && pos.getY() < Settings.FIELD_SIZE;
    }

    public String movePiece(Position oldPosition, Position newPosition) {
        GamePiece gp = getPiece(oldPosition);
        gp.setLastPosition(oldPosition);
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
}
