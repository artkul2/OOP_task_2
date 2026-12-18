package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс, представляющий шахматную доску 8x8 и управляющий всей игровой логикой.
 * <p>
 * Хранит двумерный массив фигур, а также списки белых и чёрных фигур для быстрого доступа.
 * Управляет специальными правилами: рокировкой, взятием на проходе и превращением пешки.
 */
public class Board {
    Piece[][] board;
    List<Piece> piecesWhite = new ArrayList<>();
    List<Piece> piecesBlack = new ArrayList<>();
    int enPassantPossibleFile;

    public Board(){
        this.board = new Piece[8][8];
    }

    public static Board createBlankBoard() {
        Board board = new Board();

        for (int i = 1; i <= 8; i++) {
            for (int j = 1; j <= 8; j++) {
                board.setBlank(i, j);
            }
        }

        return board;
    }

    public static Board createStandartBoard() {
        Board board = new Board();

        board.placePiece(Rook.class, 8, 1, "Black");
        board.placePiece(Knight.class, 8, 2, "Black");
        board.placePiece(Bishop.class, 8, 3, "Black");
        board.placePiece(Queen.class, 8, 4, "Black");
        board.placePiece(King.class, 8, 5, "Black");
        board.placePiece(Bishop.class, 8, 6, "Black");
        board.placePiece(Knight.class, 8, 7, "Black");
        board.placePiece(Rook.class, 8, 8, "Black");

        board.placePiece(Rook.class, 1, 1, "White");
        board.placePiece(Knight.class, 1, 2, "White");
        board.placePiece(Bishop.class, 1, 3, "White");
        board.placePiece(Queen.class, 1, 4, "White");
        board.placePiece(King.class, 1, 5, "White");
        board.placePiece(Bishop.class, 1, 6, "White");
        board.placePiece(Knight.class, 1, 7, "White");
        board.placePiece(Rook.class, 1, 8, "White");

        for (int i = 1; i <= 8; i++) {
            board.placePiece(Pawn.class, 7, i, "Black");
            board.placePiece(Pawn.class, 2, i, "White");
        }

        for (int i = 3; i <= 6; i++) {
            for (int j = 1; j <= 8; j++) {
                board.setBlank(i, j);
            }
        }

        return board;
    }

    /**
     * Выполняет ход фигурой и автоматически превращает пешку в ферзя при достижении края.
     *
     * @param rankStart Начальная горизонталь.
     * @param fileStart Начальная вертикаль.
     * @param rankFinal Конечная горизонталь.
     * @param fileFinal Конечная вертикаль.
     */
    public void move(int rankStart, int fileStart, int rankFinal, int fileFinal){
        move(rankStart, fileStart, rankFinal, fileFinal, Queen.class);
    }

