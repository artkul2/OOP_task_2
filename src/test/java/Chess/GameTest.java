package Chess;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    @Test void standartGame_initialState() {
        Game g = Game.standartGame();
        assertEquals("White", g.currentTurn);
        assertFalse(g.isGameOver);
        assertNotNull(g.board);
        assertEquals(16, g.board.piecesWhite.size());
        assertEquals(16, g.board.piecesBlack.size());
    }

    @Test void start_foolsMate_endsGame() {
        Game g = Game.standartGame();
        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream(
                    "f2 f3\ne7 e5\ng2 g4\nd8 h4\n".getBytes()));
            g.startTextless();
            assertTrue(g.isGameOver);
        } finally {
            System.setIn(original);
        }
    }

    @Test void startTextless_doesNotThrowOnFoolsMate() {
        Game g = Game.standartGame();
        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream(
                    "f2 f3\ne7 e5\ng2 g4\nd8 h4\n".getBytes()));
            assertDoesNotThrow(g::startTextless);
        } finally {
            System.setIn(original);
        }
    }
}