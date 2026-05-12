package backend.engine;

import backend.model.*;

import java.util.ArrayList;
import java.util.List;

public class MoveValidator {

    private Board board;

    public MoveValidator(Board board) {
        this.board = board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public List<Move> getLegalMoves(Player player) {
        List<Move> allMoves = new ArrayList<>();
        List<Move> jumps = new ArrayList<>();

        for (int[] pos : board.getPiecePositions(player)) {
            int row = pos[0];
            int col = pos[1];
            Piece piece = board.get(row, col);
            findMoves(row, col, piece, allMoves, jumps);
        }

        return jumps.isEmpty() ? allMoves : jumps;
    }

    public boolean isMoveLegal(Player player, Move move) {
        return getLegalMoves(player).contains(move);
    }

    private void findMoves(int row, int col, Piece piece, List<Move> allMoves, List<Move> jumps) {
        if (piece.isQueen()) {
            addSlidesInDirection(row, col, piece, allMoves, jumps, -1, -1);
            addSlidesInDirection(row, col, piece, allMoves, jumps, -1, 1);
            addSlidesInDirection(row, col, piece, allMoves, jumps, 1, -1);
            addSlidesInDirection(row, col, piece, allMoves, jumps, 1, 1);
        } else {
            int direction = piece.isWhite() ? -1 : 1;
            addSlidesInDirection(row, col, piece, allMoves, jumps, direction, -1);
            addSlidesInDirection(row, col, piece, allMoves, jumps, direction, 1);
        }
    }

    private void addSlidesInDirection(int row, int col, Piece piece,
            List<Move> allMoves, List<Move> jumps,
            int rowDir, int colDir) {
        int toRow = row + rowDir;
        int toCol = col + colDir;

        if (Board.isValidPosition(toRow, toCol) && board.get(toRow, toCol) == Piece.EMPTY) {
            allMoves.add(new Move(row, col, toRow, toCol));
        }

        int jumpRow = row + 2 * rowDir;
        int jumpCol = col + 2 * colDir;

        if (Board.isValidPosition(jumpRow, jumpCol)
                && board.get(jumpRow, jumpCol) == Piece.EMPTY
                && board.get(toRow, toCol) != Piece.EMPTY
                && !board.get(toRow, toCol).belongsTo(piece.isWhite() ? Player.WHITE : Player.BLACK)) {
            Move jump = new Move(row, col, jumpRow, jumpCol);
            jumps.add(jump);
            allMoves.add(jump);
        }
    }

    public boolean hasJumpAvailable(Player player, int fromRow, int fromCol) {
        return getLegalMoves(player).stream()
                .filter(Move::isJump)
                .anyMatch(m -> m.fromRow() == fromRow && m.fromCol() == fromCol);
    }
}
