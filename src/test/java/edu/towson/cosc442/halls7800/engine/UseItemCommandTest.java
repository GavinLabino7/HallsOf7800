package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.combat.CombatResolver;
import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseItemCommandTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
    }

    @Test
    void drinkingAnUnknownPotionIdentifiesIt() {
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));

        CommandResult result = game.submit(new UseItemCommand(slot));

        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.HASTE));
    }

    @Test
    void shieldingPotionPreventsPoisonFromAHitItFullyAbsorbs() {
        Potion potion = new Potion(Potion.Kind.SHIELDING, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);

        CommandResult drink = game.submit(new UseItemCommand(slot));

        assertTrue(drink.performed());
        assertTrue(game.player().effects().has(EffectType.SHIELDED));
        AttackProfile poisonBite = new AttackProfile(
                10, 1, 1, DamageType.PHYSICAL, 0,
                EffectType.POISONED, 100, 4, 1, "bite");
        AttackResult attack = CombatResolver.resolve(
                new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false),
                game.player(), poisonBite, new ScriptedRng(10, 50, 0, 0));

        assertTrue(attack.hit());
        assertEquals(0, attack.damage());
        assertNull(attack.inflicted());
        assertFalse(game.player().effects().has(EffectType.POISONED));
    }
}
