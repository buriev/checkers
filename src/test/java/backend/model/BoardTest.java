package backend.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void initialPieceCounts() {
        assertEquals(12, board.pieceCount(Player.BLACK));
        assertEquals(12, board.pieceCount(Player.WHITE));
    }

    @Test
    void copyConstructorCreatesIndependentCopy() {
        var copy = new Board(board);
        var originalPiece = board.get(0, 1);
        copy.set(0, 1, Piece.EMPTY);

        assertEquals(originalPiece, board.get(0, 1));
        assertEquals(Piece.EMPTY, copy.get(0, 1));
    }

    @Test
    void isValidPosition() {
        assertAll(
                () -> assertTrue(Board.isValidPosition(0, 0)),
                () -> assertTrue(Board.isValidPosition(7, 7)),
                () -> assertFalse(Board.isValidPosition(-1, 0)),
                () -> assertFalse(Board.isValidPosition(0, 8))
        );
    }

    @Test
    void getReturnsNullForInvalidPosition() {
        assertNull(board.get(-1, 0));
    }

    @Test
    void setIgnoresInvalidPosition() {
        board.set(-1, 0, Piece.BLACK_DEFAULT);
        assertNull(board.get(-1, 0));
    }

    @Nested
    class ExecuteMove {

        @Test
        void simpleMove() {
            var move = new Move(5, 0, 4, 1, false);
            board.executeMove(move);

            assertEquals(Piece.EMPTY, board.get(5, 0));
            assertEquals(Piece.WHITE_DEFAULT, board.get(4, 1));
        }

        @Test
        void promotionToQueen() {
            clearBoard();
            board.set(6, 1, Piece.BLACK_DEFAULT);
            var move = new Move(6, 1, 7, 0, false);
            board.executeMove(move);

            assertEquals(Piece.BLACK_QUEEN, board.get(7, 0));
        }

        @Test
        void captureRemovesOpponentPiece() {
            clearBoard();
            board.set(5, 0, Piece.WHITE_DEFAULT);
            board.set(4, 1, Piece.BLACK_DEFAULT);
            var move = new Move(5, 0, 3, 2, true);
            board.executeMove(move);

            assertEquals(Piece.EMPTY, board.get(4, 1));
            assertEquals(Piece.WHITE_DEFAULT, board.get(3, 2));
        }
    }

    @Nested
    class GetPiecePositions {

        @Test
        void returnsAllPositionsForPlayer() {
            var positions = board.getPiecePositions(Player.WHITE);
            assertEquals(12, positions.size());
        }

        @Test
        void emptyWhenNoPieces() {
            clearBoard();
            assertTrue(board.getPiecePositions(Player.BLACK).isEmpty());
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
