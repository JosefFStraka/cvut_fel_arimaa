package dev.m4gicpi3.arimma.Helpers;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.Models.GamePiece;
import dev.m4gicpi3.arimma.Models.Position;

public class ArimmaNotationHelper {
    public static String getNotationFromGP(GamePiece gamePiece) {
        GamePieceType gpt = gamePiece.getType();
        PlayerColor pc = gamePiece.getColor();

        char letter = gpt.getName().charAt(0);
        if (pc == PlayerColor.GOLD) {
            return Character.toString(letter);
        } else {
            return Character.toString((letter - 'A') + 'a');
        }
    }

    public static String getNotationFromPos(Position position) {
        return Character.toString('a' + position.getX()) + position.getY();
    }

    public static Position getPositionFromNot(String notation) {
        //TODO: implement
        throw new RuntimeException("Not implemented yet");
    }

    public static String getNotationDirection(int x, int y) {
        if (x == 0) {
            if (y == -1) {
                return "s";
            } else if (y == 1) {
                return "n";
            }
        } else if (y == 0) {
            if (x == -1) {
                return "w";
            } else if (x == 1) {
                return "e";
            }
        }
        return "";
    }

    public static Position getDirectionFromNot(String notation) {
        return switch (notation) {
            case "n" -> new Position(0, -1);
            case "s" -> new Position(0, 1);
            case "w" -> new Position(-1, 0);
            case "e" -> new Position(1, 0);
            default -> null;
        };
    }
}
