package de.mkalb.etpetssim.engine;

import org.junit.jupiter.api.Test;

import java.util.BitSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class GridCoordinateTest {

    private static final int HASH_GRID_SIZE = 1_024;
    private static final int HASH_TABLE_BITS = 20;

    @Test
    void testRecord() {
        GridCoordinate coordinate = new GridCoordinate(3, 4);
        assertAll(
                () -> assertEquals(3, coordinate.x()),
                () -> assertEquals(4, coordinate.y())
        );
    }

    @Test
    void testIsIllegal() {
        assertAll(
                () -> assertFalse(new GridCoordinate(0, 0).isIllegal()),
                () -> assertFalse(new GridCoordinate(Integer.MAX_VALUE, Integer.MAX_VALUE).isIllegal()),
                () -> assertTrue(new GridCoordinate(-1, 0).isIllegal()),
                () -> assertTrue(new GridCoordinate(0, -1).isIllegal()),
                () -> assertTrue(GridCoordinate.ILLEGAL.isIllegal()),
                () -> assertTrue(new GridCoordinate(Integer.MAX_VALUE, Integer.MIN_VALUE).isIllegal()),
                () -> assertTrue(new GridCoordinate(Integer.MIN_VALUE, Integer.MAX_VALUE).isIllegal())
        );
    }

    @Test
    void testIsWithinBoundsWithInts() {
        GridCoordinate coordinate = new GridCoordinate(5, 5);
        assertAll(
                () -> assertTrue(coordinate.isWithinBounds(0, 0, 10, 10)),
                () -> assertFalse(coordinate.isWithinBounds(0, 0, 5, 5)),
                () -> assertFalse(coordinate.isWithinBounds(6, 6, 10, 10))
        );
    }

    @Test
    void testIsWithinBounds() {
        GridCoordinate coordinate = new GridCoordinate(5, 5);
        assertAll(
                () -> assertTrue(coordinate.isWithinBounds(new GridCoordinate(0, 0), new GridCoordinate(10, 10))),
                () -> assertFalse(coordinate.isWithinBounds(new GridCoordinate(0, 0), new GridCoordinate(5, 5))),
                () -> assertFalse(coordinate.isWithinBounds(new GridCoordinate(6, 6), new GridCoordinate(10, 10)))
        );
    }

    @Test
    void testIsWithinOriginBounds() {
        GridCoordinate coordinate = new GridCoordinate(5, 5);
        assertAll(
                () -> assertTrue(coordinate.isWithinOriginBounds(new GridCoordinate(10, 10))),
                () -> assertFalse(coordinate.isWithinOriginBounds(new GridCoordinate(5, 5))),
                () -> assertFalse(GridCoordinate.ILLEGAL.isWithinOriginBounds(new GridCoordinate(5, 5)))
        );
    }

    @Test
    void testIsXWithinAndYOutOfOriginBounds() {
        GridCoordinate coordinate = new GridCoordinate(5, 15);
        assertAll(
                () -> assertTrue(coordinate.isXWithinAndYOutOfOriginBounds(new GridCoordinate(10, 10))),
                () -> assertFalse(coordinate.isXWithinAndYOutOfOriginBounds(new GridCoordinate(10, 20))),
                () -> assertFalse(coordinate.isXWithinAndYOutOfOriginBounds(new GridCoordinate(5, 20)))
        );
    }

    @Test
    void testIsYWithinAndXOutOfOriginBounds() {
        GridCoordinate coordinate = new GridCoordinate(15, 5);
        assertAll(
                () -> assertTrue(coordinate.isYWithinAndXOutOfOriginBounds(new GridCoordinate(10, 10))),
                () -> assertFalse(coordinate.isYWithinAndXOutOfOriginBounds(new GridCoordinate(20, 10))),
                () -> assertFalse(coordinate.isYWithinAndXOutOfOriginBounds(new GridCoordinate(20, 5)))
        );
    }

    @Test
    void testIsXAndYOutOfOriginBounds() {
        GridCoordinate coordinate = new GridCoordinate(15, 15);
        assertAll(
                () -> assertTrue(coordinate.isXAndYOutOfOriginBounds(new GridCoordinate(10, 10))),
                () -> assertFalse(coordinate.isXAndYOutOfOriginBounds(new GridCoordinate(20, 20))),
                () -> assertFalse(coordinate.isXAndYOutOfOriginBounds(new GridCoordinate(20, 5))),
                () -> assertFalse(coordinate.isXAndYOutOfOriginBounds(new GridCoordinate(5, 20)))
        );
    }

    @Test
    void testIsEvenColumn() {
        assertAll(
                () -> assertTrue(new GridCoordinate(0, 0).isEvenColumn()),
                () -> assertTrue(new GridCoordinate(2, 3).isEvenColumn()),
                () -> assertFalse(new GridCoordinate(1, 4).isEvenColumn()),
                () -> assertTrue(new GridCoordinate(6, 8).isEvenColumn()),
                () -> assertFalse(new GridCoordinate(7, 9).isEvenColumn())
        );
    }

    @Test
    void testIsOddColumn() {
        assertAll(
                () -> assertFalse(new GridCoordinate(0, 0).isOddColumn()),
                () -> assertFalse(new GridCoordinate(2, 3).isOddColumn()),
                () -> assertTrue(new GridCoordinate(1, 4).isOddColumn()),
                () -> assertFalse(new GridCoordinate(6, 8).isOddColumn()),
                () -> assertTrue(new GridCoordinate(7, 9).isOddColumn())
        );
    }

    @Test
    void testIsEvenRow() {
        assertAll(
                () -> assertTrue(new GridCoordinate(0, 0).isEvenRow()),
                () -> assertFalse(new GridCoordinate(2, 3).isEvenRow()),
                () -> assertTrue(new GridCoordinate(1, 4).isEvenRow()),
                () -> assertTrue(new GridCoordinate(6, 8).isEvenRow()),
                () -> assertFalse(new GridCoordinate(7, 9).isEvenRow())
        );
    }

    @Test
    void testIsOddRow() {
        assertAll(
                () -> assertFalse(new GridCoordinate(0, 0).isOddRow()),
                () -> assertTrue(new GridCoordinate(2, 3).isOddRow()),
                () -> assertFalse(new GridCoordinate(1, 4).isOddRow()),
                () -> assertFalse(new GridCoordinate(6, 8).isOddRow()),
                () -> assertTrue(new GridCoordinate(7, 9).isOddRow())
        );
    }

    @Test
    void testIsTriangleCellPointingDown() {
        assertAll(
                () -> assertTrue(new GridCoordinate(0, 0).isTriangleCellPointingDown()),
                () -> assertFalse(new GridCoordinate(1, 0).isTriangleCellPointingDown()),
                () -> assertFalse(new GridCoordinate(2, 1).isTriangleCellPointingDown()),
                () -> assertTrue(new GridCoordinate(3, 1).isTriangleCellPointingDown()),
                () -> assertTrue(new GridCoordinate(4, 2).isTriangleCellPointingDown()),
                () -> assertFalse(new GridCoordinate(5, 2).isTriangleCellPointingDown()),
                () -> assertFalse(new GridCoordinate(6, 3).isTriangleCellPointingDown()),
                () -> assertTrue(new GridCoordinate(7, 3).isTriangleCellPointingDown())
        );
    }

    @Test
    void testHasHexagonCellYOffset() {
        assertAll(
                () -> assertFalse(new GridCoordinate(0, 0).hasHexagonCellYOffset()),
                () -> assertFalse(new GridCoordinate(0, 1).hasHexagonCellYOffset()),
                () -> assertTrue(new GridCoordinate(1, 2).hasHexagonCellYOffset()),
                () -> assertTrue(new GridCoordinate(1, 3).hasHexagonCellYOffset()),
                () -> assertFalse(new GridCoordinate(2, 4).hasHexagonCellYOffset()),
                () -> assertFalse(new GridCoordinate(2, 5).hasHexagonCellYOffset()),
                () -> assertTrue(new GridCoordinate(3, 6).hasHexagonCellYOffset()),
                () -> assertTrue(new GridCoordinate(3, 7).hasHexagonCellYOffset())
        );
    }

    @Test
    void testClampToBoundsWithInts() {
        GridCoordinate coordinate = new GridCoordinate(15, -5);
        assertAll(
                () -> assertEquals(new GridCoordinate(9, 0), coordinate.clampToBounds(0, 0, 10, 10)),
                () -> assertEquals(new GridCoordinate(5, 5), new GridCoordinate(5, 5).clampToBounds(0, 0, 10, 10)),
                () -> assertEquals(new GridCoordinate(3, 4), coordinate.clampToBounds(3, 4, 4, 5))
        );
    }

    @Test
    void testClampToBoundsWithIntsRejectsEmptyBounds() {
        GridCoordinate coordinate = new GridCoordinate(5, 5);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> coordinate.clampToBounds(3, 0, 3, 10)),
                () -> assertThrows(IllegalArgumentException.class, () -> coordinate.clampToBounds(0, 4, 10, 2)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> coordinate.clampToBounds(0, 0, Integer.MIN_VALUE, 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> coordinate.clampToBounds(0, 0, 1, Integer.MIN_VALUE))
        );
    }

    @Test
    void testClampToBounds() {
        GridCoordinate coordinate = new GridCoordinate(15, -5);
        assertEquals(new GridCoordinate(9, 0),
                coordinate.clampToBounds(new GridCoordinate(0, 0), new GridCoordinate(10, 10)));
    }

    @Test
    void testClampToOriginBounds() {
        GridCoordinate coordinate = new GridCoordinate(15, -5);
        assertAll(
                () -> assertEquals(new GridCoordinate(9, 0),
                        coordinate.clampToOriginBounds(new GridCoordinate(10, 10))),
                () -> assertEquals(new GridCoordinate(0, 0),
                        GridCoordinate.ILLEGAL.clampToOriginBounds(new GridCoordinate(10, 10)))
        );
    }

    @Test
    void testIncremented() {
        assertEquals(new GridCoordinate(4, 5), new GridCoordinate(3, 4).incremented());
    }

    @Test
    void testIncrementedRejectsOverflow() {
        assertAll(
                () -> assertEquals(new GridCoordinate(Integer.MAX_VALUE, Integer.MAX_VALUE),
                        new GridCoordinate(Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 1).incremented()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridCoordinate(Integer.MAX_VALUE, 0).incremented()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridCoordinate(0, Integer.MAX_VALUE).incremented())
        );
    }

    @Test
    void testDecremented() {
        assertEquals(new GridCoordinate(2, 3), new GridCoordinate(3, 4).decremented());
    }

    @Test
    void testDecrementedRejectsOverflow() {
        assertAll(
                () -> assertEquals(new GridCoordinate(Integer.MIN_VALUE, Integer.MIN_VALUE),
                        new GridCoordinate(Integer.MIN_VALUE + 1, Integer.MIN_VALUE + 1).decremented()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridCoordinate(Integer.MIN_VALUE, 0).decremented()),
                () -> assertThrows(ArithmeticException.class,
                        () -> new GridCoordinate(0, Integer.MIN_VALUE).decremented())
        );
    }

    @Test
    void testOffsetWithInts() {
        GridCoordinate coordinate = new GridCoordinate(3, 4);
        assertAll(
                () -> assertEquals(new GridCoordinate(5, 1), coordinate.offset(2, -3)),
                () -> assertEquals(new GridCoordinate(1, 7), coordinate.offset(-2, 3))
        );
    }

    @Test
    void testOffsetWithIntsRejectsOverflow() {
        GridCoordinate max = new GridCoordinate(Integer.MAX_VALUE, Integer.MAX_VALUE);
        GridCoordinate min = new GridCoordinate(Integer.MIN_VALUE, Integer.MIN_VALUE);
        assertAll(
                () -> assertEquals(max, new GridCoordinate(Integer.MAX_VALUE - 1, Integer.MAX_VALUE).offset(1, 0)),
                () -> assertThrows(ArithmeticException.class, () -> max.offset(1, 0)),
                () -> assertThrows(ArithmeticException.class, () -> max.offset(0, 1)),
                () -> assertThrows(ArithmeticException.class, () -> min.offset(-1, 0)),
                () -> assertThrows(ArithmeticException.class, () -> min.offset(0, -1))
        );
    }

    @Test
    void testOffset() {
        GridCoordinate coordinate = new GridCoordinate(3, 4);
        assertAll(
                () -> assertEquals(new GridCoordinate(5, 1), coordinate.offset(new GridOffset(2, -3))),
                () -> assertEquals(new GridCoordinate(1, 7), coordinate.offset(new GridOffset(-2, 3)))
        );
    }

    @Test
    void testOffsetRejectsOverflow() {
        GridCoordinate max = new GridCoordinate(Integer.MAX_VALUE, Integer.MAX_VALUE);
        GridCoordinate min = new GridCoordinate(Integer.MIN_VALUE, Integer.MIN_VALUE);
        assertAll(
                () -> assertThrows(ArithmeticException.class, () -> max.offset(new GridOffset(1, 0))),
                () -> assertThrows(ArithmeticException.class, () -> min.offset(new GridOffset(0, -1)))
        );
    }

    @Test
    void testOffsetTo() {
        GridCoordinate coordinate = new GridCoordinate(3, 4);
        assertAll(
                () -> assertEquals(new GridOffset(-1, 3), coordinate.offsetTo(new GridCoordinate(2, 7))),
                () -> assertEquals(new GridOffset(-3, -4), coordinate.offsetTo(new GridCoordinate(0, 0)))
        );
    }

    @Test
    void testOffsetToRejectsOverflow() {
        assertThrows(ArithmeticException.class, () -> GridCoordinate.ILLEGAL.offsetTo(GridCoordinate.ORIGIN));
    }

    @Test
    void testCompareTo() {
        assertAll(
                () -> assertEquals(0, new GridCoordinate(5, 10).compareTo(new GridCoordinate(5, 10))),
                () -> assertTrue(new GridCoordinate(4, 100).compareTo(new GridCoordinate(5, 0)) < 0),
                () -> assertTrue(new GridCoordinate(6, 0).compareTo(new GridCoordinate(5, 100)) > 0),
                () -> assertTrue(new GridCoordinate(5, 9).compareTo(new GridCoordinate(5, 10)) < 0),
                () -> assertTrue(new GridCoordinate(5, 11).compareTo(new GridCoordinate(5, 10)) > 0)
        );
    }

    @Test
    void testHashCode() {
        assertAll(
                () -> assertEquals(new GridCoordinate(5, 10).hashCode(), new GridCoordinate(5, 10).hashCode()),
                () -> assertNotEquals(new GridCoordinate(5, 10).hashCode(), new GridCoordinate(10, 5).hashCode())
        );
    }

    @Test
    void testHashCodeReturnsDistinctValuesForLargeGrid() {
        Set<Integer> hashCodes = new HashSet<>();
        for (int x = 0; x < HASH_GRID_SIZE; x++) {
            for (int y = 0; y < HASH_GRID_SIZE; y++) {
                hashCodes.add(new GridCoordinate(x, y).hashCode());
            }
        }
        assertEquals(HASH_GRID_SIZE * HASH_GRID_SIZE, hashCodes.size());
    }

    @Test
    void testHashCodeReturnsDistinctValuesForMaxSizeEdges() {
        int max = GridSize.MAX_SIZE - 1;
        Set<Integer> hashCodes = new HashSet<>();
        for (int i = 0; i <= max; i++) {
            hashCodes.add(new GridCoordinate(i, 0).hashCode());
            hashCodes.add(new GridCoordinate(i, max).hashCode());
            hashCodes.add(new GridCoordinate(0, i).hashCode());
            hashCodes.add(new GridCoordinate(max, i).hashCode());
        }
        assertEquals((4 * GridSize.MAX_SIZE) - 4, hashCodes.size());
    }

    @Test
    void testHashCodeSpreadsOverHashTableBuckets() {
        int mask = (1 << HASH_TABLE_BITS) - 1;
        BitSet usedBuckets = new BitSet(1 << HASH_TABLE_BITS);
        for (int x = 0; x < HASH_GRID_SIZE; x++) {
            for (int y = 0; y < HASH_GRID_SIZE; y++) {
                int hashCode = new GridCoordinate(x, y).hashCode();
                usedBuckets.set((hashCode ^ (hashCode >>> 16)) & mask);
            }
        }
        // HashMap folds the upper 16 bits into the lower ones before it masks the bucket index; random hash codes
        // use about 63 % of the buckets, the generated record hash code (31 * x + y) only about 3 %.
        assertTrue(usedBuckets.cardinality() > (1 << (HASH_TABLE_BITS - 1)),
                "usedBuckets=" + usedBuckets.cardinality());
    }

    @Test
    void testToDisplayString() {
        assertAll(
                () -> assertEquals("(7, 8)", new GridCoordinate(7, 8).toDisplayString()),
                () -> assertEquals("(2048, -1024)", new GridCoordinate(2_048, -1_024).toDisplayString()),
                () -> assertEquals("(-2048, 1024)", new GridCoordinate(-2_048, 1_024).toDisplayString()),
                () -> assertEquals("(illegal)", GridCoordinate.ILLEGAL.toDisplayString()),
                () -> assertEquals("(illegal)",
                        new GridCoordinate(Integer.MIN_VALUE, Integer.MIN_VALUE).toDisplayString()),
                () -> assertEquals("(2147483647, 2147483647)",
                        new GridCoordinate(Integer.MAX_VALUE, Integer.MAX_VALUE).toDisplayString())
        );
    }

}