    /**
     * Выполняет ход фигурой с указанием класса для превращения пешки.
     * <p>
     * Этот метод содержит полную логику обработки ходов, включая:
     * <ul>
     *   <li>Рокировку (перемещает и короля, и ладью).</li>
     *   <li>Взятие на проходе (удаляет пешку, которая только что сделала прыжок).</li>
     *   <li>Обычное взятие (удаляет фигуру из списков).</li>
     *   <li>Превращение пешки при достижении 1 или 8 горизонтали.</li>
     *   <li>Обновление флага {@code enPassantPossibleFile}.</li>
     * </ul>
     *
     * @param rankStart Начальная горизонталь.
     * @param fileStart Начальная вертикаль.
     * @param rankFinal Конечная горизонталь.
     * @param fileFinal Конечная вертикаль.
     * @param promotionPiece Класс фигуры, в которую превратится пешка (Queen, Rook, Bishop, Knight).
     * @throws IllegalArgumentException Если ход невозможен или координаты некорректны.
     */
    public void move(int rankStart, int fileStart, int rankFinal, int fileFinal, Class<? extends Piece> promotionPiece){
        Piece piece = getPiece(rankStart, fileStart);

        if (piece.getClass() == BlankSquare.class){
            throw new IllegalArgumentException("Нельзя ходить из пустого поля");
        }

        if (!isMovePossible(rankStart, fileStart, rankFinal, fileFinal)){
            throw new IllegalArgumentException("Невозможный ход");
        }

        if (isCastlingAttempt(rankStart, fileStart, rankFinal, fileFinal)) {
            boolean kingSide = fileFinal == 7;
            int rookFile = kingSide ? 8 : 1;
            int newRookFile = kingSide ? 6 : 4;

            Piece rook = getPiece(rankStart, rookFile);

            setBlank(rankStart, fileStart);
            setBlank(rankStart, rookFile);

            setPiece(rankFinal, fileFinal, piece);
            piece.rank = rankFinal;
            piece.file = fileFinal;

            setPiece(rankStart, newRookFile, rook);
            rook.rank = rankStart;
            rook.file = newRookFile;

            piece.hasMoved = true;
            rook.hasMoved = true;
            return;
        }

        Piece target = getPiece(rankFinal, fileFinal);
        if (!isBlank(target)) {
            if (target.color.equals("White")){
                piecesWhite.remove(target);
            }
            else piecesBlack.remove(target);
        }

        if (isEnPassant(rankStart, fileStart, rankFinal, fileFinal) && fileFinal == enPassantPossibleFile) {
            int capturedRank = piece.color.equals("White") ? 5 : 4;

            Piece capturedPawn = getPiece(capturedRank, fileFinal);

            if (capturedPawn.color.equals("White")) {
                piecesWhite.remove(capturedPawn);
            } else {
                piecesBlack.remove(capturedPawn);
            }

            setBlank(capturedRank, fileFinal);
        }

        if (piece.getClass() == Pawn.class && !piece.hasMoved && Math.abs(rankFinal - rankStart) == 2){
            enPassantPossibleFile = fileFinal;
        } else{
            enPassantPossibleFile = 0;
        }


        setBlank(rankStart, fileStart);
        setPiece(rankFinal, fileFinal, piece);

        piece.rank = rankFinal;
        piece.file = fileFinal;

        piece.hasMoved = true;

        if (piece.getClass() == Pawn.class && (rankFinal == 8 || rankFinal == 1)) {
            Piece promotedPiece = null;

            if (promotionPiece == Queen.class) {
                promotedPiece = new Queen(rankFinal, fileFinal, piece.color);
            } else if (promotionPiece == Rook.class) {
                promotedPiece = new Rook(rankFinal, fileFinal, piece.color);
            } else if (promotionPiece == Bishop.class) {
                promotedPiece = new Bishop(rankFinal, fileFinal, piece.color);
            } else if (promotionPiece == Knight.class) {
                promotedPiece = new Knight(rankFinal, fileFinal, piece.color);
            } else {
                throw new IllegalArgumentException("Неверная фигура для превращения");
            }

            promotedPiece.hasMoved = true;

            setPiece(rankFinal, fileFinal, promotedPiece);

            if (piece.color.equals("White")) {
                piecesWhite.remove(piece);
                piecesWhite.add(promotedPiece);
            } else {
                piecesBlack.remove(piece);
                piecesBlack.add(promotedPiece);
            }
        }
    }

    /**
     * Проверяет, является ли ход полностью легальным с точки зрения правил шахмат.
     * <p>
     * Включает проверку геометрии хода, блокировок, а также симуляцию хода для проверки
     * того, не окажется ли собственный король под шахом после этого хода.
     *
     * @return {@code true}, если ход разрешён.
     */
    boolean isMovePossible(int rankStart, int fileStart, int rankFinal, int fileFinal){
        if (rankFinal < 1 || rankFinal > 8 || fileFinal < 1 || fileFinal > 8) {
            return false;
        }
        if (getPiece(rankStart, fileStart).getClass() == BlankSquare.class) {
            return false;
        }

        if (isCastlingAttempt(rankStart, fileStart, rankFinal, fileFinal)) {
            return isCastlingPossible(rankStart, fileStart, rankFinal, fileFinal);
        }

        if (isEnPassant(rankStart, fileStart, rankFinal, fileFinal) && fileFinal != enPassantPossibleFile){
            return false;
        }

        if(!isMoveGeometricallyPossible(rankStart, fileStart, rankFinal, fileFinal)){
            return false;
        }

        Piece movingPiece = getPiece(rankStart, fileStart);

        Piece capturedPiece = makeTemporaryMove(rankStart, fileStart, rankFinal, fileFinal);
        if(isKingInCheck(movingPiece.color)){
            undoTemporaryMove(rankStart, fileStart, rankFinal, fileFinal, capturedPiece);
            return false;
        }
        undoTemporaryMove(rankStart, fileStart, rankFinal, fileFinal, capturedPiece);
        return true;
    }

