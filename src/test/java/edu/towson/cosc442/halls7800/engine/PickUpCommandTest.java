package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {

    @Test
    void picksUpAnItemFromUnderThePlayer() {
        GameSession game = newGame();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.placeItem(game.player().position(), potion);

        CommandResult result = game.submit(new PickUpCommand());

        assertTrue(result.performed());
        assertTrue(game.player().inventory().contains(potion));
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }

    @Test
    void picksUpGoldDirectlyIntoThePurse() {
        GameSession game = newGame();
        Gold gold = new Gold(7);
        game.placeItem(game.player().position(), gold);

        CommandResult result = game.submit(new PickUpCommand());

        assertTrue(result.performed());
        assertEquals(7, game.player().gold());
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }

    @Test
    void rejectsPickupWhenTheTileIsEmpty() {
        GameSession game = newGame();

        CommandResult result = game.submit(new PickUpCommand());

        assertFalse(result.performed());
        assertEquals(0, game.turn());
    }

    private static GameSession newGame() {
        return new GameSession(12L,
                new FixedFloorSource().add("Test floor", "#####", "#@..#", "#####"),
                "Tester");
    }
}
