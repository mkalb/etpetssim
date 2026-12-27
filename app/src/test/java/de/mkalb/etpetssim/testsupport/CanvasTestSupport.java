package de.mkalb.etpetssim.testsupport;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.GridCanvasGeometry;
import javafx.geometry.Point2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.paint.Color;

/**
 * Utility class for checking the colors that are drawn into the cells of a canvas.
 */
public final class CanvasTestSupport {

    private CanvasTestSupport() {
    }

    /**
     * Returns the color of the canvas pixel at a position in a cell. Must be called on the JavaFX Application Thread.
     *
     * <p>The position is normalized: the origin is the center of the cell, {@code 1.0} is its inner radius, and y
     * points down.
     *
     * @param painter     the painter whose canvas is read
     * @param coordinate  the grid coordinate of the cell
     * @param normalizedX the normalized x-coordinate in the cell
     * @param normalizedY the normalized y-coordinate in the cell
     * @return the color of the pixel; transparent if nothing is drawn there
     */
    public static Color snapshotColorInCell(FXGridCanvasPainter painter, GridCoordinate coordinate,
                                            double normalizedX, double normalizedY) {
        Point2D center = GridCanvasGeometry.computeCellCenter(coordinate, painter.cellDimension(),
                painter.gridStructure().cellShape());
        double innerRadius = painter.cellDimension().innerRadius();
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return painter.canvas().snapshot(parameters, null).getPixelReader().getColor(
                Math.toIntExact(Math.round(center.getX() + (normalizedX * innerRadius))),
                Math.toIntExact(Math.round(center.getY() + (normalizedY * innerRadius))));
    }

}
