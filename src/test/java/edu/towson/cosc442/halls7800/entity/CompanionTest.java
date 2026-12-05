package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CompanionTest {

    @Test
    void levelsUpWithoutReducingHealthAndImprovesItsAttack() {
        Companion doc = new Companion(new Position(1, 1));
        doc.takeDamage(5);

        doc.syncLevel(3);

        assertEquals(3, doc.level());
        assertEquals(Companion.BASE_HP + 2 * Companion.HP_PER_LEVEL, doc.maxHp());
        assertEquals(Companion.BASE_HP - 5 + 2 * Companion.HP_PER_LEVEL, doc.hp());
        assertEquals(7, doc.accuracy());
        assertEquals(3, doc.meleeAttack().minDamage());
        assertEquals("Doc", doc.subject());
        assertEquals("Doc", doc.object());
        assertTrue(doc.meleeAttack().maxDamage() > 5);
        doc.syncLevel(2);
        assertEquals(3, doc.level());
    }

    @Test
    void companionFollowsPlayerUsingAWalkablePath() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room",
                        "#########", "#@......#", "#.......#", "#.......#", "#########"),
                "Tester");
        assertTrue(game.recruitCompanion());
        Companion doc = game.companion();
        doc.setPosition(new Position(7, 3));
        Position before = doc.position();

        doc.act(game);

        assertTrue(before.distanceTo(game.player().position())
                > doc.position().distanceTo(game.player().position()));
    }
}
