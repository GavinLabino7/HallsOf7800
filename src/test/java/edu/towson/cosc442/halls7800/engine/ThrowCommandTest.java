package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    @Test
    void throwsOneMissileAtVisibleMonster() {
        GameSession game = newGame();
        Position targetPosition = new Position(4, 1);
        Monster target = new Monster(MonsterType.TRAINING_DUMMY, targetPosition, false);
        game.addMonster(target);
        game.refreshVisibility();
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().indexOf(darts);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, darts.quantity());
        assertEquals(1, game.itemsAt(targetPosition).stream()
                .filter(ThrownWeapon.class::isInstance)
                .mapToInt(item -> item.quantity())
                .sum());
    }

    @Test
    void rejectsThrowWhenThereIsNoTargetInRange() {
        GameSession game = newGame();
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().indexOf(darts);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(2, darts.quantity());
    }

    private static GameSession newGame() {
        return new GameSession(10L,
                new FixedFloorSource().add("Test floor", "#########", "#@.....>#", "#########"),
                "Tester");
    }
}
