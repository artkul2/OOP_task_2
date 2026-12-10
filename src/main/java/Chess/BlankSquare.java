package Chess;

/**
 * Класс, представляющий пустую клетку на доске.
 * <p>
 * Реализует паттерн проектирования <b>Null Object</b>. Вместо использования {@code null}
 * в массиве доски, мы используем этот класс. Это избавляет от необходимости
 * постоянных проверок на {@code null} при вызове методов вроде {@code getClass()}
 * или доступе к полю {@code color}.
 */
public class BlankSquare extends Piece{
    public BlankSquare(int rank, int file, String color) {
        super(rank, file, color);
    }
}
