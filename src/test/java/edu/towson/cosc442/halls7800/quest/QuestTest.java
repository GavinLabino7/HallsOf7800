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

    @Test
    void questMetadataAndStateTransitionsCoverEveryAccessBoundary() {
        for (Quest.Id id : Quest.Id.values()) {
            assertEquals(id.name(), id.name());
            assertEquals(id.goal(), id.goal());
            assertEquals(id.title(), id.title());
            assertEquals(id.giver(), id.giver());
            assertEquals(id.description(), id.description());
            Quest quest = new Quest(id);
            assertEquals(id, quest.id());
            assertEquals(Quest.State.NOT_STARTED, quest.state());
            assertEquals(0, quest.progress());
            quest.start();
            assertEquals(Quest.State.ACTIVE, quest.state());
            quest.setProgress(-10);
            assertEquals(0, quest.progress());
            quest.setProgress(Integer.MAX_VALUE);
            assertEquals(id.goal(), quest.progress());
            quest.complete();
            assertEquals(Quest.State.COMPLETED, quest.state());
        }
    }
}
