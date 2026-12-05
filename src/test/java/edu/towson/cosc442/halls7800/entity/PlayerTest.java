package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Experience;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void equipmentMustBelongToInventoryAndChangesAttackAndDefense() {
        Player player = new Player("Rin", new Position(0, 0));
        Weapon weapon = new Weapon(Weapon.Kind.SHORT_SWORD, 1, true);
        Armor armor = new Armor(Armor.Kind.CHAIN_MAIL, 0, true);

        assertThrows(IllegalArgumentException.class, () -> player.setWeapon(weapon));
        assertThrows(IllegalArgumentException.class, () -> player.setWornArmor(armor));
        player.inventory().add(weapon);
        player.inventory().add(armor);
        player.setWeapon(weapon);
        player.setWornArmor(armor);

        assertTrue(player.isEquipped(weapon));
        assertTrue(player.isEquipped(armor));
        assertFalse(player.isEquipped(null));
        assertEquals(Player.BASE_ACCURACY + weapon.accuracyBonus(), player.accuracy());
        assertEquals(armor.armorValue(), player.armor());
        assertEquals(Player.BASE_EVASION - armor.evasionPenalty(), player.evasion());
        assertEquals(weapon.attackCost(), player.attackCost());

        player.applyEffect(EffectType.HASTED, 2, 0);
        assertEquals(weapon.attackCost() / 2, player.attackCost());
        player.setWeapon(null);
        player.setWornArmor(null);
        assertEquals(Player.UNARMED_MIN, player.meleeAttack().minDamage());
        assertFalse(player.isEquipped(weapon));
    }

    @Test
    void purseAndHungerTransitionsEnforceTheirBounds() {
        Player player = new Player("Rin", new Position(0, 0));

        assertTrue(player.spendGold(0));
        assertFalse(player.spendGold(-1));
        assertFalse(player.spendGold(1));
        assertThrows(IllegalArgumentException.class, () -> player.addGold(-1));
        player.addGold(10);
        assertTrue(player.spendGold(7));
        assertFalse(player.spendGold(4));
        assertEquals(3, player.gold());

        assertEquals(Player.Hunger.FED, player.hunger());
        String transition = null;
        for (int i = 0; i < Player.STARTING_SATIETY - Player.HUNGRY_AT; i++) {
            String message = player.tickHunger();
            if (message != null) {
                transition = message;
            }
        }
        assertEquals(Player.Hunger.HUNGRY, player.hunger());
        assertEquals("You are getting hungry.", transition);
        player.eat(Player.MAX_SATIETY);
        assertEquals(Player.MAX_SATIETY, player.satiety());
        player.eat(-10);
        assertEquals(Player.MAX_SATIETY, player.satiety());
    }

    @Test
    void levelingOffersOnlyUnownedPerksAndAppliesToughnessAndPrecision() {
        Player player = new Player("Rin", new Position(0, 0));
        ScriptedRng rng = shuffleWithoutChangingOrder();

        assertTrue(player.gainExperience(Experience.thresholdFor(3), rng).stream()
                .anyMatch(message -> message.contains("level 3")));
        assertEquals(3, player.level());
        assertEquals(Player.STARTING_HP + 2 * Experience.HP_PER_LEVEL, player.maxHp());
        assertFalse(player.choosePerk(Perk.BERSERKER, rng));
        assertTrue(player.perkChoices().contains(Perk.TOUGHNESS));
        assertTrue(player.choosePerk(Perk.TOUGHNESS, rng));
        assertEquals(Player.STARTING_HP + 2 * Experience.HP_PER_LEVEL + 10, player.maxHp());
        assertTrue(player.hasPerk(Perk.TOUGHNESS));
        assertThrows(UnsupportedOperationException.class, () -> player.perks().clear());
        assertThrows(UnsupportedOperationException.class, () -> player.perkChoices().clear());

        player.gainExperience(Experience.thresholdFor(6) - player.experience(),
                new ScriptedRng(5, 4, 3, 2, 1, 0));
        assertTrue(player.perkChoices().contains(Perk.PRECISION));
        assertTrue(player.choosePerk(Perk.PRECISION, shuffleWithoutChangingOrder()));
        assertEquals(Player.BASE_ACCURACY + player.level() - 1 + 2, player.accuracy());
        assertEquals(10, player.meleeAttack().critPercent());
        assertThrows(IllegalArgumentException.class, () -> player.addExperience(-1));
    }

    @Test
    void ironStomachAndNaturalRegenerationRespectTurnIntervals() {
        Player player = new Player("Rin", new Position(0, 0));
        player.gainExperience(Experience.thresholdFor(3), shuffleForIronStomach());
        assertTrue(player.perkChoices().contains(Perk.IRON_STOMACH));
        assertTrue(player.choosePerk(Perk.IRON_STOMACH, shuffleWithoutChangingOrder()));

        int before = player.satiety();
        player.tickHunger();
        assertEquals(before, player.satiety());
        player.tickHunger();
        assertEquals(before - 1, player.satiety());

        player.takeDamage(5);
        int hp = player.hp();
        for (int i = 0; i < Player.REGEN_INTERVAL - 1; i++) {
            assertEquals(0, player.naturalRegeneration());
        }
        assertEquals(1, player.naturalRegeneration());
        assertEquals(hp + 1, player.hp());
    }

    @Test
    void starvationPreventsNaturalHealingAndEventuallyDealsDamage() {
        Player player = new Player("Rin", new Position(0, 0));
        player.setMaxHp(2_000);
        player.heal(2_000);
        for (int i = 0; i < Player.STARTING_SATIETY; i++) {
            player.tickHunger();
        }
        int hp = player.hp();

        for (int i = 0; i < Player.REGEN_INTERVAL; i++) {
            assertEquals(0, player.naturalRegeneration());
        }
        assertEquals(hp, player.hp());
        player.takeDamage(2);
        int afterDamage = player.hp();
        for (int i = 0; i < Player.STARVE_INTERVAL * 2; i++) {
            player.tickHunger();
        }
        assertEquals(afterDamage - 2, player.hp());
        assertEquals(Player.Hunger.STARVING, player.hunger());
    }

    private static ScriptedRng shuffleWithoutChangingOrder() {
        return new ScriptedRng(6, 5, 4, 3, 2, 1, 0);
    }

    private static ScriptedRng shuffleForIronStomach() {
        return new ScriptedRng(0, 0, 0, 1, 0, 0, 0);
    }
}
