package de.mkalb.etpetssim.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class GridGeometryTest {

    private static final double DELTA = 1.0e-12d;
    private static final double SQRT_THREE = Math.sqrt(3.0d);

    private static void assertCenter(double expectedX, double expectedY, int x, int y, CellShape shape) {
        PlanePoint center = GridGeometry.computeCellCenter(new GridCoordinate(x, y), shape);

        assertAll(
                () -> assertEquals(expectedX, center.x(), DELTA),
                () -> assertEquals(expectedY, center.y(), DELTA)
        );
    }

    private static void assertDistance(double expected, GridCoordinate from, int toX, int toY, CellShape shape) {
        GridCoordinate to = new GridCoordinate(toX, toY);

        assertAll(
                () -> assertEquals(expected, GridGeometry.computeCenterDistance(from, to, shape), DELTA),
                () -> assertEquals(expected, GridGeometry.computeCenterDistance(to, from, shape), DELTA)
        );
    }

    @Test
    void testComputeCellCenterForTriangle() {
        assertAll(
                () -> assertCenter(0.5d, SQRT_THREE / 6.0d, 0, 0, CellShape.TRIANGLE),
                () -> assertCenter(1.0d, SQRT_THREE / 3.0d, 1, 0, CellShape.TRIANGLE),
                () -> assertCenter(0.5d, (5.0d * SQRT_THREE) / 6.0d, 0, 1, CellShape.TRIANGLE),
                () -> assertCenter(1.0d, (2.0d * SQRT_THREE) / 3.0d, 1, 1, CellShape.TRIANGLE)
        );
    }

    @Test
    void testComputeCellCenterForSquare() {
        assertAll(
                () -> assertCenter(0.5d, 0.5d, 0, 0, CellShape.SQUARE),
                () -> assertCenter(3.5d, 4.5d, 3, 4, CellShape.SQUARE)
        );
    }

    @Test
    void testComputeCellCenterForHexagon() {
        assertAll(
                () -> assertCenter(1.0d, SQRT_THREE / 2.0d, 0, 0, CellShape.HEXAGON),
                () -> assertCenter(2.5d, SQRT_THREE, 1, 0, CellShape.HEXAGON),
                () -> assertCenter(4.0d, 3.5d * SQRT_THREE, 2, 3, CellShape.HEXAGON),
                () -> assertCenter(5.5d, 4.0d * SQRT_THREE, 3, 3, CellShape.HEXAGON)
        );
    }

    @Test
    void testComputeCenterDistanceReturnsZeroForSameCell() {
        GridCoordinate coordinate = new GridCoordinate(3, 4);

        assertAll(
                () -> assertDistance(0.0d, coordinate, 3, 4, CellShape.TRIANGLE),
                () -> assertDistance(0.0d, coordinate, 3, 4, CellShape.SQUARE),
                () -> assertDistance(0.0d, coordinate, 3, 4, CellShape.HEXAGON)
        );
    }

    @Test
    void testComputeCenterDistanceForTriangleEdgeNeighbors() {
        double expected = 1.0d / SQRT_THREE;
        GridCoordinate pointingDown = new GridCoordinate(2, 2);
        GridCoordinate pointingUp = new GridCoordinate(3, 2);

        assertAll(
                () -> assertDistance(expected, pointingDown, 1, 2, CellShape.TRIANGLE),
                () -> assertDistance(expected, pointingDown, 3, 2, CellShape.TRIANGLE),
                () -> assertDistance(expected, pointingDown, 2, 1, CellShape.TRIANGLE),
                () -> assertDistance(expected, pointingUp, 2, 2, CellShape.TRIANGLE),
                () -> assertDistance(expected, pointingUp, 4, 2, CellShape.TRIANGLE),
                () -> assertDistance(expected, pointingUp, 3, 3, CellShape.TRIANGLE)
        );
    }

    @Test
    void testComputeCenterDistanceForSquareEdgeNeighbors() {
        GridCoordinate coordinate = new GridCoordinate(2, 2);

        assertAll(
                () -> assertDistance(1.0d, coordinate, 2, 1, CellShape.SQUARE),
                () -> assertDistance(1.0d, coordinate, 3, 2, CellShape.SQUARE),
                () -> assertDistance(1.0d, coordinate, 2, 3, CellShape.SQUARE),
                () -> assertDistance(1.0d, coordinate, 1, 2, CellShape.SQUARE)
        );
    }

    @Test
    void testComputeCenterDistanceForHexagonEdgeNeighbors() {
        GridCoordinate evenColumn = new GridCoordinate(2, 2);
        GridCoordinate oddColumn = new GridCoordinate(3, 2);

        assertAll(
                () -> assertDistance(SQRT_THREE, evenColumn, 2, 1, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, evenColumn, 3, 1, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, evenColumn, 3, 2, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, evenColumn, 2, 3, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, evenColumn, 1, 2, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, evenColumn, 1, 1, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, oddColumn, 3, 1, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, oddColumn, 4, 2, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, oddColumn, 4, 3, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, oddColumn, 3, 3, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, oddColumn, 2, 3, CellShape.HEXAGON),
                () -> assertDistance(SQRT_THREE, oddColumn, 2, 2, CellShape.HEXAGON)
        );
    }

    @Test
    void testComputeCenterDistanceForDistantCells() {
        assertAll(
                () -> assertDistance(2.0d, GridCoordinate.ORIGIN, 4, 0, CellShape.TRIANGLE),
                () -> assertDistance(5.0d, GridCoordinate.ORIGIN, 3, 4, CellShape.SQUARE),
                () -> assertDistance(3.0d, GridCoordinate.ORIGIN, 2, 0, CellShape.HEXAGON)
        );
    }

    @ParameterizedTest
    @EnumSource(CellShape.class)
    void testComputeCenterDistanceIsEqualForTranslatedCells(CellShape shape) {
        GridCoordinate from = new GridCoordinate(2, 2);
        List<GridOffset> translations = List.of(new GridOffset(0, 2), new GridOffset(2, 0),
                new GridOffset(10_000, 10_000), new GridOffset(GridSize.MAX_SIZE - 6, GridSize.MAX_SIZE - 6));
        List<Executable> checks = new ArrayList<>();
        for (int x = 0; x < 6; x++) {
            for (int y = 0; y < 6; y++) {
                GridCoordinate to = new GridCoordinate(x, y);
                double expected = GridGeometry.computeCenterDistance(from, to, shape);
                for (GridOffset translation : translations) {
                    // Exact comparison: equal cell pairs must not differ even by rounding.
                    checks.add(() -> assertEquals(expected, GridGeometry.computeCenterDistance(
                            from.offset(translation), to.offset(translation), shape)));
                }
            }
        }

        assertAll(checks);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10_000, GridSize.MAX_SIZE - 2})
    void testComputeCenterDistanceIsEqualForHexagonRows(int row) {
        double expected = GridGeometry.computeCenterDistance(GridCoordinate.ORIGIN, new GridCoordinate(0, 1),
                CellShape.HEXAGON);

        // Exact comparison: equal cell pairs must not differ even by rounding.
        assertEquals(expected, GridGeometry.computeCenterDistance(new GridCoordinate(0, row),
                new GridCoordinate(0, row + 1), CellShape.HEXAGON));
    }

    @ParameterizedTest
    @EnumSource(CellShape.class)
    void testComputeEdgeNeighborDistance(CellShape shape) {
        double expected = GridGeometry.computeCenterDistance(new GridCoordinate(2, 2), new GridCoordinate(3, 2), shape);

        assertEquals(expected, GridGeometry.computeEdgeNeighborDistance(shape), DELTA);
    }

}
