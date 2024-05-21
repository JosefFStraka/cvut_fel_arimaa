package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.MoveType;

public class GamePieceMove {
    private final GamePiece owner;
    private final Position from;
    private final Position to;
    private final MoveType moveType;

    public GamePiece getOwner() {
        return owner;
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
        this.owner = owner;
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
