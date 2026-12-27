package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.geometry.Dimension2D;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class FXGridCanvasPainterTest {

    private static final int CANVAS_SIZE = 120;
    private static final double EDGE_LENGTH = 10.0d;

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
    }

    private static GridStructure createStructure() {
        return createStructure(CellShape.SQUARE);
    }

    private static GridStructure createStructure(CellShape shape) {
        return new GridStructure(new GridTopology(shape, GridEdgeBehavior.ABSORB_XY),
                GridSize.square(GridSize.MIN_SIZE));
    }

    private static FXGridCanvasPainter createPainter(Canvas canvas) {
        return new FXGridCanvasPainter(canvas, createStructure(), EDGE_LENGTH);
    }

    private static FXGridCanvasPainter createHexagonPainter(GridEdgeBehavior edgeBehavior, int height,
                                                            boolean edgeCellsRepeated) {
        GridStructure structure = new GridStructure(new GridTopology(CellShape.HEXAGON, edgeBehavior),
                new GridSize(GridSize.MIN_SIZE, height));
        Dimension2D gridDimension = GridCanvasGeometry.computeGridDimension(structure.size(), EDGE_LENGTH,
                CellShape.HEXAGON);
        return new FXGridCanvasPainter(new Canvas(gridDimension.getWidth(), gridDimension.getHeight()), structure,
                EDGE_LENGTH, 1.0d, edgeCellsRepeated);
    }

    private static PixelReader createSnapshotReader(Canvas canvas) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null).getPixelReader();
    }

    private static Color snapshotColorAt(Canvas canvas, int x, int y) {
        return createSnapshotReader(canvas).getColor(x, y);
    }

    private static Color snapshotColorInCell(FXGridCanvasPainter painter, GridCoordinate coordinate,
                                             double normalizedX, double normalizedY) {
        Point2D center = GridCanvasGeometry.computeCellCenter(coordinate, painter.cellDimension(),
                painter.gridStructure().cellShape());
        double innerRadius = painter.cellDimension().innerRadius();
        return snapshotColorAt(painter.canvas(),
                Math.toIntExact(Math.round(center.getX() + (normalizedX * innerRadius))),
                Math.toIntExact(Math.round(center.getY() + (normalizedY * innerRadius))));
    }

    private static boolean isPaintedAt(Canvas canvas, int x, int y) {
        return snapshotColorAt(canvas, x, y).getOpacity() > 0.0d;
    }

    private static int countPaintedPixels(Canvas canvas) {
        PixelReader pixelReader = createSnapshotReader(canvas);
        int count = 0;
        for (int x = 0; x < canvas.getWidth(); x++) {
            for (int y = 0; y < canvas.getHeight(); y++) {
                if (pixelReader.getColor(x, y).getOpacity() > 0.0d) {
                    count++;
                }
            }
        }
        return count;
    }

    private static double computeOpacitySum(Canvas canvas) {
        PixelReader pixelReader = createSnapshotReader(canvas);
        double sum = 0.0d;
        for (int x = 0; x < canvas.getWidth(); x++) {
            for (int y = 0; y < canvas.getHeight(); y++) {
                sum += pixelReader.getColor(x, y).getOpacity();
            }
        }
        return sum;
    }

    private static double computeMinOpacity(Canvas canvas, Rectangle2D area) {
        PixelReader pixelReader = createSnapshotReader(canvas);
        double minOpacity = 1.0d;
        for (int x = Math.toIntExact(Math.round(area.getMinX())); x < area.getMaxX(); x++) {
            for (int y = Math.toIntExact(Math.round(area.getMinY())); y < area.getMaxY(); y++) {
                minOpacity = Math.min(minOpacity, pixelReader.getColor(x, y).getOpacity());
            }
        }
        return minOpacity;
    }

    private static double computeDrawnCellOpacitySum(CellShape shape, double edgeLength, double textureScale,
                                                     Paint fillColor, Paint strokeColor, double strokeLineWidth) {
        Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
        new FXGridCanvasPainter(canvas, createStructure(shape), edgeLength, textureScale)
                .drawCell(new GridCoordinate(1, 1), fillColor, strokeColor, strokeLineWidth);
        return computeOpacitySum(canvas);
    }

    private static double computeExactCellOpacitySum(CellShape shape, double edgeLength,
                                                     Paint fillColor, Paint strokeColor, double strokeLineWidth) {
        Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
        FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(shape), edgeLength);
        double[][] polygon = GridCanvasGeometry.computeCellPolygon(new GridCoordinate(1, 1), painter.cellDimension(),
                shape);
        painter.drawPolygon(polygon[0], polygon[1], fillColor, strokeColor, strokeLineWidth);
        return computeOpacitySum(canvas);
    }

    private static Canvas createStrokedRectangleCanvas(Rectangle2D rectangle, StrokeType strokeType) {
        Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
        createPainter(canvas).drawRectangle(rectangle, null, Color.RED, 4.0d, strokeType);
        return canvas;
    }

    private static Canvas createStrokedCircleCanvas(StrokeType strokeType) {
        Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
        createPainter(canvas).drawCircle(new Point2D(60, 60), 10.0d, null, Color.RED, 4.0d, strokeType);
        return canvas;
    }

    private static boolean isPaintedNear(Canvas canvas, int x, int y) {
        PixelReader pixelReader = createSnapshotReader(canvas);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                if (pixelReader.getColor(x + dx, y + dy).getOpacity() > 0.0d) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isCellOutsideCanvasWithSize(FXGridCanvasPainter painter, GridCoordinate coordinate,
                                                       double canvasWidth, double canvasHeight) {
        painter.canvas().setWidth(canvasWidth);
        painter.canvas().setHeight(canvasHeight);
        return painter.isCellOutsideCanvas(coordinate);
    }

    private static void assertColorEquals(Color expected, Color actual) {
        assertAll(
                () -> assertEquals(expected.getRed(), actual.getRed(), 0.000_001d),
                () -> assertEquals(expected.getGreen(), actual.getGreen(), 0.000_001d),
                () -> assertEquals(expected.getBlue(), actual.getBlue(), 0.000_001d),
                () -> assertEquals(expected.getOpacity(), actual.getOpacity(), 0.000_001d)
        );
    }

    @Test
    void testConstructor() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            GridStructure structure = createStructure();
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, structure, EDGE_LENGTH);

            assertAll(
                    () -> assertSame(canvas, painter.canvas()),
                    () -> assertSame(structure, painter.gridStructure()),
                    () -> assertSame(canvas.getGraphicsContext2D(), painter.graphicsContext2D()),
                    () -> assertEquals(GridCanvasGeometry.computeCellDimension(EDGE_LENGTH, CellShape.SQUARE),
                            painter.cellDimension()),
                    () -> assertEquals(
                            GridCanvasGeometry.computeGridDimension(structure.size(), EDGE_LENGTH, CellShape.SQUARE),
                            painter.gridDimension2D())
            );
        });
    }

    @Test
    void testConstructorRejectsCellEdgeLengthOutOfRange() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            GridStructure structure = createStructure();

            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new FXGridCanvasPainter(canvas, structure,
                                    GridCanvasGeometry.MIN_EDGE_LENGTH - 0.5d)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new FXGridCanvasPainter(canvas, structure,
                                    GridCanvasGeometry.MAX_EDGE_LENGTH + 0.5d))
            );
        });
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0d, 0.5d, Double.NaN, Double.POSITIVE_INFINITY})
    void testConstructorRejectsInvalidTextureScale(double textureScale) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            GridStructure structure = createStructure();

            assertThrows(IllegalArgumentException.class,
                    () -> new FXGridCanvasPainter(canvas, structure, EDGE_LENGTH, textureScale));
        });
    }

    @Test
    void testIsInsideGrid() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE));
            GridSize size = painter.gridStructure().size();

            assertAll(
                    () -> assertTrue(painter.isInsideGrid(GridCoordinate.ORIGIN)),
                    () -> assertFalse(painter.isInsideGrid(new GridCoordinate(size.width(), size.height())))
            );
        });
    }

    @Test
    void testIsOutsideGrid() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE));
            GridSize size = painter.gridStructure().size();

            assertAll(
                    () -> assertFalse(painter.isOutsideGrid(GridCoordinate.ORIGIN)),
                    () -> assertTrue(painter.isOutsideGrid(new GridCoordinate(size.width(), size.height())))
            );
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testFillCanvasBackground() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.fillCanvasBackground(Color.RED);

            assertColorEquals(Color.RED, snapshotColorAt(canvas, 5, 5));
        });
    }

    @Test
    void testClearCanvasBackground() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);
            painter.fillCanvasBackground(Color.RED);

            painter.clearCanvasBackground();

            assertEquals(0.0d, snapshotColorAt(canvas, 5, 5).getOpacity(), 0.000_001d);
        });
    }

    @Test
    void testFillGridBackground() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.fillGridBackground(Color.BLUE);

            assertAll(
                    () -> assertColorEquals(Color.BLUE, snapshotColorAt(canvas, 5, 5)),
                    () -> assertEquals(0.0d, snapshotColorAt(canvas, 95, 95).getOpacity(), 0.000_001d)
            );
        });
    }

    @Test
    void testClearGridBackground() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);
            painter.fillGridBackground(Color.BLUE);

            painter.clearGridBackground();

            assertEquals(0.0d, snapshotColorAt(canvas, 5, 5).getOpacity(), 0.000_001d);
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawCell() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCell(GridCoordinate.ORIGIN, Color.RED, null, 0.0d);

            assertColorEquals(Color.RED, snapshotColorAt(canvas, 5, 5));
        });
    }

    @ParameterizedTest
    @EnumSource(CellShape.class)
    void testDrawCellFillsCellCenterForEachShape(CellShape shape) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(shape), EDGE_LENGTH);
            GridCoordinate coordinate = new GridCoordinate(1, 1);
            Point2D center = GridCanvasGeometry.computeCellCenter(coordinate, painter.cellDimension(), shape);
            int centerX = Math.toIntExact(Math.round(center.getX()));
            int centerY = Math.toIntExact(Math.round(center.getY()));

            painter.drawCell(coordinate, Color.RED, null, 0.0d);

            assertAll(
                    () -> assertEquals(Color.RED, snapshotColorAt(canvas, centerX, centerY)),
                    () -> assertFalse(isPaintedAt(canvas, 0, 0))
            );
        });
    }

    @Test
    void testDrawCellDrawsPartlyVisibleCellsAtCanvasEdges() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(35, 35);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCell(new GridCoordinate(3, 0), Color.RED, null, 0.0d);
            painter.drawCell(new GridCoordinate(0, 3), Color.BLUE, null, 0.0d);

            assertAll(
                    () -> assertEquals(Color.RED, snapshotColorAt(canvas, 33, 5)),
                    () -> assertEquals(Color.BLUE, snapshotColorAt(canvas, 5, 33))
            );
        });
    }

    @ParameterizedTest
    @EnumSource(value = CellShape.class, names = {"TRIANGLE", "HEXAGON"})
    void testDrawCellSkipsEnlargedCellOutsideCanvas(CellShape shape) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(shape), EDGE_LENGTH);
            GridCoordinate coordinate = new GridCoordinate(2, 0);
            canvas.setWidth(GridCanvasGeometry.computeCellBounds(coordinate, painter.cellDimension(), shape).getMinX());

            painter.drawCell(coordinate, Color.RED, null, 0.0d);

            assertEquals(0, countPaintedPixels(canvas));
        });
    }

    @ParameterizedTest
    @CsvSource({"TRIANGLE, 7", "TRIANGLE, 14", "HEXAGON, 3", "HEXAGON, 8"})
    void testDrawCellLeavesNoSeamsBetweenAdjacentCells(CellShape shape, double edgeLength) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(shape), edgeLength);
            double marginX = painter.cellDimension().width();
            double marginY = painter.cellDimension().height();
            Rectangle2D innerArea = new Rectangle2D(marginX, marginY,
                    painter.gridDimension2D().getWidth() - (2.0d * marginX),
                    painter.gridDimension2D().getHeight() - (2.0d * marginY));

            painter.gridStructure().coordinatesList()
                    .forEach(coordinate -> painter.drawCell(coordinate, Color.RED, null, 0.0d));

            assertEquals(1.0d, computeMinOpacity(canvas, innerArea), 0.02d);
        });
    }

    @ParameterizedTest
    @CsvSource({"TRIANGLE, 7", "HEXAGON, 3"})
    void testDrawCellEnlargesCellByHalfTexturePixel(CellShape shape, double edgeLength) {
        FXTestSupport.runAndWait(() -> {
            double innerRadius = GridCanvasGeometry.computeCellDimension(edgeLength, shape).innerRadius();
            double exactSum = computeExactCellOpacitySum(shape, edgeLength, Color.RED, null, 0.0d);
            double expectedSum = exactSum * Math.pow((innerRadius + 0.5d) / innerRadius, 2.0d);
            double expectedScaledSum = exactSum * Math.pow((innerRadius + 0.25d) / innerRadius, 2.0d);

            assertAll(
                    () -> assertEquals(expectedSum,
                            computeDrawnCellOpacitySum(shape, edgeLength, 1.0d, Color.RED, null, 0.0d), 1.0d),
                    () -> assertEquals(expectedSum,
                            computeDrawnCellOpacitySum(shape, edgeLength, 1.0d, Color.RED, Color.BLUE, 0.0d), 1.0d),
                    () -> assertEquals(expectedScaledSum,
                            computeDrawnCellOpacitySum(shape, edgeLength, 2.0d, Color.RED, null, 0.0d), 1.0d)
            );
        });
    }

    @ParameterizedTest
    @CsvSource({"TRIANGLE, 6", "HEXAGON, 2", "SQUARE, 10"})
    void testDrawCellKeepsExactShapeOfSmallAndSquareCells(CellShape shape, double edgeLength) {
        FXTestSupport.runAndWait(() ->
                assertEquals(computeExactCellOpacitySum(shape, edgeLength, Color.RED, null, 0.0d),
                        computeDrawnCellOpacitySum(shape, edgeLength, 1.0d, Color.RED, null, 0.0d), 0.000_001d));
    }

    @ParameterizedTest
    @EnumSource(value = CellShape.class, names = {"TRIANGLE", "HEXAGON"})
    void testDrawCellKeepsExactShapeWithBorderOrTranslucentFill(CellShape shape) {
        FXTestSupport.runAndWait(() -> {
            double edgeLength = 20.0d;
            Color translucentColor = Color.color(1.0d, 0.0d, 0.0d, 0.5d);

            assertAll(
                    () -> assertEquals(
                            computeExactCellOpacitySum(shape, edgeLength, Color.RED, Color.BLUE, 1.0d),
                            computeDrawnCellOpacitySum(shape, edgeLength, 1.0d, Color.RED, Color.BLUE, 1.0d),
                            0.000_001d),
                    () -> assertEquals(
                            computeExactCellOpacitySum(shape, edgeLength, translucentColor, null, 0.0d),
                            computeDrawnCellOpacitySum(shape, edgeLength, 1.0d, translucentColor, null, 0.0d),
                            0.000_001d)
            );
        });
    }

    @Test
    void testDrawCellRepeatsCornerCellInAllCorners() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createHexagonPainter(GridEdgeBehavior.WRAP_XY, GridSize.MIN_SIZE, true);
            Canvas canvas = painter.canvas();
            int right = Math.toIntExact(Math.round(canvas.getWidth())) - 2;
            int bottom = Math.toIntExact(Math.round(canvas.getHeight())) - 2;

            painter.drawCell(GridCoordinate.ORIGIN, Color.RED, null, 0.0d);

            assertAll(
                    () -> assertEquals(Color.RED, snapshotColorAt(canvas, 10, 8)),
                    () -> assertEquals(Color.RED, snapshotColorAt(canvas, right, 8)),
                    () -> assertEquals(Color.RED, snapshotColorAt(canvas, 10, bottom)),
                    () -> assertEquals(Color.RED, snapshotColorAt(canvas, right, bottom)),
                    () -> assertFalse(isPaintedAt(canvas, 1, bottom - 10))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({"WRAP_XY, false", "ABSORB_XY, true"})
    void testDrawCellDoesNotRepeatEdgeCell(GridEdgeBehavior edgeBehavior, boolean edgeCellsRepeated) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createHexagonPainter(edgeBehavior, GridSize.MIN_SIZE, edgeCellsRepeated);
            Canvas canvas = painter.canvas();

            painter.drawCell(GridCoordinate.ORIGIN, Color.RED, null, 0.0d);

            assertAll(
                    () -> assertTrue(isPaintedAt(canvas, 10, 8)),
                    () -> assertFalse(isPaintedAt(canvas, Math.toIntExact(Math.round(canvas.getWidth())) - 2, 8))
            );
        });
    }

    @Test
    void testDrawCellRepeatsCellWhoseOriginalIsOutsideCanvas() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createHexagonPainter(GridEdgeBehavior.WRAP_XY, GridSize.MIN_SIZE, true);
            Canvas canvas = painter.canvas();
            canvas.setWidth(50.0d);

            painter.drawCell(new GridCoordinate(GridSize.MIN_SIZE - 1, 2), Color.RED, null, 0.0d);

            assertEquals(Color.RED, snapshotColorAt(canvas, 1, 51));
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawScaledCell() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawScaledCell(new GridCoordinate(1, 0), Color.GREEN, null, 0.0d, 1.0d);

            assertColorEquals(Color.GREEN, snapshotColorAt(canvas, 15, 5));
        });
    }

    @Test
    void testDrawCellFrameSegment() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCellFrameSegment(new GridCoordinate(2, 0), Color.BLUE, 1.0d, CellShapeSide.TOP);

            assertTrue(snapshotColorAt(canvas, 25, 0).getOpacity() > 0.0d);
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawCellBoundingBox() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCellBoundingBox(new GridCoordinate(3, 0), Color.YELLOW, null, 0.0d, StrokeType.CENTERED);

            assertColorEquals(Color.YELLOW, snapshotColorAt(canvas, 35, 5));
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawCellInnerCircle() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCellInnerCircle(new GridCoordinate(4, 0), Color.BLACK, null, 0.0d, StrokeType.CENTERED);

            assertColorEquals(Color.BLACK, snapshotColorAt(canvas, 45, 5));
        });
    }

    @Test
    void testDrawCellOuterCircle() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCellOuterCircle(new GridCoordinate(5, 0), Color.PURPLE, null, 0.0d, StrokeType.CENTERED);

            assertTrue(snapshotColorAt(canvas, 55, 5).getOpacity() > 0.0d);
        });
    }

    @Test
    void testDrawTriangle() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawTriangle(GridCoordinate.ORIGIN, EDGE_LENGTH, Color.RED, null, 0.0d);

            assertTrue(snapshotColorAt(canvas, 5, 5).getOpacity() > 0.0d);
        });
    }

    @Test
    void testDrawTriangleKeepsOrientationOfRepeatedCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createHexagonPainter(GridEdgeBehavior.WRAP_XY, GridSize.MIN_SIZE + 1, true);
            Canvas canvas = painter.canvas();
            int bottomRowY = Math.toIntExact(Math.round(
                    painter.gridStructure().size().height() * painter.cellDimension().rowHeight()));

            painter.drawTriangle(GridCoordinate.ORIGIN, 20.0d, Color.RED, null, 0.0d);

            // A triangle pointing down is widest at its top edge
            assertAll(
                    () -> assertTrue(isPaintedAt(canvas, 3, 1)),
                    () -> assertTrue(isPaintedAt(canvas, 3, bottomRowY + 1))
            );
        });
    }

    @Test
    void testDrawTriangleMatchingCellWidth() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawTriangleMatchingCellWidth(new GridCoordinate(2, 0), Color.GREEN, null, 0.0d);

            assertTrue(snapshotColorAt(canvas, 25, 5).getOpacity() > 0.0d);
        });
    }

    @Test
    void testDrawTriangleMatchingCellWidthSkipsEdgeLengthAboveMax() {
        FXTestSupport.runAndWait(() -> {
            double maxHexagonEdgeLength = GridCanvasGeometry.MAX_EDGE_LENGTH / 2.0d;
            Canvas atMaxCanvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            Canvas aboveMaxCanvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);

            new FXGridCanvasPainter(atMaxCanvas, createStructure(CellShape.HEXAGON), maxHexagonEdgeLength)
                    .drawTriangleMatchingCellWidth(GridCoordinate.ORIGIN, Color.GREEN, null, 0.0d);
            new FXGridCanvasPainter(aboveMaxCanvas, createStructure(CellShape.HEXAGON), maxHexagonEdgeLength + 1.0d)
                    .drawTriangleMatchingCellWidth(GridCoordinate.ORIGIN, Color.GREEN, null, 0.0d);

            assertAll(
                    () -> assertTrue(countPaintedPixels(atMaxCanvas) > 0),
                    () -> assertEquals(0, countPaintedPixels(aboveMaxCanvas))
            );
        });
    }

    @Test
    void testDrawHexagon() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawHexagon(new GridCoordinate(4, 0), EDGE_LENGTH / 2.0d, Color.BLUE, null, 0.0d);

            assertTrue(snapshotColorAt(canvas, 45, 5).getOpacity() > 0.0d);
        });
    }

    @Test
    void testDrawHexagonMatchingCellWidth() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawHexagonMatchingCellWidth(new GridCoordinate(6, 0), Color.YELLOW, null, 0.0d);

            assertTrue(snapshotColorAt(canvas, 65, 5).getOpacity() > 0.0d);
        });
    }

    @Test
    void testDrawHexagonMatchingCellWidthSkipsEdgeLengthBelowMin() {
        FXTestSupport.runAndWait(() -> {
            double minSquareEdgeLength = GridCanvasGeometry.MIN_EDGE_LENGTH * 2.0d;
            Canvas atMinCanvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            Canvas belowMinCanvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);

            new FXGridCanvasPainter(atMinCanvas, createStructure(), minSquareEdgeLength)
                    .drawHexagonMatchingCellWidth(new GridCoordinate(1, 1), Color.YELLOW, null, 0.0d);
            new FXGridCanvasPainter(belowMinCanvas, createStructure(), GridCanvasGeometry.MIN_EDGE_LENGTH)
                    .drawHexagonMatchingCellWidth(new GridCoordinate(1, 1), Color.YELLOW, null, 0.0d);

            assertAll(
                    () -> assertTrue(countPaintedPixels(atMinCanvas) > 0),
                    () -> assertEquals(0, countPaintedPixels(belowMinCanvas))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({"TRIANGLE, 40, 1", "TRIANGLE, 40, 2", "SQUARE, 30, 1", "HEXAGON, 20, 1", "HEXAGON, 20, 2"})
    void testDrawPolygonShapeInCell(CellShape cellShape, double edgeLength, int x) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(cellShape), edgeLength);
            GridCoordinate coordinate = new GridCoordinate(x, 1);
            PolygonShape shape = new PolygonShape(List.of(
                    PolygonShape.Part.of(Color.RED, -0.8d, -0.8d, 0.8d, -0.8d, 0.8d, 0.4d, -0.8d, 0.4d),
                    PolygonShape.Part.of(Color.BLUE, -0.4d, -0.4d, 0.4d, -0.4d, 0.4d, 0.4d, -0.4d, 0.4d)));

            painter.drawPolygonShapeInCell(coordinate, shape);

            assertAll(
                    () -> assertEquals(Color.BLUE, snapshotColorInCell(painter, coordinate, 0.0d, 0.0d)),
                    () -> assertEquals(Color.RED, snapshotColorInCell(painter, coordinate, 0.0d, -0.6d)),
                    () -> assertEquals(Color.RED, snapshotColorInCell(painter, coordinate, -0.6d, 0.0d)),
                    () -> assertEquals(Color.RED, snapshotColorInCell(painter, coordinate, 0.6d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, -1.0d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, 1.0d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, 0.0d, -1.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, 0.0d, 0.6d))
            );
        });
    }

    @SuppressWarnings("SuspiciousNameCombination")
    @ParameterizedTest
    @CsvSource({
            "TRIANGLE, 40, N, 0.0, -0.6",
            "TRIANGLE, 40, SE, 0.52, 0.3",
            "TRIANGLE, 40, SW, -0.52, 0.3",
            "SQUARE, 30, N, 0.0, -0.6",
            "SQUARE, 30, NE, 0.42, -0.42",
            "SQUARE, 30, E, 0.6, 0.0",
            "SQUARE, 30, S, 0.0, 0.6",
            "SQUARE, 30, W, -0.6, 0.0",
            "HEXAGON, 20, NE, 0.52, -0.3",
            "HEXAGON, 20, S, 0.0, 0.6",
            "HEXAGON, 20, NW, -0.52, -0.3"
    })
    void testDrawPolygonShapeInCellWithDirection(CellShape cellShape, double edgeLength, CompassDirection direction,
                                                 double frontX, double frontY) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(cellShape), edgeLength);
            GridCoordinate coordinate = new GridCoordinate(1, 1);
            PolygonShape shape = new PolygonShape(List.of(
                    PolygonShape.Part.of(Color.RED, -0.3d, -0.9d, 0.3d, -0.9d, 0.3d, -0.3d, -0.3d, -0.3d)));

            painter.drawPolygonShapeInCell(coordinate, shape, direction);

            assertAll(
                    () -> assertEquals(Color.RED, snapshotColorInCell(painter, coordinate, frontX, frontY)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, -frontX, -frontY)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, -frontY, frontX)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, coordinate, frontY, -frontX))
            );
        });
    }

    @Test
    void testDrawPolygonShapeInCellWithDirectionRotatesRepeatedCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createHexagonPainter(GridEdgeBehavior.WRAP_XY, GridSize.MIN_SIZE, true);
            GridCoordinate repeatedCoordinate = new GridCoordinate(GridSize.MIN_SIZE, 0);
            PolygonShape shape = new PolygonShape(List.of(
                    PolygonShape.Part.of(Color.RED, -0.3d, -0.9d, 0.3d, -0.9d, 0.3d, -0.3d, -0.3d, -0.3d)));

            painter.drawPolygonShapeInCell(GridCoordinate.ORIGIN, shape, CompassDirection.NW);

            // Only the left third of the repeated cell lies on the canvas
            assertAll(
                    () -> assertEquals(Color.RED,
                            snapshotColorInCell(painter, GridCoordinate.ORIGIN, -0.69d, -0.4d)),
                    () -> assertEquals(Color.RED,
                            snapshotColorInCell(painter, repeatedCoordinate, -0.69d, -0.4d))
            );
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawRectangle() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawRectangle(new Rectangle2D(1, 1, 10, 10), Color.RED, null, 0.0d, StrokeType.CENTERED);

            assertColorEquals(Color.RED, snapshotColorAt(canvas, 5, 5));
        });
    }

    @Test
    void testDrawRectangleAppliesStrokeType() {
        FXTestSupport.runAndWait(() -> {
            Rectangle2D rectangle = new Rectangle2D(20, 20, 20, 20);
            Canvas inside = createStrokedRectangleCanvas(rectangle, StrokeType.INSIDE);
            Canvas centered = createStrokedRectangleCanvas(rectangle, StrokeType.CENTERED);
            Canvas outside = createStrokedRectangleCanvas(rectangle, StrokeType.OUTSIDE);

            // The stroke of width 4 covers x in [20, 24] (inside), [18, 22] (centered), or [16, 20] (outside).
            assertAll(
                    () -> assertTrue(isPaintedAt(inside, 21, 30)),
                    () -> assertFalse(isPaintedAt(inside, 18, 30)),
                    () -> assertTrue(isPaintedAt(centered, 18, 30)),
                    () -> assertTrue(isPaintedAt(centered, 21, 30)),
                    () -> assertFalse(isPaintedAt(centered, 16, 30)),
                    () -> assertFalse(isPaintedAt(centered, 23, 30)),
                    () -> assertTrue(isPaintedAt(outside, 17, 30)),
                    () -> assertFalse(isPaintedAt(outside, 22, 30))
            );
        });
    }

    @Test
    void testDrawRectangleSkipsInsideStrokeAsWideAsShorterSide() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = createStrokedRectangleCanvas(new Rectangle2D(20, 20, 4, 20), StrokeType.INSIDE);

            assertEquals(0, countPaintedPixels(canvas));
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawPolygon() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawPolygon(new double[]{40, 50, 40}, new double[]{40, 40, 50}, Color.BLUE, null, 0.0d);

            assertColorEquals(Color.BLUE, snapshotColorAt(canvas, 42, 42));
        });
    }

    @Test
    void testDrawPolygonIgnoresInvalidPointArrays() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawPolygon(new double[0], new double[0], Color.BLUE, Color.BLUE, 1.0d);
            painter.drawPolygon(new double[]{40, 50, 40}, new double[]{40, 40}, Color.BLUE, Color.BLUE, 1.0d);

            assertEquals(0, countPaintedPixels(canvas));
        });
    }

    @Test
    void testDrawPolyline() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawPolyline(new double[]{60, 70}, new double[]{60, 60}, Color.BLACK, 1.0d);

            assertTrue(snapshotColorAt(canvas, 65, 60).getOpacity() > 0.0d);
        });
    }

    @Test
    void testDrawPolylineIgnoresInvalidPointArrays() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawPolyline(new double[0], new double[0], Color.BLACK, 1.0d);
            painter.drawPolyline(new double[]{60, 70, 80}, new double[]{60, 60}, Color.BLACK, 1.0d);

            assertEquals(0, countPaintedPixels(canvas));
        });
    }

    @Test
    void testDrawPixelDirect() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawPixelDirect(1, 1, Color.GREEN);
            painter.drawPixelDirect(2, 2, null);

            assertAll(
                    () -> assertColorEquals(Color.GREEN, snapshotColorAt(canvas, 1, 1)),
                    () -> assertEquals(0.0d, snapshotColorAt(canvas, 2, 2).getOpacity(), 0.000_001d)
            );
        });
    }

    @Test
    void testDrawPixelDirectIgnoresPixelsOutsideCanvas() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);
            int last = CANVAS_SIZE - 1;

            painter.drawPixelDirect(last, last, Color.BLUE);
            painter.drawPixelDirect(-1, 1, Color.RED);
            painter.drawPixelDirect(1, -1, Color.RED);
            painter.drawPixelDirect(last + 1, 1, Color.RED);
            painter.drawPixelDirect(1, last + 1, Color.RED);

            assertAll(
                    () -> assertEquals(Color.BLUE, snapshotColorAt(canvas, last, last)),
                    () -> assertEquals(1, countPaintedPixels(canvas))
            );
        });
    }

    @Test
    void testDrawPixelRect() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawPixelRect(3, 3, Color.BLUE);
            painter.drawPixelRect(4, 4, null);

            assertAll(
                    () -> assertColorEquals(Color.BLUE, snapshotColorAt(canvas, 3, 3)),
                    () -> assertEquals(0.0d, snapshotColorAt(canvas, 4, 4).getOpacity(), 0.000_001d)
            );
        });
    }

    @Test
    void testDrawCenteredTextInCell() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCenteredTextInCell(new GridCoordinate(2, 2), "W", Color.BLACK, Font.font("System", 12.0d));

            assertAll(
                    () -> assertTrue(isPaintedNear(canvas, 25, 25)),
                    () -> assertFalse(isPaintedNear(canvas, 5, 5))
            );
        });
    }

    @Test
    void testDrawCenteredTextAt() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCenteredTextAt(new Point2D(60, 60), "W", Color.BLACK, Font.font("System", 12.0d));

            assertAll(
                    () -> assertTrue(isPaintedNear(canvas, 60, 60)),
                    () -> assertFalse(isPaintedNear(canvas, 5, 5))
            );
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testDrawCircle() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCircle(new Point2D(25, 25), 5, Color.GREEN, null, 0.0d, StrokeType.CENTERED);

            assertColorEquals(Color.GREEN, snapshotColorAt(canvas, 25, 25));
        });
    }

    @Test
    void testDrawCircleAppliesStrokeType() {
        FXTestSupport.runAndWait(() -> {
            Canvas inside = createStrokedCircleCanvas(StrokeType.INSIDE);
            Canvas centered = createStrokedCircleCanvas(StrokeType.CENTERED);
            Canvas outside = createStrokedCircleCanvas(StrokeType.OUTSIDE);

            // The stroke of width 4 covers the distances [6, 10] (inside), [8, 12] (centered), or [10, 14] (outside)
            // from the center.
            assertAll(
                    () -> assertTrue(isPaintedAt(inside, 68, 60)),
                    () -> assertFalse(isPaintedAt(inside, 71, 60)),
                    () -> assertTrue(isPaintedAt(centered, 69, 60)),
                    () -> assertFalse(isPaintedAt(centered, 66, 60)),
                    () -> assertFalse(isPaintedAt(centered, 73, 60)),
                    () -> assertTrue(isPaintedAt(outside, 72, 60)),
                    () -> assertFalse(isPaintedAt(outside, 67, 60))
            );
        });
    }

    @Test
    void testDrawCircleKeepsFillDiameterWhenInsideStrokeIsSkipped() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCircle(new Point2D(60, 60), 10.0d, Color.GREEN, Color.RED, 20.0d, StrokeType.INSIDE);

            assertTrue(isPaintedAt(canvas, 69, 60));
        });
    }

    @Test
    void testDrawCenteredTextWithBackgroundAt() {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = createPainter(canvas);

            painter.drawCenteredTextWithBackgroundAt(new Point2D(30, 30), "A", Color.WHITE, Font.font("System", 12.0d),
                    Color.BLACK, 4.0d);

            assertTrue(snapshotColorAt(canvas, 30, 30).getOpacity() > 0.0d);
        });
    }

    @ParameterizedTest
    @EnumSource(CellShape.class)
    void testIsCellOutsideCanvas(CellShape shape) {
        FXTestSupport.runAndWait(() -> {
            Canvas canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
            FXGridCanvasPainter painter = new FXGridCanvasPainter(canvas, createStructure(shape), EDGE_LENGTH);
            GridCoordinate coordinate = new GridCoordinate(3, 3);
            Rectangle2D bounds = GridCanvasGeometry.computeCellBounds(coordinate, painter.cellDimension(), shape);
            double left = bounds.getMinX();
            double top = bounds.getMinY();

            assertAll(
                    () -> assertFalse(painter.isCellOutsideCanvas(GridCoordinate.ORIGIN)),
                    () -> assertFalse(painter.isCellOutsideCanvas(coordinate)),
                    () -> assertFalse(isCellOutsideCanvasWithSize(painter, coordinate, left + 0.5d, top + 0.5d)),
                    () -> assertTrue(isCellOutsideCanvasWithSize(painter, coordinate, left, CANVAS_SIZE)),
                    () -> assertTrue(isCellOutsideCanvasWithSize(painter, coordinate, CANVAS_SIZE, top)),
                    () -> assertTrue(isCellOutsideCanvasWithSize(painter, coordinate, left - 0.5d, CANVAS_SIZE)),
                    () -> assertTrue(isCellOutsideCanvasWithSize(painter, coordinate, CANVAS_SIZE, top - 0.5d))
            );
        });
    }

    @Test
    void testComputeTextDimension() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE));

            Dimension2D dimension = painter.computeTextDimension("A", Font.font("System", 12.0d));

            assertAll(
                    () -> assertTrue(dimension.getWidth() > 0.0d),
                    () -> assertTrue(dimension.getHeight() > 0.0d)
            );
        });
    }

    @Test
    void testComputeCenteredTextOffset() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE));

            Point2D offset = painter.computeCenteredTextOffset("A", Font.font("System", 12.0d));

            assertTrue(offset.getX() < 0.0d);
        });
    }

    @Test
    void testToString() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = createPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE));

            assertTrue(painter.toString().contains("FXGridCanvasPainter"));
        });
    }

    @Test
    void testCountMaskShapeAndFlushLeavesNoTraces() {
        FXTestSupport.runAndWait(() -> {
            int positionCount = 300;
            int columns = 30;
            Canvas canvas = new Canvas(320, 320);
            FXGridCanvasPainter painter = createPainter(canvas);

            for (int i = 0; i < positionCount; i++) {
                int column = i % columns;
                int row = i / columns;
                double x = 10.0d + (column * 10.0d);
                double y = 10.0d + (row * 10.0d);
                double[] xPoints = {x, x + 8.0d, x + 8.0d, x};
                double borderY = y + 100.0d;
                double lineY = y + 200.0d;
                painter.drawPolygon(xPoints, new double[]{y, y, y + 8.0d, y + 8.0d}, Color.RED, null, 0.0d);
                painter.drawPolygon(xPoints, new double[]{borderY, borderY, borderY + 8.0d, borderY + 8.0d},
                        null, Color.BLUE, 2.0d);
                painter.drawPolyline(new double[]{x, x + 8.0d}, new double[]{lineY, lineY}, Color.GREEN, 2.0d);
            }

            PixelReader pixelReader = createSnapshotReader(canvas);
            assertEquals(Color.TRANSPARENT, pixelReader.getColor(0, 0));
            for (int i = 0; i < positionCount; i++) {
                int x = 14 + ((i % columns) * 10);
                int y = 10 + ((i / columns) * 10);
                assertAll("position " + i,
                        () -> assertEquals(Color.RED, pixelReader.getColor(x, y + 4)),
                        () -> assertEquals(Color.BLUE, pixelReader.getColor(x, y + 100)),
                        () -> assertEquals(Color.TRANSPARENT, pixelReader.getColor(x, y + 104)),
                        () -> assertEquals(Color.GREEN, pixelReader.getColor(x, y + 200))
                );
            }
        });
    }

    @ParameterizedTest
    @EnumSource(CellDrawing.class)
    void testDrawAtVisibleCoordinatesRepeatsCellOnlyIfEnabled(CellDrawing drawing) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter repeatingPainter = createHexagonPainter(GridEdgeBehavior.WRAP_XY, GridSize.MIN_SIZE,
                    true);
            FXGridCanvasPainter plainPainter = createHexagonPainter(GridEdgeBehavior.WRAP_XY, GridSize.MIN_SIZE,
                    false);
            int repeatedX = Math.toIntExact(Math.round(repeatingPainter.canvas().getWidth())) - 5;

            drawing.draw(repeatingPainter, GridCoordinate.ORIGIN);
            drawing.draw(plainPainter, GridCoordinate.ORIGIN);

            assertAll(
                    () -> assertTrue(isPaintedNear(repeatingPainter.canvas(), 5, 8)),
                    () -> assertTrue(isPaintedNear(repeatingPainter.canvas(), repeatedX, 8)),
                    () -> assertTrue(isPaintedNear(plainPainter.canvas(), 5, 8)),
                    () -> assertFalse(isPaintedNear(plainPainter.canvas(), repeatedX, 8))
            );
        });
    }

    private enum CellDrawing {

        CELL,
        SCALED_CELL,
        FRAME_SEGMENT,
        BOUNDING_BOX,
        INNER_CIRCLE,
        OUTER_CIRCLE,
        TRIANGLE,
        HEXAGON,
        POLYGON_SHAPE,
        CENTERED_TEXT;

        private void draw(FXGridCanvasPainter painter, GridCoordinate coordinate) {
            switch (this) {
                case CELL -> painter.drawCell(coordinate, Color.RED, null, 0.0d);
                case SCALED_CELL -> painter.drawScaledCell(coordinate, Color.RED, null, 0.0d, 0.9d);
                case FRAME_SEGMENT -> painter.drawCellFrameSegment(coordinate, Color.RED, 2.0d, CellShapeSide.LEFT);
                case BOUNDING_BOX ->
                        painter.drawCellBoundingBox(coordinate, Color.RED, null, 0.0d, StrokeType.CENTERED);
                case INNER_CIRCLE ->
                        painter.drawCellInnerCircle(coordinate, Color.RED, null, 0.0d, StrokeType.CENTERED);
                case OUTER_CIRCLE ->
                        painter.drawCellOuterCircle(coordinate, Color.RED, null, 0.0d, StrokeType.CENTERED);
                case TRIANGLE -> painter.drawTriangle(coordinate, EDGE_LENGTH, Color.RED, null, 0.0d);
                case HEXAGON -> painter.drawHexagon(coordinate, EDGE_LENGTH, Color.RED, null, 0.0d);
                case POLYGON_SHAPE -> painter.drawPolygonShapeInCell(coordinate, new PolygonShape(List.of(
                        PolygonShape.Part.of(Color.RED, -1.0d, -1.0d, 1.0d, -1.0d, 1.0d, 1.0d, -1.0d, 1.0d))));
                case CENTERED_TEXT ->
                        painter.drawCenteredTextInCell(coordinate, "MMMM", Color.RED, Font.font("System", 12.0d));
            }
        }

    }

}
