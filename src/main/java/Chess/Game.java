package Chess;

import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class Game {
    Board board;
    String currentTurn;
    boolean isGameOver;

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
        Scanner scanner = new Scanner(System.in);
        while (!isGameOver) {
            board.print();

            if (!board.hasAnyLegalMoves(currentTurn)){
                isGameOver = true;

                if(board.isKingInCheck(currentTurn)) {
                    System.out.println("Мат. Игра завершена победой " + (currentTurn.equals("White") ? "Чёрных" : "Белых"));
                }else{
                    System.out.println("Игра завершена патом");
                }

                break;
            }

            System.out.println("Ход " + (currentTurn.equals("White") ? "Белых" : "Чёрных") + ". Введите координаты (rankStart fileStart rankFinal fileFinal):");

            try {
                String line = scanner.nextLine();
                String[] move = line.split(" ");

                if (move.length != 4) {
                    System.out.println("Ошибка: Нужно ввести ровно 4 числа через пробел! Попробуйте ещё раз.");
                    continue;
                }

                int rankStart = Integer.parseInt(move[0]);
                int fileStart = Integer.parseInt(move[1]);
                int rankFinal = Integer.parseInt(move[2]);
                int fileFinal = Integer.parseInt(move[3]);

                if (!Objects.equals(board.getPiece(rankStart, fileStart).color, currentTurn)) {
                    System.out.println("Ошибка: Вы не можете ходить этой фигурой. Сейчас ход " + (currentTurn.equals("White") ? "Белых" : "Чёрных") + ".");
                    continue;
                }

                board.move(rankStart, fileStart, rankFinal, fileFinal);

                currentTurn = currentTurn.equals("White") ? "Black" : "White";

            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Вводить можно только числа! Попробуйте ещё раз.");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage() + ". Попробуйте ещё раз.");
            }
        }
        scanner.close();
    }


}
