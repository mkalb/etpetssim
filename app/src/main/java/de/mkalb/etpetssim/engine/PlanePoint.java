package de.mkalb.etpetssim.engine;

/**
 * Represents an immutable point in the plane in which the grid lies.
 *
 * <p>The unit of both components is the cell edge length. A point is not a cell; {@link GridCoordinate} identifies
 * the cells of a grid.
 *
 * @param x the horizontal position, increasing to the right
 * @param y the vertical position, increasing downwards
 * @see GridGeometry
 */
public record PlanePoint(double x, double y) {

    /**
     * Returns the Euclidean distance between this point and another point.
     *
     * @param other the other point
     * @return the distance in cell edge lengths
     */
    public double distanceTo(PlanePoint other) {
        return Math.hypot(other.x - x, other.y - y);
    }

}
