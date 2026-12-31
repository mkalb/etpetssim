package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import javafx.geometry.Dimension2D;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Draws grids, cells, shapes, pixels, and text on one JavaFX {@link Canvas}.
 *
 * <p>The cell edge length given at construction defines the length of each edge of the cell
 * (TRIANGLE, SQUARE, HEXAGON) in pixels; the cell and grid dimensions are computed once from it.
 *
 * <p>The methods that draw at a grid coordinate skip a cell outside the canvas, so that the drawing cost depends on
 * the canvas size instead of the grid size. The grid starts at the canvas origin, so a cell is outside the canvas if
 * the top-left corner of its bounds lies at or beyond the right or bottom edge of the canvas at the time of the call.
 * Partly visible cells are drawn. The check is not exact: strokes, scale factors, enlarged cells, shapes matching the
 * cell width, outer circles, polygon shapes, and texts that reach from a skipped cell into the canvas are missing. The
 * methods that take canvas positions instead of grid coordinates do not skip cells.
 *
 * <p>If the painter repeats edge cells, the methods that draw at a grid coordinate also draw a cell at the edge of a
 * wrapping axis at its repeated coordinates outside the grid
 * ({@link GridCanvasGeometry#computeRepeatedCoordinates(GridCoordinate, GridStructure)}). The canvas check applies to
 * each of these coordinates separately, so a repeated cell can be drawn although its original lies outside the canvas.
 */
public final class FXGridCanvasPainter {

    /**
     * The minimum inner radius in pixels of a cell that {@link #drawCell(GridCoordinate, Paint, Paint, double)}
     * enlarges. The enlargement would visibly distort smaller cells.
     */
    private static final double ENLARGED_CELL_INNER_RADIUS_MIN = 2.0d;

    /**
     * The distance in texture pixels by which the edges of an enlarged cell move outward.
     */
    private static final double CELL_ENLARGEMENT = 0.5d;
    private static final double DEFAULT_TEXTURE_SCALE = 1.0d;

    /**
     * The maximum number of shapes with a mask (filled polygons, polygon borders, and polylines) that are drawn between
     * two invisible rectangles. The rectangles work around a bug in the hardware rendering of JavaFX (JDK-8401231),
     * checked with JavaFX 27.0.1.1, that draws single shapes with a wrong form, so that small holes appear between
     * cells.
     *
     * <p>JavaFX stores the anti-aliasing mask of each of these shapes in a shared buffer and adds a quad that refers to
     * the position of the mask. When the vertex buffer is full, JavaFX draws the stored quads and starts again at the
     * beginning of the mask buffer. The quad that triggers this is added only afterwards and keeps its old mask
     * position, which later shapes can overwrite before the quad is drawn. The vertex buffer holds 4096 quads, or 256
     * with {@code -Dprism.supershader=false}; the interval is below both, so that shapes with a mask never fill the
     * buffer.
     *
     * <p>The measurements and the programs that check the bug with hardware rendering are in
     * https://github.com/mkalb/etpetssim/issues/234 and its sub-issues. The workaround can be removed when JavaFX has
     * fixed the bug and the check through this painter, described in a sub-issue, shows no wrong pixels without the
     * workaround. The tests use software rendering, which does not have the bug.
     */
    private static final int MASK_FLUSH_INTERVAL = 200;

    private final Canvas canvas;
    private final GridStructure structure;

    private final GraphicsContext graphicsContext2D;
    private final CellDimension cellDimension;
    private final Dimension2D gridDimension2D;
    private final Text textHelper;
    /**
     * The scale factor for cells filled without seams; {@code 1.0} if the cells keep their exact shape.
     */
    private final double enlargedCellScale;
    private final boolean edgeCellsRepeated;

    /**
     * The number of shapes with a mask drawn since the last invisible rectangle (see {@link #MASK_FLUSH_INTERVAL}).
     */
    private int maskShapeCount;

    /**
     * Creates a painter for the given canvas and grid structure, whose canvas texture has one pixel per canvas pixel,
     * and which does not repeat edge cells.
     *
     * @param canvas         the canvas to draw on
     * @param structure      the structure of the grid, defining its cell shape and size
     * @param cellEdgeLength the length of each edge of the cell in pixels
     * @throws IllegalArgumentException if {@code cellEdgeLength} is outside the inclusive range
     *                                  [{@link GridCanvasGeometry#MIN_EDGE_LENGTH},
     *                                  {@link GridCanvasGeometry#MAX_EDGE_LENGTH}]
     */
    public FXGridCanvasPainter(Canvas canvas, GridStructure structure, double cellEdgeLength) {
        this(canvas, structure, cellEdgeLength, DEFAULT_TEXTURE_SCALE);
    }

    /**
     * Creates a painter for the given canvas and grid structure and the scale of the canvas texture, which does not
     * repeat edge cells.
     *
     * @param canvas         the canvas to draw on
     * @param structure      the structure of the grid, defining its cell shape and size
     * @param cellEdgeLength the length of each edge of the cell in pixels
     * @param textureScale   the number of texture pixels per canvas pixel in each direction, at least {@code 1.0};
     *                       JavaFX uses the highest display scaling of all screens, rounded up to a whole number
     * @throws IllegalArgumentException if {@code cellEdgeLength} is outside the inclusive range
     *                                  [{@link GridCanvasGeometry#MIN_EDGE_LENGTH},
     *                                  {@link GridCanvasGeometry#MAX_EDGE_LENGTH}], or if {@code textureScale} is not
     *                                  finite or less than {@code 1.0}
     */
    public FXGridCanvasPainter(Canvas canvas, GridStructure structure, double cellEdgeLength, double textureScale) {
        this(canvas, structure, cellEdgeLength, textureScale, false);
    }

    /**
     * Creates a painter for the given canvas and grid structure, the scale of the canvas texture, and the repetition of
     * edge cells.
     *
     * @param canvas            the canvas to draw on
     * @param structure         the structure of the grid, defining its cell shape and size
     * @param cellEdgeLength    the length of each edge of the cell in pixels
     * @param textureScale      the number of texture pixels per canvas pixel in each direction, at least {@code 1.0};
     *                          JavaFX uses the highest display scaling of all screens, rounded up to a whole number
     * @param edgeCellsRepeated {@code true} to also draw the cells at the edges of a wrapping axis at their repeated
     *                          coordinates outside the grid (see the class description)
     * @throws IllegalArgumentException if {@code cellEdgeLength} is outside the inclusive range
     *                                  [{@link GridCanvasGeometry#MIN_EDGE_LENGTH},
     *                                  {@link GridCanvasGeometry#MAX_EDGE_LENGTH}], or if {@code textureScale} is not
     *                                  finite or less than {@code 1.0}
     */
    public FXGridCanvasPainter(Canvas canvas, GridStructure structure, double cellEdgeLength, double textureScale,
                               boolean edgeCellsRepeated) {
        if (!Double.isFinite(textureScale) || (textureScale < 1.0d)) {
            throw new IllegalArgumentException("textureScale must be finite and at least 1.0, but was: "
                    + textureScale);
        }
        this.canvas = canvas;
        this.structure = structure;
        graphicsContext2D = canvas.getGraphicsContext2D();
        cellDimension = GridCanvasGeometry.computeCellDimension(cellEdgeLength, structure.cellShape());
        gridDimension2D = GridCanvasGeometry.computeGridDimension(structure.size(), cellDimension,
                structure.cellShape());
        // Reusable Text instance for measuring text.
        textHelper = new Text();
        enlargedCellScale = computeEnlargedCellScale(cellDimension, structure.cellShape(), textureScale);
        this.edgeCellsRepeated = edgeCellsRepeated;
    }

    private static double computeEnlargedCellScale(CellDimension cellDimension, CellShape cellShape,
                                                   double textureScale) {
        double innerRadius = cellDimension.innerRadius();
        if ((cellShape == CellShape.SQUARE) || (innerRadius < ENLARGED_CELL_INNER_RADIUS_MIN)) {
            return 1.0d;
        }
        // All edges of a regular polygon have the distance of the inner radius from the center.
        return (innerRadius + (CELL_ENLARGEMENT / textureScale)) / innerRadius;
    }

    private static boolean hasStroke(@Nullable Paint strokeColor, double strokeLineWidth) {
        return (strokeColor != null) && (strokeLineWidth > 0.0d);
    }

    /**
     * Scales the vertices of a polygon outward or inward from a given center point by the specified scale factor.
     *
     * @param xPoints the x-coordinates of the polygon's vertices
     * @param yPoints the y-coordinates of the polygon's vertices
     * @param centerX the x-coordinate of the center point
     * @param centerY the y-coordinate of the center point
     * @param scale   the scale factor (greater than 1 enlarges, less than 1 shrinks)
     * @return a two-dimensional array containing the scaled x and y coordinates
     */
    private static double[][] scalePolygonFromCenter(double[] xPoints, double[] yPoints,
                                                     double centerX, double centerY,
                                                     double scale) {
        double[] newX = new double[xPoints.length];
        double[] newY = new double[yPoints.length];
        for (int i = 0; i < xPoints.length; i++) {
            double dx = xPoints[i] - centerX;
            double dy = yPoints[i] - centerY;
            newX[i] = centerX + (dx * scale);
            newY[i] = centerY + (dy * scale);
        }
        return new double[][]{newX, newY};
    }

    private static boolean isDrawableEdgeLength(double edgeLength) {
        return (edgeLength >= GridCanvasGeometry.MIN_EDGE_LENGTH) && (edgeLength <= GridCanvasGeometry.MAX_EDGE_LENGTH);
    }

    public Canvas canvas() {
        return canvas;
    }

    public GridStructure gridStructure() {
        return structure;
    }

    public GraphicsContext graphicsContext2D() {
        return graphicsContext2D;
    }

    public CellDimension cellDimension() {
        return cellDimension;
    }

    /**
     * Returns the pixel width and height of the entire grid area.
     *
     * @return the pixel dimensions of the grid area
     */
    public Dimension2D gridDimension2D() {
        return gridDimension2D;
    }

    /**
     * Checks whether the given grid coordinate lies inside the drawable grid area.
     *
     * @param coordinate the grid coordinate to check
     * @return {@code true} if the coordinate is inside the grid area, {@code false} otherwise
     * @see #isOutsideGrid(GridCoordinate)
     */
    public boolean isInsideGrid(GridCoordinate coordinate) {
        return structure.isCoordinateValid(coordinate);
    }

    /**
     * Checks whether the given grid coordinate lies outside the drawable grid area.
     * If a drawing method is called with a coordinate outside the grid, the result may be invisible,
     * clipped, or cause unexpected rendering behavior depending on the canvas size and context.
     *
     * @param coordinate the grid coordinate to check
     * @return {@code true} if the coordinate is outside the grid area, {@code false} otherwise
     * @see #isInsideGrid(GridCoordinate)
     */
    public boolean isOutsideGrid(GridCoordinate coordinate) {
        return !isInsideGrid(coordinate);
    }

    /**
     * Fills the entire canvas background with the specified color.
     *
     * @param fillColor the color used to fill the canvas background
     */
    public void fillCanvasBackground(Paint fillColor) {
        graphicsContext2D.setFill(fillColor);
        graphicsContext2D.fillRect(0.0d, 0.0d, canvas.getWidth(), canvas.getHeight());
    }

    /**
     * Clears the entire canvas background.
     */
    public void clearCanvasBackground() {
        graphicsContext2D.clearRect(0.0d, 0.0d, canvas.getWidth(), canvas.getHeight());
    }

    /**
     * Fills the background of the grid area ({@link #gridDimension2D()}) with the specified color.
     *
     * @param fillColor the color used to fill the grid background
     */
    public void fillGridBackground(Paint fillColor) {
        graphicsContext2D.setFill(fillColor);
        graphicsContext2D.fillRect(0.0d, 0.0d, gridDimension2D.getWidth(), gridDimension2D.getHeight());
    }

    /**
     * Clears the background of the grid area ({@link #gridDimension2D()}).
     */
    public void clearGridBackground() {
        graphicsContext2D.clearRect(0.0d, 0.0d, gridDimension2D.getWidth(), gridDimension2D.getHeight());
    }

    /**
     * Draws a cell at the specified grid coordinate using the given fill and stroke colors.
     * Positions outside the canvas are skipped (see the class description).
     *
     * <p>Triangle and hexagon cells are enlarged slightly, so that no background shows through between adjacent cells:
     * each edge moves outward by half a pixel of the canvas texture. A cell keeps its exact shape if its inner radius
     * is less than 2 pixels, if a border is drawn, or if the fill is not opaque, because overlapping translucent cells
     * would show darker lines. Square cells always keep their exact shape.
     *
     * @param coordinate      the grid coordinate of the cell to draw
     * @param fillColor       the color used to fill the cell, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the cell's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     */
    public void drawCell(GridCoordinate coordinate,
                         @Nullable Paint fillColor, @Nullable Paint strokeColor,
                         double strokeLineWidth) {
        if ((enlargedCellScale > 1.0d) && !hasStroke(strokeColor, strokeLineWidth)
                && (fillColor != null) && fillColor.isOpaque()) {
            drawScaledCell(coordinate, fillColor, null, 0.0d, enlargedCellScale);
            return;
        }
        // Optimization hint: Consider using `fillRect` or `PixelWriter.setColor()` for SQUARE cells.
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> {
            double[][] cellPolygon = GridCanvasGeometry.computeCellPolygon(visibleCoordinate, cellDimension,
                    structure.cellShape());
            drawPolygon(cellPolygon[0], cellPolygon[1], fillColor, strokeColor, strokeLineWidth);
        });
    }

    /**
     * Draws a cell at the specified grid coordinate, scaling its polygon shape from the center
     * by the given scale factor before rendering. The scale factor is applied exactly; use
     * {@link #drawCell(GridCoordinate, Paint, Paint, double)} to fill adjacent cells without visible seams.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate of the cell to draw
     * @param fillColor       the color used to fill the cell, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the cell's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param scale           the scale factor to apply to the cell polygon (e.g. 1.01 for 1% larger)
     */
    public void drawScaledCell(GridCoordinate coordinate,
                               @Nullable Paint fillColor, @Nullable Paint strokeColor,
                               double strokeLineWidth,
                               double scale) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> {
            double[][] cellPolygon = GridCanvasGeometry.computeCellPolygon(visibleCoordinate, cellDimension,
                    structure.cellShape());
            Point2D center = computeCellCenter(visibleCoordinate);
            double[][] scaled = scalePolygonFromCenter(cellPolygon[0], cellPolygon[1], center.getX(), center.getY(),
                    scale);
            drawPolygon(scaled[0], scaled[1], fillColor, strokeColor, strokeLineWidth);
        });
    }

    /**
     * Draws a partial frame (one or more connected edges) of a cell at the specified grid coordinate.
     * The frame segment is defined by the cell's shape and the given side.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate of the cell whose frame segment is to be drawn
     * @param strokeColor     the color used to draw the frame segment
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param side            the side specifying which part of the cell frame to draw
     */
    public void drawCellFrameSegment(GridCoordinate coordinate,
                                     Paint strokeColor,
                                     double strokeLineWidth,
                                     CellShapeSide side) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> {
            double[][] polyline = GridCanvasGeometry.computeCellFrameSegmentPolyline(visibleCoordinate, cellDimension,
                    structure.cellShape(), side);
            drawPolyline(polyline[0], polyline[1], strokeColor, strokeLineWidth);
        });
    }

    /**
     * Draws the bounding box of a cell at the specified grid coordinate.
     * The bounding box is defined by the cell's shape and dimensions.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate of the cell whose bounding box is to be drawn
     * @param fillColor       the color used to fill the bounding box, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the bounding box's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param strokeType      specifies how the stroke is rendered relative to the bounding box outline
     */
    public void drawCellBoundingBox(GridCoordinate coordinate,
                                    @Nullable Paint fillColor, @Nullable Paint strokeColor,
                                    double strokeLineWidth, StrokeType strokeType) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> drawRectangle(
                GridCanvasGeometry.computeCellBounds(visibleCoordinate, cellDimension, structure.cellShape()),
                fillColor, strokeColor, strokeLineWidth, strokeType));
    }

    /**
     * Draws the inner circle of a cell at the specified grid coordinate.
     * The inner circle is defined by the cell's inner radius and center point.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate of the cell whose inner circle is to be drawn
     * @param fillColor       the color used to fill the inner circle, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the inner circle's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param strokeType      specifies how the stroke is rendered relative to the circle outline
     */
    public void drawCellInnerCircle(GridCoordinate coordinate,
                                    @Nullable Paint fillColor, @Nullable Paint strokeColor,
                                    double strokeLineWidth, StrokeType strokeType) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> drawCircle(computeCellCenter(visibleCoordinate),
                cellDimension.innerRadius(), fillColor, strokeColor, strokeLineWidth, strokeType));
    }

    /**
     * Draws the outer circle of a cell at the specified grid coordinate.
     * The outer circle is defined by the cell's outer radius and center point.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate of the cell whose outer circle is to be drawn
     * @param fillColor       the color used to fill the outer circle, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the outer circle's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param strokeType      specifies how the stroke is rendered relative to the circle outline
     */
    public void drawCellOuterCircle(GridCoordinate coordinate,
                                    @Nullable Paint fillColor, @Nullable Paint strokeColor,
                                    double strokeLineWidth, StrokeType strokeType) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> drawCircle(computeCellCenter(visibleCoordinate),
                cellDimension.outerRadius(), fillColor, strokeColor, strokeLineWidth, strokeType));
    }

    /**
     * Draws a triangle on the canvas at the specified grid coordinate.
     * The triangle is defined by its edge length and is drawn with optional fill and stroke properties.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate         the grid coordinate where the triangle will be drawn
     * @param triangleEdgeLength the length of each edge of the triangle in pixels
     * @param fillColor          the color used to fill the triangle, or {@code null} if no fill is desired
     * @param strokeColor        the color used to draw the triangle's border, or {@code null} if no border is desired
     * @param strokeLineWidth    the width of the stroke line in pixels
     * @throws IllegalArgumentException if {@code triangleEdgeLength} is outside
     *                                  [{@link GridCanvasGeometry#MIN_EDGE_LENGTH},
     *                                  {@link GridCanvasGeometry#MAX_EDGE_LENGTH}]
     */
    public void drawTriangle(GridCoordinate coordinate, double triangleEdgeLength,
                             @Nullable Paint fillColor, @Nullable Paint strokeColor,
                             double strokeLineWidth) {
        // In a hexagon grid with an odd height, the orientation at a repeated coordinate would differ from the original
        boolean isPointingDown = coordinate.isTriangleCellPointingDown();
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> {
            CellDimension triangleCellDimension = GridCanvasGeometry.computeCellDimension(triangleEdgeLength,
                    CellShape.TRIANGLE);
            double[][] trianglePoints = GridCanvasGeometry.computeTrianglePolygon(toCanvasPosition(visibleCoordinate),
                    triangleCellDimension, isPointingDown);
            drawPolygon(trianglePoints[0], trianglePoints[1], fillColor, strokeColor, strokeLineWidth);
        });
    }

    /**
     * Draws a triangle at the specified grid coordinate with its edge length converted
     * so that the triangle matches the width of the current cell shape.
     * The triangle is drawn with optional fill and stroke properties.
     * Nothing is drawn if the converted edge length is outside
     * [{@link GridCanvasGeometry#MIN_EDGE_LENGTH}, {@link GridCanvasGeometry#MAX_EDGE_LENGTH}].
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate where the triangle will be drawn
     * @param fillColor       the color used to fill the triangle, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the triangle's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     */
    public void drawTriangleMatchingCellWidth(GridCoordinate coordinate,
                                              @Nullable Paint fillColor, @Nullable Paint strokeColor,
                                              double strokeLineWidth) {
        double convertedEdgeLength = GridCanvasGeometry.computeEdgeLengthToMatchWidth(cellDimension.edgeLength(),
                structure.cellShape(), CellShape.TRIANGLE);
        if (isDrawableEdgeLength(convertedEdgeLength)) {
            drawTriangle(coordinate, convertedEdgeLength, fillColor, strokeColor, strokeLineWidth);
        }
    }

    /**
     * Draws a hexagon on the canvas at the specified grid coordinate.
     * The hexagon is defined by its edge length and is drawn with optional fill and stroke properties.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate        the grid coordinate where the hexagon will be drawn
     * @param hexagonEdgeLength the length of each edge of the hexagon in pixels
     * @param fillColor         the color used to fill the hexagon, or {@code null} if no fill is desired
     * @param strokeColor       the color used to draw the hexagon's border, or {@code null} if no border is desired
     * @param strokeLineWidth   the width of the stroke line in pixels
     * @throws IllegalArgumentException if {@code hexagonEdgeLength} is outside
     *                                  [{@link GridCanvasGeometry#MIN_EDGE_LENGTH},
     *                                  {@link GridCanvasGeometry#MAX_EDGE_LENGTH}]
     */
    public void drawHexagon(GridCoordinate coordinate, double hexagonEdgeLength,
                            @Nullable Paint fillColor, @Nullable Paint strokeColor,
                            double strokeLineWidth) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> {
            CellDimension hexagonCellDimension = GridCanvasGeometry.computeCellDimension(hexagonEdgeLength,
                    CellShape.HEXAGON);
            double[][] hexagonPoints = GridCanvasGeometry.computeHexagonPolygon(toCanvasPosition(visibleCoordinate),
                    hexagonCellDimension);
            drawPolygon(hexagonPoints[0], hexagonPoints[1], fillColor, strokeColor, strokeLineWidth);
        });
    }

    /**
     * Draws a hexagon at the specified grid coordinate with its edge length converted
     * so that the hexagon matches the width of the current cell shape.
     * The hexagon is drawn with optional fill and stroke properties.
     * Nothing is drawn if the converted edge length is outside
     * [{@link GridCanvasGeometry#MIN_EDGE_LENGTH}, {@link GridCanvasGeometry#MAX_EDGE_LENGTH}].
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate      the grid coordinate where the hexagon will be drawn
     * @param fillColor       the color used to fill the hexagon, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the hexagon's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     */
    public void drawHexagonMatchingCellWidth(GridCoordinate coordinate,
                                             @Nullable Paint fillColor, @Nullable Paint strokeColor,
                                             double strokeLineWidth) {
        double convertedEdgeLength = GridCanvasGeometry.computeEdgeLengthToMatchWidth(cellDimension.edgeLength(),
                structure.cellShape(), CellShape.HEXAGON);
        if (isDrawableEdgeLength(convertedEdgeLength)) {
            drawHexagon(coordinate, convertedEdgeLength, fillColor, strokeColor, strokeLineWidth);
        }
    }

    /**
     * Draws a polygon shape upright into the cell at the specified grid coordinate.
     * The shape is scaled to the inner radius of the cell and moved to its center; its parts are filled in their order.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate the grid coordinate of the cell
     * @param shape      the shape to draw
     */
    public void drawPolygonShapeInCell(GridCoordinate coordinate, PolygonShape shape) {
        drawPolygonShapeInCell(coordinate, shape, CompassDirection.N);
    }

    /**
     * Draws a polygon shape into the cell at the specified grid coordinate, rotated to the given direction.
     * The shape faces north in its normalized form. It is rotated around its origin by the angle of the direction for
     * the cell shape ({@link GridCanvasGeometry#computeRotationAngle(CompassDirection, CellShape)}), scaled to the
     * inner radius of the cell, and moved to its center; its parts are filled in their order.
     * Positions outside the canvas are skipped (see the class description).
     *
     * @param coordinate the grid coordinate of the cell
     * @param shape      the shape to draw
     * @param direction  the direction the drawn shape faces
     */
    public void drawPolygonShapeInCell(GridCoordinate coordinate, PolygonShape shape, CompassDirection direction) {
        double angle = Math.toRadians(GridCanvasGeometry.computeRotationAngle(direction, structure.cellShape()));
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        drawAtVisibleCoordinates(coordinate, visibleCoordinate -> {
            Point2D center = computeCellCenter(visibleCoordinate);
            for (PolygonShape.Part part : shape.parts()) {
                drawPolygonShapePart(center, part, sin, cos);
            }
        });
    }

    /**
     * Draws a rectangle on the canvas with optional fill and stroke properties.
     * The stroke can be adjusted to be inside, outside, or centered relative to the rectangle's outline.
     * An inside stroke at least as wide as the shorter side of the rectangle is not drawn.
     *
     * @param rectangle       the rectangle to be drawn
     * @param fillColor       the color used to fill the rectangle, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the rectangle's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param strokeType      specifies how the stroke is rendered relative to the rectangle's outline
     */
    public void drawRectangle(Rectangle2D rectangle,
                              @Nullable Paint fillColor, @Nullable Paint strokeColor,
                              double strokeLineWidth, StrokeType strokeType) {
        if ((rectangle.getWidth() > 0.0d) && (rectangle.getHeight() > 0.0d)) {
            if (fillColor != null) {
                graphicsContext2D.setFill(fillColor);
                graphicsContext2D.fillRect(rectangle.getMinX(), rectangle.getMinY(), rectangle.getWidth(),
                        rectangle.getHeight());
            }

            if ((strokeColor != null) && (strokeLineWidth > 0.0d)) {
                graphicsContext2D.setStroke(strokeColor);
                graphicsContext2D.setLineWidth(strokeLineWidth);
                double adjustment = switch (strokeType) {
                    case INSIDE -> strokeLineWidth / 2.0d;
                    case OUTSIDE -> -strokeLineWidth / 2.0d;
                    case CENTERED -> 0.0d;
                };
                double strokeWidth = rectangle.getWidth() - (adjustment * 2);
                double strokeHeight = rectangle.getHeight() - (adjustment * 2);
                if ((strokeWidth > 0.0d) && (strokeHeight > 0.0d)) {
                    graphicsContext2D.strokeRect(
                            rectangle.getMinX() + adjustment,
                            rectangle.getMinY() + adjustment,
                            strokeWidth,
                            strokeHeight
                    );
                }
            }
        }
    }

    /**
     * Draws a polygon on the canvas with optional fill and stroke properties.
     * Nothing is drawn if the arrays are empty or differ in length.
     *
     * @param xPoints         an array of x-coordinates for the vertices of the polygon
     * @param yPoints         an array of y-coordinates for the vertices of the polygon
     * @param fillColor       the color used to fill the polygon, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the polygon's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     */
    public void drawPolygon(double[] xPoints, double[] yPoints,
                            @Nullable Paint fillColor, @Nullable Paint strokeColor,
                            double strokeLineWidth) {
        if ((xPoints.length > 0) && (xPoints.length == yPoints.length)) {
            if (fillColor != null) {
                countMaskShapeAndFlush();
                graphicsContext2D.setFill(fillColor);
                graphicsContext2D.fillPolygon(xPoints, yPoints, xPoints.length);
            }
            if (hasStroke(strokeColor, strokeLineWidth)) {
                countMaskShapeAndFlush();
                graphicsContext2D.setStroke(strokeColor);
                graphicsContext2D.setLineWidth(strokeLineWidth);
                graphicsContext2D.strokePolygon(xPoints, yPoints, xPoints.length);
            }
        }
    }

    /**
     * Draws a polyline (an open series of connected line segments) on the canvas.
     * The polyline is defined by arrays of x- and y-coordinates for its vertices.
     * Nothing is drawn if the arrays are empty or differ in length.
     *
     * @param xPoints         an array of x-coordinates for the vertices of the polyline
     * @param yPoints         an array of y-coordinates for the vertices of the polyline
     * @param strokeColor     the color used to draw the line segments
     * @param strokeLineWidth the width of the stroke line in pixels
     */
    public void drawPolyline(double[] xPoints, double[] yPoints,
                             Paint strokeColor,
                             double strokeLineWidth) {
        if ((xPoints.length > 0) && (xPoints.length == yPoints.length)) {
            if (strokeLineWidth > 0) {
                countMaskShapeAndFlush();
                graphicsContext2D.setStroke(strokeColor);
                graphicsContext2D.setLineWidth(strokeLineWidth);
                graphicsContext2D.strokePolyline(xPoints, yPoints, xPoints.length);
            }
        }
    }

    /**
     * Draws a single pixel directly on the canvas using the PixelWriter.
     * Checks if the given coordinates are within the canvas bounds
     * and if a valid color is provided before drawing the pixel.
     *
     * @param x         the x-coordinate of the pixel
     * @param y         the y-coordinate of the pixel
     * @param fillColor the color of the pixel, or {@code null} if nothing should be drawn
     */
    public void drawPixelDirect(int x, int y, @Nullable Color fillColor) {
        if ((fillColor != null) && isOnCanvas(x, y)) {
            PixelWriter pw = graphicsContext2D.getPixelWriter();
            pw.setColor(x, y, fillColor);
        }
    }

    /**
     * Draws a single pixel on the canvas by filling a 1x1 rectangle at the specified position.
     * Checks if the given coordinates are within the canvas bounds
     * and if a valid color is provided before drawing the pixel.
     *
     * @param x         the x-coordinate of the pixel
     * @param y         the y-coordinate of the pixel
     * @param fillColor the color of the pixel, or {@code null} if nothing should be drawn
     */
    public void drawPixelRect(int x, int y, @Nullable Paint fillColor) {
        if ((fillColor != null) && isOnCanvas(x, y)) {
            graphicsContext2D.setFill(fillColor);
            graphicsContext2D.fillRect(x, y, 1, 1);
        }
    }

    /**
     * Draws text centered within the specified cell.
     * Positions outside the canvas are skipped without measuring the text (see the class description).
     *
     * @param coordinate the grid coordinate of the cell
     * @param text       the text to draw
     * @param textColor  the color of the text
     * @param font       the font used for rendering the text
     */
    public void drawCenteredTextInCell(GridCoordinate coordinate, String text, Paint textColor, Font font) {
        drawAtVisibleCoordinates(coordinate, visibleCoordinate ->
                drawCenteredTextAt(computeCellCenter(visibleCoordinate), text, textColor, font));
    }

    /**
     * Draws text centered at the specified canvas position.
     * The text is positioned so that its center aligns with the given point.
     *
     * @param center    the center position on the canvas where the text should be drawn
     * @param text      the text to draw
     * @param textColor the color of the text
     * @param font      the font used for rendering the text
     */
    public void drawCenteredTextAt(Point2D center, String text, Paint textColor, Font font) {
        Point2D textOffset = computeCenteredTextOffset(text, font);

        graphicsContext2D.setFill(textColor);
        graphicsContext2D.setFont(font);
        graphicsContext2D.fillText(text,
                center.getX() + textOffset.getX(),
                center.getY() + textOffset.getY()
        );
    }

    /**
     * Draws a circle on the canvas with optional fill and stroke properties.
     * The stroke can be adjusted to be inside, outside, or centered relative to the circle's outline.
     * An inside stroke at least as wide as the diameter is not drawn, and the fill then keeps the full diameter.
     *
     * @param center          the center point of the circle
     * @param radius          the radius of the circle in pixels
     * @param fillColor       the color used to fill the circle, or {@code null} if no fill is desired
     * @param strokeColor     the color used to draw the circle's border, or {@code null} if no border is desired
     * @param strokeLineWidth the width of the stroke line in pixels
     * @param strokeType      specifies how the stroke is rendered relative to the circle's outline
     */
    public void drawCircle(Point2D center, double radius,
                           @Nullable Paint fillColor, @Nullable Paint strokeColor,
                           double strokeLineWidth, StrokeType strokeType) {
        if (radius > 0.0d) {
            double adjustedRadius = switch (strokeType) {
                case INSIDE -> radius - (strokeLineWidth / 2.0d);
                case OUTSIDE -> radius + (strokeLineWidth / 2.0d);
                case CENTERED -> radius;
            };
            boolean hasStroke = (strokeColor != null) && (strokeLineWidth > 0.0d) && (adjustedRadius > 0.0d);

            if (fillColor != null) {
                double diameter = radius * 2;
                double x = center.getX() - radius;
                double y = center.getY() - radius;
                double fillDiameter = diameter;
                double fillX = x;
                double fillY = y;
                if (hasStroke && (strokeLineWidth >= 1.0d)) {
                    double epsilon = Math.min(2.0d, strokeLineWidth * 0.4d);
                    double fillAdjustment = switch (strokeType) {
                        case INSIDE -> -epsilon;
                        case OUTSIDE -> epsilon;
                        case CENTERED -> 0.0d;
                    };
                    fillDiameter += fillAdjustment;
                    fillX -= fillAdjustment / 2.0d;
                    fillY -= fillAdjustment / 2.0d;
                }
                if (fillDiameter > 0.0d) {
                    graphicsContext2D.setFill(fillColor);
                    graphicsContext2D.fillOval(fillX, fillY, fillDiameter, fillDiameter);
                }
            }

            if (hasStroke) {
                double strokeDiameter = adjustedRadius * 2;
                double strokeX = center.getX() - adjustedRadius;
                double strokeY = center.getY() - adjustedRadius;
                graphicsContext2D.setStroke(strokeColor);
                graphicsContext2D.setLineWidth(strokeLineWidth);
                graphicsContext2D.strokeOval(strokeX, strokeY, strokeDiameter, strokeDiameter);
            }
        }
    }

    /**
     * Draws text centered at the specified canvas position with a background rectangle.
     * The background rectangle is sized to fit the text plus the given padding and is centered at the provided point.
     *
     * @param center          the center position on the canvas where the text and background should be drawn
     * @param text            the text to draw
     * @param textColor       the color of the text
     * @param font            the font used for rendering the text
     * @param backgroundColor the color used to fill the background rectangle
     * @param padding         the total padding added to the text width and height in pixels; each side gets half of it
     */
    public void drawCenteredTextWithBackgroundAt(Point2D center, String text, Paint textColor, Font font,
                                                 Paint backgroundColor, double padding) {
        Dimension2D textDimension = computeTextDimension(text, font);

        double bgWidth = textDimension.getWidth() + padding;
        double bgHeight = textDimension.getHeight() + padding;
        double bgX = center.getX() - (bgWidth / 2);
        double bgY = center.getY() - (bgHeight / 2);

        // Draw background rectangle.
        graphicsContext2D.setFill(backgroundColor);
        graphicsContext2D.fillRect(bgX, bgY, bgWidth, bgHeight);

        // Draw centered text.
        drawCenteredTextAt(center, text, textColor, font);
    }

    /**
     * Checks whether the cell at the given grid coordinate lies outside the canvas, as the class description defines.
     * The current canvas size is used, because the canvas may be resized after the painter has been created.
     *
     * @param coordinate the grid coordinate of the cell
     * @return {@code true} if the top-left corner of the cell bounds lies at or beyond the right or bottom edge of the
     * canvas, {@code false} otherwise
     */
    boolean isCellOutsideCanvas(GridCoordinate coordinate) {
        Point2D cellTopLeft = toCanvasPosition(coordinate);
        return (cellTopLeft.getX() >= canvas.getWidth()) || (cellTopLeft.getY() >= canvas.getHeight());
    }

    /**
     * Computes the width and height of the given text when rendered with the specified font.
     * It is not thread-safe and should not be called from multiple threads simultaneously.
     *
     * @param text the text to measure
     * @param font the font used for rendering the text
     * @return the width and height of the text as a Dimension2D object
     */
    Dimension2D computeTextDimension(String text, Font font) {
        textHelper.setText(text);
        textHelper.setFont(font);
        double textWidth = textHelper.getLayoutBounds().getWidth();
        double textHeight = textHelper.getLayoutBounds().getHeight();
        return new Dimension2D(textWidth, textHeight);
    }

    /**
     * Computes the offset needed to center the given text.
     * It is not thread-safe and should not be called from multiple threads simultaneously.
     *
     * @param text the text to center
     * @param font the font used for rendering the text
     * @return the offset as a Point2D object, where x is the horizontal offset and y is the vertical offset
     */
    Point2D computeCenteredTextOffset(String text, Font font) {
        Dimension2D textDimension = computeTextDimension(text, font);

        double baselineOffset = textHelper.getBaselineOffset();
        double xOffset = -(textDimension.getWidth() / 2.0d);
        double yOffset = -(textDimension.getHeight() / 2.0d) + baselineOffset;
        return new Point2D(xOffset, yOffset);
    }

    @Override
    public String toString() {
        return "FXGridCanvasPainter{" +
                "structure=" + structure.toDisplayString() +
                ", gridDimension2D=[" + gridDimension2D.getWidth() + ", " + gridDimension2D.getHeight() + "]" +
                ", canvas=[" + canvas.getWidth() + ", " + canvas.getHeight() + "]" +
                ", cellDimension=" + cellDimension.toDisplayString() +
                '}';
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    private boolean isOnCanvas(int x, int y) {
        return (x >= 0) && (x < (int) canvas.getWidth()) && (y >= 0) && (y < (int) canvas.getHeight());
    }

    private Point2D toCanvasPosition(GridCoordinate coordinate) {
        return GridCanvasGeometry.toCanvasPosition(coordinate, cellDimension, structure.cellShape());
    }

    private Point2D computeCellCenter(GridCoordinate coordinate) {
        return GridCanvasGeometry.computeCellCenter(coordinate, cellDimension, structure.cellShape());
    }

    /**
     * Draws an invisible rectangle if {@link #MASK_FLUSH_INTERVAL} shapes with a mask have been drawn since the last
     * one, and counts the shape that follows. Must be called directly before every shape that uses a mask, because an
     * uncounted shape could fill the vertex buffer of JavaFX, and before the fill of the shape is set, because it
     * changes the fill of the graphics context.
     *
     * <p>The transparent rectangle changes no pixel, but it uses another shader than the shapes with a mask, and JavaFX
     * draws the stored quads before it changes the shader. This happens before the mask of the next shape is stored, so
     * every quad is drawn while its mask is still valid.
     *
     * <p>One counter per painter is enough, because JavaFX also draws the stored quads when the canvas changes, so the
     * shapes of several canvases do not add up.
     */
    private void countMaskShapeAndFlush() {
        if (maskShapeCount >= MASK_FLUSH_INTERVAL) {
            maskShapeCount = 0;
            graphicsContext2D.setFill(Color.TRANSPARENT);
            graphicsContext2D.fillRect(0, 0, 1, 1);
        }
        maskShapeCount++;
    }

    private void drawPolygonShapePart(Point2D center, PolygonShape.Part part, double sin, double cos) {
        List<Point2D> points = part.points();
        double[] xPoints = new double[points.size()];
        double[] yPoints = new double[points.size()];
        for (int i = 0; i < xPoints.length; i++) {
            Point2D point = points.get(i);
            // The rotation is clockwise, because the y-axis points down
            double rotatedX = (point.getX() * cos) - (point.getY() * sin);
            double rotatedY = (point.getX() * sin) + (point.getY() * cos);
            xPoints[i] = center.getX() + (rotatedX * cellDimension.innerRadius());
            yPoints[i] = center.getY() + (rotatedY * cellDimension.innerRadius());
        }
        drawPolygon(xPoints, yPoints, part.fillColor(), null, 0.0d);
    }

    /**
     * Calls the drawer for the coordinate of a cell and, if edge cells are repeated, for its repeated coordinates.
     * Coordinates outside the canvas are skipped separately, because a repeated cell can be visible on a canvas that is
     * too small to show the original.
     *
     * @param coordinate the grid coordinate of the cell
     * @param drawer     draws the cell at the passed coordinate, which may lie outside the grid
     */
    private void drawAtVisibleCoordinates(GridCoordinate coordinate, Consumer<GridCoordinate> drawer) {
        if (!isCellOutsideCanvas(coordinate)) {
            drawer.accept(coordinate);
        }
        if (edgeCellsRepeated) {
            for (GridCoordinate repeatedCoordinate
                    : GridCanvasGeometry.computeRepeatedCoordinates(coordinate, structure)) {
                if (!isCellOutsideCanvas(repeatedCoordinate)) {
                    drawer.accept(repeatedCoordinate);
                }
            }
        }
    }

}
