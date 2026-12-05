package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    @Test
    void throwsOneMissileAtVisibleMonster() {
        GameSession game = newGame();
        Position targetPosition = new Position(4, 1);
        Monster target = new Monster(MonsterType.TRAINING_DUMMY, targetPosition, false);
        game.addMonster(target);
        game.refreshVisibility();
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().indexOf(darts);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, darts.quantity());
        assertEquals(1, game.itemsAt(targetPosition).stream()
                .filter(ThrownWeapon.class::isInstance)
                .mapToInt(item -> item.quantity())
                .sum());
        assertFalse(game.messages().lastText().contains("falls short"));
    }

    @Test
    void rejectsThrowWhenThereIsNoTargetInRange() {
        GameSession game = newGame();
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().indexOf(darts);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(2, darts.quantity());
    }

    @Test
    void throwsPoisonPotionAndIdentifiesItWhenTheEffectTakesHold() {
        GameSession game = newGame();
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        Potion potion = new Potion(Potion.Kind.POISON, 2);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        ThrowCommand command = new ThrowCommand(slot);

        assertEquals("T:" + slot, command.encode());
        CommandResult result = command.execute(game);

        assertTrue(result.performed());
        assertEquals(game.player().actionCost(), result.timeCost());
        assertEquals(1, potion.quantity());
        assertTrue(target.effects().has(EffectType.POISONED));
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(2, target.effects().magnitude(EffectType.POISONED));
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(game.player().position(), target.lastKnownPlayerPosition());
        assertTrue(game.itemsAt(target.position()).stream().noneMatch(Potion.class::isInstance));
        assertTrue(result.message().contains("potion of poison"));
    }

    @Test
    void thrownStatusPotionsApplyTheirConfiguredEffects() {
        GameSession game = newGame();
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        Potion confusion = new Potion(Potion.Kind.CONFUSION, 1);
        Potion blindness = new Potion(Potion.Kind.BLINDNESS, 1);
        game.player().inventory().add(confusion);
        game.player().inventory().add(blindness);

        CommandResult confusionResult =
                new ThrowCommand(game.player().inventory().indexOf(confusion)).execute(game);
        CommandResult blindnessResult =
                new ThrowCommand(game.player().inventory().indexOf(blindness)).execute(game);

        assertEquals(8, target.effects().remaining(EffectType.CONFUSED));
        assertEquals(10, target.effects().remaining(EffectType.BLINDED));
        assertTrue(game.identification().isKnown(Potion.Kind.CONFUSION));
        assertTrue(game.identification().isKnown(Potion.Kind.BLINDNESS));
        assertTrue(confusionResult.message().contains("confused"));
        assertTrue(blindnessResult.message().contains("blinded"));
    }

    @Test
    void repeatedThrownPoisonStacksUsingExistingEffectRules() {
        GameSession game = newGame();
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        Potion poison = new Potion(Potion.Kind.POISON, 2);
        game.player().inventory().add(poison);
        int slot = game.player().inventory().indexOf(poison);

        new ThrowCommand(slot).execute(game);
        new ThrowCommand(slot).execute(game);

        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(4, target.effects().magnitude(EffectType.POISONED));
        assertFalse(game.player().inventory().contains(poison));
    }

    @Test
    void beneficialPotionIsWastedAndStillUsesOneTurnAndOneItem() {
        GameSession game = newGame();
        Monster target = addTarget(game, MonsterType.TRAINING_DUMMY, new Position(4, 1));
        Potion vitality = new Potion(Potion.Kind.VITALITY, 2);
        game.player().inventory().add(vitality);
        int slot = game.player().inventory().indexOf(vitality);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(GameRules.NORMAL_ACTION_COST, result.timeCost());
        assertEquals(1, vitality.quantity());
        assertTrue(result.message().contains("wasted"));
        assertFalse(game.identification().isKnown(Potion.Kind.VITALITY));
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(game.player().position(), target.lastKnownPlayerPosition());
        assertTrue(game.itemsAt(target.position()).stream().noneMatch(Potion.class::isInstance));
    }

    @Test
    void potionThrowIsRejectedWhenNoTargetIsInRange() {
        GameSession game = newGame();
        Potion poison = new Potion(Potion.Kind.POISON, 2);
        game.player().inventory().add(poison);
        int slot = game.player().inventory().indexOf(poison);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(2, poison.quantity());
    }

    @Test
    void potionCanTargetAMonsterAtTheMaximumThrowingRange() {
        GameSession game = newGame("###########",
                "#@........#",
                "###########");
        Monster target = addTarget(game, MonsterType.TRAINING_DUMMY, new Position(8, 1));
        Potion potion = new Potion(Potion.Kind.VITALITY, 1);
        game.player().inventory().add(potion);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.performed());
        assertEquals(Monster.State.HUNTING, target.state());
        assertFalse(game.player().inventory().contains(potion));
    }

    @Test
    void equalDistanceTargetsKeepTheFirstMonsterSelected() {
        GameSession game = newGame("#####",
                "#@..#",
                "#...#",
                "#...#",
                "#####");
        Monster first = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(3, 1));
        Monster second = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(1, 3));
        Potion confusion = new Potion(Potion.Kind.CONFUSION, 1);
        game.player().inventory().add(confusion);

        new ThrowCommand(game.player().inventory().indexOf(confusion)).execute(game);

        assertTrue(first.effects().has(EffectType.CONFUSED));
        assertFalse(second.effects().has(EffectType.CONFUSED));
    }

    @Test
    void poisonImmuneMonsterResistsThrownPoisonWithoutIdentifyingIt() {
        GameSession game = newGame();
        Monster target = addTarget(game, MonsterType.TRAINING_DUMMY, new Position(4, 1));
        Potion poison = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(poison);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(poison)).execute(game);

        assertFalse(target.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(result.message().contains("resists"));
    }

    @Test
    void wetOrFireImmuneMonsterResistsFireButTheShatterTileStillIgnites() {
        for (MonsterType type : new MonsterType[] {
                MonsterType.OFF_BY_ONE_GOBLIN, MonsterType.FIREWALL_ELEMENTAL
        }) {
            GameSession game = newGrassTargetGame();
            Monster target = addTarget(game, type, new Position(4, 1));
            if (type == MonsterType.OFF_BY_ONE_GOBLIN) {
                target.applyEffect(EffectType.WET, 5, 0);
            }
            Potion fire = new Potion(Potion.Kind.LIQUID_FIRE, 1);
            game.player().inventory().add(fire);

            CommandResult result = new ThrowCommand(game.player().inventory().indexOf(fire)).execute(game);

            assertFalse(target.effects().has(EffectType.BURNING));
            assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
            assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(target.position()));
            assertTrue(result.message().contains("resists"));
        }
    }

    @Test
    void liquidFireThatFallsShortIgnitesGrassWhereItStops() {
        GameSession game = newGame("#########",
                "#@:.....#",
                "#########");
        Position grass = game.player().position();
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        Potion fire = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        game.player().inventory().add(fire);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(fire)).execute(game);

        assertTrue(result.message().contains("falls short"));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertTrue(game.itemsAt(grass).stream().noneMatch(Potion.class::isInstance));
    }

    @Test
    void liquidFireIgnitesGrassAndBurnsTheMonsterItHits() {
        GameSession game = newGrassTargetGame();
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        Potion fire = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        game.player().inventory().add(fire);

        new ThrowCommand(game.player().inventory().indexOf(fire)).execute(game);

        assertTrue(target.effects().has(EffectType.BURNING));
        assertEquals(4, target.effects().remaining(EffectType.BURNING));
        assertTrue(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(target.position()));
    }

    private static GameSession newGame() {
        return newGame("#########",
                "#@.....>#",
                "#########");
    }

    private static GameSession newGrassTargetGame() {
        return newGame("#########",
                "#@..\"...#",
                "#########");
    }

    private static GameSession newGame(String... layout) {
        return new GameSession(10L,
                new FixedFloorSource().add("Test floor", layout),
                "Tester");
    }

    private static Monster addTarget(GameSession game, MonsterType type, Position position) {
        Monster target = new Monster(type, position, true);
        game.addMonster(target);
        game.refreshVisibility();
        return target;
    }
}
