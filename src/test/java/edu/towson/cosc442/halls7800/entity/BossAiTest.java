package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import org.junit.jupiter.api.Test;
import edu.towson.cosc442.halls7800.world.Position;

class BossAiTest {

    @Test
    void bossThresholdsAreSpecificToBossTypes() {
        assertArrayEquals(new int[] {66, 33}, BossAi.thresholds(MonsterType.SPAGHETTI_HYDRA));
        assertArrayEquals(new int[] {50}, BossAi.thresholds(MonsterType.DEADLOCK_COLOSSUS));
        assertArrayEquals(new int[] {50}, BossAi.thresholds(MonsterType.ZERO_DAY_WYRM));
        assertArrayEquals(new int[] {75, 50, 25}, BossAi.thresholds(MonsterType.HOLLOW_REGISTRAR));
        assertArrayEquals(new int[0], BossAi.thresholds(MonsterType.GIANT_RAT));
    }

    @Test
    void deadlockAndWyrmGainTheirPhaseEffectsOnceThresholdIsCrossed() {
        GameSession game = game();
        Monster colossus = new Monster(MonsterType.DEADLOCK_COLOSSUS, new Position(5, 2), false);
        game.addMonster(colossus);
        colossus.takeDamage(35);

        BossAi.checkPhases(colossus, game);
        BossAi.checkPhases(colossus, game);

        assertEquals(1, colossus.bossPhase());
        assertTrue(colossus.effects().has(EffectType.HASTED));

        Monster wyrm = new Monster(MonsterType.ZERO_DAY_WYRM, new Position(7, 2), false);
        game.addMonster(wyrm);
        wyrm.takeDamage(60);
        BossAi.checkPhases(wyrm, game);

        assertEquals(1, wyrm.bossPhase());
        assertEquals(25, wyrm.effects().magnitude(EffectType.SHIELDED));
    }

    @Test
    void hydraCrossingItsFirstThresholdSummonsTwoHuntingImps() {
        GameSession game = game();
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(5, 2), false);
        game.addMonster(hydra);
        int monstersBefore = game.monsters().size();
        hydra.takeDamage(15);

        BossAi.checkPhases(hydra, game);

        assertEquals(1, hydra.bossPhase());
        assertEquals(monstersBefore + 2, game.monsters().size());
        assertEquals(2, game.monsters().stream()
                .filter(monster -> monster.type() == MonsterType.NULL_POINTER_IMP)
                .count());
        assertTrue(game.monsters().stream()
                .filter(monster -> monster.type() == MonsterType.NULL_POINTER_IMP)
                .allMatch(monster -> monster.state() == Monster.State.HUNTING));
    }

    private static GameSession game() {
        return new GameSession(12L,
                new FixedFloorSource().add("Room",
                        "###########", "#@........#", "#.........#", "#.........#", "###########"),
                "Tester");
    }
}
