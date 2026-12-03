package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.CloseDoorCommand;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.PickUpCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.world.Direction;
import java.util.Map;
import org.junit.jupiter.api.Test;
import javafx.scene.input.KeyCode;

class InputMapperTest {

    @Test
    void movementAliasesMapToTheirDirections() {
        Map<KeyCode, Direction> keys = Map.ofEntries(
                Map.entry(KeyCode.UP, Direction.NORTH), Map.entry(KeyCode.W, Direction.NORTH),
                Map.entry(KeyCode.NUMPAD8, Direction.NORTH), Map.entry(KeyCode.KP_UP, Direction.NORTH),
                Map.entry(KeyCode.DOWN, Direction.SOUTH), Map.entry(KeyCode.S, Direction.SOUTH),
                Map.entry(KeyCode.NUMPAD2, Direction.SOUTH), Map.entry(KeyCode.KP_DOWN, Direction.SOUTH),
                Map.entry(KeyCode.LEFT, Direction.WEST), Map.entry(KeyCode.A, Direction.WEST),
                Map.entry(KeyCode.NUMPAD4, Direction.WEST), Map.entry(KeyCode.KP_LEFT, Direction.WEST),
                Map.entry(KeyCode.RIGHT, Direction.EAST), Map.entry(KeyCode.D, Direction.EAST),
                Map.entry(KeyCode.NUMPAD6, Direction.EAST), Map.entry(KeyCode.KP_RIGHT, Direction.EAST),
                Map.entry(KeyCode.Q, Direction.NORTH_WEST), Map.entry(KeyCode.NUMPAD7, Direction.NORTH_WEST),
                Map.entry(KeyCode.E, Direction.NORTH_EAST), Map.entry(KeyCode.NUMPAD9, Direction.NORTH_EAST),
                Map.entry(KeyCode.Z, Direction.SOUTH_WEST), Map.entry(KeyCode.NUMPAD1, Direction.SOUTH_WEST),
                Map.entry(KeyCode.C, Direction.SOUTH_EAST), Map.entry(KeyCode.NUMPAD3, Direction.SOUTH_EAST));

        keys.forEach((key, direction) ->
                assertEquals(new MoveCommand(direction), InputMapper.fromKey(key), key.toString()));
    }

    @Test
    void mapsActionKeysAndIgnoresUnboundKeys() {
        assertInstanceOf(WaitCommand.class, InputMapper.fromKey(KeyCode.SPACE));
        assertInstanceOf(WaitCommand.class, InputMapper.fromKey(KeyCode.NUMPAD5));
        assertInstanceOf(CloseDoorCommand.class, InputMapper.fromKey(KeyCode.X));
        assertInstanceOf(PickUpCommand.class, InputMapper.fromKey(KeyCode.G));
        assertInstanceOf(SearchCommand.class, InputMapper.fromKey(KeyCode.F));
        assertInstanceOf(StairsCommand.class, InputMapper.fromKey(KeyCode.PAGE_DOWN));
        assertInstanceOf(StairsCommand.class, InputMapper.fromKey(KeyCode.PAGE_UP));
        assertNull(InputMapper.fromKey(KeyCode.ESCAPE));
    }

    @Test
    void mapsTypedStairSymbolsAndMovementOnlyForMovementKeys() {
        StairsCommand down = assertInstanceOf(StairsCommand.class, InputMapper.fromTyped(">"));
        StairsCommand up = assertInstanceOf(StairsCommand.class, InputMapper.fromTyped("<"));
        assertTrue(down.isDown());
        assertFalse(up.isDown());
        assertNull(InputMapper.fromTyped("x"));
        assertEquals(Direction.NORTH, InputMapper.directionFor(KeyCode.W));
        assertNull(InputMapper.directionFor(KeyCode.F));
    }
}
