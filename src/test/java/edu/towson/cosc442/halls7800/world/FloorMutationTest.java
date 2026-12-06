package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FloorMutationTest {

    @Test
    void floorMetadataBoundsAndVisibilityAreExact() {
        Floor floor = new Floor(8, 6, 3, "Clockwork");

        assertEquals(8, floor.width());
        assertEquals(6, floor.height());
        assertEquals(3, floor.depth());
        assertEquals("Clockwork", floor.name());
        assertTrue(floor.isInBounds(new Position(7, 5)));
        assertFalse(floor.isInBounds(new Position(-1, 0)));
        assertFalse(floor.isInBounds(new Position(8, 5)));
        assertFalse(floor.isInterior(new Position(0, 1)));
        assertTrue(floor.isInterior(new Position(1, 1)));
        assertEquals(Terrain.WALL, floor.terrainAt(new Position(-1, 0)));
        assertEquals(Terrain.WALL, floor.terrainAt(new Position(8, 0)));
    }

    @Test
    void floorTerrainRectVisibilityAndDoorsMutateDeterministically() {
        Floor floor = new Floor(9, 7, 2, "Test");
        floor.fillRect(2, 2, 5, 4, Terrain.FLOOR);
        floor.setTerrain(new Position(3, 3), Terrain.DOOR_CLOSED);

        assertEquals(Terrain.FLOOR, floor.terrainAt(new Position(2, 2)));
        assertEquals(Terrain.DOOR_CLOSED, floor.terrainAt(new Position(3, 3)));
        assertTrue(floor.isPassable(new Position(2, 2)));
        assertFalse(floor.isPassable(new Position(0, 0)));
        assertTrue(floor.blocksSight(new Position(0, 0)));
        assertFalse(floor.blocksSight(new Position(2, 2)));

        floor.updateVisibility(java.util.List.of(new Position(3, 3)));
        assertTrue(floor.isVisible(new Position(3, 3)));
        assertTrue(floor.isExplored(new Position(3, 3)));
        floor.updateVisibility(java.util.List.of());
        assertFalse(floor.isVisible(new Position(3, 3)));

        floor.setTerrain(new Position(3, 3), Terrain.DOOR_OPEN);
        assertTrue(floor.canStep(new Position(2, 3), Direction.EAST, false));
        assertTrue(floor.canStep(new Position(4, 3), Direction.WEST, false));
    }

    @Test
    void invalidFloorAndPositionValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Floor(2, 5, 0, "Bad"));
        assertThrows(IllegalArgumentException.class, () -> new Floor(5, 2, 0, "Bad"));
        assertThrows(IllegalArgumentException.class, () -> new Floor(5, 5, -1, "Bad"));
        assertThrows(NullPointerException.class, () -> new Floor(5, 5, 0, null));
        Floor floor = new Floor(5, 5, 0, "Test");
        assertThrows(IndexOutOfBoundsException.class,
                () -> floor.setTerrain(new Position(5, 5), Terrain.FLOOR));
    }
}
