package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void missingRequiredArgumentsAreRejectedAsMalformedTokens() {
        for (String token : new String[] {"M", "R", "U", "T"}) {
            assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
        }
    }
}
