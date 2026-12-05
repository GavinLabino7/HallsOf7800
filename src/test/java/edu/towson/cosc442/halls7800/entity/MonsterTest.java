package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterTest {

    @Test
    void alertWakesMonsterButLeavesFleeingStateAlone() {
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(0, 0), true);

        monster.alert();
        assertEquals(Monster.State.HUNTING, monster.state());
        assertFalse(monster.isAsleep());

        monster.frighten(3);
        monster.alert();
        assertEquals(Monster.State.FLEEING, monster.state());
    }

    @Test
    void fearAndFleeCountersChangeOnlyThroughTheirExplicitOperations() {
        Monster monster = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(0, 0), false);

        monster.countFleeingTurn();
        monster.frighten(3);
        monster.frighten(2);
        assertEquals(1, monster.turnsFleeing());
        assertEquals(3, monster.fearTurns());
        monster.countDownFear();
        assertEquals(2, monster.fearTurns());
        monster.setState(Monster.State.HUNTING);
        assertEquals(0, monster.turnsFleeing());
        monster.countDownFear();
        monster.countDownFear();
        assertEquals(0, monster.fearTurns());
    }

    @Test
    void monsterRetainsItsTypeSpecificCombatAndRuntimeMetadata() {
        Monster monster = new Monster(MonsterType.RECURSIVE_BOLTER, new Position(4, 5), false);

        assertEquals(MonsterType.RECURSIVE_BOLTER.meleeProfile(), monster.meleeAttack());
        assertEquals(MonsterType.RECURSIVE_BOLTER.rangedProfile(), monster.rangedAttack());
        assertEquals(DamageType.PHYSICAL, monster.rangedAttack().damageType());
        assertNull(new Monster(MonsterType.GIANT_RAT, new Position(0, 0), false).rangedAttack());

        monster.setLastKnownPlayerPosition(new Position(7, 8));
        monster.setWanderTarget(new Position(8, 9));
        monster.setGeneration(2);
        monster.incrementGeneration();
        monster.setStolenGold(14);
        monster.advanceBossPhase();

        assertEquals(new Position(7, 8), monster.lastKnownPlayerPosition());
        assertEquals(new Position(8, 9), monster.wanderTarget());
        assertEquals(3, monster.generation());
        assertEquals(14, monster.stolenGold());
        assertEquals(1, monster.bossPhase());
        assertTrue(new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(0, 0), false).isBoss());
        assertFalse(monster.isBoss());
    }
}
