package Chess;

import java.util.ArrayList;
import java.util.List;

/**
 * Базовый абстрактный класс для всех фигур на шахматной доске.
 * <p>
 * Хранит координаты фигуры, её цвет и состояние (сделала ли фигура ход).
 * Координаты на доске варьируются от 1 до 8 включительно.
 */
abstract class Piece{
    int rank;
    int file;
    String color;
    boolean hasMoved = false;

    Piece(int rank, int file, String color){
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты фигуры должны быть между 1 и 8 включительно");
        }

        this.rank = rank;
        this.file = file;
        this.color = color;
    }

    /**
     * Проверяет, атакует ли фигура указанную клетку (с учетом правил её движения).
     * <p>
     * <b>Внимание:</b> Метод проверяет только геометрию хода.
     * Наличие других фигур на пути (блокировку) нужно проверять отдельно.
     *
     * @param rank Горизонталь проверяемой клетки (1-8).
     * @param file Вертикаль проверяемой клетки (1-8).
     * @return {@code true}, если фигура может атаковать эту клетку.
     */
    boolean isAttackingSquare(int rank, int file){
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты поля должны быть между 1 и 8 включительно");
        }

        return contains(listOfAttackingSquares(), new int[]{rank, file});
    }

    /**
     * Возвращает список всех клеток, которые фигура теоретически может атаковать
     * из текущей позиции (без учета блокировок другими фигурами).
     *
     * @return Список координат в виде массивов {@code [rank, file]}.
     */
    List<int[]> listOfAttackingSquares(){
        return new ArrayList<>();
    }

    void move(int rank, int file){
        this.rank = rank;
        this.file = file;
    }

    /**
     * Возвращает цвет противника.
     * Например, если фигура белая, вернёт "Black", и наоборот.
     *
     * @return Строка с цветом противника.
     */
    String invertedColor(){
        if (color.equals("Black")){
            return "White";
        }
        if (color.equals("White")){
            return "Black";
        }
        return "";
    }

    static boolean contains (List<int[]> list, int[] arr){
        boolean temp = false;
        for (int[] temp_arr : list){
            temp = temp_arr[0] == arr[0] && temp_arr[1] == arr[1];
            if (temp){
                return temp;
            }
        }
        return temp;
    }
}