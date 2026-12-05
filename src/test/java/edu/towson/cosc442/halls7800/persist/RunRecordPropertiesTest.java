package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.CommandCodec;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.ThrowCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Pathfinder;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunRecordPropertiesTest {

    @TempDir
    Path directory;

    @Test
    void continuingSavedRunOnSecondFloorReproducesStateAndNextTurn() {
        GameSession original = newGame(61L);
        descendToDepth(original, 2);
        Position snare = original.contents().traps().entrySet().stream()
                .filter(entry -> entry.getValue().type() == Trap.Type.SNARE)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Seed 61 should have a snare on the second floor"));
        moveToPosition(original, snare);
        assertTrue(original.player().kills() > 0, "The recorded run should include a defeated monster");
        assertTrue(original.player().effects().has(EffectType.STUNNED));

        SaveStore store = new SaveStore(directory);
        store.saveRun(RunRecord.of(original));
        RunRecord saved = new SaveStore(directory).loadRun().orElseThrow();
        GameSession continued = ReplayRunner.replay(saved);

        assertEquals(2, continued.depth());
        assertSameState(original, continued);

        original.submit(new WaitCommand());
        continued.submit(new WaitCommand());
        assertSameState(original, continued);
    }

    @Test
    void thrownPotionRunCanBeSavedReplayedAndContinuedIdentically() {
        GameSession original = newPotionThrowGame();
        Potion potion = original.player().inventory().ofType(Potion.class).stream()
                .filter(item -> item.kind() == Potion.Kind.POISON)
                .findFirst()
                .orElseThrow();
        int slot = original.player().inventory().indexOf(potion);
        int potionsBefore = potion.quantity();

        assertTrue(original.submit(new ThrowCommand(slot)).performed());
        assertTrue(original.identification().isKnown(Potion.Kind.POISON));

        SaveStore store = new SaveStore(directory);
        store.saveRun(RunRecord.of(original));
        RunRecord saved = store.loadRun().orElseThrow();
        GameSession continued = newPotionThrowGame();
        saved.actions().forEach(action -> CommandCodec.apply(continued, action));

        assertSameState(original, continued);
        assertEquals(List.of("T:" + slot), saved.actions());
        assertEquals(potionsBefore - 1, potionCount(original, Potion.Kind.POISON));
        assertEquals(potionCount(original, Potion.Kind.POISON), potionCount(continued, Potion.Kind.POISON));

        original.submit(new WaitCommand());
        continued.submit(new WaitCommand());
        assertSameState(original, continued);
    }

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

    private static GameSession newPotionThrowGame() {
        GameSession session = new GameSession(61L,
                new FixedFloorSource().add("Test floor", "#########",
                        "#@.....>#", "#########"),
                "Potion Replay Tester");
        session.addMonster(new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1), true));
        session.refreshVisibility();
        session.player().inventory().add(new Potion(Potion.Kind.POISON, 2));
        return session;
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

    private static void descendToDepth(GameSession session, int targetDepth) {
        while (session.depth() < targetDepth) {
            Position stairs = session.floor().exit();
            assertNotNull(stairs);
            moveToPosition(session, stairs);
            assertTrue(session.submit(StairsCommand.descend()).performed());
        }
    }

    private static void moveToPosition(GameSession session, Position target) {
        int steps = 0;
        while (!session.player().position().equals(target)) {
            assertTrue(steps++ < 500, "Player did not reach " + target);
            List<Position> path = Pathfinder.findPath(
                    session.floor(), session.player().position(), target, true,
                    position -> session.contents().trapAt(position) != null && !position.equals(target));
            assertFalse(path.isEmpty(), "Target should be reachable: " + target);
            Position next = path.get(0);
            Direction direction = Direction.toward(session.player().position(), next).orElseThrow();
            session.submit(new MoveCommand(direction));
            assertTrue(session.player().isAlive(), "Player died while reaching " + target);
        }
    }

    private static int potionCount(GameSession session, Potion.Kind kind) {
        return session.player().inventory().ofType(Potion.class).stream()
                .filter(potion -> potion.kind() == kind)
                .mapToInt(Potion::quantity)
                .sum();
    }

    private static void assertSameState(GameSession expected, GameSession actual) {
        assertEquals(expected.turn(), actual.turn());
        assertEquals(expected.phase(), actual.phase());
        assertEquals(expected.floor().depth(), actual.floor().depth());
        assertEquals(expected.player().position(), actual.player().position());
        assertEquals(expected.player().hp(), actual.player().hp());
        assertEquals(expected.player().kills(), actual.player().kills());
        assertEquals(effectSnapshots(expected), effectSnapshots(actual));
        assertEquals(expected.render(), actual.render());
        assertEquals(monsterSnapshots(expected), monsterSnapshots(actual));
        assertEquals(RunRecord.of(expected), RunRecord.of(actual));
    }

    private static List<String> effectSnapshots(GameSession session) {
        return session.player().effects().active().stream()
                .map(effect -> effect.type() + ":" + effect.remaining() + ":" + effect.magnitude())
                .toList();
    }

    private static List<String> monsterSnapshots(GameSession session) {
        return session.monsters().stream()
                .map(monster -> monster.type() + "@" + monster.position() + ":" + monster.hp()
                        + ":" + monster.state() + ":" + monster.isAsleep())
                .sorted()
                .toList();
    }
}
