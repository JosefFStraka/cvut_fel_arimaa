package dev.m4gicpi3.arimma.Enums;

public enum GamePieceType {
    ELEPHANT (8, "Elephant"),
    CAMEL (8, "Camel"),
    HORSE (2, "Horse"),
    DOG (2, "Dog"),
    CAT (2, "Cat"),
    RABBIT (1, "Rabbit");

    public int getStrength() {
        return this.strength;
    }
    private final int strength;

    public String getName() {
        return name;
    }
    private final String name;

    GamePieceType(int strength, String name) {
        this.strength = strength;
        this.name = name;
    }

}