package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.quest.Quest;
import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {

    @Test
    void appliesRunStatsQuestRewardsDifficultyAndVictoryBonus() {
        GameSession game = game(Difficulty.FRESHMAN);
        game.player().addExperience(40);
        game.stats().addGoldCollected(150);
        game.stats().recordKill(MonsterType.SPAGHETTI_HYDRA);
        game.stats().recordBoss();
        Quest sideQuest = game.quests().get(Quest.Id.CARTOGRAPHY);
        sideQuest.start();
        sideQuest.setProgress(sideQuest.id().goal());
        sideQuest.complete();

        assertEquals(515, ScoreCalculator.score(game));
        game.endGame(GamePhase.VICTORY, "won");
        assertEquals(8_515, ScoreCalculator.score(game));
    }

    @Test
    void tutorialAlwaysScoresZeroAndVictorySpeedBonusNeverGoesBelowZero() {
        GameSession tutorial = new GameSession(7800L, new edu.towson.cosc442.halls7800.gen.TutorialFloorSource(),
                "Tester", Difficulty.GRADUATE);
        tutorial.player().addExperience(100);
        tutorial.stats().addGoldCollected(100);
        assertEquals(0, ScoreCalculator.score(tutorial));

        GameSession game = game(Difficulty.GRADUATE);
        game.endGame(GamePhase.VICTORY, "won");
        assertEquals(8_000, ScoreCalculator.score(game));
    }

    @Test
    void victorySpeedBonusUsesOneTurnAsHalfTurn() {
        GameSession game = game(Difficulty.GRADUATE);
        for (int i = 0; i < 3; i++) {
            assertTrue(game.submit(new WaitCommand()).performed());
        }
        game.endGame(GamePhase.VICTORY, "won");

        assertEquals(7_999, ScoreCalculator.score(game));
    }

    private static GameSession game(Difficulty difficulty) {
        return new GameSession(42L,
                new FixedFloorSource().add("Atrium", "#####", "#@..#", "#####"),
                "Tester", difficulty);
    }
}
