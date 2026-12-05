package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ItemBehaviorMutationTest {

    private final Identification identification = new Identification(new SplitMixRng(12));

    @Test
    void stackSplittingAndDescriptionsPreserveTheOriginalAndCopyQuantities() {
        Potion stack = new Potion(Potion.Kind.HEALING, 4);

        Potion split = (Potion) stack.split(2);

        assertEquals(2, stack.quantity());
        assertEquals(2, split.quantity());
        assertEquals("2 " + stack.pluralName(identification), stack.describe(identification));
        assertEquals("an " + new Potion(Potion.Kind.HEALING, 1).name(identification),
                new Potion(Potion.Kind.HEALING, 1).describe(identification));
        assertEquals("an", Item.article("Azure"));
        assertEquals("a", Item.article("Dagger"));
        assertEquals("a", Item.article(""));
        assertEquals("Potionx2", stack.toString());
        assertThrows(IllegalArgumentException.class, () -> stack.split(0));
        assertThrows(IllegalArgumentException.class, () -> stack.split(stack.quantity()));
        assertThrows(IllegalArgumentException.class, () -> stack.setQuantity(0));
    }

    @Test
    void equipmentAppliesUpgradeRulesAndBuildsAccurateAttackProfiles() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 2, false);
        assertEquals(4, weapon.accuracyBonus());
        assertEquals(30, weapon.value());
        assertFalse(weapon.isKnown());
        assertEquals("dagger", weapon.name(identification));
        weapon.reveal();
        assertEquals("+2 dagger", weapon.name(identification));
        assertEquals("a +2 dagger", weapon.describe(identification));

        AttackProfile profile = weapon.profile(8);
        assertEquals(8, profile.accuracy());
        assertEquals(4, profile.minDamage());
        assertEquals(6, profile.maxDamage());
        assertEquals("stab", profile.verb());
        assertEquals(10, profile.withAccuracyBonus(2).accuracy());

        Weapon cursed = new Weapon(Weapon.Kind.DAGGER, -5, true);
        assertEquals(0, cursed.profile(1).minDamage());
        assertEquals(0, cursed.profile(1).maxDamage());
        assertEquals(1, cursed.value());
        assertTrue(cursed.isCursed());
        cursed.removeCurse();
        assertFalse(cursed.isCursed());
        assertEquals(0, cursed.upgrade());

        Armor armor = new Armor(Armor.Kind.PLATE_ARMOR, -10, false);
        assertEquals(0, armor.armorValue());
        assertEquals(3, armor.evasionPenalty());
        armor.addUpgrade(12);
        assertEquals(9, armor.armorValue());
        assertEquals(130, armor.value());
    }

    @Test
    void stackableItemsOnlyMergeWithTheirOwnMatchingKinds() {
        Food ration = new Food(Food.Kind.TRAIL_RATION, 1);
        assertTrue(ration.isStackable());
        assertTrue(ration.canStackWith(new Food(Food.Kind.TRAIL_RATION, 2)));
        assertFalse(ration.canStackWith(new Food(Food.Kind.ENERGY_BAR, 1)));
        assertEquals("trail ration", ration.name(identification));
        assertEquals("trail rations", ration.pluralName(identification));
        assertEquals(1000, Food.Kind.TRAIL_RATION.satiety());
        assertEquals(3, Food.Kind.TRAIL_RATION.healing());

        Gold gold = new Gold(5);
        assertTrue(gold.canStackWith(new Gold(1)));
        assertFalse(gold.canStackWith(ration));
        assertEquals(5, gold.quantity());
        assertEquals(1, gold.value());

        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2);
        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        assertTrue(pages.canStackWith(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        assertFalse(pages.canStackWith(diploma));
        assertFalse(diploma.isStackable());
        assertEquals("the Diploma of Ascendance", diploma.describe(identification));
        assertEquals("2 torn requirements pages", pages.describe(identification));
    }

    @Test
    void keyAndThrownItemsExposeTheirRangeAndDamageBehavior() {
        KeyItem key = new KeyItem(4);
        KeyItem master = new KeyItem(KeyItem.MASTER);
        assertTrue(key.opens(4));
        assertFalse(key.opens(3));
        assertTrue(master.isMaster());
        assertTrue(master.opens(99));
        assertEquals("vault key (depth 4)", key.name(identification));
        assertEquals("master keys", master.pluralName(identification));

        ThrownWeapon javelin = new ThrownWeapon(ThrownWeapon.Kind.JAVELIN, 2);
        AttackProfile profile = javelin.profile(6);
        assertEquals(5, profile.accuracy());
        assertEquals(4, profile.minDamage());
        assertEquals(8, profile.maxDamage());
        assertEquals("javelins", javelin.pluralName(identification));
        assertTrue(javelin.canStackWith(new ThrownWeapon(ThrownWeapon.Kind.JAVELIN, 1)));
        assertFalse(javelin.canStackWith(new ThrownWeapon(ThrownWeapon.Kind.DART, 1)));
    }

    @Test
    void wandChargesRechargeAtTheDocumentedIntervalAndCopiesCurrentState() {
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 2);
        assertEquals(2, wand.capacity());
        assertTrue(wand.useCharge());
        for (int i = 0; i < Wand.RECHARGE_TURNS - 1; i++) {
            assertFalse(wand.tickRecharge());
        }
        assertTrue(wand.tickRecharge());
        assertEquals(2, wand.charges());
        assertFalse(wand.tickRecharge());
        assertEquals(70, wand.value());
        assertEquals("wand of firebolt (2/2)", wand.name(identification));

        wand.useCharge();
        assertEquals(1, wand.charges());
        assertThrows(IllegalArgumentException.class, () -> new Wand(Wand.Kind.FIREBOLT, 0));
    }

    @Test
    void identificationIsRunSpecificAndLearningIsIdempotent() {
        Identification first = new Identification(new SplitMixRng(1));
        Identification second = new Identification(new SplitMixRng(1));
        assertEquals(first.colorOf(Potion.Kind.HEALING), second.colorOf(Potion.Kind.HEALING));
        assertEquals(first.labelOf(Scroll.Kind.DEBUGGING), second.labelOf(Scroll.Kind.DEBUGGING));
        assertNotEquals(first.colorOf(Potion.Kind.HEALING), first.colorOf(Potion.Kind.POISON));
        assertFalse(first.isKnown(Potion.Kind.HEALING));
        assertTrue(first.learn(Potion.Kind.HEALING));
        assertFalse(first.learn(Potion.Kind.HEALING));
        assertTrue(first.knownPotions().contains(Potion.Kind.HEALING));

        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 1, false);
        assertFalse(first.isIdentified(weapon));
        first.identify(weapon);
        assertTrue(first.isIdentified(weapon));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        first.identify(potion);
        assertTrue(first.isIdentified(potion));
        assertTrue(first.isIdentified(new Gold(1)));
    }
}
