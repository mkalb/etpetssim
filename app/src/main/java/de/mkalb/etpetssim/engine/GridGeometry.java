package de.mkalb.etpetssim.engine;

/**
 * Computes the positions of grid cells in the plane and the distances between them.
 *
 * <p>All values use the cell edge length as the unit and are independent of pixels. The origin of the plane is the
 * top-left corner of the bounding box of the cell at {@link GridCoordinate#ORIGIN}; x increases to the right and y
 * increases downwards.
 */
public final class GridGeometry {

    private static final double SQRT_THREE = Math.sqrt(3);
    private static final double ONE_THIRD = 1.0d / 3.0d;
    private static final double TWO_THIRDS = 2.0d / 3.0d;
    private static final double ONE_HALF = 1.0d / 2.0d;
    private static final double THREE_HALVES = 3.0d / 2.0d;

    private GridGeometry() {
    }

    /**
     * Computes the center of a cell in the plane. The center of a triangle cell is its centroid.
     *
     * @param coordinate the grid coordinate of the cell
     * @param cellShape  the shape of the cell
     * @return the center of the cell, in cell edge lengths
     */
    public static PlanePoint computeCellCenter(GridCoordinate coordinate, CellShape cellShape) {
        double halfWidth = switch (cellShape) {
            case TRIANGLE, SQUARE -> ONE_HALF;
            case HEXAGON -> 1.0d;
        };
        return new PlanePoint((coordinate.x() * columnWidth(cellShape)) + halfWidth,
                (coordinate.y() + centerRowOffset(coordinate, cellShape)) * rowHeight(cellShape));
    }

    /**
     * Computes the Euclidean distance between the centers of two cells.
     *
     * <p>The distance is measured in the plane and ignores the edge behavior of the grid; with
     * {@link EdgeBehavior#WRAP}, it is not shortened across a wrapped edge.
     *
     * <p>The result depends only on the relative position of the cells and, for triangle and hexagon cells, on their
     * orientation or column offset, not on their location in the grid. It is still rounded, so comparisons with a
     * threshold need a tolerance.
     *
     * @param from      the grid coordinate of the first cell
     * @param to        the grid coordinate of the second cell
     * @param cellShape the shape of both cells
     * @return the distance between the cell centers, in cell edge lengths
     */
    public static double computeCenterDistance(GridCoordinate from, GridCoordinate to, CellShape cellShape) {
        // Scaling the differences instead of subtracting two centers keeps the rounding independent of the location.
        double columns = (double) to.x() - from.x();
        double rows = ((double) to.y() - from.y())
                + (centerRowOffset(to, cellShape) - centerRowOffset(from, cellShape));
        return Math.hypot(columns * columnWidth(cellShape), rows * rowHeight(cellShape));
    }

    /**
     * Computes the Euclidean distance between the centers of two cells that share an edge. It is the same for all edge
     * neighbors of a cell shape.
     *
     * @param cellShape the shape of the cells
     * @return the distance between the centers of two edge neighbors, in cell edge lengths
     */
    public static double computeEdgeNeighborDistance(CellShape cellShape) {
        return switch (cellShape) {
            case TRIANGLE -> 1.0d / SQRT_THREE;
            case SQUARE -> 1.0d;
            case HEXAGON -> SQRT_THREE;
        };
    }

    private static double columnWidth(CellShape cellShape) {
        return switch (cellShape) {
            case TRIANGLE -> ONE_HALF;
            case SQUARE -> 1.0d;
            case HEXAGON -> THREE_HALVES;
        };
    }

    private static double rowHeight(CellShape cellShape) {
        return switch (cellShape) {
            case TRIANGLE -> SQRT_THREE * ONE_HALF;
            case SQUARE -> 1.0d;
            case HEXAGON -> SQRT_THREE;
        };
    }

    /**
     * Returns the vertical distance of the cell center from the top of its row, as a fraction of the row height.
     *
     * @param coordinate the grid coordinate of the cell
     * @param cellShape  the shape of the cell
     * @return the offset of the cell center in rows
     */
    private static double centerRowOffset(GridCoordinate coordinate, CellShape cellShape) {
        return switch (cellShape) {
            case TRIANGLE -> coordinate.isTriangleCellPointingDown() ? ONE_THIRD : TWO_THIRDS;
            case SQUARE -> ONE_HALF;
            case HEXAGON -> coordinate.hasHexagonCellYOffset() ? 1.0d : ONE_HALF;
        };
    }

}
