package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Companion;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.ItemCategory;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import edu.towson.cosc442.halls7800.world.Zone;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TileRendererMutationTest {

    @BeforeAll
    static void startJavaFx() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                started.countDown();
            });
        } catch (IllegalStateException alreadyStarted) {
            started.countDown();
        }
        assertTrue(started.await(10, TimeUnit.SECONDS), "JavaFX toolkit did not start");
    }

    @Test
    void terrainPaletteAndLightingRenderDistinctExpectedColors() throws Exception {
        WritableImage image = onFx(() -> {
            Canvas canvas = new Canvas(512, 256);
            GraphicsContext g = canvas.getGraphicsContext2D();
            TileRenderer.clear(g, 512, 256);
            TileRenderer.usePalette(Zone.ATRIUM);
            TileRenderer.drawTerrain(g, Terrain.FLOOR, 0, 0, 32, 3, false);
            TileRenderer.drawTerrain(g, Terrain.WATER, 40, 0, 32, 3, false);
            TileRenderer.drawTerrain(g, Terrain.CHASM, 80, 0, 32, 3, false);
            TileRenderer.drawTerrain(g, Terrain.WALL, 120, 0, 32, 3, false);

            for (Zone zone : Zone.values()) {
                TileRenderer.usePalette(zone);
                TileRenderer.drawTerrain(g, Terrain.FLOOR, 0, 40 + zone.ordinal() * 32, 32, zone.ordinal(), false);
            }
            for (Terrain terrain : Terrain.values()) {
                TileRenderer.drawTerrain(g, terrain, 160 + (terrain.ordinal() % 8) * 40,
                        40 + (terrain.ordinal() / 8) * 40, 32, terrain.ordinal() * 7, true);
            }

            TileRenderer.usePalette(Zone.ATRIUM);
            TileRenderer.drawTerrain(g, Terrain.FLOOR, 400, 0, 32, 3, false);
            TileRenderer.shade(g, 400, 0, 32, 1, false);
            g.setFill(Color.WHITE);
            g.fillRect(440, 0, 32, 32);
            TileRenderer.shade(g, 440, 0, 32, 0, false);
            g.setFill(Color.WHITE);
            g.fillRect(480, 0, 32, 32);
            TileRenderer.shade(g, 480, 0, 32, 1, true);
            return canvas.snapshot(null, null);
        });

        Color background = image.getPixelReader().getColor(300, 240);
        assertEquals(Color.web("#07070c"), background);
        Color floor = image.getPixelReader().getColor(16, 16);
        Color water = image.getPixelReader().getColor(56, 16);
        Color chasm = image.getPixelReader().getColor(96, 16);
        Color wall = image.getPixelReader().getColor(136, 16);
        assertNotEquals(floor, water);
        assertNotEquals(floor, chasm);
        assertNotEquals(floor, wall);
        assertTrue(water.getBlue() > water.getRed());
        assertTrue(chasm.getRed() < floor.getRed());
        assertEquals(floor, image.getPixelReader().getColor(416, 16));
        assertTrue(Math.abs(image.getPixelReader().getColor(456, 16).getRed() - 0.4) < 0.02);
        assertNotEquals(floor, image.getPixelReader().getColor(496, 16));
        assertEquals(6_915_276_782_474_721_789L, pixelSignature(image, 0, 0, 512, 256));
    }

    @Test
    void everyItemCreatureAndSpecialEffectHasVisibleCanvasOutput() throws Exception {
        WritableImage image = onFx(() -> {
            Canvas canvas = new Canvas(640, 384);
            GraphicsContext g = canvas.getGraphicsContext2D();
            TileRenderer.clear(g, 640, 384);
            TileRenderer.drawPlayer(g, 0, 0, 40);

            Monster awake = new Monster(MonsterType.GIANT_RAT, new Position(0, 0), false);
            TileRenderer.drawMonster(g, awake, 48, 0, 40);
            awake.takeDamage(1);
            TileRenderer.drawMonster(g, awake, 96, 0, 40);
            TileRenderer.drawMonster(g, new Monster(MonsterType.SPAGHETTI_HYDRA,
                    new Position(0, 0), false), 144, 0, 40);
            TileRenderer.drawMonster(g, new Monster(MonsterType.GIANT_RAT,
                    new Position(0, 0), true), 192, 0, 40);
            TileRenderer.drawCompanion(g, new Companion(new Position(0, 0)), 240, 0, 40);

            int column = 0;
            for (Npc.Role role : Npc.Role.values()) {
                TileRenderer.drawNpc(g, new Npc(role, new Position(0, 0)), column * 48, 48, 40);
                column++;
            }
            column = 0;
            for (ItemCategory category : ItemCategory.values()) {
                TileRenderer.drawItem(g, category, column * 48, 96, 40);
                column++;
            }
            TileRenderer.drawFire(g, 0, 144, 40, 1);
            TileRenderer.drawFire(g, 48, 144, 40, 2);
            column = 0;
            for (Trap.Type type : Trap.Type.values()) {
                TileRenderer.drawTrap(g, new Trap(type, true), column * 48, 192, 40);
                column++;
            }
            return canvas.snapshot(null, null);
        });

        assertTileHasPaint(image, 0, 0);
        assertTileHasPaint(image, 48, 0);
        assertTileHasPaint(image, 96, 0);
        assertTileHasPaint(image, 144, 0);
        assertTileHasPaint(image, 192, 0);
        assertTileHasPaint(image, 240, 0);
        for (int x = 0; x < Npc.Role.values().length; x++) {
            assertTileHasPaint(image, x * 48, 48);
        }
        for (int x = 0; x < ItemCategory.values().length; x++) {
            assertTileHasPaint(image, x * 48, 96);
        }
        assertTileHasPaint(image, 0, 144);
        assertTileHasPaint(image, 48, 144);
        for (int x = 0; x < Trap.Type.values().length; x++) {
            assertTileHasPaint(image, x * 48, 192);
        }
        assertEquals(5_165_888_865_452_419_767L, pixelSignature(image, 0, 0, 640, 384));
    }

    @Test
    void tileHashIsStableButVariesAcrossCoordinates() {
        assertEquals(TileRenderer.hash(12, 34), TileRenderer.hash(12, 34));
        assertNotEquals(TileRenderer.hash(12, 34), TileRenderer.hash(13, 34));
        assertTrue(TileRenderer.hash(-3, 5) >= 0);
    }

    @Test
    void symbolLegendRendersItsThreeColumnLayout() throws Exception {
        WritableImage image = onFx(() -> {
            Canvas canvas = new Canvas(960, 720);
            GraphicsContext g = canvas.getGraphicsContext2D();
            TileRenderer.clear(g, 960, 720);
            TileRenderer.usePalette(Zone.ATRIUM);
            SymbolLegend.draw(g, 960, 720);
            return canvas.snapshot(null, null);
        });

        assertEquals(-3_213_583_968_653_458_678L, pixelSignature(image, 0, 0, 960, 720));
    }

    private static void assertTileHasPaint(WritableImage image, int x, int y) {
        boolean foundPaint = false;
        Color background = Color.web("#07070c");
        for (int px = x; px < x + 40; px++) {
            for (int py = y; py < y + 40; py++) {
                if (!background.equals(image.getPixelReader().getColor(px, py))) {
                    foundPaint = true;
                    break;
                }
            }
            if (foundPaint) {
                break;
            }
        }
        assertTrue(foundPaint, "Expected visible drawing in tile at " + x + "," + y);
    }

    private static long pixelSignature(WritableImage image, int x, int y, int width, int height) {
        long signature = 1_469_598_103_934_665_603L;
        for (int py = y; py < y + height; py++) {
            for (int px = x; px < x + width; px++) {
                signature ^= image.getPixelReader().getArgb(px, py);
                signature *= 1_099_511_628_211L;
            }
        }
        return signature;
    }

    private static <T> T onFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }
}
