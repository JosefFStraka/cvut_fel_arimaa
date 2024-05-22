package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameBoardTest {

    private GameBoard gameBoard;
    private Position validPosition;
    private Position invalidPosition;

    private GamePiece createNormalGamePiece() {
        return new GamePiece(PlayerColor.GOLD, GamePieceType.CAT);
    }

    @BeforeEach
    void setUp() {
        gameBoard = new GameBoard();
        validPosition = new Position(3, 3);
        invalidPosition = new Position(-1, -1);
    }

    @Test
    void testIsPositionInbound_ValidPosition() {
        assertTrue(gameBoard.isPositionInbound(validPosition), "Position should be within bounds");
    }

    @Test
    void testIsPositionInbound_InvalidPosition() {
        assertFalse(gameBoard.isPositionInbound(invalidPosition), "Position should be out of bounds");
    }

    @Test
    void testSetAndGetPiece_ValidPosition() {
        GamePiece piece = createNormalGamePiece();
        gameBoard.setPiece(validPosition, piece);
        assertEquals(piece, gameBoard.getPiece(validPosition), "The piece should be correctly set and retrieved");
    }

    @Test
    void testSetPiece_InvalidPosition() {
        GamePiece piece = createNormalGamePiece();
        gameBoard.setPiece(invalidPosition, piece);
        assertNull(gameBoard.getPiece(invalidPosition), "The piece should not be set at an invalid position");
    }

    @Test
    void testMovePiece_ValidMove() {
        GamePiece piece = createNormalGamePiece();
        Position newPosition = new Position(4, 4);
        gameBoard.setPiece(validPosition, piece);

        gameBoard.movePiece(validPosition, newPosition);
        assertNull(gameBoard.getPiece(validPosition), "The original position should be empty after moving");
        assertEquals(piece, gameBoard.getPiece(newPosition), "The piece should be at the new position");
        assertEquals(validPosition, piece.getLastPosition(), "The piece's last position should be correctly set");
    }
}
