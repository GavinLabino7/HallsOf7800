package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MonsterTypeTest {

    @Test
    void depthRangeAndTraitsControlSpawnEligibilityAndImmunity() {
        MonsterType rat = MonsterType.GIANT_RAT;
        assertTrue(rat.appearsAt(rat.minDepth()));
        assertTrue(rat.appearsAt(rat.maxDepth()));
        assertFalse(rat.appearsAt(rat.minDepth() - 1));
        assertFalse(rat.appearsAt(rat.maxDepth() + 1));
        assertTrue(MonsterType.FIREWALL_ELEMENTAL.has(MonsterTrait.FIRE_IMMUNE));
        assertTrue(MonsterType.FIREWALL_ELEMENTAL.has(MonsterTrait.POISON_IMMUNE));
        assertFalse(rat.has(MonsterTrait.BOSS));
        assertEquals(0, MonsterType.TRAINING_DUMMY.spawnWeight());
    }

    @Test
    void rangedTypesHaveDistinctMeleeAndRangedProfiles() {
        MonsterType bolter = MonsterType.RECURSIVE_BOLTER;

        assertEquals("strike", bolter.meleeProfile().verb());
        assertEquals("fire a bolt at", bolter.rangedProfile().verb());
        assertTrue(bolter.range() > 0);
        assertNull(MonsterType.GIANT_RAT.rangedProfile());
        assertEquals("bite", MonsterType.GIANT_RAT.meleeProfile().verb());
    }
}
