package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countsEveryPageInAStackAndReopensQuestWhenOneIsRemoved() {
        GameSession game = new GameSession(16L,
                new FixedFloorSource().add("Atrium", "#####", "#@..#", "#####"),
                "Tester");
        Quest requirements = game.quests().get(Quest.Id.LOST_REQUIREMENTS);
        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3);
        requirements.start();
        assertTrue(game.player().inventory().add(pages));

        game.quests().update(game);

        assertEquals(3, requirements.progress());
        assertEquals(Quest.State.READY, requirements.state());

        game.player().inventory().removeOne(pages);
        game.quests().update(game);

        assertEquals(2, requirements.progress());
        assertEquals(Quest.State.ACTIVE, requirements.state());
    }
}
