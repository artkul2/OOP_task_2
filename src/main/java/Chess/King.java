package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс, представляющий короля.
 * <p>
 * Король ходит на одну клетку в любом направлении. Это самая важная фигура в игре:
 * если королю объявлен шах и он не может от него уйти, игра заканчивается матом.
 */
public class King extends Piece{
    public King(int rank, int file, String color) {
        if (!Objects.equals(color, "Black") && !Objects.equals(color, "White")){
            throw new IllegalArgumentException("Фигура может быть только белого или чёрного цвета");
        }

        super(rank, file, color);
    }

    /**
     * Возвращает до 8 клеток вокруг короля, на которые он может теоретически шагнуть.
     * <p>
     * <b>Внимание:</b> Метод возвращает только геометрические направления.
     * Он не проверяет, атакованы ли эти клетки вражескими фигурами (то есть не приведёт ли
     * этот ход к шаху). Проверка того, не наступает ли король на атакованную клетку,
     * выполняется в {@link Board#isMovePossible} через симуляцию хода.
     * <p>
     * Рокировка (прыжок на две клетки) не входит в этот список, так как является
     * составным ходом и обрабатывается отдельно в классе {@link Board}.
     *
     * @return Список координат клеток вокруг короля.
     */
    @Override
    List<int[]> listOfAttackingSquares(){
        List<int[]> list = new ArrayList<>();

        if (rank + 1 <= 8){
            list.add(new int[]{rank + 1, file});

            if (file + 1 <= 8){
                list.add(new int[]{rank + 1, file + 1});
            }

            if (file - 1 >= 1){
                list.add(new int[]{rank + 1, file - 1});
            }
        }

        if (rank - 1 >= 1){
            list.add(new int[]{rank - 1, file});

            if (file + 1 <= 8){
                list.add(new int[]{rank - 1, file + 1});
            }

            if (file - 1 >= 1){
                list.add(new int[]{rank - 1, file - 1});
            }
        }

        if (file + 1 <= 8){
            list.add(new int[]{rank, file + 1});
        }

        if (file - 1 >= 1){
            list.add(new int[]{rank, file - 1});
        }

        return list;
    }
}
