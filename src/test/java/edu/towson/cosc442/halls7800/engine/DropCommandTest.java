package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import org.junit.jupiter.api.Test;

class DropCommandTest {

    @Test
    void dropsTheWholeStackOntoTheFloor() {
        GameSession game = newGame();
        Potion potions = new Potion(Potion.Kind.POISON, 3);
        game.player().inventory().add(potions);
        int slot = game.player().inventory().indexOf(potions);

        CommandResult result = game.submit(new DropCommand(slot));

        assertTrue(result.performed());
        assertFalse(game.player().inventory().contains(potions));
        assertTrue(game.itemsAt(game.player().position()).contains(potions));
        assertEquals(3, game.itemsAt(game.player().position()).get(0).quantity());
    }

    @Test
    void rejectsAnEmptyPackSlotWithoutTakingATurn() {
        GameSession game = newGame();

        CommandResult result = game.submit(new DropCommand(game.player().inventory().size()));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
    }

    private static GameSession newGame() {
        return new GameSession(11L,
                new FixedFloorSource().add("Test floor", "#####", "#@..#", "#####"),
                "Tester");
    }
}
