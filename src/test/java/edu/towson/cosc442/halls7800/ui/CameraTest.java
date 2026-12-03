package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CameraTest {

    @Test
    void centersAFloorThatFitsInsideTheView() {
        assertEquals(-2, Camera.origin(4, 10, 6));
        assertEquals(0, Camera.origin(4, 10, 10));
    }

    @Test
    void keepsLargeFloorViewWithinBoundsAndTracksTheCenter() {
        assertEquals(0, Camera.origin(1, 10, 20));
        assertEquals(5, Camera.origin(10, 10, 20));
        assertEquals(10, Camera.origin(19, 10, 20));
    }
}
