package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class StairsCommandTest {

    @Test
    void descendsAndReturnsUpToThePreviousFloor() {
        GameSession game = newGame();
        game.player().setPosition(new Position(3, 1));

        CommandResult down = game.submit(StairsCommand.descend());

        assertTrue(down.performed());
        assertEquals(1, game.depth());
        assertEquals(new Position(3, 1), game.player().position());

        game.player().setPosition(new Position(1, 1));
        CommandResult up = game.submit(StairsCommand.ascend());

        assertTrue(up.performed());
        assertEquals(0, game.depth());
        assertEquals(new Position(3, 1), game.player().position());
    }

    @Test
    void livingBossSealsTheDownStairs() {
        GameSession game = newGame();
        game.player().setPosition(new Position(3, 1));
        game.addMonster(new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(4, 1), false));

        CommandResult result = game.submit(StairsCommand.descend());

        assertFalse(result.performed());
        assertEquals(0, game.depth());
        assertEquals(0, game.turn());
    }

    private static GameSession newGame() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "######", "#@.>.#", "######")
                .add("Lower floor", "######", "#<.@.#", "######");
        return new GameSession(13L, source, "Tester");
    }
}
