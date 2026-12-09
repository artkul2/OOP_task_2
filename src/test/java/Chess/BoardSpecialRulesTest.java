package Chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardSpecialRulesTest {
    @Test void whiteCastleKingSide() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.move(1, 5, 1, 7);
        assertEquals(King.class, b.getPiece(1, 7).getClass());
        assertEquals(Rook.class, b.getPiece(1, 6).getClass());
        assertEquals(BlankSquare.class, b.getPiece(1, 5).getClass());
        assertEquals(BlankSquare.class, b.getPiece(1, 8).getClass());
    }
    @Test void whiteCastleQueenSide() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 1, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.move(1, 5, 1, 3);
        assertEquals(King.class, b.getPiece(1, 3).getClass());
        assertEquals(Rook.class, b.getPiece(1, 4).getClass());
    }
    @Test void blackCastleKingSide() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Rook.class, 8, 8, "Black");
        b.placePiece(King.class, 1, 5, "White");
        b.move(8, 5, 8, 7);
        assertEquals(King.class, b.getPiece(8, 7).getClass());
        assertEquals(Rook.class, b.getPiece(8, 6).getClass());
    }
    @Test void castling_kingMoved_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.getPiece(1, 5).hasMoved = true;
        assertFalse(b.isMovePossible(1, 5, 1, 7));
    }
    @Test void castling_rookMoved_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.getPiece(1, 8).hasMoved = true;
        assertFalse(b.isMovePossible(1, 5, 1, 7));
    }
    @Test void castling_pathBlocked_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(Knight.class, 1, 6, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertFalse(b.isMovePossible(1, 5, 1, 7));
    }
    @Test void castling_kingInCheck_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Rook.class, 2, 5, "Black");
        assertFalse(b.isMovePossible(1, 5, 1, 7));
    }
    @Test void castling_squareInPathAttacked_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(Rook.class, 1, 8, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Rook.class, 2, 6, "Black");
        assertFalse(b.isMovePossible(1, 5, 1, 7));
    }
    @Test void castling_noRook_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertFalse(b.isMovePossible(1, 5, 1, 7));
    }


    @Test void enPassant_whiteCaptures() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 5, 4, "White");
        b.placePiece(Pawn.class, 5, 5, "Black");
        b.enPassantPossibleFile = 5;
        int before = b.piecesBlack.size();
        b.move(5, 4, 6, 5);
        assertEquals(Pawn.class, b.getPiece(6, 5).getClass());
        assertTrue(b.isBlank(5, 5));
        assertEquals(before - 1, b.piecesBlack.size());
    }
    @Test void enPassant_blackCaptures() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 4, 4, "Black");
        b.placePiece(Pawn.class, 4, 5, "White");
        b.enPassantPossibleFile = 5;
        int before = b.piecesWhite.size();
        b.move(4, 4, 3, 5);
        assertEquals(Pawn.class, b.getPiece(3, 5).getClass());
        assertTrue(b.isBlank(4, 5));
        assertEquals(before - 1, b.piecesWhite.size());
    }
    @Test void enPassant_wrongFile_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 5, 4, "White");
        b.placePiece(Pawn.class, 5, 5, "Black");
        b.enPassantPossibleFile = 3;
        assertFalse(b.isMovePossible(5, 4, 6, 5));
    }
    @Test void doublePush_setsEnPassantFile() {
        Board b = Board.createStandartBoard();
        b.move(2, 4, 4, 4);
        assertEquals(4, b.enPassantPossibleFile);
    }
    @Test void enPassant_fileResetAfterOtherMove() {
        Board b = Board.createStandartBoard();
        b.move(2, 5, 4, 5);
        assertEquals(5, b.enPassantPossibleFile);
        b.move(8, 7, 6, 6);
        assertEquals(0, b.enPassantPossibleFile);
    }


    @Test void promotion_defaultQueen() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 7, 3, "White");
        b.move(7, 3, 8, 3);
        assertEquals(Queen.class, b.getPiece(8, 3).getClass());
        assertTrue(b.getPiece(8, 3).hasMoved);
    }
    @Test void promotion_toKnight() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 7, 3, "White");
        b.move(7, 3, 8, 3, Knight.class);
        assertEquals(Knight.class, b.getPiece(8, 3).getClass());
    }
    @Test void promotion_toRook() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 7, 3, "White");
        b.move(7, 3, 8, 3, Rook.class);
        assertEquals(Rook.class, b.getPiece(8, 3).getClass());
    }
    @Test void promotion_toBishop() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 7, 3, "White");
        b.move(7, 3, 8, 3, Bishop.class);
        assertEquals(Bishop.class, b.getPiece(8, 3).getClass());
    }
    @Test void promotion_updatesLists() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 7, 3, "White");
        long pawnsBefore = b.piecesWhite.stream().filter(p -> p.getClass() == Pawn.class).count();
        b.move(7, 3, 8, 3);
        long pawnsAfter = b.piecesWhite.stream().filter(p -> p.getClass() == Pawn.class).count();
        assertEquals(pawnsBefore - 1, pawnsAfter);
        assertTrue(b.piecesWhite.stream().anyMatch(p -> p.getClass() == Queen.class));
    }
    @Test void promotion_blackPawn_queen() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Pawn.class, 2, 3, "Black");
        b.move(2, 3, 1, 3);
        assertEquals(Queen.class, b.getPiece(1, 3).getClass());
    }
}