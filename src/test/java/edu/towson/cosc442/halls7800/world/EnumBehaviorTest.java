package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EnumBehaviorTest {

    @Test
    void everyTerrainSymbolAndTraversalRuleIsConsistent() {
        for (Terrain terrain : Terrain.values()) {
            assertEquals(terrain, Terrain.fromSymbol(terrain.symbol()));
            assertEquals(terrain.appearance().symbol(), terrain.displaySymbol());
            assertEquals(terrain.isPassable() || terrain == Terrain.DOOR_CLOSED,
                    terrain.isTraversable(true));
        }
        assertTrue(Terrain.FLOOR.isPassable());
        assertTrue(Terrain.FLOOR.isTraversable(false));
        assertFalse(Terrain.WALL.isPassable());
        assertFalse(Terrain.DOOR_CLOSED.isTraversable(false));
        assertTrue(Terrain.DOOR_CLOSED.isTraversable(true));
        assertTrue(Terrain.SECRET_DOOR.blocksSight());
        assertEquals(Terrain.WALL, Terrain.SECRET_DOOR.appearance());
        assertThrows(IllegalArgumentException.class, () -> Terrain.fromSymbol('?'));
    }

    @Test
    void everyZoneDepthRangeAndNameIsAccessible() {
        for (Zone zone : Zone.values()) {
            for (int depth = zone.firstDepth(); depth <= zone.lastDepth(); depth++) {
                assertEquals(zone, Zone.forDepth(depth));
                assertTrue(zone.floorName(depth).startsWith(zone.title()));
            }
            assertTrue(zone.title().length() > 0);
            assertTrue(zone.isGenerated() == (zone.width() > 0));
            assertTrue(zone.roomTypes() != null);
        }
        assertThrows(IllegalArgumentException.class, () -> Zone.forDepth(-1));
        assertThrows(IllegalArgumentException.class, () -> Zone.forDepth(100));
    }
}
