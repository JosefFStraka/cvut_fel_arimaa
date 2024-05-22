package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.MoveType;

public class GamePieceMove {
    private final GamePiece owner;
    private final GamePiece other;
    private final Position from;
    private final Position to;
    private final MoveType moveType;

    public GamePiece getOwner() {
        return owner;
    }
    public GamePiece getOther() {
        return other;
    }
    public Position getFrom() {
        return from;
    }
    public Position getTo() {
        return to;
    }
    public MoveType getMoveType() {
        return moveType;
    }

    public GamePieceMove(GamePiece owner, Position from, Position to, MoveType moveType) {
        this(owner, from, to, moveType, null);
    }
    public GamePieceMove(GamePiece owner, Position from, Position to, MoveType moveType, GamePiece other) {
        this.owner = owner;
        this.other = other;
        this.from = from;
        this.to = to;
        this.moveType = moveType;
    }

    @Override
    public String toString() {
        return "GamePieceMove{" +
                "owner=" + owner +
                ", from=" + from +
                ", to=" + to +
                ", moveType=" + moveType +
                '}';
    }
}
