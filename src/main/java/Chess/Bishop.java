package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс, представляющий слона. Слон ходит только по диагонали на любое расстояние.
 */
public class Bishop extends Piece {
    public Bishop(int rank, int file, String color) {
        if (!Objects.equals(color, "Black") && !Objects.equals(color, "White")){
            throw new IllegalArgumentException("Фигура может быть только белого или чёрного цвета(Black, White)");
        }

        super(rank, file, color);
    }

    @Override
    List<int[]> listOfAttackingSquares(){
        List<int[]> list = new ArrayList<>();

        for(int i = 1; rank + i <= 8 && file + i <= 8; i++){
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

        return list;
    }

    /**
     * Строит путь от текущей позиции фигуры до целевой клетки.
     * <p>
     * Возвращает список промежуточных клеток. Начальная и целевая
     * клетки в список не включаются. Если целевая клетка не находится на
     * линии атаки слона, возвращается пустой список.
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
                list.add(new int[]{this.rank - i , this.file + i});
            }
        }

        if (rank < this.rank && file < this.file){
            for (int i = 1; this.rank - i > rank; i++){
                list.add(new int[]{this.rank - i, this.file - i});
            }
        }

        return list;
    }
}
