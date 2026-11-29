package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveStoreTest {

    @TempDir
    Path directory;

    @Test
    void savesLoadsAndDeletesTheCurrentRun() {
        SaveStore store = new SaveStore(directory);
        RunRecord record = new RunRecord(123L, Difficulty.GRADUATE, "Ada", List.of("W", "M:NORTH"));

        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());

        store.saveRun(record);

        assertTrue(store.hasSavedRun());
        assertEquals(record, store.loadRun().orElseThrow());

        store.deleteRun();

        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());
    }

    @Test
    void savesAndLoadsTheLastFinishedRunSeparately() {
        SaveStore store = new SaveStore(directory);
        RunRecord record = new RunRecord(456L, Difficulty.UNDERGRADUATE, "Grace", List.of("F"));

        store.saveLastRun(record);

        assertEquals(record, store.loadLastRun().orElseThrow());
        assertFalse(store.hasSavedRun());
    }
}
