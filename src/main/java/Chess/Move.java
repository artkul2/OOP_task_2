package Chess;

class Move {
    public int rankStart, fileStart, rankFinal, fileFinal;
    public Class<? extends Piece> promotion;
    public String san;

    public Move(int r1, int f1, int r2, int f2) {
        this.rankStart = r1;
        this.fileStart = f1;
        this.rankFinal = r2;
        this.fileFinal = f2;
    }

    public Move(int r1, int f1, int r2, int f2, Class<? extends Piece> promotion) {
        this(r1, f1, r2, f2);
        this.promotion = promotion;
    }

    @Override
    public String toString() {
        return san != null ? san : rankStart + "" + fileStart + rankFinal + fileFinal;
    }
}
