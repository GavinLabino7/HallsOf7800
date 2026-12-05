package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Direction;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplayRunnerTest {

    @Test
    void savedRecordReplaysToTheSameState() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        assertEquals(Weapon.Kind.DAGGER, original.player().weapon().kind());
        for (int i = 0; i < 5; i++) {
            original.submit(new MoveCommand(Direction.EAST));
            original.submit(new SearchCommand());
            original.submit(new WaitCommand());
        }

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.render(), restored.render());
    }

    @Test
    void replayForLinkRecreatesTheMasterSwordStartingKit() {
        GameSession original = GameFactory.newGame(2024L, "Link", Difficulty.GRADUATE);
        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());

        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(Weapon.Kind.MASTER_SWORD, original.player().weapon().kind());
        assertEquals(Weapon.Kind.MASTER_SWORD, restored.player().weapon().kind());
        assertEquals(RunRecord.of(original), RunRecord.of(restored));
    }

    @Test
    void replayingAnUnknownActionFailsInsteadOfReturningAPartialRun() {
        RunRecord record = new RunRecord(1L, Difficulty.UNDERGRADUATE, "Tester", List.of("UNKNOWN"));

        assertThrows(IllegalArgumentException.class, () -> ReplayRunner.replay(record));
    }

    @Test
    void replayingAPrefixDoesNotInterpretActionsAfterTheRequestedStep() {
        RunRecord record = new RunRecord(1L, Difficulty.UNDERGRADUATE, "Tester", List.of("W", "UNKNOWN"));

        GameSession prefix = ReplayRunner.replay(record, 1);

        assertEquals(1, prefix.turn());
    }
}
