package dev.m4gicpi3.arimma.Helpers;

import dev.m4gicpi3.arimma.Controllers.GameController;
import dev.m4gicpi3.arimma.Enums.MoveType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.Models.GameBoard;
import dev.m4gicpi3.arimma.Models.GamePiece;
import dev.m4gicpi3.arimma.Models.GamePieceMove;
import dev.m4gicpi3.arimma.Models.Position;

import java.util.ArrayList;
import java.util.logging.Logger;

/**
 * Helper class for managing game piece movements and trap logic on the game board.
 */
public class BoardMovementHelper {
    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    private final GameBoard board;
    private final ArrayList<Position> moveDirections;
    private final ArrayList<Position> trapPositions;

    /**
     * Constructs a BoardMovementHelper with the specified game board.
     *
     * @param board the game board to assist with movements
     */
    public BoardMovementHelper(GameBoard board) {
        this.board = board;

        moveDirections = new ArrayList<>(4);
        moveDirections.add(new Position(0, -1));
        moveDirections.add(new Position(-1, 0));
        moveDirections.add(new Position(1, 0));
        moveDirections.add(new Position(0, 1));

        trapPositions = new ArrayList<>(4);
        trapPositions.add(new Position(2, 2));
        trapPositions.add(new Position(2, 5));
        trapPositions.add(new Position(5, 2));
        trapPositions.add(new Position(5, 5));
    }

    /**
     * Checks if a position is a trap.
     *
     * @param pos the position to check
     * @return true if the position is a trap, false otherwise
     */
    public boolean isTrap(Position pos) {
        for (Position tPos : trapPositions) {
            if (tPos.getX() == pos.getX() && tPos.getY() == pos.getY()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a game piece at a given position is movable.
     *
     * @param pos the position of the game piece
     * @return true if the game piece can move, false otherwise
     */
    public boolean checkIfMovable(Position pos) {
        GamePiece gp = board.getPiece(pos);
        if (gp == null) return false;
        boolean isFrozen = false;
        for (Position direction : moveDirections) {
            Position oldMovePos = new Position(pos.getX() + direction.getX(), pos.getY() + direction.getY());
            if (board.isPositionInbound(oldMovePos)) {
                GamePiece gpInDir = board.getPiece(oldMovePos);
                if (gpInDir != null) {
                    if (gpInDir.getColor() == gp.getColor()) {
                        return true;
                    } else {
                        if (gpInDir.isStrongerThen(gp)) {
                            isFrozen = true;
                        }
                    }
                }
            }
        }
        return !isFrozen;
    }

    /**
     * Checks if a game piece can move backwards based on its strength.
     *
     * @param gp the game piece to check
     * @return true if the game piece can move backwards, false otherwise
     */
    private boolean canMoveBackwards(GamePiece gp) {
        return gp.getType().getStrength() > 1;
    }

    /**
     * Gets possible moves for a game piece at a given position.
     *
     * @param pos the position of the game piece
     * @return a list of possible moves
     */
    public ArrayList<GamePieceMove> getPossibleMoves(Position pos) {
        return getPossibleMoves(pos, false);
    }

    /**
     * Gets possible moves for a game piece at a given position, optionally checking if the piece is movable.
     *
     * @param pos the position of the game piece
     * @param moveCheck whether to check if the piece is movable and can go backwards
     * @return a list of possible moves
     */
    public ArrayList<GamePieceMove> getPossibleMoves(Position pos, boolean moveCheck) {
        ArrayList<GamePieceMove> movePositions = new ArrayList<>();

        if (moveCheck && !checkIfMovable(pos)) {
            return movePositions;
        }

        GamePiece gp = board.getPiece(pos);
        //TODO: arimma frozen rules
        Position lastPosition = gp.getLastPosition();

        //Normal moves
        for (int i = 0; i < 4; i++) {
            if (moveCheck && !canMoveBackwards(gp)) {
                if (gp.getColor() == PlayerColor.GOLD && i == 3) {
                    continue;
                }
                if (gp.getColor() == PlayerColor.SILVER && i == 0) {
                    continue;
                }
            }

            Position direction = moveDirections.get(i);
            Position movePos = new Position(pos.getX() + direction.getX(), pos.getY() + direction.getY());
            if (board.isPositionInbound(movePos)) {
                GamePiece gpInDir = board.getPiece(movePos);
                if (gpInDir == null) {
                    //Normal move
                    GamePieceMove gpm = new GamePieceMove(gp, pos, movePos, MoveType.NORMAL_MOVE);
                    movePositions.add(gpm);
                } else if (gpInDir.getColor() != gp.getColor() && gp.isStrongerThen(gpInDir)) {
                    //Pushing
                    GamePieceMove gpm = new GamePieceMove(gp, pos, movePos, MoveType.PUSHING, gpInDir);
                    movePositions.add(gpm);
                }
            }
        }
        //Pulling
        if (lastPosition != null) {
            for (int i = 0; i < 4; i++) {
                if (moveCheck && !canMoveBackwards(gp)) {
                    if (gp.getColor() == PlayerColor.GOLD && i == 3) {
                        continue;
                    }
                    if (gp.getColor() == PlayerColor.SILVER && i == 0) {
                        continue;
                    }
                }

                Position direction = moveDirections.get(i);
                Position oldMovePos = new Position(lastPosition.getX() + direction.getX(), lastPosition.getY() + direction.getY());
                if (board.isPositionInbound(oldMovePos)) {
                    GamePiece gpInDir = board.getPiece(oldMovePos);
                    if (gpInDir != null && gpInDir.getColor() != gp.getColor() && gp.isStrongerThen(gpInDir)) {
                        GamePieceMove gpm = new GamePieceMove(gp, oldMovePos, lastPosition, MoveType.PULLING, gpInDir);
                        movePositions.add(gpm);
                    }
                }
            }
        }

        logger.info("found " + movePositions.size() + " possible moves");
        return movePositions;
    }

    /**
     * Checks if there is a friendly piece in the surroundings of a given position.
     *
     * @param pos the position to check
     * @param gp the game piece to compare with
     * @return true if there is a friendly piece in the surroundings, false otherwise
     */
    private boolean friendlyInSurroundings(Position pos, GamePiece gp) {
        for (Position dir : moveDirections) {
            Position posInDir = new Position(pos.getX() + dir.getX(), pos.getY() + dir.getY());
            GamePiece gpInDir = board.getPiece(posInDir);
            if (gpInDir != null && gpInDir.getColor() == gp.getColor()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Executes the trap logic, removing game pieces that are on trap positions without friendly pieces around.
     *
     * @return a status message (currently returns an empty string)
     */
    public String doTrapsLogic() {
        StringBuilder sb = new StringBuilder();
        for (Position trapPos : trapPositions) {
            GamePiece gp = board.getPiece(trapPos);
            if (gp != null && !friendlyInSurroundings(trapPos, gp)) {
                sb.append(ArimmaNotationHelper.getNotationFromGP(gp))
                        .append(ArimmaNotationHelper.getNotationFromPos(trapPos))
                        .append("x ");
                board.setPiece(trapPos, null);
            }
        }
        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

}
