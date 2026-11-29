package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ExaminerTest {

    @Test
    void describesThePlayerAndVisibleMonsterWithoutTakingATurn() {
        GameSession game = new GameSession(16L,
                new FixedFloorSource().add("Test floor", "#########", "#@.....>#", "#########"),
                "Tester");
        Position monsterPosition = new Position(4, 1);
        game.addMonster(new Monster(MonsterType.OFF_BY_ONE_GOBLIN, monsterPosition, false));
        game.refreshVisibility();
        int turnBeforeLook = game.turn();

        String playerDescription = Examiner.describe(game, game.player().position());
        String monsterDescription = Examiner.describe(game, monsterPosition);

        assertTrue(playerDescription.contains("Tester"));
        assertTrue(playerDescription.contains("HP"));
        assertTrue(monsterDescription.contains("off-by-one goblin"));
        assertEquals(turnBeforeLook, game.turn());
    }

    @Test
    void describesUnseenPositionsAsUnknown() {
        GameSession game = new GameSession(17L,
                new FixedFloorSource().add("Test floor", "#####", "#@..#", "#####"),
                "Tester");

        assertTrue(Examiner.describe(game, new Position(-1, -1)).contains("haven't seen"));
    }
}
