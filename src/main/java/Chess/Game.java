package Chess;

import java.awt.List;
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
                System.out.println("Ход " + (currentTurn.equals("White") ? "Белых" : "Чёрных") + ". Введите координаты (Пример: a1 b2):");
            }

            try {
                String line = scanner.nextLine();
                int[] move = parseMove(line);

                if (move.length != 4) {
                    if (isTextNeeded) {
                        System.out.println("Ошибка: Ход введён неправильно! Попробуйте ещё раз.");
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

                if (isPromotion) {
                    if (isTextNeeded) {
                        System.out.println("Превращение пешки! Выберите фигуру (Q - ферзь, R - ладья, B - слон, N - конь):");
                    }
                    String choice = scanner.nextLine().trim().toUpperCase();
                    Class<? extends Piece> promotionClass = Queen.class;

                    if (choice.equals("R")) promotionClass = Rook.class;
                    else if (choice.equals("B")) promotionClass = Bishop.class;
                    else if (choice.equals("N")) promotionClass = Knight.class;
                    else if (!choice.equals("Q")) {
                        if (isTextNeeded) {
                            System.out.println("Неверный выбор. Пешка превращена в ферзя по умолчанию.");
                        }
                    }

                    board.move(rankStart, fileStart, rankFinal, fileFinal, promotionClass);
                    fiftyMovesStalemate = 0;
                } else {
                    if (!board.isBlank(rankFinal, fileFinal) || movingPiece.getClass() == Pawn.class){
                        fiftyMovesStalemate = 0;
                    }
                    board.move(rankStart, fileStart, rankFinal, fileFinal);
                }

                fiftyMovesStalemate += 1;

                currentTurn = currentTurn.equals("White") ? "Black" : "White";

                String newPosition = board.boardIntoString(currentTurn);
                int count = positionHistory.getOrDefault(newPosition, 0) + 1;
                positionHistory.put(newPosition, count);

                if (count >= 3) {
                    isGameOver = true;

                    if (isTextNeeded) {
                        System.out.println("Игра завершена вничью из-за троекратного повторения позиции.");
                    }
                    break;
                }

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
}
