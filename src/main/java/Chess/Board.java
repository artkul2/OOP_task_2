package Chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Board {
    Piece[][] board;
    List<Piece> piecesWhite = new ArrayList<>();
    List<Piece> piecesBlack = new ArrayList<>();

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

    public void move(int rankStart, int fileStart, int rankFinal, int fileFinal){
        Piece piece = getPiece(rankStart, fileStart);

        if (piece.getClass() == BlankSquare.class){
            throw new IllegalArgumentException("Нельзя ходить из пустого поля");
        }

        if (!isMovePossible(rankStart, fileStart, rankFinal, fileFinal)){
            throw new IllegalArgumentException("Невозможный ход");
        }

        Piece target = getPiece(rankFinal, fileFinal);
        if (!isBlank(target)) {
            if (target.color.equals("White")){
                piecesWhite.remove(target);
            }
            else piecesBlack.remove(target);
        }

        setBlank(rankStart, fileStart);

        setPiece(rankFinal, fileFinal, piece);

        piece.rank = rankFinal;
        piece.file = fileFinal;
    }

    boolean isMovePossible(int rankStart, int fileStart, int rankFinal, int fileFinal){
        if (rankFinal < 1 || rankFinal > 8 || fileFinal < 1 || fileFinal > 8) {
            return false;
        }
        if (getPiece(rankStart, fileStart).getClass() == BlankSquare.class) {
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

    public boolean hasAnyLegalMoves(String color) {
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
            }
        }

        return false;
    }


    Piece makeTemporaryMove(int rankStart, int fileStart, int rankFinal, int fileFinal){
        Piece movedPiece = getPiece(rankStart, fileStart);
        Piece capturedPiece = getPiece(rankFinal, fileFinal);

        setPiece(rankFinal, fileFinal, movedPiece);
        movedPiece.rank = rankFinal;
        movedPiece.file = fileFinal;

        setBlank(rankStart, fileStart);

        if (!isBlank(capturedPiece)) {
            if (capturedPiece.color.equals("White")){
                piecesWhite.remove(capturedPiece);
            } else {
                piecesBlack.remove(capturedPiece);
            }
        }

        return capturedPiece;
    }

    void undoTemporaryMove(int rankStart, int fileStart, int rankFinal, int fileFinal, Piece capturedPiece) {
        Piece movingPiece = getPiece(rankFinal, fileFinal);

        setPiece(rankStart, fileStart, movingPiece);
        movingPiece.rank = rankStart;
        movingPiece.file = fileStart;

        setPiece(rankFinal, fileFinal, capturedPiece);

        if (!isBlank(capturedPiece)) {
            if (capturedPiece.color.equals("White")){
                piecesWhite.add(capturedPiece);
            } else {
                piecesBlack.add(capturedPiece);
            }
        }
    }

    boolean isKingInCheck(String kingColor) {
        int[] kingSquare = getKingSquare(kingColor);
        List<Piece> enemyPieces;

        if (kingColor.equals("White")){
            String enemyColor = "Black";
            enemyPieces = piecesBlack;
        } else {
            String enemyColor = "White";
            enemyPieces = piecesWhite;
        }

        for (Piece enemy : enemyPieces) {
            if (isMoveGeometricallyPossible(enemy.rank, enemy.file, kingSquare[0], kingSquare[1])) {
                return true;
            }
        }
        return false;
    }


    private boolean isBlank(int rank, int file){
        if (rank < 1 || rank > 8 || file < 1 || file >8){
            throw new IllegalArgumentException("Координаты клетки должны быть между 1 и 8 включительно");
        }

        return getPiece(rank, file).getClass() == BlankSquare.class;
    }

    private boolean isBlank(int[] square){
        if (square.length != 2){
            throw new IllegalArgumentException("Количество координат клетки должно быть ровно 2");
        }

        return getPiece(square[0], square[1]).getClass() == BlankSquare.class;
    }

    private boolean isBlank(Piece piece){
        return piece.getClass() == BlankSquare.class;
    }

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

    private boolean hasKingOnBoard(String color){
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

    public void print(){
        final String RESET = "\u001B[0m";
        final String BLUE = "\u001B[34m";
        final String RED = "\u001B[31m";
        System.out.println("- 1 2 3 4 5 6 7 8 -");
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
        System.out.println("- 1 2 3 4 5 6 7 8 -");
        System.out.println();
        System.out.println();
    }
}
