package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.persist.HighScoreTable;
import edu.towson.cosc442.halls7800.persist.LifetimeStats;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TitleScreenTest {

    @BeforeAll
    static void startJavaFx() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(started::countDown);
        } catch (IllegalStateException alreadyStarted) {
            started.countDown();
        }
        assertTrue(started.await(10, TimeUnit.SECONDS));
    }

    @Test
    void wrapAndMenuNavigationCoverTitleScreenBranches() throws Exception {
        onFx(() -> {
            RecordingActions actions = new RecordingActions();
            TitleScreen screen = new TitleScreen(actions, "Ada", Difficulty.UNDERGRADUATE, true,
                    new HighScoreTable(), Set.of(Achievement.HELLO_WORLD), new LifetimeStats(), 0, "Saved");
            screen.root().resize(1024, 640);
            screen.draw();

            screen.keyTyped(" b");
            screen.keyTyped("2");
            screen.keyPressed(KeyCode.BACK_SPACE);
            screen.keyPressed(KeyCode.LEFT);
            screen.keyPressed(KeyCode.RIGHT);
            screen.keyPressed(KeyCode.UP);
            screen.keyPressed(KeyCode.UP);
            screen.keyPressed(KeyCode.ENTER);
            assertEquals("Ada", actions.name);

            screen.keyPressed(KeyCode.ESCAPE);
            assertTrue(actions.quitCalled);
            return null;
        });

        assertEquals(2, TitleScreen.wrap("one two three", 8).size());
        assertTrue(TitleScreen.wrap("", 20).isEmpty());
    }

    @Test
    void titleScreenCanOpenEveryInformationPanel() throws Exception {
        onFx(() -> {
            RecordingActions actions = new RecordingActions();
            TitleScreen screen = new TitleScreen(actions, "", Difficulty.FRESHMAN, false,
                    new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);
            screen.root().resize(800, 600);
            screen.draw();

            screen.keyTyped("Tiger");
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.ENTER);
            screen.keyPressed(KeyCode.ESCAPE);

            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.ENTER);
            screen.keyTyped("ignored");
            screen.keyPressed(KeyCode.SPACE);

            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.ENTER);
            screen.keyPressed(KeyCode.ENTER);

            screen.keyPressed(KeyCode.ESCAPE);
            return null;
        });
    }

    @Test
    void titleActionsDefaultSelectionContinueTutorialAndQuit() throws Exception {
        onFx(() -> {
            RecordingActions noSave = new RecordingActions();
            TitleScreen first = new TitleScreen(noSave, "Ada", Difficulty.FRESHMAN, false,
                    new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);
            first.keyPressed(KeyCode.ENTER);
            assertEquals("Ada", noSave.name);
            assertEquals(Difficulty.FRESHMAN, noSave.difficulty);

            first.keyPressed(KeyCode.DOWN);
            first.keyPressed(KeyCode.ENTER);
            assertEquals("Ada", noSave.name);

            RecordingActions withSave = new RecordingActions();
            TitleScreen second = new TitleScreen(withSave, "Grace", Difficulty.UNDERGRADUATE, true,
                    new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);
            second.keyPressed(KeyCode.ENTER);
            assertEquals("continued", withSave.name);

            second.keyPressed(KeyCode.UP);
            second.keyPressed(KeyCode.ENTER);
            assertEquals("Grace", withSave.name);

            second.keyPressed(KeyCode.DOWN);
            second.keyPressed(KeyCode.DOWN);
            second.keyPressed(KeyCode.DOWN);
            second.keyPressed(KeyCode.DOWN);
            second.keyPressed(KeyCode.DOWN);
            second.keyPressed(KeyCode.ENTER);
            assertTrue(withSave.quitCalled);
            return null;
        });
    }

    @Test
    void titleTypingDifficultyAndOverlayKeysAreBounded() throws Exception {
        onFx(() -> {
            RecordingActions actions = new RecordingActions();
            TitleScreen screen = new TitleScreen(actions, "", Difficulty.FRESHMAN, false,
                    new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);

            screen.keyTyped("");
            screen.keyTyped("?");
            screen.keyTyped("Ada!");
            screen.keyTyped("-");
            for (int i = 0; i < 30; i++) {
                screen.keyTyped("x");
            }
            for (int i = 0; i < 5; i++) {
                screen.keyPressed(KeyCode.BACK_SPACE);
            }
            screen.keyPressed(KeyCode.RIGHT);
            screen.keyPressed(KeyCode.RIGHT);
            screen.keyPressed(KeyCode.LEFT);
            screen.keyPressed(KeyCode.LEFT);
            screen.keyPressed(KeyCode.DOWN);
            screen.keyPressed(KeyCode.ENTER);
            assertEquals("A-xxxxxxxxx", actions.name);

            screen.keyPressed(KeyCode.ESCAPE);
            assertTrue(actions.quitCalled);
            return null;
        });
    }

    private static <T> T onFx(java.util.concurrent.Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }

    private static final class RecordingActions implements TitleScreen.Actions {
        private String name;
        private Difficulty difficulty;
        private boolean quitCalled;

        @Override
        public void newGame(String name, Difficulty difficulty) {
            this.name = name;
            this.difficulty = difficulty;
        }

        @Override
        public void tutorial(String name) {
            this.name = name;
        }

        @Override
        public void continueGame() {
            name = "continued";
        }

        @Override
        public void quit() {
            quitCalled = true;
        }
    }
}
