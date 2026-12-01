package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void progressCanReachReadyRevertAndCompleteOnlyWhenReady() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);

        assertThrows(IllegalStateException.class, quest::complete);

        quest.start();
        quest.setProgress(Quest.Id.LOST_REQUIREMENTS.goal());
        assertEquals(Quest.State.READY, quest.state());

        quest.setProgress(Quest.Id.LOST_REQUIREMENTS.goal() - 1);
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertThrows(IllegalStateException.class, quest::complete);

        quest.setProgress(Quest.Id.LOST_REQUIREMENTS.goal());
        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());
    }
}
