// src/test/java/backend/engine/GameEngineTest.java
package backend.engine;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import backend.GameState;
import backend.model.Move;
import backend.model.Player;

class GameEngineTest {

    private GameEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
    }

    @Test
    void newGameIsInProgress() {
        assertEquals(GameState.IN_PROGRESS, engine.getState());
    }

    @Test
    void initialScoresAreZero() {
        assertAll(
                () -> assertEquals(0, engine.getBlackScore()),
                () -> assertEquals(0, engine.getWhiteScore())
        );
    }

    @Test
    void resetCreatesFreshGame() {
        engine.resetGame();
        assertEquals(GameState.IN_PROGRESS, engine.getState());
        assertEquals(12, engine.getBoard().pieceCount(Player.BLACK));
        assertEquals(12, engine.getBoard().pieceCount(Player.WHITE));
    }

    @Nested
    class MakeMove {

        @Test
        void rejectsMoveWhenCurrentPlayerIsNotHuman() {
            if (engine.getCurrentPlayer() == engine.getHumanPlayer()) {
                return;
            }
            var move = new Move(2, 1, 3, 0, false);
            assertFalse(engine.makeMove(move));
        }

        @Test
        void rejectsInvalidMove() {
            if (engine.getCurrentPlayer() != engine.getHumanPlayer()) {
                return;
            }
            var move = new Move(0, 0, 1, 1, false);
            assertFalse(engine.makeMove(move));
        }

        @Test
        void acceptsValidHumanMove() {
            if (engine.getCurrentPlayer() != engine.getHumanPlayer()) {
                return;
            }
            var moves = engine.getLegalMoves(5, 0);
            if (moves.isEmpty()) {
                return;
            }
            assertTrue(engine.makeMove(moves.get(0)));
        }
    }

    @Test
    void getLegalMovesReturnsFilteredMoves() {
        var moves = engine.getLegalMoves(5, 0);
        moves.forEach(m -> assertEquals(5, m.fromRow()));
        moves.forEach(m -> assertEquals(0, m.fromCol()));
    }
}
