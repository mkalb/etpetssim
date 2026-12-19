package de.mkalb.etpetssim.engine;

import java.util.Locale;

/**
 * Represents an immutable coordinate in a two-dimensional simulation grid.
 *
 * <p>Each coordinate is defined by its non-negative {@code x} (horizontal) and {@code y} (vertical) values.
 * Negative values are considered illegal and indicate an invalid or uninitialized state.
 *
 * <p>Provides methods for bounds checking, coordinate arithmetic, and
 * grid-specific queries (such as cell orientation and offset for different cell shapes).
 *
 * <p>The natural ordering of this type is lexicographic: first by {@code x}, then by {@code y}.
 *
 * @param x the x-coordinate (horizontal position, must be non-negative for valid coordinates)
 * @param y the y-coordinate (vertical position, must be non-negative for valid coordinates)
 */
public record GridCoordinate(int x, int y) implements Comparable<GridCoordinate> {

    /**
     * The minimum valid coordinate value; only non-negative coordinates are valid in the grid.
     */
    public static final int MIN_VALID_COORDINATE = 0;

    /**
     * The origin coordinate (0, 0).
     */
    public static final GridCoordinate ORIGIN = new GridCoordinate(MIN_VALID_COORDINATE, MIN_VALID_COORDINATE);

    /**
     * Represents an invalid or uninitialized coordinate.
     */
    public static final GridCoordinate ILLEGAL = new GridCoordinate(Integer.MIN_VALUE, Integer.MIN_VALUE);

    /**
     * Checks if the coordinate is illegal.
     *
     * @return {@code true} if the coordinate is illegal, {@code false} otherwise
     */
    public boolean isIllegal() {
        return (x < MIN_VALID_COORDINATE) || (y < MIN_VALID_COORDINATE);
    }

    /**
     * Checks if this coordinate is within the rectangular bounds defined by the given
     * minimum (inclusive) and maximum (exclusive) values.
     *
     * @param minX the minimum x-coordinate (inclusive)
     * @param minY the minimum y-coordinate (inclusive)
     * @param maxX the maximum x-coordinate (exclusive)
     * @param maxY the maximum y-coordinate (exclusive)
     * @return {@code true} if the coordinate lies within the specified bounds, {@code false} otherwise
     */
    public boolean isWithinBounds(int minX, int minY, int maxX, int maxY) {
        return (x >= minX) && (x < maxX) && (y >= minY) && (y < maxY);
    }

    /**
     * Checks if this coordinate is within the rectangular bounds defined by the given
     * minimum (inclusive) corner and maximum (exclusive) corner.
     *
     * @param minCorner the minimum corner (inclusive)
     * @param maxCorner the maximum corner (exclusive)
     * @return {@code true} if this coordinate lies within the bounds, {@code false} otherwise
     */
    public boolean isWithinBounds(GridCoordinate minCorner, GridCoordinate maxCorner) {
        return isWithinBounds(minCorner.x, minCorner.y, maxCorner.x, maxCorner.y);
    }

    /**
     * Checks if this coordinate is within the rectangular bounds defined by the origin (0, 0)
     * and the given exclusive corner coordinate.
     *
     * @param exclusiveCorner the exclusive corner coordinate defining the bounds
     * @return {@code true} if this coordinate lies within the defined bounds, {@code false} otherwise
     */
    public boolean isWithinOriginBounds(GridCoordinate exclusiveCorner) {
        return isWithinBounds(ORIGIN, exclusiveCorner);
    }

    /**
     * Checks if this coordinate has an x-value within origin bounds while y is out of origin bounds.
     * Origin bounds are defined by (0, 0) inclusive and the given exclusive corner.
     *
     * @param exclusiveCorner the exclusive corner coordinate defining the bounds
     * @return {@code true} if x is within origin bounds and y is out of origin bounds, {@code false} otherwise
     */
    public boolean isXWithinAndYOutOfOriginBounds(GridCoordinate exclusiveCorner) {
        return isXWithinOriginBounds(exclusiveCorner) && !isYWithinOriginBounds(exclusiveCorner);
    }

    /**
     * Checks if this coordinate has an x-value out of origin bounds while y is within origin bounds.
     * Origin bounds are defined by (0, 0) inclusive and the given exclusive corner.
     *
     * @param exclusiveCorner the exclusive corner coordinate defining the bounds
     * @return {@code true} if x is out of origin bounds and y is within origin bounds, {@code false} otherwise
     */
    public boolean isYWithinAndXOutOfOriginBounds(GridCoordinate exclusiveCorner) {
        return !isXWithinOriginBounds(exclusiveCorner) && isYWithinOriginBounds(exclusiveCorner);
    }

