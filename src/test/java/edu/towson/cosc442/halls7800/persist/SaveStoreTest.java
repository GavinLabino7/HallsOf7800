package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveStoreTest {

    @TempDir
    Path directory;

    @Test
    void savesLoadsAndDeletesTheCurrentRunAcrossStoreInstances() {
        SaveStore store = new SaveStore(directory);
        RunRecord record = new RunRecord(123L, Difficulty.GRADUATE, "Ada", List.of("W", "M:NORTH"));

        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());

        store.saveRun(record);

        SaveStore reopenedStore = new SaveStore(directory);
        assertTrue(reopenedStore.hasSavedRun());
        assertEquals(record, reopenedStore.loadRun().orElseThrow());

        reopenedStore.deleteRun();

        assertFalse(reopenedStore.hasSavedRun());
        assertTrue(reopenedStore.loadRun().isEmpty());
    }

    @Test
    void overwritesAnExistingCurrentRun() {
        SaveStore store = new SaveStore(directory);
        RunRecord first = new RunRecord(123L, Difficulty.GRADUATE, "Ada", List.of("W"));
        RunRecord replacement = new RunRecord(456L, Difficulty.UNDERGRADUATE, "Grace", List.of("F", "S"));

        store.saveRun(first);
        store.saveRun(replacement);

        assertEquals(replacement, new SaveStore(directory).loadRun().orElseThrow());
    }

    @Test
    void savesAndLoadsTheLastFinishedRunSeparately() {
        SaveStore store = new SaveStore(directory);
        RunRecord record = new RunRecord(456L, Difficulty.UNDERGRADUATE, "Grace", List.of("F"));

        store.saveLastRun(record);

        assertEquals(record, store.loadLastRun().orElseThrow());
        assertFalse(store.hasSavedRun());
    }

    @Test
    void returnsEmptyDefaultsWhenNoFilesExist() {
        SaveStore store = new SaveStore(directory);

        assertTrue(store.loadScores().entries().isEmpty());
        assertEquals(0, store.loadLifetimeStats().runs());
        assertTrue(store.loadAchievements().isEmpty());
    }

    @Test
    void savesAndLoadsHighScoresAcrossStoreInstances() {
        SaveStore store = new SaveStore(directory);
        HighScoreTable scores = new HighScoreTable();
        HighScoreTable.Entry first = new HighScoreTable.Entry(
                250, "Ada", 4, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 120, 10L, "2026-11-30");
        HighScoreTable.Entry second = new HighScoreTable.Entry(
                500, "Grace", 6, GamePhase.VICTORY, Difficulty.GRADUATE, 90, 20L, "2026-11-30");
        scores.add(first);
        scores.add(second);

        store.saveScores(scores);

        assertEquals(scores.entries(), new SaveStore(directory).loadScores().entries());
    }

    @Test
    void savesAndLoadsLifetimeStatsAcrossStoreInstances() {
        SaveStore store = new SaveStore(directory);
        LifetimeStats stats = new LifetimeStats();
        stats.record(GameFactory.newGame(77L, "Ada", Difficulty.GRADUATE), 321);

        store.saveLifetimeStats(stats);

        LifetimeStats loaded = new SaveStore(directory).loadLifetimeStats();
        assertEquals(stats.toText(), loaded.toText());
        assertEquals(1, loaded.runs());
        assertEquals(321, loaded.bestScore());
    }

    @Test
    void recordsOnlyNewAchievementsAndKeepsPreviouslyRecordedOnes() {
        SaveStore store = new SaveStore(directory);
        Set<Achievement> first = EnumSet.of(Achievement.HELLO_WORLD);
        Set<Achievement> later = EnumSet.of(Achievement.BUG_SQUASHER);

        assertEquals(first, store.recordAchievements(first));
        assertTrue(new SaveStore(directory).recordAchievements(first).isEmpty());
        assertEquals(later, new SaveStore(directory).recordAchievements(later));
        assertEquals(EnumSet.of(Achievement.HELLO_WORLD, Achievement.BUG_SQUASHER),
                new SaveStore(directory).loadAchievements());
    }

    @Test
    void ignoresUnknownAchievementNamesFromAnotherVersion() throws Exception {
        Files.writeString(directory.resolve(SaveStore.ACHIEVEMENTS), "HELLO_WORLD\nFUTURE_ACHIEVEMENT\n");

        assertEquals(EnumSet.of(Achievement.HELLO_WORLD), new SaveStore(directory).loadAchievements());
    }

    @Test
    void rejectsMalformedSavedRun() throws Exception {
        Files.writeString(directory.resolve(SaveStore.CURRENT_RUN), "not a run record");

        assertThrows(IllegalArgumentException.class, () -> new SaveStore(directory).loadRun());
    }

    @Test
    void reportsUnreadableSavedRun() throws Exception {
        Files.write(directory.resolve(SaveStore.CURRENT_RUN), new byte[] {(byte) 0xC3, 0x28});

        assertThrows(UncheckedIOException.class, () -> new SaveStore(directory).loadRun());
    }

    @Test
    void reportsFailureWhenStoreDirectoryCannotBeCreated() throws Exception {
        Path directoryFile = directory.resolve("not-a-directory");
        Files.writeString(directoryFile, "file");
        SaveStore store = new SaveStore(directoryFile);
        RunRecord record = new RunRecord(123L, Difficulty.GRADUATE, "Ada", List.of());

        assertThrows(UncheckedIOException.class, () -> store.saveRun(record));
    }
}
