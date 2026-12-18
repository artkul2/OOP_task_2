package Chess;

import java.io.*;
import java.util.*;

/**
 * Класс, управляющий игровым процессом.
 * <p>
 * Содержит основной цикл игры, обрабатывает ввод пользователя, следит за сменой ходов
 * и проверяет условия окончания игры (мат, пат, ничья по 50 ходам, троекратное повторение).
 */
public class Game {
    Board board;
    String currentTurn;
    boolean isGameOver;
    int fiftyMovesStalemate = 0;
    List<String> moveHistory = new ArrayList<>();
    Deque<GameState> undoStack = new ArrayDeque<>();
    Deque<GameState> redoStack = new ArrayDeque<>();

    Map<String, Integer> positionHistory = new HashMap<>();

    public static Game standartGame(){
        Game game = new Game();

        game.board = Board.createStandartBoard();
        game.currentTurn = "White";
        game.isGameOver = false;

        return game;
    }

    public static Game customGame(Board board, String currentTurn){
        if (!(Objects.equals(currentTurn, "White") || Objects.equals(currentTurn, "Black"))){
            throw new IllegalArgumentException("Ход может быть только белых или чёрных");
        }
        if (!board.hasKingOnBoard("White") || !(board.hasKingOnBoard("Black"))) {
            throw new IllegalArgumentException("Невозможно создать игру. На поле должны стоять короли обеих команд");
        }
        Game game = new Game();

        game.board = board;
        game.currentTurn = currentTurn;
        game.isGameOver = false;

        return game;
    }

    public void start(){
        start(true);
    }

    public void startTextless(){
        start(false);
    }

