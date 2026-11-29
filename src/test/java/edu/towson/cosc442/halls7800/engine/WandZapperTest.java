package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class WandZapperTest {

    @Test
    void throttlingBoltSlowsAndAlertsTheTargetAndUsesACharge() {
        GameSession game = newGame();
        Monster target = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1), true);
        game.addMonster(target);
        game.refreshVisibility();
        Wand wand = new Wand(Wand.Kind.THROTTLING, 2);

        CommandResult result = WandZapper.zap(game, wand);

        assertTrue(result.performed());
        assertEquals(1, wand.charges());
        assertTrue(target.effects().has(EffectType.SLOWED));
        assertEquals(Monster.State.HUNTING, target.state());
    }

    @Test
    void rejectsZapWhenNoMonsterIsVisible() {
        GameSession game = newGame();
        Wand wand = new Wand(Wand.Kind.THROTTLING, 2);

        CommandResult result = WandZapper.zap(game, wand);

        assertFalse(result.performed());
        assertEquals(2, wand.charges());
    }

    private static GameSession newGame() {
        return new GameSession(15L,
                new FixedFloorSource().add("Test floor", "#########", "#@.....>#", "#########"),
                "Tester");
    }
}
