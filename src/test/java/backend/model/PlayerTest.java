package backend.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void opponent() {
        assertAll(
                () -> assertEquals(Player.WHITE, Player.BLACK.opponent()),
                () -> assertEquals(Player.BLACK, Player.WHITE.opponent())
        );
    }
}