    /**
     * Основной игровой цикл.
     * <p>
     * Запрашивает ходы у игроков до тех пор, пока игра не завершится.
     * В зависимости от флага {@code isTextNeeded}, выводит текстовые подсказки в консоль
     * (используется в {@link #startTextless()} для юнит-тестов).
     *
     * @param isTextNeeded Нужно ли выводить текстовые сообщения в консоль.
     */
    private void start(boolean isTextNeeded){
        Scanner scanner = new Scanner(System.in);

        positionHistory.put(board.boardIntoString(currentTurn), 1);


        while (!isGameOver) {
            if (isTextNeeded) {
                System.out.println();
                board.print();
            }

            if (!board.hasAnyLegalMoves(currentTurn)){
                isGameOver = true;

                if (board.isKingInCheck(currentTurn) && isTextNeeded) {
                    System.out.println("Мат. Игра завершена победой " + (currentTurn.equals("White") ? "Чёрных" : "Белых"));
                }else if (isTextNeeded){
                    System.out.println("Игра завершена патом");
                }

                break;
            }

            if (fiftyMovesStalemate == 100){
                isGameOver = true;

                if (isTextNeeded) {
                    System.out.println("Ничья по завершению 50 ходов без продвижения пешки и взятия");
                }

                break;
            }

            if (isTextNeeded) {
                System.out.println("Ход " + (currentTurn.equals("White") ? "Белых" : "Чёрных") + ". Введите команду('help' для списка команд):");
            }

            try {
                String line = scanner.nextLine();

                if (line.equalsIgnoreCase("undo")) {
                    undo();
                    continue;
                }

                if (line.equalsIgnoreCase("redo")) {
                    redo(); continue;
                }

                if (line.equalsIgnoreCase("bot")) {
                    botMove(3);
                    continue;
                }

                if (line.startsWith("save ")) {
                    try {
                        saveToFile(line.substring(5).trim());
                        if (isTextNeeded) System.out.println("Партия сохранена.");
                    } catch (IOException e) {
                        if (isTextNeeded) System.out.println("Ошибка сохранения: " + e.getMessage());
                    }
                    continue;
                }

                if (line.startsWith("load ")) {
                    try {
                        loadFromFile(line.substring(5).trim());
                        if (isTextNeeded) System.out.println("Партия загружена.");
                    } catch (Exception e) {
                        if (isTextNeeded) System.out.println("Ошибка загрузки: " + e.getMessage());
                    }
                    continue;
                }

                if (line.equals("help")){
                    System.out.println("'undo' Отменить ход");
                    System.out.println("'redo' Возвращает ход обратно, после отмены командой undo");
                    System.out.println("'bot' Сделать ход ботом");
                    System.out.println("'save *' Сохранить игру в текстовый файл с названием *");
                    System.out.println("'load *' Загружает игру из текстового файла с названием *");
                    System.out.println("Для хода введите начальное и конечное поле через пробел (например, e2 e4):");
                    continue;
                }

                int[] move = parseMove(line);

                if (move.length != 4) {
                    if (isTextNeeded) {
                        System.out.println("Ошибка: Неверная команда.");
                    }
                    continue;
                }

                int rankStart = move[0];
                int fileStart = move[1];
                int rankFinal = move[2];
                int fileFinal = move[3];

                if (!Objects.equals(board.getPiece(rankStart, fileStart).color, currentTurn)) {
                    if (isTextNeeded) {
                        System.out.println("Ошибка: Вы не можете ходить этой фигурой. Сейчас ход " + (currentTurn.equals("White") ? "Белых" : "Чёрных") + ".");
                    }
                    continue;
                }

                Piece movingPiece = board.getPiece(rankStart, fileStart);
                boolean isPromotion = movingPiece.getClass() == Pawn.class && (rankFinal == 8 || rankFinal == 1);
                Class<? extends Piece> promotionClass = null;

                if (isPromotion) {
                    if (isTextNeeded) {
                        System.out.println("Превращение пешки! Выберите фигуру (Q - ферзь, R - ладья, B - слон, N - конь):");
                    }
                    String choice = scanner.nextLine().trim().toUpperCase();
                    promotionClass = Queen.class;
                    if (choice.equals("R")) promotionClass = Rook.class;
                    else if (choice.equals("B")) promotionClass = Bishop.class;
                    else if (choice.equals("N")) promotionClass = Knight.class;
                    else if (!choice.equals("Q")) {
                        if (isTextNeeded) {
                            System.out.println("Неверный выбор. Пешка превращена в ферзя по умолчанию.");
                        }
                    }
                }

                makeMove(rankStart, fileStart, rankFinal, fileFinal, promotionClass);

            } catch (NumberFormatException e) {
                if (isTextNeeded) {
                    System.out.println("Ошибка: Вводить можно только числа! Попробуйте ещё раз.");
                }
            } catch (IllegalArgumentException e) {
                if (isTextNeeded) {
                    System.out.println("Ошибка: " + e.getMessage() + ". Попробуйте ещё раз.");
                }
            }
        }
        scanner.close();
    }

    private static int[] parseMove(String string){
        if (string.length() < 5) return new int[0];

        int[] arr = new int[4];

        arr[0] = Character.getNumericValue(string.charAt(1));
        arr[1] = "abcdefgh".indexOf(string.charAt(0)) + 1;

        arr[2] =  Character.getNumericValue(string.charAt(4));
        arr[3] = "abcdefgh".indexOf(string.charAt(3)) + 1;

        return arr;
    }

    public void undo() {
        if (undoStack.isEmpty()) return;
        redoStack.push(snapshot());
        restore(undoStack.pop());
        isGameOver = false;
    }

    public void redo() {
        if (redoStack.isEmpty()) return;
        undoStack.push(snapshot());
        restore(redoStack.pop());
        isGameOver = false;
    }