    /**
     * Проверяет только геометрическую возможность хода (соответствие правилам фигуры)
     * и отсутствие препятствий.
     * <p>
     * <b>Не проверяет</b>, оставляет ли этот ход короля под шахом.
     */
    boolean isMoveGeometricallyPossible(int rankStart, int fileStart, int rankFinal, int fileFinal){
        Piece piece = getPiece(rankStart, fileStart);

        if(piece.getClass() == Pawn.class){
            Pawn pawn = (Pawn) piece;

            if(pawn.moveSquare()[0] == rankFinal && pawn.moveSquare()[1] == fileFinal && getPiece(pawn.moveSquare()[0], pawn.moveSquare()[1]).getClass() == BlankSquare.class){
                return true;
            }

            if (Objects.equals(pawn.color, "White") && pawn.rank == 2 && rankFinal == 4 && pawn.moveSquare()[1] == fileFinal && getPiece(pawn.moveSquare()[0] + 1, pawn.moveSquare()[1]).getClass() == BlankSquare.class && getPiece(pawn.moveSquare()[0], pawn.moveSquare()[1]).getClass() == BlankSquare.class){
                return true;
            }

            if (Objects.equals(pawn.color, "Black") && pawn.rank == 7 && rankFinal == 5 && pawn.moveSquare()[1] == fileFinal && getPiece(pawn.moveSquare()[0] - 1, pawn.moveSquare()[1]).getClass() == BlankSquare.class && getPiece(pawn.moveSquare()[0], pawn.moveSquare()[1]).getClass() == BlankSquare.class){
                return true;
            }

            if (pawn.isAttackingSquare(rankFinal, fileFinal) && getPiece(rankFinal, fileFinal).color.equals(pawn.invertedColor())){
                return true;
            }

            if (isEnPassant(rankStart, fileStart, rankFinal, fileFinal)){
                return true;
            }
        }

        if (piece.getClass() == Knight.class){
            if (getPiece(rankFinal, fileFinal).getClass() == BlankSquare.class || Objects.equals(getPiece(rankFinal, fileFinal).color, piece.invertedColor())){
                return piece.isAttackingSquare(rankFinal, fileFinal);
            }
        }

        if (piece.getClass() == King.class){
            if (getPiece(rankFinal, fileFinal).getClass() == BlankSquare.class || Objects.equals(getPiece(rankFinal, fileFinal).color, piece.invertedColor())){
                return piece.isAttackingSquare(rankFinal, fileFinal);
            }
        }


        if (piece.getClass() == Bishop.class){
            Bishop bishop = (Bishop) piece;

            for (int[] square: bishop.pathToSquare(rankFinal, fileFinal)){
                if (!isBlank(square)){
                    return false;
                }
            }

            if (getPiece(rankFinal, fileFinal).getClass() == BlankSquare.class || Objects.equals(getPiece(rankFinal, fileFinal).color, bishop.invertedColor())){
                return bishop.isAttackingSquare(rankFinal, fileFinal);
            }
        }

        if (piece.getClass() == Rook.class){
            Rook rook = (Rook) piece;

            for (int[] square: rook.pathToSquare(rankFinal, fileFinal)){
                if (!isBlank(square)){
                    return false;
                }
            }

            if (getPiece(rankFinal, fileFinal).getClass() == BlankSquare.class || Objects.equals(getPiece(rankFinal, fileFinal).color, rook.invertedColor())){
                return rook.isAttackingSquare(rankFinal, fileFinal);
            }
        }

        if (piece.getClass() == Queen.class){
            Queen queen = (Queen) piece;

            for (int[] square: queen.pathToSquare(rankFinal, fileFinal)){
                if (!isBlank(square)){
                    return false;
                }
            }

                if (getPiece(rankFinal, fileFinal).getClass() == BlankSquare.class || Objects.equals(getPiece(rankFinal, fileFinal).color, queen.invertedColor())){
                return queen.isAttackingSquare(rankFinal, fileFinal);
            }
        }

        return false;
    }

