package Chess;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {
    @Test void piece_rankBelowRange_throws() { assertThrows(IllegalArgumentException.class, () -> new Pawn(0, 5, "White")); }
    @Test void piece_rankAboveRange_throws() { assertThrows(IllegalArgumentException.class, () -> new Pawn(9, 5, "White")); }
    @Test void piece_fileBelowRange_throws() { assertThrows(IllegalArgumentException.class, () -> new Pawn(5, 0, "White")); }
    @Test void piece_fileAboveRange_throws() { assertThrows(IllegalArgumentException.class, () -> new Pawn(5, 9, "White")); }
    @Test void pawn_onRank1_throws()         { assertThrows(IllegalArgumentException.class, () -> new Pawn(1, 5, "White")); }
    @Test void pawn_onRank8_throws()         { assertThrows(IllegalArgumentException.class, () -> new Pawn(8, 5, "White")); }
    @Test void invalidColor_bishop_throws()  { assertThrows(IllegalArgumentException.class, () -> new Bishop(4, 4, "Red")); }
    @Test void invalidColor_knight_throws()  { assertThrows(IllegalArgumentException.class, () -> new Knight(4, 4, "Red")); }
    @Test void invalidColor_rook_throws()    { assertThrows(IllegalArgumentException.class, () -> new Rook(4, 4, "Red")); }
    @Test void invalidColor_queen_throws()   { assertThrows(IllegalArgumentException.class, () -> new Queen(4, 4, "Red")); }
    @Test void invalidColor_king_throws()    { assertThrows(IllegalArgumentException.class, () -> new King(4, 4, "Red")); }
    @Test void invalidColor_pawn_throws()    { assertThrows(IllegalArgumentException.class, () -> new Pawn(4, 4, "Red")); }


    @Test void bishop_center_11Squares() { assertEquals(13, new Bishop(4, 4, "White").listOfAttackingSquares().size()); }
    @Test void bishop_corner_7Squares()  { assertEquals(7,  new Bishop(1, 1, "White").listOfAttackingSquares().size()); }
    @Test void bishop_diagonal_true()    { assertTrue(new Bishop(3, 3, "White").isAttackingSquare(6, 6)); }
    @Test void bishop_straight_false()   { assertFalse(new Bishop(3, 3, "White").isAttackingSquare(3, 6)); }
    @Test void isAttackingSquare_outOfBounds_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Bishop(4, 4, "White").isAttackingSquare(0, 4));
    }

    @Test void rook_center_14Squares()  { assertEquals(14, new Rook(4, 4, "White").listOfAttackingSquares().size()); }
    @Test void rook_sameRank_true()     { assertTrue(new Rook(4, 4, "White").isAttackingSquare(4, 1)); }
    @Test void rook_diagonal_false()    { assertFalse(new Rook(4, 4, "White").isAttackingSquare(5, 5)); }

    @Test void queen_center_27Squares() {
        assertEquals(27, new Queen(4, 4, "White").listOfAttackingSquares().size());
    }
    @Test void queen_attacksBothLines() {
        Queen q = new Queen(4, 4, "White");
        assertTrue(q.isAttackingSquare(4, 1));
        assertTrue(q.isAttackingSquare(7, 7));
    }
    @Test void queen_knightShape_false() { assertFalse(new Queen(4, 4, "White").isAttackingSquare(6, 5)); }

    @Test void knight_center_8Squares() { assertEquals(8, new Knight(4, 4, "White").listOfAttackingSquares().size()); }
    @Test void knight_corner_2Squares() { assertEquals(2, new Knight(1, 1, "White").listOfAttackingSquares().size()); }
    @Test void knight_LShape_true()     { assertTrue(new Knight(4, 4, "White").isAttackingSquare(6, 5)); }
    @Test void knight_adjacent_false()  { assertFalse(new Knight(4, 4, "White").isAttackingSquare(4, 5)); }

    @Test void king_center_8Squares() { assertEquals(8, new King(4, 4, "White").listOfAttackingSquares().size()); }
    @Test void king_corner_3Squares() { assertEquals(3, new King(1, 1, "White").listOfAttackingSquares().size()); }
    @Test void king_adjacent_true()   { assertTrue(new King(4, 4, "White").isAttackingSquare(5, 5)); }
    @Test void king_twoAway_false()   { assertFalse(new King(4, 4, "White").isAttackingSquare(4, 6)); }

    @Test void whitePawn_attacksUpDiagonal() {
        Pawn p = new Pawn(4, 4, "White");
        assertTrue(p.isAttackingSquare(5, 3));
        assertTrue(p.isAttackingSquare(5, 5));
    }
    @Test void whitePawn_forward_false()   { assertFalse(new Pawn(4, 4, "White").isAttackingSquare(5, 4)); }
    @Test void blackPawn_attacksDownDiagonal() {
        Pawn p = new Pawn(4, 4, "Black");
        assertTrue(p.isAttackingSquare(3, 3));
        assertTrue(p.isAttackingSquare(3, 5));
    }
    @Test void pawn_moveSquare_white() { assertArrayEquals(new int[]{5, 4}, new Pawn(4, 4, "White").moveSquare()); }
    @Test void pawn_moveSquare_black() { assertArrayEquals(new int[]{3, 4}, new Pawn(4, 4, "Black").moveSquare()); }
    @Test void pawn_allMoveSquares_white() {
        List<int[]> moves = new Pawn(2, 4, "White").allMoveSquares();
        assertTrue(Piece.contains(moves, new int[]{3, 4}));
        assertTrue(Piece.contains(moves, new int[]{4, 4}));
        assertTrue(Piece.contains(moves, new int[]{3, 3}));
        assertTrue(Piece.contains(moves, new int[]{3, 5}));
    }


    @Test void bishopPath_diagonal()           { assertEquals(2, new Bishop(1, 1, "White").pathToSquare(4, 4).size()); }
    @Test void bishopPath_notAttacked_empty()  { assertTrue(new Bishop(1, 1, "White").pathToSquare(1, 5).isEmpty()); }
    @Test void bishopPath_outOfBounds_empty()  { assertTrue(new Bishop(1, 1, "White").pathToSquare(0, 0).isEmpty()); }
    @Test void rookPath_horizontal()           { assertEquals(2, new Rook(1, 1, "White").pathToSquare(1, 4).size()); }
    @Test void rookPath_notAttacked_empty()    { assertTrue(new Rook(1, 1, "White").pathToSquare(2, 2).isEmpty()); }
    @Test void queenPath_diagonal()            { assertEquals(2, new Queen(1, 1, "White").pathToSquare(4, 4).size()); }
    @Test void queenPath_straight()            { assertEquals(2, new Queen(1, 1, "White").pathToSquare(1, 4).size()); }
    @Test void queenPath_knightShape_empty()   { assertTrue(new Queen(1, 1, "White").pathToSquare(2, 3).isEmpty()); }

    @Test void invertedColor_white_isBlack() { assertEquals("Black", new Pawn(2, 2, "White").invertedColor()); }
    @Test void invertedColor_black_isWhite() { assertEquals("White", new Pawn(2, 2, "Black").invertedColor()); }
}