package Chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardBasicTest {
    private Board boardWithKings() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        return b;
    }


    @Test void move_pieceToEmpty() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 1, 1, "White");
        b.move(1, 1, 1, 4);
        assertEquals(Rook.class, b.getPiece(1, 4).getClass());
        assertEquals(BlankSquare.class, b.getPiece(1, 1).getClass());
    }
    @Test void move_setsHasMoved() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 1, 1, "White");
        b.move(1, 1, 1, 4);
        assertTrue(b.getPiece(1, 4).hasMoved);
    }
    @Test void move_captures_removesFromList() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 4, 1, "White");
        b.placePiece(Pawn.class, 4, 4, "Black");
        int before = b.piecesBlack.size();

        b.move(4, 1, 4, 4);

        assertEquals(before - 1, b.piecesBlack.size());
        assertEquals(Rook.class, b.getPiece(4, 4).getClass());
    }
    @Test void move_fromEmpty_throws() {
        assertThrows(IllegalArgumentException.class, () -> boardWithKings().move(3, 3, 3, 4));
    }
    @Test void move_impossible_throws() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 1, 1, "White");
        assertThrows(IllegalArgumentException.class, () -> b.move(1, 1, 3, 3));
    }
    @Test void move_pawnOneSquare() {
        Board b = boardWithKings();
        b.placePiece(Pawn.class, 2, 3, "White");
        b.move(2, 3, 3, 3);
        assertEquals(Pawn.class, b.getPiece(3, 3).getClass());
    }
    @Test void move_pawnDoublePush() {
        Board b = boardWithKings();
        b.placePiece(Pawn.class, 2, 3, "White");
        b.move(2, 3, 4, 3);
        assertEquals(Pawn.class, b.getPiece(4, 3).getClass());
    }
    @Test void move_knightJumps() {
        Board b = boardWithKings();
        b.placePiece(Knight.class, 1, 2, "White");
        b.move(1, 2, 3, 3);
        assertEquals(Knight.class, b.getPiece(3, 3).getClass());
    }
    @Test void move_kingOneSquare() {
        Board b = boardWithKings();
        b.move(1, 5, 2, 5);
        assertEquals(King.class, b.getPiece(2, 5).getClass());
    }
    @Test void move_kingTwoSquares_throws() {
        assertThrows(IllegalArgumentException.class, () -> boardWithKings().move(1, 5, 3, 5));
    }


    @Test void isMovePossible_ownPieceInPath_false() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 4, 1, "White");
        b.placePiece(Pawn.class, 4, 3, "White");
        assertFalse(b.isMovePossible(4, 1, 4, 5));
    }
    @Test void isMovePossible_ownPieceAtTarget_false() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 4, 1, "White");
        b.placePiece(Pawn.class, 4, 4, "White");
        assertFalse(b.isMovePossible(4, 1, 4, 4));
    }
    @Test void isMovePossible_bishopBlocked_false() {
        Board b = boardWithKings();
        b.placePiece(Bishop.class, 1, 1, "White");
        b.placePiece(Pawn.class, 2, 2, "Black");
        assertFalse(b.isMovePossible(1, 1, 4, 4));
    }
    @Test void isMovePossible_rookBlocked_false() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 4, 1, "White");
        b.placePiece(Pawn.class, 4, 2, "Black");
        assertFalse(b.isMovePossible(4, 1, 4, 4));
    }
    @Test void isMovePossible_queenBlocked_false() {
        Board b = boardWithKings();
        b.placePiece(Queen.class, 1, 1, "White");
        b.placePiece(Pawn.class, 2, 2, "Black");
        assertFalse(b.isMovePossible(1, 1, 4, 4));
    }
    @Test void isMovePossible_outOfBounds_false() {
        Board b = boardWithKings();
        b.placePiece(Rook.class, 1, 1, "White");
        assertFalse(b.isMovePossible(1, 1, 1, 9));
    }
    @Test void isMovePossible_emptySquare_false() {
        assertFalse(boardWithKings().isMovePossible(4, 4, 5, 5));
    }
    @Test void isMovePossible_leavesKingInCheck_false() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        b.placePiece(Rook.class, 1, 1, "Black");
        b.placePiece(Rook.class, 1, 3, "White"); // pin
        assertFalse(b.isMovePossible(1, 3, 3, 3));
    }
    @Test void isMovePossible_pawnDiagonalOwnPiece_false() {
        Board b = boardWithKings();
        b.placePiece(Pawn.class, 4, 4, "White");
        b.placePiece(Pawn.class, 5, 5, "White");
        assertFalse(b.isMovePossible(4, 4, 5, 5));
    }
    @Test void isMovePossible_pawnDiagonalEnemy_true() {
        Board b = boardWithKings();
        b.placePiece(Pawn.class, 4, 4, "White");
        b.placePiece(Pawn.class, 5, 5, "Black");
        assertTrue(b.isMovePossible(4, 4, 5, 5));
    }
    @Test void isMovePossible_pawnForwardBlocked_false() {
        Board b = boardWithKings();
        b.placePiece(Pawn.class, 4, 4, "White");
        b.placePiece(Pawn.class, 5, 4, "Black");
        assertFalse(b.isMovePossible(4, 4, 5, 4));
    }


    @Test void getPiece_outOfBounds_throws() {
        assertThrows(IllegalArgumentException.class, () -> Board.createBlankBoard().getPiece(0, 0));
    }
    @Test void setBlank_outOfBounds_throws() {
        assertThrows(IllegalArgumentException.class, () -> Board.createBlankBoard().setBlank(9, 1));
    }
    @Test void isBlank_outOfBounds_throws() {
        assertThrows(IllegalArgumentException.class, () -> Board.createBlankBoard().isBlank(0, 5));
    }
    @Test void isBlank_wrongArrayLength_throws() {
        assertThrows(IllegalArgumentException.class, () -> Board.createBlankBoard().isBlank(new int[]{1, 2, 3}));
    }
    @Test void isBlank_blankPiece_true() {
        assertTrue(Board.createBlankBoard().isBlank(new BlankSquare(1, 1, "")));
    }

    @Test void placePiece_twoKingsSameColor_throws() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        assertThrows(IllegalArgumentException.class, () -> b.placePiece(King.class, 2, 5, "White"));
    }
    @Test void placePiece_invalidColor_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Board.createBlankBoard().placePiece(King.class, 1, 5, "Red"));
    }
    @Test void placePiece_addsToList() {
        Board b = Board.createBlankBoard();
        b.placePiece(King.class, 1, 5, "White");
        b.placePiece(King.class, 8, 5, "Black");
        assertEquals(1, b.piecesWhite.size());
        assertEquals(1, b.piecesBlack.size());
    }
}