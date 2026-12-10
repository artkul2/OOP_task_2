package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс, представляющий пешку.
 * <p>
 * Пешка уникальна тем, что её обычный ход и ход со взятием различаются.
 * Она ходит строго вперёд, но бьёт по диагонали.
 */
public class Pawn extends Piece {
    public Pawn(int rank, int file, String color) {
        if (rank == 1 || rank == 8){
            throw new IllegalArgumentException("Пешка не может стоять на краевых горизонталях");
        }

        if (!Objects.equals(color, "Black") && !Objects.equals(color, "White")){
            throw new IllegalArgumentException("Фигура может быть только белого или чёрного цвета");
        }

        super(rank, file, color);
    }

    /**
     * Возвращает две диагональные клетки, которые бьёт пешка.
     * <p>
     * Направление зависит от цвета: белые бьют вверх, чёрные — вниз.
     */
    @Override
    List<int[]> listOfAttackingSquares(){
        List<int[]> list = new ArrayList<>();

        if (Objects.equals(this.color, "Black")){
            list.add(new int[]{this.rank - 1, this.file + 1});
            list.add(new int[]{this.rank - 1, this.file - 1});
        }else {
            list.add(new int[]{this.rank + 1, this.file + 1});
            list.add(new int[]{this.rank + 1, this.file - 1});
        }

        return list;
    }

    /**
     * Возвращает координаты клетки, на которую пешка может сделать обычный ход вперёд.
     *
     * @return Массив {@code [rank, file]} впереди стоящей клетки.
     */
    int[] moveSquare(){
        if (Objects.equals(this.color, "Black")){
            return new int[]{rank - 1, file};
        }else{
            return new int[]{rank + 1, file};
        }
    }

    /**
     * Возвращает список всех возможных ходов пешки (включая диагональные и прыжок на 2 клетки).
     * Используется для перебора возможных ходов, например, при проверке на мат.
     */
    List<int[]> allMoveSquares(){
        List<int[]> list = new ArrayList<>();

        list.addAll(listOfAttackingSquares());
        list.add(moveSquare());

        if (Objects.equals(this.color, "Black")){
            list.add(new int[]{rank - 2, file});
        }else{
            list.add(new int[]{rank + 2, file});
        }

        return list;
    }
}
