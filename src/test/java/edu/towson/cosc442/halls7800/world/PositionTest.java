package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void stepEastIncreasesColumn() {
        assertEquals(new Position(4, 2), new Position(3, 2).step(Direction.EAST));
    }

    @Test
    void stepNorthDecreasesRow() {
        assertEquals(new Position(3, 1), new Position(3, 2).step(Direction.NORTH));
    }

    @Test
    void distancesUseChebyshevManhattanAndSquaredEuclideanMetrics() {
        Position origin = new Position(2, 3);
        Position other = new Position(5, 7);

        assertEquals(4, origin.distanceTo(other));
        assertEquals(7, origin.manhattanDistanceTo(other));
        assertEquals(25, origin.squaredDistanceTo(other));
    }

    @Test
    void adjacencyIncludesDiagonalsButNotTheSamePosition() {
        Position origin = new Position(2, 3);

        assertTrue(origin.isAdjacentTo(new Position(3, 4)));
        assertFalse(origin.isAdjacentTo(origin));
        assertFalse(origin.isAdjacentTo(new Position(4, 3)));
    }

    @Test
    void neighborsFollowDirectionOrderAndOrthogonalNeighborsExcludeDiagonals() {
        Position origin = new Position(2, 3);

        assertEquals(
                java.util.List.of(
                        new Position(2, 2), new Position(3, 2), new Position(3, 3), new Position(3, 4),
                        new Position(2, 4), new Position(1, 4), new Position(1, 3), new Position(1, 2)),
                origin.neighbors());
        assertEquals(
                java.util.List.of(new Position(2, 2), new Position(3, 3), new Position(2, 4), new Position(1, 3)),
                origin.orthogonalNeighbors());
    }

    @Test
    void offsetAndStringRepresentationPreserveCoordinates() {
        assertEquals(new Position(1, 8), new Position(3, 5).offset(-2, 3));
        assertEquals("(3,5)", new Position(3, 5).toString());
    }
}
