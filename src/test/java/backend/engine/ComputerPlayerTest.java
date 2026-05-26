// src/test/java/backend/engine/ComputerPlayerTest.java
package backend.engine;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import backend.model.Board;
import backend.model.Piece;
import backend.model.Player;

class ComputerPlayerTest {

    private Board board;
    private ComputerPlayer ai;

    @BeforeEach
    void setUp() {
        board = new Board();
        ai = new ComputerPlayer(new MoveValidator(board));
    }

    @Test
    void returnsNullWhenNoMoves() {
        clearBoard();
        board.set(7, 0, Piece.BLACK_DEFAULT);

        assertNull(ai.findBestMove(Player.BLACK));
    }

    @Test
    void returnsLegalMove() {
        var move = ai.findBestMove(Player.WHITE);
        assertNotNull(move);
        assertTrue(new MoveValidator(board).isMoveLegal(Player.WHITE, move));
    }

    private void clearBoard() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.set(r, c, Piece.EMPTY);
            }
        }
    }
}
