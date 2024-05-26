package dev.m4gicpi3.arimma.Enums;

public enum PlayerColor {
    GOLD('g'),
    SILVER('s');

    private final char c;
    PlayerColor(char c) {
        this.c = c;
    }

    public char getChar() {
        return c;
    }

    public String getLongString() {
        return switch (c) {
            case 'g' -> "Gold";
            case 's' -> "Silver";
            default -> null;
        };
    }
}
