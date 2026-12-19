package de.mkalb.etpetssim.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class PlanePointTest {

    private static final double DELTA = 1.0e-12d;

    @Test
    void testDistanceTo() {
        PlanePoint point = new PlanePoint(1.5d, -2.0d);
        PlanePoint other = new PlanePoint(4.5d, 2.0d);

        assertAll(
                () -> assertEquals(0.0d, point.distanceTo(point), DELTA),
                () -> assertEquals(5.0d, point.distanceTo(other), DELTA),
                () -> assertEquals(5.0d, other.distanceTo(point), DELTA)
        );
    }

}
