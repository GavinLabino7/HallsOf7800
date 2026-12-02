package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapsTest {

    @Test
    void trapdoorCannotBypassALivingGuardian() {
        GameSession game = gameWithFourFloors();
        game.changeFloor(1);
        game.addMonster(new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(5, 2), false));
        int hpBefore = game.player().hp();

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(1, game.depth());
        assertEquals(hpBefore - 3, game.player().hp());
        assertTrue(game.contents().traps().isEmpty());
        assertTrue(game.messages().lastText().contains("jammed"));
    }

    @Test
    void trapdoorMovesToNextFloorWhenNoGuardianBlocksIt() {
        GameSession game = gameWithFourFloors();
        game.changeFloor(1);
        int hpBefore = game.player().hp();

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(2, game.depth());
        assertEquals(hpBefore - 3, game.player().hp());
    }

    @Test
    void lethalTrapdoorDamageEndsTheRunWithoutChangingFloors() {
        GameSession game = gameWithFourFloors();
        game.changeFloor(1);
        game.player().takeDamage(game.player().hp() - 3);

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(1, game.depth());
        assertEquals(0, game.player().hp());
        assertEquals(GamePhase.DEAD, game.phase());
        assertTrue(game.stats().causeOfDeath().contains("trapdoor"));
    }

    @Test
    void triggeringATrapRevealsItAndRecordsTheTrap() {
        GameSession game = gameWithFourFloors();
        Trap trap = new Trap(Trap.Type.SNARE, true);

        Traps.trigger(game, trap);

        assertFalse(trap.isHidden());
        assertEquals(1, game.stats().trapsTriggered());
    }

    private static GameSession gameWithFourFloors() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#######", "#@....#", "#.....#", "#######")
                .add("Floor one", "#######", "#@....#", "#.....#", "#######")
                .add("Floor two", "#######", "#@....#", "#.....#", "#######")
                .add("Floor three", "#######", "#@....#", "#.....#", "#######");
        return new GameSession(17L, source, "Tester");
    }
}
