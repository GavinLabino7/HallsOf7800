package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExperienceTest {

    @Test
    void levelThresholdsAreInclusiveAndLevelIsCapped() {
        assertEquals(1, Experience.levelFor(-1));
        assertEquals(1, Experience.levelFor(Experience.thresholdFor(2) - 1));
        assertEquals(2, Experience.levelFor(Experience.thresholdFor(2)));
        assertEquals(Experience.MAX_LEVEL, Experience.levelFor(Integer.MAX_VALUE));
        assertEquals(0, Experience.thresholdFor(1));
        assertEquals(976, Experience.thresholdFor(Experience.MAX_LEVEL));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(0));
        assertThrows(IllegalArgumentException.class,
                () -> Experience.thresholdFor(Experience.MAX_LEVEL + 1));
    }

    @Test
    void perkAndEvasionRewardsFollowTheirLevelIntervals() {
        assertTrue(Experience.grantsPerk(3));
        assertFalse(Experience.grantsPerk(4));
        assertTrue(Experience.grantsEvasion(2));
        assertFalse(Experience.grantsEvasion(3));
    }
}