    /**
     * Checks if both x and y values of this coordinate are out of origin bounds.
     * Origin bounds are defined by (0, 0) inclusive and the given exclusive corner.
     *
     * @param exclusiveCorner the exclusive corner coordinate defining the bounds
     * @return {@code true} if both x and y are out of origin bounds, {@code false} otherwise
     */
    public boolean isXAndYOutOfOriginBounds(GridCoordinate exclusiveCorner) {
        return !isXWithinOriginBounds(exclusiveCorner) && !isYWithinOriginBounds(exclusiveCorner);
    }

    /**
     * Checks if this coordinate is in an even-numbered column.
     *
     * @return {@code true} if the x-coordinate is even, {@code false} otherwise
     */
    public boolean isEvenColumn() {
        return (x % 2) == 0;
    }

    /**
     * Checks if this coordinate is in an odd-numbered column.
     *
     * @return {@code true} if the x-coordinate is odd, {@code false} otherwise
     */
    public boolean isOddColumn() {
        return (x % 2) != 0;
    }

    /**
     * Checks if this coordinate is in an even-numbered row.
     *
     * @return {@code true} if the y-coordinate is even, {@code false} otherwise
     */
    public boolean isEvenRow() {
        return (y % 2) == 0;
    }

    /**
     * Checks if this coordinate is in an odd-numbered row.
     *
     * @return {@code true} if the y-coordinate is odd, {@code false} otherwise
     */
    public boolean isOddRow() {
        return (y % 2) != 0;
    }

    /**
     * Returns whether a triangle cell at this coordinate would be oriented with its tip downwards.
     * Only meaningful if the cell shape is {@link CellShape#TRIANGLE}.
     *
     * @return {@code true} if the triangle would point down, {@code false} if up
     */
    public boolean isTriangleCellPointingDown() {
        return isOddColumn() == isOddRow();
    }

    /**
     * Determines whether a hexagon cell at this coordinate should be vertically offset.
     * In a staggered hexagon grid, rows are vertically offset in every second column to create the staggered layout.
     * Even columns start at the base Y position, odd columns are shifted down by half a hexagon height.
     *
     * @return {@code true} if the hexagon cell at this coordinate is vertically offset, {@code false} otherwise
     */
    public boolean hasHexagonCellYOffset() {
        return isOddColumn();
    }

    /**
     * Clamps this coordinate to the rectangular bounds defined by the given minimum (inclusive)
     * and maximum (exclusive) values. If the coordinate lies outside the bounds, it is adjusted
     * to the nearest valid value within the bounds.
     *
     * @param minX the minimum x-coordinate (inclusive)
     * @param minY the minimum y-coordinate (inclusive)
     * @param maxX the maximum x-coordinate (exclusive)
     * @param maxY the maximum y-coordinate (exclusive)
     * @return a new GridCoordinate clamped to the specified bounds
     * @throws IllegalArgumentException if {@code maxX} is not greater than {@code minX} or {@code maxY} is not
     *                                  greater than {@code minY}
     */
    @SuppressWarnings("SpellCheckingInspection")
    public GridCoordinate clampToBounds(int minX, int minY, int maxX, int maxY) {
        if (maxX <= minX) {
            throw new IllegalArgumentException("maxX must be greater than minX, but was: minX=" + minX
                    + ", maxX=" + maxX);
        }
        if (maxY <= minY) {
            throw new IllegalArgumentException("maxY must be greater than minY, but was: minY=" + minY
                    + ", maxY=" + maxY);
        }
        int clampedX = Math.clamp(x, minX, maxX - 1);
        int clampedY = Math.clamp(y, minY, maxY - 1);
        return new GridCoordinate(clampedX, clampedY);
    }

    /**
     * Clamps this coordinate to the rectangular bounds defined by the given
     * minimum (inclusive) corner and maximum (exclusive) corner.
     *
     * @param minCorner the minimum corner (inclusive)
     * @param maxCorner the maximum corner (exclusive)
     * @return a new GridCoordinate clamped to the specified bounds
     * @throws IllegalArgumentException if the bounds are empty, i.e., a component of {@code maxCorner} is not greater
     *                                  than the same component of {@code minCorner}
     */
    public GridCoordinate clampToBounds(GridCoordinate minCorner, GridCoordinate maxCorner) {
        return clampToBounds(minCorner.x, minCorner.y, maxCorner.x, maxCorner.y);
    }

