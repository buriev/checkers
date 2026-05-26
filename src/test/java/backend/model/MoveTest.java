package backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class MoveTest {

    @Test
    void equalsAndHashCode() {
        var a = new Move(2, 1, 3, 0, false);
        var b = new Move(2, 1, 3, 0, false);
        var c = new Move(2, 1, 3, 0, true);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void isJumpReturnsCaptureFlag() {
        assertTrue(new Move(0, 0, 1, 1, true).isJump());
        assertFalse(new Move(0, 0, 1, 1, false).isJump());
    }
}
