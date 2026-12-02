package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.ArrayList;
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
        assertTrue(game.messages().lastText().contains("wall"));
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
        Monster monster = new Monster(MonsterType.MUTANT, new Position(2, 1), false);
        game.quests().get(Quest.Id.MUTATION_TRIAL).start();
        game.addMonster(monster);

        assertTrue(game.scheduler().contains(monster));
        game.killMonster(monster, game.player());

        assertFalse(game.monsters().contains(monster));
        assertFalse(game.scheduler().contains(monster));
        assertEquals(1, game.player().kills());
        assertEquals(1, game.stats().totalKills());
        assertEquals(monster.type().experience(), game.player().experience());
        assertEquals(1, game.quests().mutantsKilled());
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

    @Test
    void shopActionsAreFreeAndRejectClosedShopOrInsufficientGold() {
        int initialGold = game.player().gold();
        int initialStock = game.shop().stock().size();

        assertEquals("The shop is closed.", game.buy(0));
        assertEquals(initialGold, game.player().gold());
        assertEquals(initialStock, game.shop().stock().size());

        game.openShop();
        String rejected = game.buy(0);

        assertTrue(rejected.contains("Come back when the purse is heavier"));
        assertEquals(initialGold, game.player().gold());
        assertEquals(initialStock, game.shop().stock().size());
        assertEquals(0, game.turn());
    }

    @Test
    void successfulShopPurchaseAndInvalidSalePreserveTheirObservableResults() {
        game.player().addGold(1000);
        game.openShop();
        int initialStock = game.shop().stock().size();
        int healingPotionsBefore = game.player().inventory().ofType(Potion.class).stream()
                .filter(potion -> potion.kind() == Potion.Kind.HEALING)
                .mapToInt(Potion::quantity)
                .sum();
        int initialGold = game.player().gold();

        String purchase = game.buy(0);

        assertTrue(purchase.startsWith("You buy"));
        assertEquals(initialStock - 1, game.shop().stock().size());
        int healingPotionsAfter = game.player().inventory().ofType(Potion.class).stream()
                .filter(potion -> potion.kind() == Potion.Kind.HEALING)
                .mapToInt(Potion::quantity)
                .sum();
        assertEquals(healingPotionsBefore + 1, healingPotionsAfter);
        assertTrue(game.player().gold() < initialGold);
        assertEquals(0, game.turn());

        int stockAfterPurchase = game.shop().stock().size();
        int goldAfterPurchase = game.player().gold();
        String invalidSale = game.sell(-1);
        assertTrue(invalidSale.contains("don't have that item"));
        assertEquals(stockAfterPurchase, game.shop().stock().size());
        assertEquals(goldAfterPurchase, game.player().gold());
        assertEquals(0, game.turn());
    }

    @Test
    void companionCanBeRecruitedOnlyOnceAndReturnsAfterResting() {
        assertTrue(game.recruitCompanion());
        assertTrue(game.companion() != null);
        assertFalse(game.recruitCompanion());
        Position playerPosition = game.player().position();
        assertNotEquals(playerPosition, game.companion().position());
        assertTrue(game.floor().isPassable(game.companion().position()));
        assertTrue(game.scheduler().contains(game.companion()));
        var companion = game.companion();

        game.companionKnockedOut();

        assertTrue(game.isCompanionResting());
        assertTrue(game.companion() == null);
        assertFalse(game.scheduler().contains(companion));
        assertFalse(game.recruitCompanion());

        game.changeFloor(1);
        game.changeFloor(0);

        assertFalse(game.isCompanionResting());
        assertTrue(game.companion() != null);
        assertNotEquals(game.player().position(), game.companion().position());
        assertTrue(game.scheduler().contains(game.companion()));
    }

    @Test
    void explicitPlayerDeathEndsTheRunAndRecordsTheCause() {
        game.playerKilled("caught in a test");

        assertEquals(GamePhase.DEAD, game.phase());
        assertEquals("caught in a test", game.stats().causeOfDeath());
        assertFalse(game.submit(new WaitCommand()).performed());
        assertEquals(0, game.turn());
    }

    @Test
    void carryingTheDiplomaOutOfTheAtriumWinsAndCompletesItsQuest() {
        GameSession finale = new GameSession(2L,
                new FixedFloorSource().add("Atrium", "######", "#<..@#", "######"),
                "Tester");
        finale.player().setPosition(new Position(1, 1));
        finale.player().inventory().add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));

        CommandResult result = finale.submit(StairsCommand.ascend());

        assertTrue(result.performed());
        assertEquals(GamePhase.VICTORY, finale.phase());
        assertEquals(Quest.State.COMPLETED, finale.quests().state(Quest.Id.DIPLOMA));
    }

    @Test
    void freshmanRunInitializesBonusSuppliesVisibilityAndWelcomeMessage() {
        FixedFloorSource source = new FixedFloorSource() {
            @Override
            public FloorContents populate(Floor floor) {
                FloorContents contents = new FloorContents();
                contents.addMonster(new Monster(MonsterType.OFF_BY_ONE_GOBLIN,
                        new Position(4, 1), false));
                return contents;
            }

            @Override
            public String welcomeMessage() {
                return "Welcome to the test floor.";
            }
        }.add("Hub",
                "#######",
                "#@.+.>#",
                "#######");

        GameSession freshman = new GameSession(12L, source, "Tester", Difficulty.FRESHMAN);

        assertEquals(40, freshman.player().maxHp());
        assertEquals(40, freshman.player().hp());
        assertEquals(2, freshman.player().inventory().ofType(Potion.class).stream()
                .filter(potion -> potion.kind() == Potion.Kind.HEALING)
                .mapToInt(Potion::quantity)
                .sum());
        assertTrue(freshman.player().weapon() != null);
        assertTrue(freshman.player().wornArmor() != null);
        assertTrue(freshman.floor().isVisible(freshman.player().position()));
        assertTrue(freshman.scheduler().contains(freshman.monsters().get(0)));
        assertEquals("Welcome to the test floor.", freshman.messages().lastText());
    }

    @Test
    void completedTurnsTickPoisonAndFireWithoutNaturalRegeneration() {
        Position grass = new Position(2, 1);
        game.player().takeDamage(5);
        game.player().applyEffect(EffectType.POISONED, 8, 1);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        game.contents().addFire(grass, 10);
        List<GameEvent> events = new ArrayList<>();
        game.events().subscribe(events::add);

        for (int i = 0; i < 6; i++) {
            assertTrue(game.submit(new WaitCommand()).performed());
        }

        assertEquals(19, game.player().hp());
        assertEquals(4, game.contents().fireAt(grass));
        assertEquals(6, game.turn());
        assertEquals(600, game.scheduler().now());
        assertEquals(6, events.stream().filter(event -> event.type() == GameEvent.Type.TURN_ENDED).count());
        assertTrue(events.stream().anyMatch(event -> event.type() == GameEvent.Type.MESSAGE
                && event.message().contains("poison damage")));
    }

    @Test
    void lethalPoisonEndsTheRunWithTheCorrectCauseAndGameOverEvent() {
        game.player().takeDamage(game.player().hp() - 1);
        game.player().applyEffect(EffectType.POISONED, 1, 1);
        List<GameEvent> events = new ArrayList<>();
        game.events().subscribe(events::add);

        assertTrue(game.submit(new WaitCommand()).performed());

        assertEquals(GamePhase.DEAD, game.phase());
        assertEquals("overcome by poison", game.stats().causeOfDeath());
        assertTrue(events.stream().anyMatch(event -> event.type() == GameEvent.Type.GAME_OVER
                && event.message().contains("overcome by poison")));
        assertFalse(events.stream().anyMatch(event -> event.type() == GameEvent.Type.TURN_ENDED));
    }

    @Test
    void movingOntoGoldCollectsItAndLeavesOtherItemsForInspection() {
        Position destination = new Position(2, 1);
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        game.placeItem(destination, new Gold(7));
        game.placeItem(destination, potion);
        List<GameEvent> events = new ArrayList<>();
        game.events().subscribe(events::add);

        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());

        assertEquals(7, game.player().gold());
        assertEquals(7, game.stats().goldCollected());
        assertEquals(List.of(potion), game.itemsAt(destination));
        assertTrue(events.stream().anyMatch(event -> event.type() == GameEvent.Type.GOLD_PICKED_UP
                && destination.equals(event.position())));
        assertTrue(events.stream().anyMatch(event -> event.type() == GameEvent.Type.PLAYER_MOVED
                && destination.equals(event.position())));
        assertTrue(game.messages().lastText().startsWith("You see "));
    }

    @Test
    void movingOntoWaterExtinguishesBurningAndReportsTheInteraction() {
        Position water = new Position(2, 1);
        game.floor().setTerrain(water, Terrain.WATER);
        game.player().applyEffect(EffectType.BURNING, 3, 2);

        game.moveCreature(game.player(), water);

        assertFalse(game.player().effects().has(EffectType.BURNING));
        assertTrue(game.player().effects().has(EffectType.WET));
        assertTrue(game.messages().lastText().contains("douse the flames"));
    }

    @Test
    void changingFloorsRestoresArrivalStateAndRejectsMissingDepths() {
        List<GameEvent> events = new ArrayList<>();
        game.events().subscribe(events::add);

        game.changeFloor(1);

        assertEquals(1, game.depth());
        assertEquals(new Position(1, 1), game.player().position());
        assertEquals(1, game.deepestReached());
        assertEquals(1, game.deepestDepth());
        assertEquals(game.floor(), game.visitedFloor(1));
        assertEquals(2, game.visitedDepths().size());

        game.changeFloor(0);

        assertEquals(0, game.depth());
        assertEquals(new Position(5, 1), game.player().position());
        assertEquals(1, game.deepestReached());
        assertEquals(2, events.stream().filter(event -> event.type() == GameEvent.Type.FLOOR_CHANGED).count());
        assertThrows(IllegalArgumentException.class, () -> game.changeFloor(2));
        assertEquals(0, game.depth());
    }

    @Test
    void changingSightRadiusValidatesInputAndRefreshesVisibility() {
        Position nearby = new Position(2, 1);
        assertTrue(game.floor().isVisible(nearby));

        game.setSightRadius(0);

        assertEquals(0, game.sightRadius());
        assertTrue(game.floor().isVisible(game.player().position()));
        assertFalse(game.floor().isVisible(nearby));
        assertThrows(IllegalArgumentException.class, () -> game.setSightRadius(-1));
        assertEquals(0, game.sightRadius());
    }
}
