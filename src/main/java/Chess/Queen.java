package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс, представляющий ферзя.
 * <p>
 * Ферзь сочетает в себе возможности ладьи и слона:
 * может двигаться на любое расстояние по горизонтали,
 * вертикали и диагонали. Как и ладья со слоном, ферзь не может перепрыгивать через фигуры.
 */
public class Queen extends Piece{
    public Queen(int rank, int file, String color) {
        if (!Objects.equals(color, "Black") && !Objects.equals(color, "White")){
            throw new IllegalArgumentException("Фигура может быть только белого или чёрного цвета");
        }

        super(rank, file, color);
    }

    /**
     * Возвращает все клетки, которые ферзь может теоретически атаковать.
     * <p>
     * Включает в себя 8 направлений: 4 диагональных (как слон) и
     * 4 прямых (как ладья).
     *
     * @return Список координат в виде массивов {@code [rank, file]}.
     */
    @Override
    List<int[]> listOfAttackingSquares(){
        List<int[]> list = new ArrayList<>();

        for(int i = 1; rank + i <= 8 && file + i <= 8; i++){    // поля по диагонали
            list.add(new int[]{rank + i, file + i});
        }

        for(int i = 1; rank - i >= 1 && file + i <= 8; i++){
            list.add(new int[]{rank - i, file + i});
        }

        for(int i = 1; rank + i <= 8 && file - i >= 1; i++){
            list.add(new int[]{rank + i, file - i});
        }

        for(int i = 1; rank - i >= 1 && file - i >= 1; i++){
            list.add(new int[]{rank - i, file - i});
        }

        for(int i = 1; rank + i <= 8; i++){    // поля по горизонтали и вертикали
            list.add(new int[]{rank + i, file});
        }

        for(int i = 1; rank - i >= 1; i++){
            list.add(new int[]{rank - i, file});
        }

        for(int i = 1; file + i <= 8; i++){
            list.add(new int[]{rank, file + i});
        }

        for(int i = 1; file - i >= 1; i++){
            list.add(new int[]{rank, file - i});
        }

        return list;
    }

    /**
     * Строит путь от текущей позиции ферзя до целевой клетки.
     * <p>
     * Метод объединяет в себе логику движения ладьи и слона.
     * Возвращает список промежуточных клеток. Начальная и целевая клетки
     * в список не включаются. Если целевая клетка не лежит на линии атаки
     * ферзя, возвращается пустой список.
     *
     * @param rank Горизонталь целевой клетки.
     * @param file Вертикаль целевой клетки.
     * @return Список координат промежуточных клеток.
     */
    List<int[]> pathToSquare(int rank, int file){
        if (rank < 1 || rank > 8 || file < 1 || file > 8){
            return new ArrayList<>();
        }
        if (!isAttackingSquare(rank, file)){
            return new ArrayList<>();
        }

        List<int[]> list = new ArrayList<>();

        if (this.rank == rank){
            if (this.file > file){
                for (int i = 1; this.file - i > file; i++){
                    list.add(new int[]{this.rank, this.file - i});
                }
            }

            if (this.file < file){
                for (int i = 1; this.file + i < file; i++){
                    list.add(new int[]{this.rank, this.file + i});
                }
            }
        }

        if (this.file == file){
            if (this.rank > rank){
                for (int i = 1; this.rank - i > rank; i++){
                    list.add(new int[]{this.rank - i, this.file});
                }
            }

            if (this.rank < rank){
                for (int i = 1; this.rank + i < rank; i++){
                    list.add(new int[]{this.rank + i, this.file});
                }
            }
        }

        if (rank > this.rank && file > this.file){
            for (int i = 1; this.rank + i < rank; i++){
                list.add(new int[]{this.rank + i, this.file + i});
            }
        }

        if(rank > this.rank && file < this.file){
            for (int i = 1; this.rank + i < rank; i++){
                list.add(new int[]{this.rank + i, this.file - i});
            }
        }

        if (rank < this.rank && file > this.file){
            for (int i = 1; this.rank - i > rank; i++){
                list.add(new int[]{this.rank - i, this.file + i});
            }
        }

        if (rank < this.rank && file < this.file){
            for (int i = 1; this.rank - i > rank; i++){
                list.add(new int[]{this.rank - i, this.file - i });
            }
        }

        return list;
    }
}
