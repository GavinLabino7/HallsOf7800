package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatTest {

    @Test
    void requestingRangedAttackWithoutRangedProfileFailsBeforeChangingTheGame() {
        GameSession game = new GameSession(15L,
                new FixedFloorSource().add("Test floor", "#####", "#@..#", "#####"),
                "Tester");
        Monster target = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(3, 1), false);
        int targetHp = target.hp();

        assertThrows(IllegalArgumentException.class,
                () -> Combat.attack(game, game.player(), target, true));

        assertEquals(targetHp, target.hp());
        assertEquals(0, game.turn());
    }
}
