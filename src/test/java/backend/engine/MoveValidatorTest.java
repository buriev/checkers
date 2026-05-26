package backend.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import backend.model.Board;
import backend.model.Move;
import backend.model.Piece;
import backend.model.Player;

class MoveValidatorTest {

    private Board board;
    private MoveValidator validator;

    @BeforeEach
    void setUp() {
        board = new Board();
        validator = new MoveValidator(board);
    }

    @Nested
    class GetLegalMoves {

        @Test
        void whiteHasForwardMovesOnly() {
            var moves = validator.getLegalMoves(Player.WHITE);
            assertFalse(moves.isEmpty());
            moves.forEach(m -> assertTrue(m.toRow() < m.fromRow()));
        }

        @Test
        void blackHasForwardMovesOnly() {
            var moves = validator.getLegalMoves(Player.BLACK);
            assertFalse(moves.isEmpty());
            moves.forEach(m -> assertTrue(m.toRow() > m.fromRow()));
        }

        @Test
        void queenMovesAllDirections() {
            clearBoard();
            board.set(3, 2, Piece.WHITE_QUEEN);
            board.set(4, 1, Piece.BLACK_DEFAULT);
            board.set(4, 3, Piece.BLACK_DEFAULT);
            board.set(2, 1, Piece.BLACK_DEFAULT);
            board.set(2, 3, Piece.BLACK_DEFAULT);

            var moves = validator.getLegalMoves(Player.WHITE).stream()
                    .filter(m -> m.fromRow() == 3 && m.fromCol() == 2)
                    .toList();

            assertTrue(moves.stream().anyMatch(m -> m.toRow() > 3));
            assertTrue(moves.stream().anyMatch(m -> m.toRow() < 3));
        }

        @Test
        void mustCaptureWhenPossible() {
            clearBoard();
            board.set(2, 1, Piece.WHITE_DEFAULT);
            board.set(3, 2, Piece.BLACK_DEFAULT);

            var moves = validator.getLegalMoves(Player.BLACK);
            moves.forEach(m -> assertTrue(m.isJump()));
        }
    }

    @Nested
    class GetContinuationMoves {

        @Test
        void returnsEmptyForEmptySquare() {
            assertTrue(validator.getContinuationMoves(Player.WHITE, 3, 3).isEmpty());
        }

        @Test
        void returnsMovesForPieceWithFurtherCaptures() {
            clearBoard();
            board.set(2, 1, Piece.WHITE_DEFAULT);
            board.set(3, 2, Piece.BLACK_DEFAULT);
            board.set(3, 4, Piece.BLACK_DEFAULT);

            var capture = validator.getLegalMoves(Player.WHITE).get(0);
            board.executeMove(capture);
            var continuations = validator.getContinuationMoves(Player.WHITE, capture.toRow(), capture.toCol());

            assertFalse(continuations.isEmpty());
            continuations.forEach(m -> assertTrue(m.isJump()));
        }
    }

    @Nested
    class IsMoveLegal {

        @Test
        void rejectsBackwardMoveForRegularPiece() {
            var backward = new Move(5, 0, 6, 1, false);
            assertFalse(validator.isMoveLegal(Player.WHITE, backward));
        }

        @Test
        void acceptsForwardMove() {
            var forward = new Move(5, 0, 4, 1, false);
            assertTrue(validator.isMoveLegal(Player.WHITE, forward));
        }
    }

    private void clearBoard() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.set(r, c, Piece.EMPTY);
            }
        }
    }
}
