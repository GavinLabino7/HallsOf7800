package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TuneTest {

    @Test
    void parsesSharpsRestsAndBarSeparators() {
        assertEquals(
                List.of(new Tune.Note(73, 2), new Tune.Note(-1, 1), new Tune.Note(67, 3)),
                Tune.parse(" C#5:2 R:1 | G4:3 "));
    }

    @Test
    void countsNoteLengthsAndDistinguishesRepeatingMusicFromJingles() {
        assertEquals(6, Tune.lengthOf("C5:2 R:1 | G4:3"));
        assertTrue(Tune.TITLE.loops());
        assertFalse(Tune.VICTORY.loops());
        assertFalse(Tune.DEFEAT.loops());
    }
}
