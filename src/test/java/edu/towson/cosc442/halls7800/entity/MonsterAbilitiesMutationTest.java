package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAbilitiesMutationTest {

    private static final AttackResult HIT = new AttackResult(true, false, 1, 0, false, false, null);
    private static final AttackResult MISS = AttackResult.miss();

    @Test
    void splittingMonsterCreatesAnAlertedEqualHpChildOnlyAfterPositiveDamage() {
        GameSession game = game();
        Monster parent = addMonster(game, MonsterType.MEMORY_LEAK_OOZE, new Position(3, 1));

        MonsterAbilities.afterHit(game, parent, MISS);
        assertEquals(1, game.monsters().size());

        parent.takeDamage(2);
        MonsterAbilities.afterHit(game, parent, HIT);

        assertEquals(2, game.monsters().size());
        Monster child = game.monsters().stream().filter(monster -> monster != parent).findFirst().orElseThrow();
        assertEquals(8, parent.hp());
        assertEquals(8, child.hp());
        assertEquals(1, parent.generation());
        assertEquals(1, child.generation());
        assertEquals(Monster.State.HUNTING, child.state());
        assertEquals(game.player().position(), child.lastKnownPlayerPosition());
        assertFalse(parent.position().equals(child.position()));
    }

    @Test
    void splittingStopsAtGenerationLimitAndWhenMonsterHasTooLittleHealth() {
        GameSession game = game();
        Monster capped = addMonster(game, MonsterType.MEMORY_LEAK_OOZE, new Position(3, 1));
        capped.setGeneration(MonsterAbilities.MAX_SPLIT_GENERATIONS);
        MonsterAbilities.afterHit(game, capped, HIT);
        assertEquals(1, game.monsters().size());

        GameSession weakGame = game();
        Monster weak = addMonster(weakGame, MonsterType.MEMORY_LEAK_OOZE, new Position(3, 1));
        weak.takeDamage(weak.hp() - MonsterAbilities.MIN_SPLIT_HP + 1);
        MonsterAbilities.afterHit(weakGame, weak, HIT);
        assertEquals(1, weakGame.monsters().size());
    }

    @Test
    void thiefStealsDepthScaledGoldOnceAndFlees() {
        GameSession game = game();
        Monster thief = addMonster(game, MonsterType.SESSION_HIJACKER, new Position(3, 1));
        game.player().addGold(50);

        MonsterAbilities.afterHittingPlayer(game, thief, MISS);
        assertEquals(50, game.player().gold());
        assertEquals(0, thief.stolenGold());

        MonsterAbilities.afterHittingPlayer(game, thief, HIT);
        assertEquals(35, game.player().gold());
        assertEquals(15, thief.stolenGold());
        assertEquals(MonsterAbilities.THIEF_FLEE_TURNS, thief.fearTurns());
        assertEquals(Monster.State.FLEEING, thief.state());

        MonsterAbilities.afterHittingPlayer(game, thief, HIT);
        assertEquals(35, game.player().gold());
        assertEquals(15, thief.stolenGold());
    }

    @Test
    void thiefWithNoGoldDoesNotStartFleeing() {
        GameSession game = game();
        Monster thief = addMonster(game, MonsterType.SESSION_HIJACKER, new Position(3, 1));

        MonsterAbilities.afterHittingPlayer(game, thief, HIT);

        assertEquals(0, game.player().gold());
        assertEquals(0, thief.stolenGold());
        assertEquals(0, thief.fearTurns());
        assertNull(thief.lastKnownPlayerPosition());
    }

    private static GameSession game() {
        return new GameSession(7L,
                new FixedFloorSource().add("Test", "#######", "#@....#", "#######"),
                "Tester", Difficulty.UNDERGRADUATE);
    }

    private static Monster addMonster(GameSession game, MonsterType type, Position position) {
        Monster monster = new Monster(type, position, false);
        game.addMonster(monster);
        return monster;
    }
}
