package dev.m4gicpi3.arimma;

import dev.m4gicpi3.arimma.Enums.GamePieceType;

import java.util.HashMap;

public class Settings {
    public static final int FIELD_SIZE = 8;
    public static final int TILE_SIZE = 80;

    public static final int WINDOW_HEIGHT = 600;
    public static final int WINDOW_WIDTH= 600;
    public static final int PLAYER_MAX_MOVES = 4;

    public static HashMap<GamePieceType, Integer> GamePiecesCounts = null;
    
    public static void init() {
        GamePiecesCounts = new HashMap<>(6);
        GamePiecesCounts.put(GamePieceType.ELEPHANT, 1);
        GamePiecesCounts.put(GamePieceType.CAMEL, 1);
        GamePiecesCounts.put(GamePieceType.HORSE, 2);
        GamePiecesCounts.put(GamePieceType.DOG, 2);
        GamePiecesCounts.put(GamePieceType.CAT, 2);
        GamePiecesCounts.put(GamePieceType.RABBIT, 8);
    }
}


