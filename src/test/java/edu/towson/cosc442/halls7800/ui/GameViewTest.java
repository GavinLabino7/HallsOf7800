package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.ui.audio.AudioPlayer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GameViewTest {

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
    void refreshAndEveryKeyModeRunWithoutThrowing() throws Exception {
        onFx(() -> {
            GameSession game = new GameSession(42L,
                    new FixedFloorSource().add("Test", "#####", "#@..#", "#####"), "Ada");
            RecordingListener listener = new RecordingListener();
            AudioPlayer audio = new AudioPlayer();
            GameView view = new GameView(game, listener, audio);
            view.resize(1024, 640);
            view.refresh();

            view.keyPressed(KeyCode.F1);
            view.keyPressed(KeyCode.TAB);
            view.keyPressed(KeyCode.J);
            view.keyPressed(KeyCode.L);
            view.keyPressed(KeyCode.RIGHT);
            view.keyPressed(KeyCode.L);
            view.keyPressed(KeyCode.M);
            view.keyPressed(KeyCode.N);
            view.keyPressed(KeyCode.U);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.R);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.T);
            view.keyTyped(">");
            view.keyTyped("?");
            view.keyTyped(" ");
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.ESCAPE);

            assertTrue(listener.quitCalled);
            audio.close();
            return null;
        });
    }

    @Test
    void shopHelpJournalLookPerkAndEndStatesExerciseViewBehavior() throws Exception {
        onFx(() -> {
            GameSession game = new GameSession(42L,
                    new FixedFloorSource().add("Test", "#####", "#@..#", "#####"), "Ada");
            RecordingListener listener = new RecordingListener();
            AudioPlayer audio = new AudioPlayer();
            GameView view = new GameView(game, listener, audio);
            view.resize(1024, 640);

            game.openShop();
            assertTrue(game.isShopOpen());
            view.refresh();
            view.keyPressed(KeyCode.TAB);
            view.keyPressed(KeyCode.A);
            view.keyPressed(KeyCode.TAB);
            view.keyPressed(KeyCode.Z);
            view.keyPressed(KeyCode.ESCAPE);
            assertFalse(game.isShopOpen());

            view.keyPressed(KeyCode.F1);
            view.keyPressed(KeyCode.TAB);
            view.keyPressed(KeyCode.ESCAPE);
            assertFalse(listener.quitCalled);
            view.keyPressed(KeyCode.ESCAPE);
            assertTrue(listener.quitCalled);

            view.keyPressed(KeyCode.J);
            view.keyTyped("?");
            view.keyPressed(KeyCode.L);
            view.keyPressed(KeyCode.W);
            view.keyPressed(KeyCode.ESCAPE);

            game.endGame(edu.towson.cosc442.halls7800.engine.GamePhase.DEAD, "Test defeat");
            view.refresh();
            view.keyPressed(KeyCode.ENTER);
            assertTrue(listener.finishedCalled);

            audio.close();
            return null;
        });
    }

    @Test
    void itemPromptsAndTypedCommandsPreserveGameTurns() throws Exception {
        onFx(() -> {
            GameSession game = new GameSession(42L,
                    new FixedFloorSource().add("Test", "#####", "#@..#", "#####"), "Ada");
            RecordingListener listener = new RecordingListener();
            AudioPlayer audio = new AudioPlayer();
            GameView view = new GameView(game, listener, audio);
            view.resize(800, 600);
            view.refresh();

            int turnBefore = game.turn();
            view.keyPressed(KeyCode.U);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.R);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.T);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.SPACE);
            view.keyTyped(">");
            view.keyTyped("<");
            view.keyTyped("?");
            view.keyTyped("");
            view.refresh();

            assertTrue(game.turn() >= turnBefore);
            assertTrue(listener.quitCalled == false);
            audio.close();
            return null;
        });
    }

    private static <T> T onFx(java.util.concurrent.Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }

    private static final class RecordingListener implements GameView.Listener {
        private boolean quitCalled;
        private boolean finishedCalled;

        @Override
        public void quitToTitle(GameSession session) {
            quitCalled = true;
        }

        @Override
        public void runFinished(GameSession session) {
            finishedCalled = true;
        }
    }
}
