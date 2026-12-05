package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CreatureTest {

    @Test
    void healthChangesAreClampedAndMaximumHealthCannotBeInvalid() {
        Player player = new Player("Ari", new Position(2, 3));

        assertEquals(0, player.takeDamage(-4));
        assertEquals(0, player.heal(5));
        assertEquals(8, player.takeDamage(8));
        assertEquals(Player.STARTING_HP - 8, player.takeDamage(50));
        assertFalse(player.isAlive());
        assertEquals(0, player.heal(0));
        assertThrows(IllegalArgumentException.class, () -> player.setMaxHp(0));

        player.setMaxHp(20);
        assertEquals(20, player.maxHp());
        assertEquals(0, player.hp());
        player.heal(5);
        player.setMaxHp(3);
        assertEquals(3, player.hp());
    }

    @Test
    void helplessnessAndImmunityAreRespectedWhenApplyingEffects() {
        Monster asleep = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), true);
        assertTrue(asleep.isAsleep());
        assertTrue(asleep.isHelpless());
        assertEquals(0, asleep.evasion());

        Monster elemental = new Monster(MonsterType.FIREWALL_ELEMENTAL, new Position(2, 2), false);
        assertEquals(EffectManager.Outcome.RESISTED, elemental.applyEffect(EffectType.BURNING, 3, 2));
        assertEquals(EffectManager.Outcome.RESISTED, elemental.applyEffect(EffectType.POISONED, 3, 2));
        assertFalse(elemental.effects().has(EffectType.BURNING));
        assertFalse(elemental.effects().has(EffectType.POISONED));
        assertFalse(elemental.isImmuneTo(DamageType.PHYSICAL));
    }

    @Test
    void grammarAndPositionChangesMatchCreatureIdentity() {
        Player player = new Player("Ari", new Position(2, 3));
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(1, 3), false);

        assertEquals("You", player.subject());
        assertEquals("you", player.object());
        assertEquals("hit", player.verb("hit"));
        assertEquals("The giant rat", rat.subject());
        assertEquals("the giant rat", rat.object());
        assertEquals("is", rat.verb("are"));
        assertEquals("hits", rat.verb("hit"));
        assertEquals("giant rat@(1,3) 6/6", rat.toString());

        player.setPosition(new Position(4, 5));
        assertEquals(new Position(4, 5), player.position());
        assertThrows(NullPointerException.class, () -> player.setPosition(null));
    }
}
