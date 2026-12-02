package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void missingRequiredArgumentsAreRejectedAsMalformedTokens() {
        for (String token : new String[] {"M", "R", "U", "T"}) {
            assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
        }
    }

    @Test
    void malformedMenuArgumentsFailWithoutApplyingAnAction() {
        GameSession game = new GameSession(3L,
                new FixedFloorSource().add("Test floor", "#####", "#@..#", "#####"),
                "Tester");

        assertThrows(NumberFormatException.class, () -> CommandCodec.apply(game, "BUY:not-a-number"));
        assertThrows(NumberFormatException.class, () -> CommandCodec.apply(game, "SELL:not-a-number"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.apply(game, "PERK:not-a-perk"));
        assertEquals(0, game.turn());
    }

    @Test
    void menuTokensDecodeAsNonTimedActions() {
        assertNull(CommandCodec.decode("BUY:0"));
        assertNull(CommandCodec.decode("SELL:0"));
        assertNull(CommandCodec.decode("PERK:SCAVENGER"));
        assertNull(CommandCodec.decode("SHOP:CLOSE"));
    }
}
