package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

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
        for (Terrain terrain : Terrain.values()) {
            int x = 160 + (terrain.ordinal() % 8) * 40;
            int y = 40 + (terrain.ordinal() / 8) * 40;
            assertTileHasPaint(image, x, y);
            if (terrain != Terrain.FLOOR) {
                assertTilesDiffer(image, 160, 40, x, y);
            }
        }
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
            if (x > 0) {
                assertTilesDiffer(image, (x - 1) * 48, 96, x * 48, 96);
            }
        }
        assertTileHasPaint(image, 0, 144);
        assertTileHasPaint(image, 48, 144);
        assertTilesDiffer(image, 0, 144, 48, 144);
        for (int x = 0; x < Trap.Type.values().length; x++) {
            assertTileHasPaint(image, x * 48, 192);
        }
        assertTilesDiffer(image, 48, 0, 96, 0);
        assertTilesDiffer(image, 48, 0, 192, 0);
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

        Color panel = image.getPixelReader().getColor(920, 680);
        assertRegionHasInk(image, 40, 64, 280, 34, panel);
        assertRegionHasInk(image, 333, 64, 280, 34, panel);
        assertRegionHasInk(image, 626, 64, 280, 34, panel);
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

    private static void assertTilesDiffer(WritableImage image, int x1, int y1, int x2, int y2) {
        for (int y = 0; y < 40; y++) {
            for (int x = 0; x < 40; x++) {
                if (image.getPixelReader().getArgb(x1 + x, y1 + y)
                        != image.getPixelReader().getArgb(x2 + x, y2 + y)) {
                    return;
                }
            }
        }
        fail("Expected different tile output at " + x1 + "," + y1 + " and " + x2 + "," + y2);
    }

    private static void assertRegionHasInk(WritableImage image, int x, int y, int width, int height,
                                           Color background) {
        for (int py = y; py < y + height; py++) {
            for (int px = x; px < x + width; px++) {
                if (!background.equals(image.getPixelReader().getColor(px, py))) {
                    return;
                }
            }
        }
        fail("Expected content in region at " + x + "," + y);
    }

    private static <T> T onFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }
}
