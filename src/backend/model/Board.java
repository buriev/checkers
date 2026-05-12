package backend.model;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private final Piece[][] grid;
    public static final int SIZE = 8;

    public Board() {
        grid = new Piece[SIZE][SIZE];
        initialize();
    }

    public Board(Board other) {
        grid = new Piece[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(other.grid[row], 0, grid[row], 0, SIZE);
        }
    }

    private void initialize() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    if (row < 3) {
                        grid[row][col] = Piece.BLACK_DEFAULT;
                    } else if (row > 4) {
                        grid[row][col] = Piece.WHITE_DEFAULT;
                    } else {
                        grid[row][col] = Piece.EMPTY;
                    }
                } else {
                    grid[row][col] = Piece.EMPTY;
                }
            }
        }
    }

    public Piece get(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    public void set(int row, int col, Piece piece) {
        if (isValidPosition(row, col)) {
            grid[row][col] = piece;
        }
    }

    public void executeMove(Move move) {
        Piece piece = grid[move.fromRow()][move.fromCol()];
        grid[move.toRow()][move.toCol()] = piece;
        grid[move.fromRow()][move.fromCol()] = Piece.EMPTY;

        if (move.isJump()) {
            removeCapturedPieces(move);
        }

        if (shouldPromote(move.toRow(), piece)) {
            grid[move.toRow()][move.toCol()] = piece.promote();
        }
    }

    private void removeCapturedPieces(Move move) {
        int rowStep = Integer.signum(move.toRow() - move.fromRow());
        int colStep = Integer.signum(move.toCol() - move.fromCol());

        int captureRow = move.fromRow() + rowStep;
        int captureCol = move.fromCol() + colStep;

        while (captureRow != move.toRow() || captureCol != move.toCol()) {
            if (grid[captureRow][captureCol] != Piece.EMPTY) {
                grid[captureRow][captureCol] = Piece.EMPTY;
            }
            captureRow += rowStep;
            captureCol += colStep;
        }
    }

    private boolean shouldPromote(int row, Piece piece) {
        return (piece == Piece.BLACK_DEFAULT && row == SIZE - 1)
                || (piece == Piece.WHITE_DEFAULT && row == 0);
    }

    public List<Piece> getPieces(Player player) {
        List<Piece> pieces = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col].belongsTo(player)) {
                    pieces.add(grid[row][col]);
                }
            }
        }
        return pieces;
    }

    public int pieceCount(Player player) {
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col].belongsTo(player)) {
                    count++;
                }
            }
        }
        return count;
    }

    public static boolean isValidPosition(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public List<int[]> getPiecePositions(Player player) {
        List<int[]> positions = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col].belongsTo(player)) {
                    positions.add(new int[]{row, col});
                }
            }
        }
        return positions;
    }
}
