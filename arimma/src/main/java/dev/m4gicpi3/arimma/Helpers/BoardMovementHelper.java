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
    public BoardMovementHelper(GameBoard board) {
        this.board = board;

        moveDirections = new ArrayList<>(4);
        moveDirections.add(new Position( 0, -1));
        moveDirections.add(new Position(-1, 0));
        moveDirections.add(new Position( 1, 0));
        moveDirections.add(new Position( 0, 1));
    }

    public boolean checkIfMovable(Position pos) {
        //TODO: implement
        return true;
    }

    public ArrayList<GamePieceMove> getPossibleMoves(Position pos) {
        ArrayList<GamePieceMove> movePositions = new ArrayList<>();

        if (!checkIfMovable(pos)) {
            return movePositions;
        }

        GamePiece gp = board.getPiece(pos);
        //TODO: arimma frozen rules

        int dirStart = gp.getColor() == PlayerColor.GOLD ? 0 : 1;
        int dirEnd = gp.getColor() == PlayerColor.GOLD ? 3 : 4;

        for (int i = dirStart; i < dirEnd; i++) {
            Position direction = moveDirections.get(i);
            Position movePos = new Position(pos.getX() + direction.getX(), pos.getY() + direction.getY());

            if (board.isPositionInbound(movePos)) {
                GamePiece gpInDir = board.getPiece(movePos);
                if (gpInDir == null) {
                    GamePieceMove gpm = new GamePieceMove(gp, pos, movePos, MoveType.NORMAL_MOVE);

                    movePositions.add(gpm);
                }
            }
        }

        logger.info("found " + movePositions.size() + " possible moves");
        return movePositions;
    }
}
