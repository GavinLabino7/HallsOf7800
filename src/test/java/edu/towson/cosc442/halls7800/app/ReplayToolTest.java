package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ReplayToolTest {

    @Test
    void replaysActionsAndPrintsSummaryMapAndRecentMessages() throws Exception {
        GameSession game = new GameSession(87L,
                new FixedFloorSource().add("Test floor", "#####", "#@..#", "#####"), "Tester");
        game.submit(new WaitCommand());
        Path recordFile = Files.createTempFile("halls-replay-test", ".txt");

        try {
            Files.writeString(recordFile, RunRecord.of(game).toText(), StandardCharsets.UTF_8);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            int result;
            try (PrintStream stream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
                result = ReplayTool.run(
                        new String[] {recordFile.toString(), "--steps=1", "--map", "--log=2"}, stream);
            }

            String text = output.toString(StandardCharsets.UTF_8);
            assertEquals(0, result);
            assertTrue(text.contains("Adventurer: Tester"));
            assertTrue(text.contains("Actions replayed: 1 of 1"));
            assertTrue(text.contains("Last messages:"));
            assertTrue(text.contains("#"));
        } finally {
            Files.deleteIfExists(recordFile);
        }
    }

    @Test
    void reportsUnreadableAndMalformedReplayFiles() throws Exception {
        Path missing = Files.createTempFile("halls-replay-missing", ".txt");
        Files.delete(missing);
        ByteArrayOutputStream missingOutput = new ByteArrayOutputStream();
        int missingResult;
        try (PrintStream stream = new PrintStream(missingOutput, true, StandardCharsets.UTF_8)) {
            missingResult = ReplayTool.run(new String[] {missing.toString()}, stream);
        }
        assertEquals(1, missingResult);
        assertTrue(missingOutput.toString(StandardCharsets.UTF_8).contains("Could not read run record"));

        Path malformed = Files.createTempFile("halls-replay-invalid", ".txt");
        try {
            Files.writeString(malformed, "not a run record", StandardCharsets.UTF_8);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            int result;
            try (PrintStream stream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
                result = ReplayTool.run(new String[] {malformed.toString()}, stream);
            }
            assertEquals(1, result);
            assertTrue(output.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
        } finally {
            Files.deleteIfExists(malformed);
        }
    }
}
