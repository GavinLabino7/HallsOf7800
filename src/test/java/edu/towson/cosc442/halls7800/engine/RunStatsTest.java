package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import org.junit.jupiter.api.Test;

class RunStatsTest {

    @Test
    void aggregatesRunCountersAndClampsNegativeAmounts() {
        RunStats stats = new RunStats();

        stats.recordKill(MonsterType.GIANT_RAT);
        stats.recordKill(MonsterType.GIANT_RAT);
        stats.recordKill(MonsterType.SPAGHETTI_HYDRA);
        stats.addDamageDealt(12);
        stats.addDamageDealt(-5);
        stats.addDamageTaken(7);
        stats.addDamageTaken(-1);
        stats.addGoldCollected(40);
        stats.addGoldCollected(-10);
        stats.recordPotion();
        stats.recordScroll();
        stats.recordTrap();
        stats.recordBoss();
        stats.setCauseOfDeath("starvation");

        assertEquals(3, stats.totalKills());
        assertEquals(2, stats.killsByType().get(MonsterType.GIANT_RAT));
        assertEquals(12, stats.damageDealt());
        assertEquals(7, stats.damageTaken());
        assertEquals(40, stats.goldCollected());
        assertEquals(1, stats.potionsDrunk());
        assertEquals(1, stats.scrollsRead());
        assertEquals(1, stats.trapsTriggered());
        assertEquals(1, stats.bossesDefeated());
        assertEquals("starvation", stats.causeOfDeath());
        assertThrows(UnsupportedOperationException.class, () -> stats.killsByType().clear());
    }
}
