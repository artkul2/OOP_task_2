package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс, представляющий ладью.
 * <p>
 * Ладья может двигаться на любое количество клеток по горизонтали или вертикали.
 * Она не может перепрыгивать через другие фигуры (за это отвечает проверка пути в классе {@link Board}).
 */
public class Rook extends Piece{
    public Rook(int rank, int file, String color) {
        if (!Objects.equals(color, "Black") && !Objects.equals(color, "White")){
            throw new IllegalArgumentException("Фигура может быть только белого или чёрного цвета");
        }

        super(rank, file, color);
    }

    /**
     * Возвращает все клетки по вертикали и горизонтали, которые ладья может
     * теоретически атаковать из текущей позиции.
     * <p>
     * Метод не учитывает препятствия (другие фигуры). Проверка того,
     * свободен ли путь, выполняется отдельно в {@link Board}.
     *
     * @return Список координат в виде массивов {@code [rank, file]}.
     */
    @Override
    List<int[]> listOfAttackingSquares(){
        List<int[]> list = new ArrayList<>();

        for(int i = 1; rank + i <= 8; i++){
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
     * Строит путь от текущей позиции ладьи до целевой клетки.
     * <p>
     * Возвращает список промежуточных клеток по горизонтали или вертикали.
     * Начальная и целевая клетки в список не включаются. Если целевая клетка
     * не находится на линии атаки ладьи, возвращается пустой список.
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

        return list;
    }
}
