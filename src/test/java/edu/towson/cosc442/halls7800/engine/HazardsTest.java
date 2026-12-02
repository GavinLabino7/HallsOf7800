package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class HazardsTest {

    @Test
    void onlyTallGrassCanBeIgnitedAndExistingFireIsNotReignited() {
        GameSession game = new GameSession(18L,
                new FixedFloorSource().add("Grass", "#######", "#@\"...#", "#######"),
                "Tester");
        Position grass = new Position(2, 1);
        Position floor = new Position(3, 1);
        Position wall = new Position(0, 0);

        assertFalse(Hazards.ignite(game, floor));
        assertFalse(Hazards.ignite(game, wall));
        assertTrue(Hazards.ignite(game, grass));
        assertFalse(Hazards.ignite(game, grass));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
    }

    @Test
    void fireSpreadsToGrassAndBurnsDownToFloor() {
        GameSession game = new GameSession(19L,
                new FixedFloorSource().add("Grass", "#######", "#@\"\"..#", "#######"),
                "Tester");
        Position burning = new Position(2, 1);
        Position nextGrass = new Position(3, 1);
        game.contents().addFire(burning, 2);
        game.setRng(RandomStream.EFFECTS, new ScriptedRng(0));

        Hazards.tick(game);

        assertEquals(1, game.contents().fireAt(burning));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(nextGrass));

        game.contents().removeFire(burning);
        game.contents().addFire(burning, 1);
        Hazards.tick(game);
        assertEquals(0, game.contents().fireAt(burning));
        assertEquals(Terrain.FLOOR, game.floor().terrainAt(burning));
    }

    @Test
    void waterSoaksThePlayerAndCancelsBurning() {
        GameSession game = new GameSession(20L,
                new FixedFloorSource().add("Wet grass", "######", "#@~\".#", "######"),
                "Tester");
        Position grass = new Position(3, 1);
        Position water = new Position(2, 1);
        game.contents().addFire(grass, 2);

        game.moveCreature(game.player(), grass);
        assertTrue(game.player().effects().has(EffectType.BURNING));

        game.moveCreature(game.player(), water);

        assertFalse(game.player().effects().has(EffectType.BURNING));
        assertTrue(game.player().effects().has(EffectType.WET));
    }
}