    /**
     * Проверяет, есть ли у указанной стороны хотя бы один легальный ход.
     * Используется для определения мата или пата.
     *
     * @param color Цвет игрока ("White" или "Black").
     * @return {@code true}, если есть хотя бы один возможный ход.
     */
    boolean hasAnyLegalMoves(String color) {
        List<Piece> myPieces = color.equals("White") ? piecesWhite : piecesBlack;

        for (Piece piece : myPieces) {
            if (piece.getClass() == Pawn.class) {
                for (int[] square : ((Pawn) piece).allMoveSquares()) {
                    if (isMovePossible(piece.rank, piece.file, square[0], square[1])) {
                        return true;
                    }
                }
            } else {
                for (int[] square : piece.listOfAttackingSquares()) {
                    if (isMovePossible(piece.rank, piece.file, square[0], square[1])) {
                        return true;
                    }
                }

                if (piece.getClass() == King.class) {
                    if (isMovePossible(piece.rank, piece.file, piece.rank, 7) || isMovePossible(piece.rank, piece.file, piece.rank, 3)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Временно перемещает фигуру на целевую клетку для проверки, не окажется ли король под шахом.
     * <p>
     * <b>Внимание:</b> Этот метод изменяет состояние доски! После проверки
     * обязательно нужно вызвать {@link #undoTemporaryMove}, чтобы откатить изменения.
     *
     * @return Фигура, которая была съедена на целевой клетке (или BlankSquare),
     *         чтобы её можно было восстановить при откате.
     */
    Piece makeTemporaryMove(int rankStart, int fileStart, int rankFinal, int fileFinal){
        Piece movedPiece = getPiece(rankStart, fileStart);
        Piece capturedPiece = getPiece(rankFinal, fileFinal);

        setPiece(rankFinal, fileFinal, movedPiece);
        movedPiece.rank = rankFinal;
        movedPiece.file = fileFinal;

        setBlank(rankStart, fileStart);

        if (isEnPassant(rankStart, fileStart, rankFinal, fileFinal)){
            if (movedPiece.color.equals("White")){
                capturedPiece = getPiece(5, fileFinal);
                setBlank(5, fileFinal);
            }else{
                capturedPiece = getPiece(4, fileFinal);
                setBlank(4, fileFinal);
            }
        }

        if (!isBlank(capturedPiece)) {
            if (capturedPiece.color.equals("White")){
                piecesWhite.remove(capturedPiece);
            } else {
                piecesBlack.remove(capturedPiece);
            }
        }

        return capturedPiece;
    }

    /**
     * Откатывает изменения, сделанные в {@link #makeTemporaryMove}.
     * Возвращает фигуру на исходное место и восстанавливает съеденную фигуру.
     */
    void undoTemporaryMove(int rankStart, int fileStart, int rankFinal, int fileFinal, Piece capturedPiece) {
        Piece movingPiece = getPiece(rankFinal, fileFinal);

        setPiece(rankStart, fileStart, movingPiece);
        movingPiece.rank = rankStart;
        movingPiece.file = fileStart;

        if (isEnPassant(rankStart, fileStart, rankFinal, fileFinal)){
            if (movingPiece.color.equals("White")){
                setPiece(5, fileFinal, capturedPiece);
            }else{
                setPiece(4, fileFinal, capturedPiece);
            }

            setBlank(rankFinal, fileFinal);
        } else {
            setPiece(rankFinal, fileFinal, capturedPiece);
        }

        if (!isBlank(capturedPiece)) {
            if (capturedPiece.color.equals("White")){
                piecesWhite.add(capturedPiece);
            } else {
                piecesBlack.add(capturedPiece);
            }
        }
    }

    /**
     * Проверяет, находится ли король указанного цвета под шахом.
     */
    boolean isKingInCheck(String kingColor) {
        int[] kingSquare = getKingSquare(kingColor);
        String enemyColor = kingColor.equals("White") ? "Black" : "White";
        return isSquareAttacked(kingSquare[0], kingSquare[1], enemyColor);
    }


    boolean isBlank(int rank, int file){
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты клетки должны быть между 1 и 8 включительно");
        }

        return getPiece(rank, file).getClass() == BlankSquare.class;
    }

    boolean isBlank(int[] square){
        if (square.length != 2){
            throw new IllegalArgumentException("Количество координат клетки должно быть ровно 2");
        }

        return getPiece(square[0], square[1]).getClass() == BlankSquare.class;
    }

    boolean isBlank(Piece piece){
        return piece.getClass() == BlankSquare.class;
    }

    /**
     * Создаёт новую фигуру указанного типа и ставит её на доску
     */
    public void placePiece(Class<? extends Piece> piece, int rank, int file, String color){
        if (piece == Piece.class){
            throw new IllegalArgumentException("Невозможно создать фигуру типа Piece");
        }

        if (piece == Pawn.class){
            board[rank - 1][file - 1] = new Pawn(rank, file, color);
        }

        if (piece == Knight.class){
            board[rank - 1][file - 1] = new Knight(rank, file, color);
        }

        if (piece == Bishop.class){
            board[rank - 1][file - 1] = new Bishop(rank, file, color);
        }

        if (piece == Rook.class){
            board[rank - 1][file - 1] = new Rook(rank, file, color);
        }

        if (piece == Queen.class){
            board[rank - 1][file - 1] = new Queen(rank, file, color);
        }

        if (piece == King.class){
            if (hasKingOnBoard(color)){
                throw new IllegalArgumentException("Король такого цвета уже есть на доске");
            }
            board[rank - 1][file - 1] = new King(rank, file, color);
        }

        if (Objects.equals(color, "White")){
            piecesWhite.add(getPiece(rank, file));
        }

        if (Objects.equals(color, "Black")){
            piecesBlack.add(getPiece(rank, file));
        }
    }

    boolean isSquareAttacked(int rank, int file, String byColor) {
        List<Piece> enemies = byColor.equals("White") ? piecesWhite : piecesBlack;

        for (Piece p : enemies) {
            if (p.getClass() == Pawn.class || p.getClass() == Knight.class || p.getClass() == King.class) {
                if (p.isAttackingSquare(rank, file)) {
                    return true;
                }
            }

            if (p.getClass() == Bishop.class) {
                Bishop b = (Bishop) p;
                if (b.isAttackingSquare(rank, file) && pathIsClear(b.pathToSquare(rank, file))) {
                    return true;
                }
            }

            if (p.getClass() == Rook.class) {
                Rook r = (Rook) p;
                if (r.isAttackingSquare(rank, file) && pathIsClear(r.pathToSquare(rank, file))) {
                    return true;
                }
            }

            if (p.getClass() == Queen.class) {
                Queen q = (Queen) p;
                if (q.isAttackingSquare(rank, file) && pathIsClear(q.pathToSquare(rank, file))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean pathIsClear(List<int[]> path) {
        for (int[] square : path) {
            if (!isBlank(square)) {
                return false;
            }
        }
        return true;
    }

    private boolean isCastlingAttempt(int rankStart, int fileStart, int rankFinal, int fileFinal) {
        Piece piece = getPiece(rankStart, fileStart);
        return piece.getClass() == King.class && rankStart == rankFinal && Math.abs(fileFinal - fileStart) == 2;
    }

    boolean isEnPassant(int rankStart, int fileStart, int rankFinal, int fileFinal){
        Piece piece = getPiece(rankStart, fileStart);
        if (piece.getClass() == Pawn.class && piece.isAttackingSquare(rankFinal, fileFinal) && isBlank(rankFinal, fileFinal)){
            return piece.color.equals("White") ? rankFinal == 6 : rankFinal == 3;
        }
        return false;
    }

    private boolean isCastlingPossible(int rankStart, int fileStart, int rankFinal, int fileFinal) {
        Piece king = getPiece(rankStart, fileStart);

        if (king.getClass() != King.class || king.hasMoved) {
            return false;
        }

        if (!((king.color.equals("White") && rankStart == 1 && fileStart == 5) || (king.color.equals("Black") && rankStart == 8 && fileStart == 5))) {
            return false;
        }

        boolean kingSide = fileFinal == 7;
        boolean queenSide = fileFinal == 3;

        if (!kingSide && !queenSide) {
            return false;
        }

        int rookFile = kingSide ? 8 : 1;
        Piece rook = getPiece(rankStart, rookFile);

        if (rook.getClass() != Rook.class || !rook.color.equals(king.color) || rook.hasMoved) {
            return false;
        }

        int from = Math.min(fileStart, rookFile) + 1;
        int to = Math.max(fileStart, rookFile) - 1;

        for (int f = from; f <= to; f++) {
            if (!isBlank(rankStart, f)) {
                return false;
            }
        }

        String enemyColor = king.color.equals("White") ? "Black" : "White";

        if (isSquareAttacked(rankStart, fileStart, enemyColor)) {
            return false;
        }

        int step = kingSide ? 1 : -1;
        for (int f = fileStart + step; ; f += step) {
            if (isSquareAttacked(rankStart, f, enemyColor)) {
                return false;
            }
            if (f == fileFinal) {
                break;
            }
        }

        return true;
    }

    private int[] getKingSquare(String color){
        if (color.equals("White")){
            for (Piece piece : piecesWhite){
                if (piece.getClass() == King.class){
                    return new int[]{piece.rank, piece.file};
                }
            }
        }

        if (color.equals("Black")){
            for (Piece piece : piecesBlack){
                if (piece.getClass() == King.class){
                    return new int[]{piece.rank, piece.file};
                }
            }
        }

        throw new IllegalArgumentException("Король не найден на доске");
    }

    boolean hasKingOnBoard(String color){
        if (!Objects.equals(color, "Black") && !Objects.equals(color, "White")){
            throw new IllegalArgumentException("Фигура может быть только белого или чёрного цвета");
        }

        if (color.equals("White")){
            for (Piece piece : piecesWhite){
                if (piece.getClass() == King.class){
                    return true;
                }
            }
        }

        if (color.equals("Black")){
            for (Piece piece : piecesBlack){
                if (piece.getClass() == King.class){
                    return true;
                }
            }
        }

        return false;
    }

    public Piece getPiece(int rank, int file) {
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты клетки должны быть между 1 и 8 включительно");
        }

        return board[rank - 1][file - 1];
    }

    /**
     * Ставит указанную фигуру на новое место
     * <p>
     * <b>Внимание:</b> Этот метод не убирает фигуру с её прошлого места,
     * а также не меняет данные о своём расположении у самой фигуры
     */
    void setPiece(int rank, int file, Piece piece) {
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты клетки должны быть между 1 и 8 включительно");
        }

        board[rank - 1][file - 1] = piece;
    }

    void setBlank(int rank, int file){
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты клетки должны быть между 1 и 8 включительно");
        }

        board[rank - 1][file - 1] = new BlankSquare(rank, file, "");
    }

    /**
     * Преобразует текущее состояние доски в строку (упрощённый аналог FEN).
     * Включает расположение фигур, доступные рокировки и файл для взятия на проходе.
     *
     * @param currentTurn Чей сейчас ход (добавляется в начало строки).
     * @return Строковое представление доски.
     */
    String boardIntoString(String currentTurn){
        StringBuilder sb = new StringBuilder();

        sb.append(currentTurn);

        for (int i = 1; i <= 8; i++){
            for (int j = 1; j <= 8; j++){
                if(getPiece(i, j).getClass() == BlankSquare.class){
                    sb.append("-");
                }

                if(getPiece(i, j).getClass() == King.class) {
                    sb.append("K");
                }

                if(getPiece(i, j).getClass() == Queen.class){
                    sb.append("Q");
                }

                if(getPiece(i, j).getClass() == Rook.class){
                    sb.append("r");
                }

                if(getPiece(i, j).getClass() == Knight.class){
                    sb.append("k");
                }

                if(getPiece(i, j).getClass() == Bishop.class){
                    sb.append("b");
                }

                if(getPiece(i, j).getClass() == Pawn.class){
                    sb.append("p");
                }

                if(getPiece(i, j).color.equals("White")){
                    sb.append("w");
                }

                if(getPiece(i, j).color.equals("Black")){
                    sb.append("b");
                }
            }
        }

        boolean castlingAdded = false;

        Piece wKing = getPiece(1, 5);
        if (wKing.getClass() == King.class && !wKing.hasMoved) {
            Piece wRookK = getPiece(1, 8);
            Piece wRookQ = getPiece(1, 1);

            if (wRookK.getClass() == Rook.class && !wRookK.hasMoved) {
                sb.append("kw"); castlingAdded = true;
            }
            if (wRookQ.getClass() == Rook.class && !wRookQ.hasMoved) {
                sb.append("qw"); castlingAdded = true;
            }
        }

        Piece bKing = getPiece(8, 5);

        if (bKing.getClass() == King.class && !bKing.hasMoved) {
            Piece bRookK = getPiece(8, 8);
            Piece bRookQ = getPiece(8, 1);

            if (bRookK.getClass() == Rook.class && !bRookK.hasMoved) {
                sb.append("kb"); castlingAdded = true;
            }
            if (bRookQ.getClass() == Rook.class && !bRookQ.hasMoved) {
                sb.append("qb"); castlingAdded = true;
            }
        }

        if (!castlingAdded){
            sb.append("-");
        }

        sb.append(" ");

        sb.append(enPassantPossibleFile == 0 ? "-" : enPassantPossibleFile);

        return sb.toString();
    }

    public void applyMove(Move move) {
        if (move.promotion != null) {
            move(move.rankStart, move.fileStart, move.rankFinal, move.fileFinal, move.promotion);
        } else {
            move(move.rankStart, move.fileStart, move.rankFinal, move.fileFinal);
        }
    }

    public List<Move> getAllLegalMoves(String color) {
        List<Move> moves = new ArrayList<>();
        List<Piece> myPieces = color.equals("White") ? piecesWhite : piecesBlack;
        for (Piece p : myPieces) {
            if (p.getClass() == Pawn.class) {
                Pawn pawn = (Pawn) p;
                for (int[] sq : pawn.allMoveSquares()) {
                    if (isMovePossible(p.rank, p.file, sq[0], sq[1])) {
                        if (sq[0] == 8 || sq[0] == 1) {
                            moves.add(new Move(p.rank, p.file, sq[0], sq[1], Queen.class));
                            moves.add(new Move(p.rank, p.file, sq[0], sq[1], Rook.class));
                            moves.add(new Move(p.rank, p.file, sq[0], sq[1], Bishop.class));
                            moves.add(new Move(p.rank, p.file, sq[0], sq[1], Knight.class));
                        } else {
                            moves.add(new Move(p.rank, p.file, sq[0], sq[1]));
                        }
                    }
                }
            } else {
                for (int[] sq : p.listOfAttackingSquares()) {
                    if (isMovePossible(p.rank, p.file, sq[0], sq[1])) {
                        moves.add(new Move(p.rank, p.file, sq[0], sq[1]));
                    }
                }
                if (p.getClass() == King.class) {
                    int rank = p.rank;
                    if (isMovePossible(rank, p.file, rank, 7)) {
                        moves.add(new Move(rank, p.file, rank, 7));
                    }
                    if (isMovePossible(rank, p.file, rank, 3)) {
                        moves.add(new Move(rank, p.file, rank, 3));
                    }
                }
            }
        }
        return moves;
    }

    String generateSAN(Move move, String color) {
        Piece piece = getPiece(move.rankStart, move.fileStart);
        if (piece.getClass() == King.class && Math.abs(move.fileFinal - move.fileStart) == 2) {
            return move.fileFinal == 7 ? "O-O" : "O-O-O";
        }

        String pieceLetter = "";
        if (piece.getClass() == Knight.class) pieceLetter = "N";
        else if (piece.getClass() == Bishop.class) pieceLetter = "B";
        else if (piece.getClass() == Rook.class) pieceLetter = "R";
        else if (piece.getClass() == Queen.class) pieceLetter = "Q";
        else if (piece.getClass() == King.class) pieceLetter = "K";

        boolean capture = !isBlank(move.rankFinal, move.fileFinal)
                || isEnPassant(move.rankStart, move.fileStart, move.rankFinal, move.fileFinal);

        String disambig = "";
        if (piece.getClass() != Pawn.class && piece.getClass() != King.class) {
            List<Piece> others = new ArrayList<>();
            List<Piece> sameColor = color.equals("White") ? piecesWhite : piecesBlack;
            for (Piece p : sameColor) {
                if (p != piece && p.getClass() == piece.getClass()) {
                    if (isMovePossible(p.rank, p.file, move.rankFinal, move.fileFinal)) {
                        others.add(p);
                    }
                }
            }
            if (!others.isEmpty()) {
                boolean fileUnique = true, rankUnique = true;
                for (Piece p : others) {
                    if (p.file == piece.file) fileUnique = false;
                    if (p.rank == piece.rank) rankUnique = false;
                }
                if (fileUnique) disambig = "" + (char) ('a' + piece.file - 1);
                else if (rankUnique) disambig = "" + piece.rank;
                else disambig = "" + (char) ('a' + piece.file - 1) + piece.rank;
            }
        }

        String target = "" + (char) ('a' + move.fileFinal - 1) + move.rankFinal;
        StringBuilder sb = new StringBuilder();

        if (piece.getClass() == Pawn.class) {
            if (capture) {
                sb.append((char) ('a' + move.fileStart - 1)).append("x");
            }
            sb.append(target);
            if (move.promotion != null) {
                sb.append("=");
                if (move.promotion == Queen.class) sb.append("Q");
                else if (move.promotion == Rook.class) sb.append("R");
                else if (move.promotion == Bishop.class) sb.append("B");
                else if (move.promotion == Knight.class) sb.append("N");
            }
        } else {
            sb.append(pieceLetter).append(disambig);
            if (capture) sb.append("x");
            sb.append(target);
        }
        return sb.toString();
    }

    public String getFullSAN(Move move, String color) {
        String base = generateSAN(move, color);
        Board copy = this.copy();
        if (move.promotion != null) {
            copy.move(move.rankStart, move.fileStart, move.rankFinal, move.fileFinal, move.promotion);
        } else {
            copy.move(move.rankStart, move.fileStart, move.rankFinal, move.fileFinal);
        }
        String opponent = color.equals("White") ? "Black" : "White";
        if (copy.isKingInCheck(opponent)) {
            if (!copy.hasAnyLegalMoves(opponent)) {
                base += "#";
            } else {
                base += "+";
            }
        }
        return base;
    }

    Move findMoveBySAN(String san, String color) {
        List<Move> moves = getAllLegalMoves(color);
        for (Move m : moves) {
            if (getFullSAN(m, color).equals(san)) {
                return m;
            }
        }
        return null;
    }

    public Board copy() {
        Board b = new Board();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                b.board[i][j] = copyPiece(this.board[i][j]);
            }
        }
        b.piecesWhite = new ArrayList<>();
        b.piecesBlack = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece p = b.board[i][j];
                if (p.getClass() != BlankSquare.class) {
                    if (p.color.equals("White")) b.piecesWhite.add(p);
                    else b.piecesBlack.add(p);
                }
            }
        }
        b.enPassantPossibleFile = this.enPassantPossibleFile;
        return b;
    }

    private Piece copyPiece(Piece p) {
        if (p.getClass() == Pawn.class) {
            Pawn np = new Pawn(p.rank, p.file, p.color);
            np.hasMoved = p.hasMoved;
            return np;
        }
        if (p.getClass() == Knight.class) {
            Knight np = new Knight(p.rank, p.file, p.color);
            np.hasMoved = p.hasMoved;
            return np;
        }
        if (p.getClass() == Bishop.class) {
            Bishop np = new Bishop(p.rank, p.file, p.color);
            np.hasMoved = p.hasMoved;
            return np;
        }
        if (p.getClass() == Rook.class) {
            Rook np = new Rook(p.rank, p.file, p.color);
            np.hasMoved = p.hasMoved;
            return np;
        }
        if (p.getClass() == Queen.class) {
            Queen np = new Queen(p.rank, p.file, p.color);
            np.hasMoved = p.hasMoved;
            return np;
        }
        if (p.getClass() == King.class) {
            King np = new King(p.rank, p.file, p.color);
            np.hasMoved = p.hasMoved;
            return np;
        }
        if (p.getClass() == BlankSquare.class) {
            return new BlankSquare(p.rank, p.file, p.color);
        }
        throw new IllegalArgumentException("Unknown piece type");
    }

    public void print(){
        final String RESET = "\u001B[0m";
        final String BLUE = "\u001B[34m";
        final String RED = "\u001B[31m";
        System.out.println("- a b c d e f g h -");
        for (int i = 0; i < 8; i++){
            System.out.print(i + 1);
            System.out.print(" ");
            for(int j = 0; j < 8; j++){
                if(board[i][j].getClass() == BlankSquare.class){
                    System.out.print("-");
                }

                if(board[i][j].color.equals("White")){
                    System.out.print(BLUE);
                }

                if(board[i][j].color.equals("Black")){
                    System.out.print(RED);
                }

                if(board[i][j].getClass() == Pawn.class){
                    System.out.print("p");
                }

                if(board[i][j].getClass() == Bishop.class){
                    System.out.print("b");
                }

                if(board[i][j].getClass() == Knight.class){
                    System.out.print("k");
                }

                if(board[i][j].getClass() == Rook.class){
                    System.out.print("r");
                }

                if(board[i][j].getClass() == Queen.class){
                    System.out.print("Q");
                }

                if(board[i][j].getClass() == King.class){
                    System.out.print("K");
                }
                System.out.print(" ");
                System.out.print(RESET);
            }
            System.out.print(" ");
            System.out.print(i + 1);
            System.out.println();
        }
        System.out.println("- a b c d e f g h -");
        System.out.println();
        System.out.println();
    }
}
