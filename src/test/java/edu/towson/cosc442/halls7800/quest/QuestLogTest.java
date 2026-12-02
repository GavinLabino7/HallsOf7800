package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countsEveryPageInAStackAndReopensQuestWhenOneIsRemoved() {
        GameSession game = new GameSession(16L,
                new FixedFloorSource().add("Atrium", "#####", "#@..#", "#####"),
                "Tester");
        Quest requirements = game.quests().get(Quest.Id.LOST_REQUIREMENTS);
        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3);
        requirements.start();
        assertTrue(game.player().inventory().add(pages));

        game.quests().update(game);

        assertEquals(3, requirements.progress());
        assertEquals(Quest.State.READY, requirements.state());

        game.player().inventory().removeOne(pages);
        game.quests().update(game);

        assertEquals(2, requirements.progress());
        assertEquals(Quest.State.ACTIVE, requirements.state());
    }

    @Test
    void mutationTrialProgressOnlyCountsMutantsAfterTheQuestStarts() {
        GameSession game = gameWithThreeFloors();
        Quest trial = game.quests().get(Quest.Id.MUTATION_TRIAL);

        game.quests().onMonsterKilled(MonsterType.MUTANT);
        assertEquals(0, game.quests().mutantsKilled());

        trial.start();
        game.quests().onMonsterKilled(MonsterType.OFF_BY_ONE_GOBLIN);
        game.quests().onMonsterKilled(MonsterType.MUTANT);
        game.quests().onMonsterKilled(MonsterType.MUTANT);
        game.quests().onMonsterKilled(MonsterType.MUTANT);
        game.quests().update(game);

        assertEquals(3, trial.progress());
        assertEquals(Quest.State.READY, trial.state());
    }

    @Test
    void cartographyCountsMostlyExploredVisitedFloorsButNotTheAtrium() {
        GameSession game = gameWithThreeFloors();
        Quest cartography = game.quests().get(Quest.Id.CARTOGRAPHY);
        cartography.start();

        game.quests().update(game);
        assertEquals(0, cartography.progress());

        game.changeFloor(1);
        Floor firstFloor = game.visitedFloor(1);
        firstFloor.updateVisibility(openPositions(firstFloor));
        game.quests().update(game);

        assertEquals(1, cartography.progress());
        assertEquals(Quest.State.ACTIVE, cartography.state());
    }

    private static GameSession gameWithThreeFloors() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#######", "#@....#", "#.....#", "#######")
                .add("Floor one", "#######", "#@....#", "#.....#", "#######")
                .add("Floor two", "#######", "#@....#", "#.....#", "#######");
        return new GameSession(21L, source, "Tester");
    }

    private static List<Position> openPositions(Floor floor) {
        List<Position> positions = new ArrayList<>();
        for (int y = 0; y < floor.height(); y++) {
            for (int x = 0; x < floor.width(); x++) {
                Position position = new Position(x, y);
                if (!floor.terrainAt(position).isSolid()) {
                    positions.add(position);
                }
            }
        }
        return positions;
    }
}
