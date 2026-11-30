package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void buyingWithAFullPackDoesNotSpendGoldOrRemoveStock() {
        SplitMixRng rng = new SplitMixRng(61);
        Shop shop = new Shop(new ItemGenerator(), rng);
        Identification identification = new Identification(rng);
        Player player = new Player("Tester", new Position(1, 1));
        player.addGold(1000);

        Armor.Kind[] kinds = Armor.Kind.values();
        for (int i = 0; i < 18; i++) {
            assertTrue(player.inventory().add(
                    new Armor(kinds[i % kinds.length], i % 3, true)));
        }

        int stockSize = shop.stock().size();
        String result = shop.buy(0, player, identification);

        assertFalse(result.startsWith("You buy"));
        assertTrue(result.contains("pack's full"));
        assertEquals(1000, player.gold());
        assertEquals(stockSize, shop.stock().size());
    }
}
