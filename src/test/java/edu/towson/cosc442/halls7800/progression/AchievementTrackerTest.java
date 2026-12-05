package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class AchievementTrackerTest {

    @Test
    void unlocksEachAchievementOnceAndExposesAnUnmodifiableSet() {
        GameSession game = new GameSession(42L,
                new FixedFloorSource().add("Atrium", "#####", "#@..#", "#####"), "Tester");
        AchievementTracker tracker = new AchievementTracker();

        assertTrue(tracker.unlock(game, Achievement.HELLO_WORLD));
        assertFalse(tracker.unlock(game, Achievement.HELLO_WORLD));
        assertEquals(1, tracker.earned().size());
        assertEquals("Achievement unlocked: Hello, World!", game.messages().lastText());
        assertThrows(UnsupportedOperationException.class, () -> tracker.earned().clear());
    }
}
