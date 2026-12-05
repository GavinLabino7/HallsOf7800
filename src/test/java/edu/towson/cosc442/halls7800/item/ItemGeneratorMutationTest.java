package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.Rng;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import org.junit.jupiter.api.Test;

class ItemGeneratorMutationTest {

    private final ItemGenerator generator = new ItemGenerator();

    @Test
    void categoryWeightsAddWandsAtDepthTwoAndScaleEquipmentEveryThreeFloors() {
        assertEquals(0, generator.categoryTable(1).weightOf(ItemCategory.WAND));
        assertEquals(5, generator.categoryTable(2).weightOf(ItemCategory.WAND));
        assertEquals(11, generator.categoryTable(3).weightOf(ItemCategory.WEAPON));
        assertEquals(9, generator.categoryTable(3).weightOf(ItemCategory.ARMOR));
        assertEquals(105, generator.categoryTable(2).totalWeight());
    }

    @Test
    void upgradeRollUsesEveryBoundaryAndDepthBonus() {
        assertEquals(-1, generator.rollUpgrade(8, new ScriptedRng(0, 0)));
        assertEquals(-2, generator.rollUpgrade(8, new ScriptedRng(9, 1)));
        assertEquals(2, generator.rollUpgrade(8, new ScriptedRng(10)));
        assertEquals(2, generator.rollUpgrade(8, new ScriptedRng(69)));
        assertEquals(3, generator.rollUpgrade(8, new ScriptedRng(70)));
        assertEquals(3, generator.rollUpgrade(8, new ScriptedRng(89)));
        assertEquals(4, generator.rollUpgrade(8, new ScriptedRng(90)));
        assertEquals(4, generator.rollUpgrade(8, new ScriptedRng(97)));
        assertEquals(5, generator.rollUpgrade(8, new ScriptedRng(98)));
        assertEquals(0, generator.rollUpgrade(0, new ScriptedRng(10)));
    }

    @Test
    void equipmentGenerationHonorsDepthAndUpgradeVisibility() {
        Weapon weapon = generator.randomWeapon(0, new ScriptedRng(0, 10));
        assertEquals(Weapon.Kind.DAGGER, weapon.kind());
        assertEquals(0, weapon.upgrade());
        assertFalse(weapon.isKnown());

        Armor armor = generator.randomArmor(0, new ScriptedRng(0, 10));
        assertEquals(Armor.Kind.LEATHER, armor.kind());
        assertFalse(armor.isKnown());
    }

    @Test
    void monsterDropsCanBeAnItemGoldOrNothing() {
        assertInstanceOf(Item.class, generator.monsterDrop(0, new ScriptedRng(0, 0, 0)));
        Gold gold = assertInstanceOf(Gold.class, generator.monsterDrop(4, new ScriptedRng(99, 0, 0)));
        assertEquals(11, gold.quantity());
        assertNull(generator.monsterDrop(4, new ScriptedRng(99, 99)));
    }

    @Test
    void startingKitContainsTheExpectedEquipmentAndConsumables() {
        var kit = generator.startingKit();

        assertEquals(5, kit.size());
        Weapon weapon = assertInstanceOf(Weapon.class, kit.get(0));
        assertEquals(Weapon.Kind.DAGGER, weapon.kind());
        assertTrue(weapon.isKnown());
        Armor armor = assertInstanceOf(Armor.class, kit.get(1));
        assertEquals(Armor.Kind.TU_HOODIE, armor.kind());
        assertTrue(armor.isKnown());
        assertEquals(2, kit.stream().filter(Food.class::isInstance).count());
        assertEquals(Potion.Kind.HEALING, assertInstanceOf(Potion.class, kit.get(4)).kind());
    }

    @Test
    void linkStartsWithMasterSwordAndItIsNotRandomLoot() {
        var kit = generator.startingKit("Link");
        Weapon sword = assertInstanceOf(Weapon.class, kit.get(0));

        assertEquals(Weapon.Kind.MASTER_SWORD, sword.kind());
        assertEquals(20, sword.profile(0).minDamage());
        assertEquals(25, sword.profile(0).maxDamage());
        assertEquals(0, sword.accuracyBonus());
        assertEquals(10, sword.profile(0).critPercent());
        assertEquals(100, sword.attackCost());

        Rng highestRoll = new Rng() {
            @Override
            public long nextLong() {
                return 0;
            }

            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }

            @Override
            public double nextDouble() {
                return 0;
            }
        };
        assertEquals(Weapon.Kind.GREAT_HAMMER, generator.randomWeapon(10, highestRoll).kind());
    }
}
