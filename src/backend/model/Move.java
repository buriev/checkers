package backend.model;

public record Move(int fromRow, int fromCol, int toRow, int toCol) {

    public boolean isJump() {
        return Math.abs(fromRow - toRow) == 2;
    }
}
