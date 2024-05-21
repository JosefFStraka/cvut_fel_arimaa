package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;

public class GamePiece {
    private final PlayerColor color;
    public PlayerColor getColor() {
        return color;
    }

    private final GamePieceType type;
    public GamePieceType getType() {
        return type;
    }

    public GamePiece(PlayerColor color, GamePieceType type) {
        super();
        this.color = color;
        this.type = type;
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
