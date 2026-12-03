package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.junit.jupiter.api.Test;

class SynthTest {

    @Test
    void convertsMidiNotesAndDurationsToAudioUnits() {
        assertEquals(440.0, Synth.frequency(69), 0.0001);
        assertEquals(22_050, Synth.samples(1.0));
    }

    @Test
    void silenceAndEmptyTonesLeaveTheMixUnchanged() {
        float[] mix = {0.25f, -0.5f};
        float[] expected = mix.clone();

        Synth.tone(mix, 0, mix.length, 440, 440, Synth.Wave.REST, 1, 0.5);
        Synth.tone(mix, 0, 0, 440, 440, Synth.Wave.SQUARE, 1, 0.5);

        assertArrayEquals(expected, mix);
    }

    @Test
    void toneAddsSamplesWithoutWritingPastTheMixBuffer() {
        float[] mix = new float[3];

        Synth.tone(mix, 1, 100, 440, 440, Synth.Wave.SQUARE, 0.5, 0);

        assertEquals(0, mix[0]);
        assertEquals(0, mix[1]);
        assertNotEquals(0, mix[2]);
    }

    @Test
    void pcmUsesLittleEndianSamplesAndClipsAtFullScale() {
        byte[] pcm = Synth.toPcm(new float[] {0.5f, -0.5f, 2.0f, -2.0f}, 1.0);
        ByteBuffer samples = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);

        assertEquals(4, pcm.length / 2);
        assertEquals(16_000, samples.getShort());
        assertEquals(-16_000, samples.getShort());
        assertEquals(32_000, samples.getShort());
        assertEquals(-32_000, samples.getShort());
    }
}
