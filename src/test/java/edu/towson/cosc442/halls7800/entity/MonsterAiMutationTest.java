package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAiMutationTest {

    @Test
    void visibilityRequiresBothRangeAndUnblockedLineOfSight() {
        GameSession game = game("#########", "#@......#", "#.......#", "#########");
        Monster nearby = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false);

        assertTrue(MonsterAi.canSee(nearby, game.player(), game.floor()));

        GameSession beyondRange = game("##############", "#@...........#", "##############");
        Monster distant = new Monster(MonsterType.GIANT_RAT, new Position(12, 1), false);
        assertFalse(MonsterAi.canSee(distant, beyondRange.player(), beyondRange.floor()));

        GameSession blocked = game("#########", "#@#....##", "#########");
        Monster behindWall = new Monster(MonsterType.GIANT_RAT, new Position(4, 1), false);
        assertFalse(MonsterAi.canSee(behindWall, blocked.player(), blocked.floor()));
    }

    @Test
    void visibleWanderingMonsterSwitchesToHuntingAndApproachesThePlayer() {
        GameSession game = game("#########", "#@......#", "#.......#", "#########");
        Monster monster = add(game, MonsterType.GIANT_RAT, new Position(5, 1));
        Position before = monster.position();

        MonsterAi.takeTurn(monster, game);

        assertEquals(Monster.State.HUNTING, monster.state());
        assertNotEquals(before, monster.position());
        assertEquals(game.player().position(), monster.lastKnownPlayerPosition());
    }

    @Test
    void stationaryMonstersDoNotMoveAndAmbushersWakeWhenAdjacent() {
        GameSession game = game("#########", "#@......#", "#.......#", "#########");
        Monster dummy = add(game, MonsterType.TRAINING_DUMMY, new Position(4, 1));
        Position dummyPosition = dummy.position();
        MonsterAi.takeTurn(dummy, game);
        assertEquals(dummyPosition, dummy.position());
        assertEquals(Monster.State.WANDERING, dummy.state());

        Monster ambusher = add(game, MonsterType.ROOTKIT_LURKER, new Position(2, 1));
        assertTrue(ambusher.isAsleep());
        MonsterAi.takeTurn(ambusher, game);
        assertEquals(Monster.State.HUNTING, ambusher.state());
        assertFalse(ambusher.isAsleep());
    }

    @Test
    void rangedMonsterAttacksFromRangeInsteadOfClosingTheDistance() {
        GameSession game = game("#########", "#@......#", "#.......#", "#########");
        Monster archer = add(game, MonsterType.RECURSIVE_BOLTER, new Position(4, 1));
        Position before = archer.position();

        MonsterAi.takeTurn(archer, game);

        assertEquals(Monster.State.HUNTING, archer.state());
        assertEquals(before, archer.position());
        assertEquals(game.player().position(), archer.lastKnownPlayerPosition());
    }

    @Test
    void monsterGivesUpWhenItsLastKnownPositionIsReachedWithoutSeeingThePlayer() {
        GameSession game = game("#########", "#@#....##", "#########");
        Monster monster = add(game, MonsterType.GIANT_RAT, new Position(4, 1));
        monster.setState(Monster.State.HUNTING);
        monster.setLastKnownPlayerPosition(monster.position());

        MonsterAi.takeTurn(monster, game);

        assertEquals(Monster.State.WANDERING, monster.state());
        assertNull(monster.lastKnownPlayerPosition());
    }

    @Test
    void badlyHurtFleeingTypeRunsAwayAndFearCountsDown() {
        GameSession game = game("#########", "#@......#", "#.......#", "#########");
        Monster monster = add(game, MonsterType.SYNTAX_ERROR_SPRITE, new Position(3, 1));
        monster.setState(Monster.State.HUNTING);
        monster.takeDamage(6);
        Position before = monster.position();

        MonsterAi.takeTurn(monster, game);

        assertEquals(Monster.State.FLEEING, monster.state());
        assertNotEquals(before, monster.position());

        monster.frighten(2);
        MonsterAi.takeTurn(monster, game);
        assertEquals(1, monster.fearTurns());
    }

    private static Monster add(GameSession game, MonsterType type, Position position) {
        Monster monster = new Monster(type, position, false);
        game.addMonster(monster);
        return monster;
    }

    private static GameSession game(String... layout) {
        return new GameSession(25L, new FixedFloorSource().add("Test", layout),
                "Tester", Difficulty.UNDERGRADUATE);
    }
}
