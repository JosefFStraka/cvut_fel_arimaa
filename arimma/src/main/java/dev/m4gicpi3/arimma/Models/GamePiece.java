package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;

public class GamePiece {
    private final PlayerColor color;
    private final GamePieceType type;
    private Position lastPosition;

    public PlayerColor getColor() {
        return color;
    }
    public GamePieceType getType() {
        return type;
    }
    public Position getLastPosition() {
        return lastPosition;
    }
    public void setLastPosition(Position lastPosition) {
        this.lastPosition = lastPosition;
    }

    public GamePiece(PlayerColor color, GamePieceType type) {
        super();
        this.color = color;
        this.type = type;
        this.lastPosition = null;
    }

    public boolean isStrongerThen(GamePiece other) {
        return this.getType().getStrength() > other.getType().getStrength();
    }

    public String getImageName() {
        return getColor().getLongString() + type.getName();
    }

    @Override
    public String toString() {
        return "GamePiece{" +
                "color=" + color.getLongString() +
                ", type=" + type +
                '}';
    }
}
