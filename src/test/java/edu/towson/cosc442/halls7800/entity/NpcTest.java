package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class NpcTest {

    @Test
    void peopleAndFixturesUseDifferentConversationGrammar() {
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(1, 2));
        Npc statue = new Npc(Npc.Role.TIGER_STATUE, new Position(3, 4));
        Npc sign = new Npc(Npc.Role.SIGN, new Position(5, 6), "Welcome");

        assertEquals("Archivist Dehlinger", archivist.subject());
        assertEquals("Archivist Dehlinger", archivist.object());
        assertEquals("The tiger statue", statue.subject());
        assertEquals("the tiger statue", statue.object());
        assertEquals("Welcome", sign.text());
        assertEquals(Npc.Role.SIGN, sign.role());
        assertEquals(0, sign.takeDamage(20));
        assertEquals(999, sign.hp());
        assertEquals(0, sign.meleeAttack().maxDamage());
    }
}
