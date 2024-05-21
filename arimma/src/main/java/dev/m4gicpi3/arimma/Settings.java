package dev.m4gicpi3.arimma;

import dev.m4gicpi3.arimma.Enums.GamePieceType;

import java.util.ArrayList;
import java.util.HashMap;

public class Settings {
    public static final int FIELD_SIZE = 8;
    public static final int TILE_SIZE = 80;

    public static final int WINDOW_HEIGHT = 600;
    public static final int WINDOW_WIDTH= 600;
    public static final int PLAYER_MAX_MOVES = 4;
    public static ArrayList<GamePieceType> gamePieceTypes = null;


    public static int getGamePiecesInitCount(GamePieceType gpt) {
        return switch(gpt) {
            case RABBIT -> 8;
            case CAT, HORSE, DOG -> 2;
            case CAMEL, ELEPHANT -> 1;
        };
    }
    public static void init() {
        gamePieceTypes = new ArrayList<>(6);
        gamePieceTypes.add(GamePieceType.ELEPHANT);
        gamePieceTypes.add(GamePieceType.CAMEL);
        gamePieceTypes.add(GamePieceType.HORSE);
        gamePieceTypes.add(GamePieceType.DOG);
        gamePieceTypes.add(GamePieceType.CAT);
        gamePieceTypes.add(GamePieceType.RABBIT);
    }
}


