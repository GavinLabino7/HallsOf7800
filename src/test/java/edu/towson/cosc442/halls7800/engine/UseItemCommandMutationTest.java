package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import org.junit.jupiter.api.Test;

class UseItemCommandMutationTest {

    @Test
    void weaponAndArmorEquipRevealThemAndToggleOffUnlessCursed() {
        GameSession game = game();
        Weapon weapon = new Weapon(Weapon.Kind.SHORT_SWORD, 1, false);

        assertTrue(use(game, weapon).performed());
        assertEquals(weapon, game.player().weapon());
        assertTrue(weapon.isKnown());
        assertTrue(use(game, weapon).performed());
        assertEquals(null, game.player().weapon());

        Armor armor = new Armor(Armor.Kind.LEATHER, 0, false);
        CommandResult wear = use(game, armor);
        assertTrue(wear.performed());
        assertEquals(game.player().actionCost() * 2, wear.timeCost());
        assertEquals(armor, game.player().wornArmor());
        assertTrue(armor.isKnown());
        assertTrue(use(game, armor).performed());
        assertNull(game.player().wornArmor());

        Weapon curse = new Weapon(Weapon.Kind.DAGGER, -1, true);
        game.player().inventory().add(curse);
        game.player().setWeapon(curse);
        assertFalse(use(game, new Weapon(Weapon.Kind.MACE, 0, true)).performed());
        assertEquals(curse, game.player().weapon());
        assertNull(game.player().wornArmor());
    }

    @Test
    void potionsApplyEffectsIdentifyTheirKindAndAreConsumed() {
        GameSession game = game();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().takeDamage(4);
        int hp = game.player().hp();

        CommandResult result = use(game, potion);

        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.player().effects().has(EffectType.POISONED));
        assertEquals(hp, game.player().hp());
        assertFalse(game.player().inventory().contains(potion));
        assertEquals(1, game.stats().potionsDrunk());
    }

    @Test
    void blindPlayersCannotReadScrollsAndRejectedReadsPreserveTheScroll() {
        GameSession game = game();
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(scroll);
        game.player().applyEffect(EffectType.BLINDED, 5, 0);

        CommandResult result = use(game, scroll);

        assertFalse(result.performed());
        assertTrue(game.player().inventory().contains(scroll));
        assertEquals(0, game.stats().scrollsRead());
    }

    @Test
    void documentationAndDebuggingScrollsChangeTheFloorAndEquipment() {
        GameSession game = game();
        Scroll map = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        assertTrue(use(game, map).performed());
        assertTrue(game.currentFloor().isExplored(new edu.towson.cosc442.halls7800.world.Position(0, 0)));

        Weapon cursed = new Weapon(Weapon.Kind.DAGGER, -2, false);
        game.player().inventory().add(cursed);
        Scroll debug = new Scroll(Scroll.Kind.DEBUGGING, 1);
        assertTrue(use(game, debug).performed());
        assertFalse(cursed.isCursed());
        assertTrue(cursed.isKnown());
    }

    @Test
    void foodRestoresHungerAndSpecialItemsGiveTheirSpecificResponses() {
        GameSession game = game();
        Food food = new Food(Food.Kind.MYSTERY_MEAT, 1);
        assertTrue(use(game, food).performed());
        assertFalse(game.player().inventory().contains(food));

        KeyItem key = new KeyItem(1);
        assertFalse(use(game, key).performed());
        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        assertFalse(use(game, diploma).performed());
        assertEquals("U:2", new UseItemCommand(2).encode());
        assertEquals(2, new UseItemCommand(2).slot());
    }

    private static CommandResult use(GameSession game, edu.towson.cosc442.halls7800.item.Item item) {
        game.player().inventory().add(item);
        return new UseItemCommand(game.player().inventory().indexOf(item)).execute(game);
    }

    private static GameSession game() {
        return new GameSession(12L,
                new FixedFloorSource().add("Test", "#######", "#@....#", "#######"),
                "Tester", Difficulty.UNDERGRADUATE);
    }
}
