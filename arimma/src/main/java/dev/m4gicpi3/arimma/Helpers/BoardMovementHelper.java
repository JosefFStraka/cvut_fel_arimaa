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

public class BoardMovementHelper {
    private static final Logger logger = Logger.getLogger(GameController.class.getName());
    private final GameBoard board;
    private final ArrayList<Position> moveDirections;
    private final ArrayList<Position> trapPositions;

    public BoardMovementHelper(GameBoard board) {
        this.board = board;

        moveDirections = new ArrayList<>(4);
        moveDirections.add(new Position(0, -1));
        moveDirections.add(new Position(-1, 0));
        moveDirections.add(new Position(1, 0));
        moveDirections.add(new Position(0, 1));

        trapPositions = new ArrayList<>(4);
        trapPositions.add(new Position(2,2));
        trapPositions.add(new Position(2,5));
        trapPositions.add(new Position(5,2));
        trapPositions.add(new Position(5,5));
    }

    public boolean isTrap(Position pos) {
        for (Position tPos : trapPositions) {
            if (tPos.getX() == pos.getX() && tPos.getY() == pos.getY()){
                return true;
            }
        }
        return false;
    }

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

    private boolean checkForBackwardsMovement(GamePiece gp) {
        return gp.getType().getStrength() == 0;
    }

    public ArrayList<GamePieceMove> getPossibleMoves(Position pos) {
        return  getPossibleMoves(pos, false);
    }
    public ArrayList<GamePieceMove> getPossibleMoves(Position pos, boolean movableCheck) {
        ArrayList<GamePieceMove> movePositions = new ArrayList<>();

        if (movableCheck && !checkIfMovable(pos)) {
            return movePositions;
        }

        GamePiece gp = board.getPiece(pos);
        //TODO: arimma frozen rules
        Position lastPosition = gp.getLastPosition();

        //Normal moves
        for (int i = 0; i < 4; i++) {
            if (checkForBackwardsMovement(gp)) {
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
                if (checkForBackwardsMovement(gp)) {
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
    public String doTrapsLogic() {
        String ret = "";
        for (Position trapPos : trapPositions) {
            GamePiece gp = board.getPiece(trapPos);
            if (gp != null && !friendlyInSurroundings(trapPos, gp)) {
                board.setPiece(trapPos, null);
            }
        }
        return ret;
    }

}
