package Chess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class GameState {
    Board board;
    String currentTurn;
    int fiftyMovesStalemate;
    Map<String, Integer> positionHistory;
    boolean isGameOver;
    List<String> moveHistory;

    GameState(Board b, String turn, int fifty, Map<String, Integer> hist, boolean over, List<String> moves) {
        this.board = b.copy();
        this.currentTurn = turn;
        this.fiftyMovesStalemate = fifty;
        this.positionHistory = new HashMap<>(hist);
        this.isGameOver = over;
        this.moveHistory = new ArrayList<>(moves);
    }
}
