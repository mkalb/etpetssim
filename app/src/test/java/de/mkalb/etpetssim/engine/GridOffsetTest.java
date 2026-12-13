package de.mkalb.etpetssim.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class GridOffsetTest {

    @Test
    void testBetween() {
        assertAll(
                () -> assertEquals(new GridOffset(0, 9),
                        GridOffset.between(new GridCoordinate(0, 0), new GridCoordinate(0, 9))),
                () -> assertEquals(new GridOffset(3, 4),
                        GridOffset.between(new GridCoordinate(1, 2), new GridCoordinate(4, 6)))
        );
    }

    @Test
    void testBetweenThrowsOnOverflow() {
        assertAll(
                () -> assertEquals(new GridOffset(Integer.MAX_VALUE, Integer.MIN_VALUE),
                        GridOffset.between(new GridCoordinate(0, 0),
                                new GridCoordinate(Integer.MAX_VALUE, Integer.MIN_VALUE))),
                () -> assertThrows(ArithmeticException.class,
                        () -> GridOffset.between(new GridCoordinate(-1, 0), new GridCoordinate(Integer.MAX_VALUE, 0))),
                () -> assertThrows(ArithmeticException.class,
                        () -> GridOffset.between(new GridCoordinate(0, 1), new GridCoordinate(0, Integer.MIN_VALUE)))
        );
    }

    @Test
    void testAdd() {
        assertEquals(new GridOffset(6, 2), new GridOffset(2, 3).add(new GridOffset(4, -1)));
    }

    @Test
    void testAddThrowsOnOverflow() {
        assertAll(
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(Integer.MAX_VALUE, 0).add(new GridOffset(1, 0))),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(0, Integer.MIN_VALUE).add(new GridOffset(0, -1)))
        );
    }

    @Test
    void testSubtract() {
        assertEquals(new GridOffset(3, 4), new GridOffset(5, 7).subtract(new GridOffset(2, 3)));
    }

    @Test
    void testSubtractThrowsOnOverflow() {
        assertAll(
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(Integer.MIN_VALUE, 0).subtract(new GridOffset(1, 0))),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(0, Integer.MAX_VALUE).subtract(new GridOffset(0, -1)))
        );
    }

    @Test
    void testNegate() {
        assertAll(
                () -> assertEquals(new GridOffset(0, 0), new GridOffset(0, 0).negate()),
                () -> assertEquals(new GridOffset(-3, 4), new GridOffset(3, -4).negate())
        );
    }

    @Test
    void testNegateThrowsOnOverflow() {
        assertAll(
                () -> assertEquals(new GridOffset(-Integer.MAX_VALUE, -Integer.MAX_VALUE),
                        new GridOffset(Integer.MAX_VALUE, Integer.MAX_VALUE).negate()),
                () -> assertThrows(ArithmeticException.class, () -> new GridOffset(Integer.MIN_VALUE, 0).negate()),
                () -> assertThrows(ArithmeticException.class, () -> new GridOffset(0, Integer.MIN_VALUE).negate())
        );
    }

    @Test
    void testScale() {
        assertAll(
                () -> assertEquals(new GridOffset(0, 0), new GridOffset(0, 0).scale(2)),
                () -> assertEquals(new GridOffset(4, -6), new GridOffset(2, -3).scale(2)),
                () -> assertEquals(new GridOffset(-2, 3), new GridOffset(2, -3).scale(-1))
        );
    }

    @Test
    void testScaleThrowsOnOverflow() {
        assertAll(
                () -> assertThrows(ArithmeticException.class, () -> new GridOffset(Integer.MAX_VALUE, 0).scale(2)),
                () -> assertThrows(ArithmeticException.class, () -> new GridOffset(0, Integer.MIN_VALUE).scale(-1))
        );
    }

    @Test
    void testIsZero() {
        assertAll(
                () -> assertTrue(new GridOffset(0, 0).isZero()),
                () -> assertFalse(new GridOffset(1, 0).isZero()),
                () -> assertFalse(new GridOffset(0, 1).isZero())
        );
    }

    @Test
    void testManhattanLength() {
        assertAll(
                () -> assertEquals(0, new GridOffset(0, 0).manhattanLength()),
                () -> assertEquals(9, new GridOffset(9, 0).manhattanLength()),
                () -> assertEquals(9, new GridOffset(0, 9).manhattanLength()),
                () -> assertEquals(5, new GridOffset(2, 3).manhattanLength()),
                () -> assertEquals(7, new GridOffset(-3, 4).manhattanLength())
        );
    }

    @Test
    void testManhattanLengthThrowsOnOverflow() {
        assertAll(
                () -> assertEquals(Integer.MAX_VALUE, new GridOffset(-Integer.MAX_VALUE, 0).manhattanLength()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(Integer.MIN_VALUE, 0).manhattanLength()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(0, Integer.MIN_VALUE).manhattanLength()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridOffset(Integer.MAX_VALUE, 1).manhattanLength())
        );
    }

    @Test
    void testEuclideanLength() {
        assertAll(
                () -> assertEquals(5.0, new GridOffset(3, 4).euclideanLength(), 1.0e-5),
                () -> assertEquals(Math.sqrt(13), new GridOffset(2, 3).euclideanLength(), 1.0e-5)
        );
    }

    @Test
    void testToDisplayString() {
        assertAll(
                () -> assertEquals("[+2, -3]", new GridOffset(2, -3).toDisplayString()),
                () -> assertEquals("[+0, +0]", new GridOffset(0, 0).toDisplayString())
        );
    }

}
