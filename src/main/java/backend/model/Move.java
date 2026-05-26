package backend.model;

import java.util.Objects;

public class Move {

    private final int fromRow, fromCol, toRow, toCol;
    private final boolean capture;

    public Move(int fromRow, int fromCol, int toRow, int toCol, boolean capture) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.capture = capture;
    }

    public int fromRow() {
        return fromRow;
    }

    public int fromCol() {
        return fromCol;
    }

    public int toRow() {
        return toRow;
    }

    public int toCol() {
        return toCol;
    }

    public boolean isJump() {
        return capture;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move m)) {
            return false;
        }
        return fromRow == m.fromRow
                && fromCol == m.fromCol
                && toRow == m.toRow
                && toCol == m.toCol
                && capture == m.capture;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromRow, fromCol, toRow, toCol, capture);
    }
}