    /**
     * Clamps this coordinate to the rectangular bounds defined by the origin (0, 0)
     * and the given exclusive corner coordinate. If the coordinate lies outside the bounds, it is adjusted
     * to the nearest valid value within the bounds.
     *
     * @param exclusiveCorner the exclusive corner coordinate defining the bounds
     * @return a new GridCoordinate clamped to the specified bounds
     * @throws IllegalArgumentException if a component of {@code exclusiveCorner} is not positive
     */
    public GridCoordinate clampToOriginBounds(GridCoordinate exclusiveCorner) {
        return clampToBounds(ORIGIN, exclusiveCorner);
    }

    /**
     * Returns a new GridCoordinate with both x and y incremented by 1.
     * Useful when converting bounds (inclusive &lt;-&gt; exclusive).
     *
     * @return a new GridCoordinate with x + 1 and y + 1
     * @throws ArithmeticException if a component of the result does not fit in an {@code int}
     */
    public GridCoordinate incremented() {
        return new GridCoordinate(Math.incrementExact(x), Math.incrementExact(y));
    }

    /**
     * Returns a new GridCoordinate with both x and y decremented by 1.
     * Useful when converting bounds (inclusive &lt;-&gt; exclusive).
     *
     * @return a new GridCoordinate with x - 1 and y - 1
     * @throws ArithmeticException if a component of the result does not fit in an {@code int}
     */
    public GridCoordinate decremented() {
        return new GridCoordinate(Math.decrementExact(x), Math.decrementExact(y));
    }

    /**
     * Returns a new GridCoordinate offset by the given delta values.
     *
     * @param dx the amount to add to the x-coordinate (horizontal offset)
     * @param dy the amount to add to the y-coordinate (vertical offset)
     * @return a new GridCoordinate with x + dx and y + dy
     * @throws ArithmeticException if a component of the result does not fit in an {@code int}
     * @see #offset(GridOffset)
     */
    public GridCoordinate offset(int dx, int dy) {
        return new GridCoordinate(Math.addExact(x, dx), Math.addExact(y, dy));
    }

    /**
     * Returns a new GridCoordinate offset by the given GridOffset.
     *
     * @param offset the GridOffset specifying the delta for x and y
     * @return a new GridCoordinate with x + offset.dx() and y + offset.dy()
     * @throws ArithmeticException if a component of the result does not fit in an {@code int}
     * @see #offset(int, int)
     */
    public GridCoordinate offset(GridOffset offset) {
        return offset(offset.dx(), offset.dy());
    }

    /**
     * Returns the offset (delta) from this coordinate to the specified target coordinate.
     *
     * <p>The offset is computed as (target.x - this.x, target.y - this.y).
     *
     * @param target the target coordinate
     * @return a new GridOffset representing the difference from this to the target coordinate
     * @throws ArithmeticException if a component of the result does not fit in an {@code int}
     * @see GridOffset#between(GridCoordinate, GridCoordinate)
     */
    public GridOffset offsetTo(GridCoordinate target) {
        return GridOffset.between(this, target);
    }

    /**
     * Compares this coordinate with another coordinate using lexicographic order:
     * first by {@code x}, then by {@code y}.
     *
     * @param other the coordinate to compare against
     * @return a negative value if this coordinate is smaller, {@code 0} if equal,
     * or a positive value if this coordinate is greater
     */
    @Override
    public int compareTo(GridCoordinate other) {
        int xCompare = Integer.compare(x, other.x);
        if (xCompare != 0) {
            return xCompare;
        }
        return Integer.compare(y, other.y);
    }

    /**
     * Returns a hash code that is distinct for all coordinates with {@code 0 <= x, y < 65536}, which includes all
     * coordinates of the largest grid ({@link GridSize#MAX_SIZE}).
     *
     * <p>The hash code spreads the coordinates of a grid over the low bits, so that hash-based collections such as
     * {@link java.util.HashMap} keep few collisions also on large grids.
     *
     * @return the hash code of this coordinate
     */
    @Override
    public int hashCode() {
        return ((x << 16) ^ y) * 0x9E37_79B1;
    }

    /**
     * Returns a short, human-readable string representation of this coordinate.
     *
     * <p>Format: {@code (x, y)}, e.g., {@code (15, 20)}. Returns {@code (illegal)} if this coordinate equals the
     * constant {@link #ILLEGAL}.
     *
     * @return a concise display string for this coordinate
     */
    public String toDisplayString() {
        if (equals(ILLEGAL)) {
            return "(illegal)";
        }
        return String.format(Locale.ROOT, "(%d, %d)", x, y);
    }

    private boolean isXWithinOriginBounds(GridCoordinate exclusiveCorner) {
        return (x >= MIN_VALID_COORDINATE) && (x < exclusiveCorner.x);
    }

    private boolean isYWithinOriginBounds(GridCoordinate exclusiveCorner) {
        return (y >= MIN_VALID_COORDINATE) && (y < exclusiveCorner.y);
    }

}
