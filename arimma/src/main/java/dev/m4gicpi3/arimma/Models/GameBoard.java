package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Controllers.GameController;
import dev.m4gicpi3.arimma.Helpers.ArimmaNotationHelper;
import dev.m4gicpi3.arimma.Settings;

import java.util.logging.Logger;

/**
 * Represents the game board, which holds the game pieces and manages their positions.
 */
public class GameBoard {

    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    private final GamePiece[][] board;

    /**
     * Constructs a new game board with the dimensions specified in the settings.
     */
    public GameBoard() {
        this.board = new GamePiece[Settings.FIELD_SIZE][Settings.FIELD_SIZE];
    }

    /**
     * Checks if a given position is within the bounds of the game board.
     *
     * @param pos the position to check
     * @return true if the position is within bounds, false otherwise
     */
    public boolean isPositionInbound(Position pos) {
        return pos.getX() >= 0 && pos.getX() < Settings.FIELD_SIZE && pos.getY() >= 0 && pos.getY() < Settings.FIELD_SIZE;
    }

    /**
     * Moves a game piece from one position to another. Also sets moved pieces lastPosition.
     *
     * @param oldPosition the current position of the game piece
     * @param newPosition the new position to move the game piece to
     * @return a status message (currently returns an empty string)
     */
    public String movePiece(Position oldPosition, Position newPosition) {
        GamePiece gp = getPiece(oldPosition);
        gp.setLastPosition(oldPosition);
        setPiece(oldPosition, null);
        String notation = setPiece(newPosition, gp);
        Position diff = new Position(
                newPosition.getX() - oldPosition.getX(),
                newPosition.getY() - oldPosition.getY()
        );
        return notation + ArimmaNotationHelper.getNotationDirection(diff.getX(), diff.getY());
    }

    /**
     * Retrieves the game piece at a specified position.
     *
     * @param pos the position to retrieve the game piece from
     * @return the game piece at the specified position, or null if the position is out of bounds or empty
     */
    public GamePiece getPiece(Position pos) {
        //TODO: change to exception
        if (!isPositionInbound(pos)) {
            return null;
        }

        GamePiece p = board[pos.getY()][pos.getX()];
        logger.finest("Getting piece at " + pos + " > " + (p == null ? "null" : p));
        return p;
    }

    /**
     * Sets a game piece at a specified position.
     *
     * @param pos   the position to set the game piece at
     * @param piece the game piece to set
     * @return a Arimma notation for piece setup - {PieceCode}{Position}
     */
    public String setPiece(Position pos, GamePiece piece) {
        logger.finest("Setting piece " + piece + " at " + pos);
        if (isPositionInbound(pos)) {
            board[pos.getY()][pos.getX()] = piece;
        }
        if (piece != null) {
            return ArimmaNotationHelper.getNotationFromGP(piece) + ArimmaNotationHelper.getNotationFromPos(pos);
        }
        return "";
    }
}
