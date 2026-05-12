package backend.model;

public enum Piece {
    BLACK_DEFAULT, BLACK_QUEEN, WHITE_DEFAULT, WHITE_QUEEN, EMPTY;

    public boolean isBlack() {
        return this == BLACK_DEFAULT || this == BLACK_QUEEN;
    }

    public boolean isWhite() {
        return this == WHITE_DEFAULT || this == WHITE_QUEEN;
    }

    public boolean isQueen() {
        return this == BLACK_QUEEN || this == WHITE_QUEEN;
    }

    public boolean belongsTo(Player player) {
        return (player == Player.BLACK && isBlack()) || (player == Player.WHITE && isWhite());
    }

    public Piece promote() {
        return switch (this) {
            case BLACK_DEFAULT ->
                BLACK_QUEEN;
            case WHITE_DEFAULT ->
                WHITE_QUEEN;
            default ->
                this;
        };
    }
}
