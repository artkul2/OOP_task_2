package Chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardStateTest {
    @Test void isKingInCheck_rook() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Rook.class, 1, 8, "Black");
        assertTrue(b.isKingInCheck("White"));
    }
    @Test void isKingInCheck_notInCheck() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertFalse(b.isKingInCheck("White"));
    }
    @Test void isKingInCheck_bishop() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 1, "White");
        b.placePiece(King.class, 8, 8, "Black");
        b.placePiece(Bishop.class, 4, 4, "Black");
        assertTrue(b.isKingInCheck("White"));
    }
    @Test void isSquareAttacked_knight() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Knight.class, 3, 4, "Black");
        assertTrue(b.isSquareAttacked(1, 5, "Black"));
    }
    @Test void isSquareAttacked_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertFalse(b.isSquareAttacked(1, 5, "Black"));
    }

    @Test void hasAnyLegalMoves_true() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertTrue(b.hasAnyLegalMoves("White"));
    }
    @Test void hasAnyLegalMoves_checkmate_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 1, "White");
        b.placePiece(Pawn.class, 2, 1, "White");
        b.placePiece(Pawn.class, 2, 2, "White");
        b.placePiece(King.class, 8, 8, "Black");
        b.placePiece(Queen.class, 1, 3, "Black");
        assertTrue(b.isKingInCheck("White"));
        assertFalse(b.hasAnyLegalMoves("White"));
    }
    @Test void hasAnyLegalMoves_stalemate_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 1, "White");
        b.placePiece(King.class, 3, 1, "Black");
        b.placePiece(Queen.class, 2, 3, "Black");
        assertFalse(b.isKingInCheck("White"));
        assertFalse(b.hasAnyLegalMoves("White"));
    }

    @Test void boardIntoString_blankBoard() {
        Board b = Board.createBlankBoard();
        String s = b.boardIntoString("White");
        assertTrue(s.startsWith("White"));
        assertTrue(s.endsWith(" -"));
    }
    @Test void boardIntoString_standardBoard() {
        Board b = Board.createStandartBoard();
        String s = b.boardIntoString("White");
        assertTrue(s.startsWith("White"));
        assertTrue(s.contains("Kw"));
        assertTrue(s.contains("Kb"));
        assertTrue(s.contains("kwqw"));
        assertTrue(s.contains("kbqb"));
    }
    @Test void boardIntoString_castlingClearedAfterKingMoves() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 1, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertTrue(b.boardIntoString("White").contains("kwqw"));
        b.move(1, 5, 2, 5);
        assertFalse(b.boardIntoString("White").contains("kwqw"));
    }
    @Test void boardIntoString_enPassantFile() {
        Board b = Board.createStandartBoard();
        b.move(2, 5, 4, 5);
        assertTrue(b.boardIntoString("Black").endsWith(" 5"));
    }
}