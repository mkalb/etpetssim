package de.mkalb.etpetssim.ui;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class PolygonShapeTest {

    private static final List<Point2D> TRIANGLE_POINTS = List.of(
            new Point2D(0.0d, -1.0d), new Point2D(1.5d, 1.0d), new Point2D(-1.5d, 1.0d));

    @Test
    void testRecord() {
        PolygonShape.Part first = new PolygonShape.Part(TRIANGLE_POINTS, Color.RED);
        PolygonShape.Part second = new PolygonShape.Part(TRIANGLE_POINTS, Color.BLUE);
        List<PolygonShape.Part> parts = new ArrayList<>(List.of(first, second));

        PolygonShape shape = new PolygonShape(parts);
        parts.clear();

        assertAll(
                () -> assertEquals(List.of(first, second), shape.parts()),
                () -> assertThrows(UnsupportedOperationException.class, () -> shape.parts().clear())
        );
    }

    @Test
    void testConstructorRejectsEmptyParts() {
        assertThrows(IllegalArgumentException.class, () -> new PolygonShape(List.of()));
    }

    @Test
    void testPartRecord() {
        List<Point2D> points = new ArrayList<>(TRIANGLE_POINTS);

        PolygonShape.Part part = new PolygonShape.Part(points, Color.RED);
        points.clear();

        assertAll(
                () -> assertEquals(TRIANGLE_POINTS, part.points()),
                () -> assertEquals(Color.RED, part.fillColor()),
                () -> assertThrows(UnsupportedOperationException.class, () -> part.points().clear())
        );
    }

    @Test
    void testPartConstructorRejectsTooFewPoints() {
        assertThrows(IllegalArgumentException.class,
                () -> new PolygonShape.Part(TRIANGLE_POINTS.subList(0, 2), Color.RED));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void testPartConstructorRejectsNonFiniteCoordinates(double coordinate) {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new PolygonShape.Part(
                        List.of(Point2D.ZERO, new Point2D(1.0d, 0.0d), new Point2D(coordinate, 1.0d)), Color.RED)),
                () -> assertThrows(IllegalArgumentException.class, () -> new PolygonShape.Part(
                        List.of(Point2D.ZERO, new Point2D(1.0d, 0.0d), new Point2D(1.0d, coordinate)), Color.RED))
        );
    }

    @Test
    void testPartOf() {
        assertEquals(new PolygonShape.Part(TRIANGLE_POINTS, Color.RED),
                PolygonShape.Part.of(Color.RED, 0.0d, -1.0d, 1.5d, 1.0d, -1.5d, 1.0d));
    }

    @Test
    void testPartOfRejectsOddNumberOfCoordinates() {
        assertThrows(IllegalArgumentException.class,
                () -> PolygonShape.Part.of(Color.RED, 0.0d, -1.0d, 1.5d, 1.0d, -1.5d, 1.0d, 0.5d));
    }

}