    public void saveToFile(String filename) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (String san : moveHistory) {
                out.println(san);
            }
        }
    }

    public void loadFromFile(String filename) throws IOException {
        this.board = Board.createStandartBoard();
        this.currentTurn = "White";
        this.isGameOver = false;
        this.fiftyMovesStalemate = 0;
        this.positionHistory.clear();
        this.moveHistory.clear();
        this.undoStack.clear();
        this.redoStack.clear();
        positionHistory.put(board.boardIntoString(currentTurn), 1);

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                for (String san : line.split("\\s+")) {
                    if (san.isEmpty()) continue;
                    Move m = board.findMoveBySAN(san, currentTurn);
                    if (m == null) {
                        throw new IllegalArgumentException("Не удалось разобрать SAN: " + san);
                    }
                    makeMove(m.rankStart, m.fileStart, m.rankFinal, m.fileFinal, m.promotion);
                }
            }
        }
    }

    private void makeMove(int r1, int f1, int r2, int f2, Class<? extends Piece> promotion) {
        Piece movingPiece = board.getPiece(r1, f1);
        boolean isPawn = movingPiece.getClass() == Pawn.class;
        boolean isCapture = !board.isBlank(r2, f2) || board.isEnPassant(r1, f1, r2, f2);

        undoStack.push(snapshot());
        redoStack.clear();

        Move mv = new Move(r1, f1, r2, f2, promotion);
        String baseSAN = board.generateSAN(mv, currentTurn);

        if (promotion != null) {
            board.move(r1, f1, r2, f2, promotion);
        } else {
            board.move(r1, f1, r2, f2);
        }

        if (isPawn || isCapture) fiftyMovesStalemate = 0;
        else fiftyMovesStalemate++;

        String opponent = currentTurn.equals("White") ? "Black" : "White";
        String suffix = "";
        if (board.isKingInCheck(opponent)) {
            if (!board.hasAnyLegalMoves(opponent)) {
                suffix = "#";
            } else {
                suffix = "+";
            }
        }
        moveHistory.add(baseSAN + suffix);

        currentTurn = opponent;

        String newPosition = board.boardIntoString(currentTurn);
        int count = positionHistory.getOrDefault(newPosition, 0) + 1;
        positionHistory.put(newPosition, count);
        if (count >= 3) {
            isGameOver = true;
        }
    }


    public void botMove(int depth) {
        Move best = findBestMove(board, currentTurn, depth);
        if (best != null) {
            makeMove(best.rankStart, best.fileStart, best.rankFinal, best.fileFinal, best.promotion);
        }
    }

    private Move findBestMove(Board b, String color, int depth) {
        List<Move> moves = b.getAllLegalMoves(color);
        if (moves.isEmpty()) return null;

        Move best = null;
        int bestScore = Integer.MIN_VALUE;
        String opponent = color.equals("White") ? "Black" : "White";

        for (Move m : moves) {
            Board copy = b.copy();
            copy.applyMove(m);
            int score = -negamax(copy, depth - 1, opponent);
            if (score > bestScore) {
                bestScore = score;
                best = m;
            }
        }
        return best;
    }

    private int negamax(Board b, int depth, String color) {
        if (depth == 0) return evaluate(b, color);

        List<Move> moves = b.getAllLegalMoves(color);
        if (moves.isEmpty()) {
            if (b.isKingInCheck(color)) return -100000;
            else return 0;
        }

        String opponent = color.equals("White") ? "Black" : "White";
        int best = Integer.MIN_VALUE;

        for (Move m : moves) {
            Board copy = b.copy();
            copy.applyMove(m);
            int score = -negamax(copy, depth - 1, opponent);
            best = Math.max(best, score);
        }
        return best;
    }

    private int evaluate(Board b, String color) {
        int score = 0;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece p = b.board[i][j];
                if (p.getClass() == BlankSquare.class) continue;
                int val = pieceValue(p);
                if (p.color.equals("White")) score += val;
                else score -= val;
            }
        }
        if (color.equals("Black")) score = -score;
        return score;
    }

    private int pieceValue(Piece p) {
        if (p.getClass() == Pawn.class) return 100;
        if (p.getClass() == Knight.class) return 320;
        if (p.getClass() == Bishop.class) return 330;
        if (p.getClass() == Rook.class) return 500;
        if (p.getClass() == Queen.class) return 900;
        if (p.getClass() == King.class) return 20000;
        return 0;
    }

    private GameState snapshot() {
        return new GameState(board, currentTurn, fiftyMovesStalemate, positionHistory, isGameOver, moveHistory);
    }

    private void restore(GameState s) {
        this.board = s.board.copy();
        this.currentTurn = s.currentTurn;
        this.fiftyMovesStalemate = s.fiftyMovesStalemate;
        this.positionHistory = new HashMap<>(s.positionHistory);
        this.isGameOver = s.isGameOver;
        this.moveHistory = new ArrayList<>(s.moveHistory);
    }
}
