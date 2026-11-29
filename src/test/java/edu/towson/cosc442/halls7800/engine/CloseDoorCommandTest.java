package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    @Test
    void nearestClosesTheOnlyAdjacentOpenDoor() {
        GameSession game = new GameSession(14L,
                new FixedFloorSource().add("Test floor", "#######", "#@'..>#", "#######"),
                "Tester");

        CommandResult result = game.submit(CloseDoorCommand.nearest());

        assertTrue(result.performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(new Position(2, 1)));
        assertEquals(1, game.turn());
    }
}
