package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.quest.Quest.Id;
import edu.towson.cosc442.halls7800.quest.Quest.State;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ConversationsTest {

    @Test
    void archivistStartsQuestTracksProgressAndRewardsCompletedRequirements() {
        GameSession game = game();
        Npc archivist = npc(Npc.Role.ARCHIVIST);

        assertTrue(Conversations.talk(game, archivist).contains("Bring me all three"));
        assertTrue(Conversations.talk(game, archivist).contains("0 of 3 pages"));
        Quest requirements = game.quests().get(Id.LOST_REQUIREMENTS);
        assertEquals(State.ACTIVE, requirements.state());

        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3);
        assertTrue(game.player().inventory().add(pages));
        requirements.setProgress(3);
        int goldBefore = game.player().gold();
        String reward = Conversations.talk(game, archivist);

        assertTrue(reward.contains("100 gold"));
        assertEquals(State.COMPLETED, requirements.state());
        assertEquals(goldBefore + Conversations.REQUIREMENTS_GOLD, game.player().gold());
        assertFalse(game.player().inventory().items().contains(pages));
        assertTrue(game.identification().isKnown(edu.towson.cosc442.halls7800.item.Scroll.Kind.REFACTORING));
        assertTrue(Conversations.talk(game, archivist).contains("requirements are safe"));
    }

    @Test
    void scribeChargesForUnknownItemsAndDeciphersThemAfterQuestBegins() {
        GameSession game = game();
        Npc scribe = npc(Npc.Role.SCRIBE);
        assertTrue(Conversations.talk(game, scribe).contains("five kinds"));

        Potion potion = new Potion(Potion.Kind.VITALITY, 1);
        assertTrue(game.player().inventory().add(potion));
        game.player().addGold(Conversations.DECIPHER_PRICE - 1);
        assertTrue(Conversations.talk(game, scribe).contains("You have 29"));
        game.player().addGold(1);

        String deciphered = Conversations.talk(game, scribe);
        assertTrue(deciphered.contains("(30 gold)"));
        assertEquals(0, game.player().gold());
        assertTrue(game.identification().isIdentified(potion));
    }

    @Test
    void wardenReleasesMutantsAndRewardsACompletedTrial() {
        GameSession game = game();
        Npc warden = npc(Npc.Role.WARDEN, new Position(8, 5));

        assertTrue(Conversations.talk(game, warden).contains("3 of them"));
        assertEquals(3, game.monsters().size());
        assertTrue(game.quests().mutantsReleased());
        assertTrue(Conversations.talk(game, warden).contains("3 mutants still survive"));

        game.quests().get(Id.MUTATION_TRIAL).setProgress(3);
        assertTrue(Conversations.talk(game, warden).contains("Every mutant killed"));
        assertEquals(State.COMPLETED, game.quests().state(Id.MUTATION_TRIAL));
    }

    @Test
    void tigerStatueHealsShieldsAndRecruitsOnlyOnce() {
        GameSession game = game();
        Npc statue = npc(Npc.Role.TIGER_STATUE);
        game.player().takeDamage(5);

        assertTrue(Conversations.talk(game, statue).contains("Doc has joined"));
        assertEquals(game.player().maxHp(), game.player().hp());
        assertTrue(game.player().effects().has(EffectType.SHIELDED));
        assertTrue(game.companion() != null);
        assertTrue(Conversations.talk(game, statue).contains("polished bright"));
    }

    @Test
    void fixedDialogueRolesReturnTheirOwnTextAndTinkererOpensShop() {
        GameSession game = game();
        assertTrue(Conversations.talk(game, npc(Npc.Role.TINKERER)).contains("Curio & Circuit"));
        assertEquals("Welcome", Conversations.talk(game,
                new Npc(Npc.Role.SIGN, new Position(1, 1), "Welcome")));
        assertTrue(Conversations.talk(game, npc(Npc.Role.ZOMBIE_KID)).contains("I like turtles"));
        assertTrue(Conversations.talk(game, npc(Npc.Role.NOTICE_BOARD)).contains("Adventurers seeking"));
    }

    private static GameSession game() {
        return new GameSession(12L, new FixedFloorSource().add("Room",
                "###############", "#@............#", "#.............#", "#.............#",
                "#.............#", "#.............#", "#.............#", "#.............#",
                "#.............#", "###############"), "Tester");
    }

    private static Npc npc(Npc.Role role) {
        return npc(role, new Position(2, 1));
    }

    private static Npc npc(Npc.Role role, Position position) {
        return new Npc(role, position);
    }
}
