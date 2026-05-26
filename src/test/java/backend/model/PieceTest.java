package backend.model;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PieceTest {

    @Test
    void emptyDoesNotBelongToAnyPlayer() {
        assertAll(
                () -> assertFalse(Piece.EMPTY.belongsTo(Player.BLACK)),
                () -> assertFalse(Piece.EMPTY.belongsTo(Player.WHITE))
        );
    }

    @ParameterizedTest
    @MethodSource("belongsToProvider")
    void belongsTo(Piece piece, Player player, boolean expected) {
        assertEquals(expected, piece.belongsTo(player));
    }

    static Stream<Arguments> belongsToProvider() {
        return Stream.of(
                Arguments.of(Piece.BLACK_DEFAULT, Player.BLACK, true),
                Arguments.of(Piece.BLACK_QUEEN, Player.BLACK, true),
                Arguments.of(Piece.WHITE_DEFAULT, Player.BLACK, false),
                Arguments.of(Piece.WHITE_QUEEN, Player.BLACK, false),
                Arguments.of(Piece.WHITE_DEFAULT, Player.WHITE, true),
                Arguments.of(Piece.WHITE_QUEEN, Player.WHITE, true),
                Arguments.of(Piece.BLACK_DEFAULT, Player.WHITE, false),
                Arguments.of(Piece.BLACK_QUEEN, Player.WHITE, false)
        );
    }

    @Test
    void promoteCreatesQueen() {
        assertAll(
                () -> assertEquals(Piece.BLACK_QUEEN, Piece.BLACK_DEFAULT.promote()),
                () -> assertEquals(Piece.WHITE_QUEEN, Piece.WHITE_DEFAULT.promote())
        );
    }

    @Test
    void promoteQueenStaysQueen() {
        assertAll(
                () -> assertEquals(Piece.BLACK_QUEEN, Piece.BLACK_QUEEN.promote()),
                () -> assertEquals(Piece.WHITE_QUEEN, Piece.WHITE_QUEEN.promote())
        );
    }

    @Test
    void promoteEmptyStaysEmpty() {
        assertEquals(Piece.EMPTY, Piece.EMPTY.promote());
    }
}
