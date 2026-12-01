package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameSessionTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#######",
                        "#@.+.>#",
                        "#######")
                .add("Below",
                        "#####",
                        "#<..#",
                        "#####");
        game = new GameSession(1L, source, "Tester");
    }

    @Test
    void movingIntoOpenFloorTakesATurn() {
        CommandResult result = game.submit(new MoveCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(new Position(2, 1), game.player().position());
        assertEquals(1, game.turn());
    }

    @Test
    void movingIntoAWallIsRejectedWithoutChangingPositionOrTurn() {
        Position start = game.player().position();

        CommandResult result = game.submit(new MoveCommand(Direction.NORTH));

        assertFalse(result.performed());
        assertEquals(start, game.player().position());
        assertEquals(0, game.turn());
    }

    @Test
    void walkingIntoAClosedDoorOpensIt() {
        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(new Position(3, 1)));
        assertEquals(new Position(2, 1), game.player().position());
    }

    @Test
    void recordsActionsThatConsumeATurnWhileThePlayerIsStunned() {
        Position startingPosition = game.player().position();
        game.player().applyEffect(EffectType.STUNNED, 2, 0);

        CommandResult result = game.submit(new MoveCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(startingPosition, game.player().position());
        assertEquals(List.of("M:EAST"), game.recording());
        assertEquals(List.of("M:EAST"), RunRecord.of(game).actions());
    }

    @Test
    void playerKillCreditsThePlayerAndAwardsExperience() {
        Monster monster = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);
        game.addMonster(monster);

        game.killMonster(monster, game.player());

        assertFalse(game.monsters().contains(monster));
        assertEquals(1, game.player().kills());
        assertEquals(1, game.stats().totalKills());
        assertEquals(monster.type().experience(), game.player().experience());
    }

    @Test
    void environmentalKillDropsStolenGoldWithoutPlayerKillCredit() {
        Monster monster = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);
        monster.setStolenGold(17);
        game.addMonster(monster);

        game.killMonster(monster, null);

        assertTrue(game.contents().itemsAt(monster.position()).stream()
                .anyMatch(item -> item instanceof Gold && item.quantity() == 17));
        assertEquals(0, game.player().kills());
        assertEquals(0, game.stats().totalKills());
    }

    @Test
    void hollowRegistrarDropsDiplomaAndCountsAsBossWhenKilledWithoutPlayerCredit() {
        Monster registrar = new Monster(MonsterType.HOLLOW_REGISTRAR, new Position(2, 1), false);
        game.addMonster(registrar);

        game.killMonster(registrar, null);

        assertTrue(game.contents().itemsAt(registrar.position()).stream()
                .anyMatch(item -> item instanceof QuestItem questItem
                        && questItem.kind() == QuestItem.Kind.DIPLOMA));
        assertEquals(1, game.stats().bossesDefeated());
        assertEquals(0, game.stats().totalKills());
    }
}
