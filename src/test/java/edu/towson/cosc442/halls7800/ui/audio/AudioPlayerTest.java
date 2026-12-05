package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.engine.GameEvent;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AudioPlayerTest {

    @Test
    void mapsGameEventsToTheCorrespondingSoundEffects() {
        Map<GameEvent.Type, Sound> sounds = Map.ofEntries(
                Map.entry(GameEvent.Type.ATTACK_HIT, Sound.HIT),
                Map.entry(GameEvent.Type.ATTACK_MISSED, Sound.MISS),
                Map.entry(GameEvent.Type.PLAYER_HURT, Sound.HURT),
                Map.entry(GameEvent.Type.CREATURE_DIED, Sound.MONSTER_DIES),
                Map.entry(GameEvent.Type.BOSS_DEFEATED, Sound.BOSS_DIES),
                Map.entry(GameEvent.Type.BOSS_AWAKENED, Sound.BOSS_ROAR),
                Map.entry(GameEvent.Type.ITEM_PICKED_UP, Sound.PICKUP),
                Map.entry(GameEvent.Type.GOLD_PICKED_UP, Sound.GOLD),
                Map.entry(GameEvent.Type.POTION_DRUNK, Sound.POTION),
                Map.entry(GameEvent.Type.SCROLL_READ, Sound.SCROLL),
                Map.entry(GameEvent.Type.FOOD_EATEN, Sound.FOOD),
                Map.entry(GameEvent.Type.ITEM_EQUIPPED, Sound.EQUIP),
                Map.entry(GameEvent.Type.WAND_ZAPPED, Sound.ZAP),
                Map.entry(GameEvent.Type.TRAP_TRIGGERED, Sound.TRAP),
                Map.entry(GameEvent.Type.LEVEL_UP, Sound.LEVEL_UP),
                Map.entry(GameEvent.Type.ACHIEVEMENT, Sound.ACHIEVEMENT),
                Map.entry(GameEvent.Type.DOOR_CHANGED, Sound.DOOR),
                Map.entry(GameEvent.Type.FLOOR_CHANGED, Sound.STAIRS),
                Map.entry(GameEvent.Type.TALKED, Sound.TALK));

        sounds.forEach((type, sound) ->
                assertEquals(sound, AudioPlayer.soundFor(new GameEvent(type, "someone", null, 0)), type.name()));
        assertEquals(Sound.TURTLES,
                AudioPlayer.soundFor(new GameEvent(GameEvent.Type.TALKED, "Zombie Kid", null, 0)));
        assertNull(AudioPlayer.soundFor(new GameEvent(GameEvent.Type.MESSAGE, null, null, 0)));
        assertNull(AudioPlayer.soundFor(new GameEvent(GameEvent.Type.PLAYER_MOVED, null, null, 0)));
    }

    @Test
    void togglesMusicAndEffectsIndependentlyAndIgnoresSilentEvents() {
        AudioPlayer player = new AudioPlayer();
        boolean musicWasOn = player.isMusicOn();
        boolean soundWasOn = player.isSoundOn();

        try {
            player.toggleMusic();
            assertNotEquals(musicWasOn, player.isMusicOn());
            assertEquals(soundWasOn, player.isSoundOn());
            player.toggleSoundEffects();
            assertNotEquals(soundWasOn, player.isSoundOn());
            assertNotEquals(musicWasOn, player.isMusicOn());
            player.onEvent(new GameEvent(GameEvent.Type.MESSAGE, "plain message", null, 0));
        } finally {
            player.close();
            if (player.isMusicOn() != musicWasOn) {
                player.toggleMusic();
            }
            if (player.isSoundOn() != soundWasOn) {
                player.toggleSoundEffects();
            }
        }
    }
}
