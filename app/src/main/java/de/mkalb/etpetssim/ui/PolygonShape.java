package de.mkalb.etpetssim.ui;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable shape of filled polygons that is drawn into a cell of any cell shape and size.
 *
 * <p>The points are normalized: the origin is the center of the cell, {@code 1.0} is its inner radius, and y points
 * down. Points may lie outside the inner circle. If a shape is drawn rotated to a direction, its normalized points
 * describe the shape facing north.
 *
 * @param parts the parts in drawing order; later parts cover earlier ones
 */
public record PolygonShape(List<Part> parts) {

    /**
     * Creates a shape with an unmodifiable copy of the parts.
     *
     * @throws IllegalArgumentException if {@code parts} is empty
     */
    public PolygonShape {
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("parts must not be empty, but was: " + parts);
        }
        parts = List.copyOf(parts);
    }

    /**
     * One filled polygon of a {@link PolygonShape}.
     *
     * @param points    the normalized vertices of the polygon
     * @param fillColor the color used to fill the polygon
     */
    public record Part(List<Point2D> points, Color fillColor) {

        private static final int MIN_POINT_COUNT = 3;

        /**
         * Creates a part with an unmodifiable copy of the points.
         *
         * @throws IllegalArgumentException if {@code points} has fewer than 3 elements or a coordinate is not finite
         */
        public Part {
            if (points.size() < MIN_POINT_COUNT) {
                throw new IllegalArgumentException("points must have at least " + MIN_POINT_COUNT
                        + " elements, but was: " + points);
            }
            if (!points.stream().allMatch(point -> Double.isFinite(point.getX()) && Double.isFinite(point.getY()))) {
                throw new IllegalArgumentException("points must be finite, but was: " + points);
            }
            points = List.copyOf(points);
        }

        /**
         * Creates a part from a flat list of coordinates.
         *
         * @param fillColor   the color used to fill the polygon
         * @param coordinates the normalized coordinates of the vertices as alternating x and y values
         * @return the part
         * @throws IllegalArgumentException if the number of coordinates is odd, if they describe fewer than 3 points,
         *                                  or if a coordinate is not finite
         */
        public static Part of(Color fillColor, double... coordinates) {
            if ((coordinates.length % 2) != 0) {
                throw new IllegalArgumentException("coordinates must have an even length, but was: "
                        + coordinates.length);
            }
            List<Point2D> points = new ArrayList<>(coordinates.length / 2);
            for (int i = 0; i < coordinates.length; i += 2) {
                points.add(new Point2D(coordinates[i], coordinates[i + 1]));
            }
            return new Part(points, fillColor);
        }

    }

}
