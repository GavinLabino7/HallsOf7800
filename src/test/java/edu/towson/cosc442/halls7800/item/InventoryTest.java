package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void capacityBoundsAddsRemovalAndLetterMappingBehaveExactly() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(0));
        assertThrows(IllegalArgumentException.class, () -> new Inventory(27));

        Inventory pack = new Inventory(2);
        Potion first = new Potion(Potion.Kind.HEALING, 2);
        Potion second = new Potion(Potion.Kind.SHIELDING, 1);

        assertTrue(pack.canAdd(first));
        assertTrue(pack.add(first));
        assertTrue(pack.canAdd(second));
        assertTrue(pack.add(second));
        assertTrue(pack.isFull());
        assertTrue(pack.add(new Potion(Potion.Kind.HEALING, 1)));
        assertFalse(pack.add(new Potion(Potion.Kind.BLINDNESS, 1)));
        assertEquals(2, pack.size());
        assertEquals('a', Inventory.letterFor(0));
        assertEquals('z', Inventory.letterFor(25));
        assertEquals(0, Inventory.indexFor('A'));
        assertEquals(25, Inventory.indexFor('z'));
        assertEquals(-1, Inventory.indexFor('!'));
        assertEquals(1, pack.indexOf(second));
        assertEquals(second, pack.remove(second, 1));
        assertFalse(pack.contains(second));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(second, 1));
    }

    @Test
    void stackRemovalAndItemTypeQueriesPreservePackState() {
        Inventory pack = new Inventory();
        Potion potions = new Potion(Potion.Kind.HEALING, 4);
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, false);
        pack.add(potions);
        pack.add(weapon);

        Potion removed = (Potion) pack.remove(potions, 1);
        assertEquals(1, removed.quantity());
        assertEquals(3, potions.quantity());
        assertEquals(List.of(potions), pack.ofType(Potion.class));
        assertEquals(List.of(weapon), pack.ofType(Weapon.class));
        assertEquals(-1, pack.indexOf(new Potion(Potion.Kind.HEALING, 1)));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(potions, 0));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(potions, 5));
        assertThrows(UnsupportedOperationException.class, () -> pack.items().clear());
    }
}
