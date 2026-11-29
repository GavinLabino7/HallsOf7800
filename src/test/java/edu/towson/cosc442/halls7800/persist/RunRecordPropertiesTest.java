package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Direction;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;

class RunRecordPropertiesTest {

    @Property(tries = 50)
    void replayingSavedActionsReproducesTheRun(
            @ForAll long seed, @ForAll("actionSequences") List<Integer> actions) {
        GameSession original = newGame(seed);
        applyActions(original, actions, 0, actions.size());

        GameSession replayed = loadSavedRun(original);

        assertSameState(original, replayed);
    }

    @Property(tries = 50)
    void savingAndContinuingMatchesAnUninterruptedRun(
            @ForAll long seed, @ForAll("actionSequences") List<Integer> actions) {
        int saveAt = actions.size() / 2;
        GameSession uninterrupted = newGame(seed);
        applyActions(uninterrupted, actions, 0, actions.size());

        GameSession beforeSave = newGame(seed);
        applyActions(beforeSave, actions, 0, saveAt);
        GameSession continued = loadSavedRun(beforeSave);
        applyActions(continued, actions, saveAt, actions.size());

        assertSameState(uninterrupted, continued);
    }

    @Provide
    Arbitrary<List<Integer>> actionSequences() {
        return Arbitraries.integers().between(0, 5)
                .list()
                .ofMinSize(0)
                .ofMaxSize(30);
    }

    private static GameSession newGame(long seed) {
        return GameFactory.newGame(seed, "Property Tester", Difficulty.UNDERGRADUATE);
    }

    private static GameSession loadSavedRun(GameSession session) {
        RunRecord saved = RunRecord.parse(RunRecord.of(session).toText());
        return ReplayRunner.replay(saved);
    }

    private static void applyActions(GameSession session, List<Integer> actions, int from, int to) {
        for (int i = from; i < to; i++) {
            int action = actions.get(i);
            if (action < Direction.CARDINALS.size()) {
                session.submit(new MoveCommand(Direction.CARDINALS.get(action)));
            } else if (action == 4) {
                session.submit(new SearchCommand());
            } else {
                session.submit(new WaitCommand());
            }
        }
    }

    private static void assertSameState(GameSession expected, GameSession actual) {
        assertEquals(expected.turn(), actual.turn());
        assertEquals(expected.phase(), actual.phase());
        assertEquals(expected.floor().depth(), actual.floor().depth());
        assertEquals(expected.player().position(), actual.player().position());
        assertEquals(expected.player().hp(), actual.player().hp());
        assertEquals(expected.render(), actual.render());
        assertEquals(monsterSnapshots(expected), monsterSnapshots(actual));
        assertEquals(RunRecord.of(expected), RunRecord.of(actual));
    }

    private static List<String> monsterSnapshots(GameSession session) {
        return session.monsters().stream()
                .map(monster -> monster.type() + "@" + monster.position() + ":" + monster.hp()
                        + ":" + monster.state() + ":" + monster.isAsleep())
                .sorted()
                .toList();
    }
}
