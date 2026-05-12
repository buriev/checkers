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
        List<MoveSequence> allSequences = new ArrayList<>();

        for (int[] pos : board.getPiecePositions(player)) {
            int row = pos[0];
            int col = pos[1];
            Piece piece = board.get(row, col);
            List<MoveSequence> sequences = findCaptureSequences(row, col, piece, player, new Board(board));
            allSequences.addAll(sequences);
        }

        if (!allSequences.isEmpty()) {
            int maxCaptures = allSequences.stream()
                    .mapToInt(seq -> seq.capturedCount)
                    .max()
                    .orElse(0);
            return allSequences.stream()
                    .filter(seq -> seq.capturedCount == maxCaptures)
                    .map(seq -> seq.moves.get(0))
                    .distinct()
                    .toList();
        }

        List<Move> simpleMoves = new ArrayList<>();
        for (int[] pos : board.getPiecePositions(player)) {
            int row = pos[0];
            int col = pos[1];
            Piece piece = board.get(row, col);
            findSimpleMoves(row, col, piece, simpleMoves);
        }

        return simpleMoves;
    }

    public boolean isMoveLegal(Player player, Move move) {
        return getLegalMoves(player).contains(move);
    }

    public List<Move> getContinuationMoves(Player player, int fromRow, int fromCol) {
        Piece piece = board.get(fromRow, fromCol);
        if (piece == null || piece == Piece.EMPTY) {
            return new ArrayList<>();
        }
        Board virtualBoard = new Board(board);
        List<MoveSequence> sequences = findCaptureSequencesFromPosition(fromRow, fromCol, piece, player, virtualBoard);
        if (sequences.isEmpty()) {
            return new ArrayList<>();
        }
        int maxCaptures = sequences.stream()
                .mapToInt(seq -> seq.capturedCount)
                .max()
                .orElse(0);
        return sequences.stream()
                .filter(seq -> seq.capturedCount == maxCaptures)
                .map(seq -> seq.moves.get(0))
                .distinct()
                .toList();
    }

    private List<MoveSequence> findCaptureSequences(int row, int col, Piece piece,
            Player player, Board virtualBoard) {
        return findCaptureSequencesFromPosition(row, col, piece, player, virtualBoard);
    }

    private List<MoveSequence> findCaptureSequencesFromPosition(int row, int col, Piece piece,
            Player player, Board virtualBoard) {
        List<MoveSequence> allSequences = new ArrayList<>();

        if (piece.isQueen()) {
            int[] dirs = {-1, 1};
            for (int rowDir : dirs) {
                for (int colDir : dirs) {
                    List<MoveSequence> sequences = findKingCaptureInDirection(
                            row, col, piece, rowDir, colDir, player, virtualBoard);
                    allSequences.addAll(sequences);
                }
            }
        } else {
            for (int rowDir = -1; rowDir <= 1; rowDir += 2) {
                for (int colDir = -1; colDir <= 1; colDir += 2) {
                    List<MoveSequence> sequences = findManCapture(
                            row, col, piece, rowDir, colDir, player, virtualBoard);
                    allSequences.addAll(sequences);
                }
            }
        }

        return allSequences;
    }

    private List<MoveSequence> findManCapture(int row, int col, Piece piece, int rowDir, int colDir,
            Player player, Board virtualBoard) {
        List<MoveSequence> sequences = new ArrayList<>();

        int midRow = row + rowDir;
        int midCol = col + colDir;
        int toRow = row + 2 * rowDir;
        int toCol = col + 2 * colDir;

        if (!Board.isValidPosition(midRow, midCol) || !Board.isValidPosition(toRow, toCol)) {
            return sequences;
        }

        Piece midPiece = virtualBoard.get(midRow, midCol);

        if (midPiece != Piece.EMPTY
                && !midPiece.belongsTo(player)
                && virtualBoard.get(toRow, toCol) == Piece.EMPTY) {

            Move jump = new Move(row, col, toRow, toCol, true);
            Board nextBoard = new Board(virtualBoard);
            nextBoard.set(row, col, Piece.EMPTY);
            nextBoard.set(toRow, toCol, piece);
            nextBoard.set(midRow, midCol, Piece.EMPTY);

            List<MoveSequence> continuations = findCaptureSequencesFromPosition(
                    toRow, toCol, piece, player, nextBoard);

            if (continuations.isEmpty()) {
                MoveSequence seq = new MoveSequence();
                seq.moves.add(jump);
                seq.capturedCount = 1;
                sequences.add(seq);
            } else {
                for (MoveSequence continuation : continuations) {
                    MoveSequence seq = new MoveSequence();
                    seq.moves.add(jump);
                    seq.moves.addAll(continuation.moves);
                    seq.capturedCount = 1 + continuation.capturedCount;
                    sequences.add(seq);
                }
            }
        }

        return sequences;
    }

    private List<MoveSequence> findKingCaptureInDirection(int row, int col, Piece piece,
            int rowDir, int colDir,
            Player player, Board virtualBoard) {
        List<MoveSequence> sequences = new ArrayList<>();

        int midRow = row + rowDir;
        int midCol = col + colDir;
        boolean foundEnemy = false;
        int enemyRow = -1, enemyCol = -1;

        while (Board.isValidPosition(midRow, midCol)) {
            Piece midPiece = virtualBoard.get(midRow, midCol);

            if (!foundEnemy) {
                if (midPiece != Piece.EMPTY) {
                    if (!midPiece.belongsTo(player)) {
                        foundEnemy = true;
                        enemyRow = midRow;
                        enemyCol = midCol;
                    } else {
                        break;
                    }
                }
            } else {
                if (midPiece == Piece.EMPTY) {
                    Move jump = new Move(row, col, midRow, midCol, true);
                    Board nextBoard = new Board(virtualBoard);
                    nextBoard.set(row, col, Piece.EMPTY);
                    nextBoard.set(midRow, midCol, piece);
                    nextBoard.set(enemyRow, enemyCol, Piece.EMPTY);

                    List<MoveSequence> continuations = findCaptureSequencesFromPosition(
                            midRow, midCol, piece, player, nextBoard);

                    if (continuations.isEmpty()) {
                        MoveSequence seq = new MoveSequence();
                        seq.moves.add(jump);
                        seq.capturedCount = 1;
                        sequences.add(seq);
                    } else {
                        for (MoveSequence continuation : continuations) {
                            MoveSequence seq = new MoveSequence();
                            seq.moves.add(jump);
                            seq.moves.addAll(continuation.moves);
                            seq.capturedCount = 1 + continuation.capturedCount;
                            sequences.add(seq);
                        }
                    }
                } else {
                    break;
                }
            }

            midRow += rowDir;
            midCol += colDir;
        }

        return sequences;
    }

    private void findSimpleMoves(int row, int col, Piece piece, List<Move> moves) {
        if (piece.isQueen()) {
            int[] dirs = {-1, 1};
            for (int rowDir : dirs) {
                for (int colDir : dirs) {
                    addKingSlidesInDirection(row, col, moves, rowDir, colDir);
                }
            }
        } else {
            int direction = piece.isWhite() ? -1 : 1;
            addSimpleSlideInDirection(row, col, moves, direction, -1);
            addSimpleSlideInDirection(row, col, moves, direction, 1);
        }
    }

    private void addSimpleSlideInDirection(int row, int col, List<Move> moves, int rowDir, int colDir) {
        int toRow = row + rowDir;
        int toCol = col + colDir;
        if (Board.isValidPosition(toRow, toCol) && board.get(toRow, toCol) == Piece.EMPTY) {
            moves.add(new Move(row, col, toRow, toCol, false));
        }
    }

    private void addKingSlidesInDirection(int row, int col, List<Move> moves, int rowDir, int colDir) {
        int toRow = row + rowDir;
        int toCol = col + colDir;
        while (Board.isValidPosition(toRow, toCol) && board.get(toRow, toCol) == Piece.EMPTY) {
            moves.add(new Move(row, col, toRow, toCol, false));
            toRow += rowDir;
            toCol += colDir;
        }
    }

    private static class MoveSequence {

        List<Move> moves = new ArrayList<>();
        int capturedCount = 0;
    }
}
