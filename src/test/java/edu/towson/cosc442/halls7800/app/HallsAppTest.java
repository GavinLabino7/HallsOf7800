package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HallsAppTest {

    @Test
    void parsesNumericSeedsAndHashesWordsCaseInsensitively() {
        assertEquals(42L, HallsApp.parseSeed("42"));
        assertEquals(-17L, HallsApp.parseSeed(" -17 "));
        assertEquals("emerald".hashCode(), HallsApp.parseSeed("Emerald"));
    }

    @Test
    void choosesARandomSeedForBlankOrRandomArguments() {
        for (String value : new String[] {null, "", "   ", "random", "RANDOM"}) {
            long seed = HallsApp.parseSeed(value);
            assertTrue(seed >= 1 && seed < 1_000_000_000L);
        }
    }
}
