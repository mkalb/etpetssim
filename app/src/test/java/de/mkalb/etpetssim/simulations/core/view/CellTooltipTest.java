package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.animation.Animation;
import javafx.event.ActionEvent;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class CellTooltipTest {

    private static final GridCoordinate SHORT_TEXT_COORDINATE = new GridCoordinate(0, 0);
    private static final GridCoordinate LONG_TEXT_COORDINATE = new GridCoordinate(1, 0);
    private static final GridCoordinate EMPTY_COORDINATE = new GridCoordinate(2, 0);
    private static final String SHORT_TEXT = "Pet";
    private static final String LONG_TEXT = "Pet with a much longer first line\nAge: 12\nEnergy: 34";
    private static final Map<GridCoordinate, String> TEXTS = Map.of(
            SHORT_TEXT_COORDINATE, SHORT_TEXT,
            LONG_TEXT_COORDINATE, LONG_TEXT);
    private static final Point2D POINTER = new Point2D(200.0d, 150.0d);
    private static final Duration PARTIAL_DELAY = Duration.millis(200.0d);
    private static final double PIXEL_TOLERANCE = 1.0d;
    private static final Rectangle2D SCREEN_BOUNDS = new Rectangle2D(0.0d, 0.0d, 1_000.0d, 800.0d);

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
    }

    private static void runWithFixture(Consumer<Fixture> test) {
        FXTestSupport.runAndWait(() -> {
            Region ownerNode = new Region();
            Stage stage = new Stage();
            stage.setScene(new Scene(new StackPane(ownerNode), 400.0d, 300.0d));
            stage.show();
            List<GridCoordinate> requestedCoordinates = new ArrayList<>();
            CellTooltip cellTooltip = new CellTooltip(ownerNode, coordinate -> {
                requestedCoordinates.add(coordinate);
                return Optional.ofNullable(TEXTS.get(coordinate));
            });
            try {
                test.accept(new Fixture(cellTooltip, requestedCoordinates));
            } finally {
                cellTooltip.hide();
                stage.close();
            }
        });
    }

    private static void finishDelay(CellTooltip cellTooltip) {
        assertEquals(Animation.Status.RUNNING, cellTooltip.showDelay().getStatus());
        cellTooltip.showDelay().stop();
        cellTooltip.showDelay().getOnFinished().handle(new ActionEvent());
    }

    private static Rectangle2D bounds(Tooltip tooltip) {
        return new Rectangle2D(tooltip.getAnchorX(), tooltip.getAnchorY(), tooltip.getWidth(), tooltip.getHeight());
    }

    @ParameterizedTest
    @CsvSource({
            "100.0, 100.0, 116.0, 116.0",
            "784.0, 734.0, 800.0, 750.0",
            "785.0, 100.0, 569.0, 116.0",
            "100.0, 735.0, 116.0, 669.0",
            "999.0, 799.0, 783.0, 733.0"
    })
    void testComputePosition(double pointerX, double pointerY, double expectedX, double expectedY) {
        Point2D pointer = new Point2D(pointerX, pointerY);

        Point2D position = CellTooltip.computePosition(pointer, 200.0d, 50.0d, SCREEN_BOUNDS);

        assertAll(
                () -> assertEquals(new Point2D(expectedX, expectedY), position),
                () -> assertFalse(new Rectangle2D(position.getX(), position.getY(), 200.0d, 50.0d).contains(pointer))
        );
    }

    @Test
    void testHandlePointerMovedShowsTooltipAfterDelay() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();

            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            boolean showingDuringDelay = cellTooltip.tooltip().isShowing();
            finishDelay(cellTooltip);

            assertAll(
                    () -> assertEquals(Duration.millis(300.0d), cellTooltip.showDelay().getDuration()),
                    () -> assertFalse(showingDuringDelay),
                    () -> assertTrue(cellTooltip.tooltip().isShowing()),
                    () -> assertEquals(SHORT_TEXT, cellTooltip.tooltip().getText()),
                    () -> assertEquals(POINTER.getX() + CellTooltip.POINTER_OFFSET,
                            cellTooltip.tooltip().getAnchorX()),
                    () -> assertEquals(POINTER.getY() + CellTooltip.POINTER_OFFSET,
                            cellTooltip.tooltip().getAnchorY())
            );
        });
    }

    @Test
    void testHandlePointerMovedRestartsDelayOnlyForOtherCell() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            cellTooltip.showDelay().jumpTo(PARTIAL_DELAY);

            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER.add(1.0d, 1.0d));
            Duration timeAfterMoveWithinCell = cellTooltip.showDelay().getCurrentTime();
            cellTooltip.handlePointerMoved(LONG_TEXT_COORDINATE, POINTER.add(2.0d, 2.0d));
            Duration timeAfterMoveToOtherCell = cellTooltip.showDelay().getCurrentTime();

            assertAll(
                    () -> assertEquals(PARTIAL_DELAY, timeAfterMoveWithinCell),
                    () -> assertEquals(Duration.ZERO, timeAfterMoveToOtherCell),
                    () -> assertEquals(Animation.Status.RUNNING, cellTooltip.showDelay().getStatus()),
                    () -> assertEquals(List.of(SHORT_TEXT_COORDINATE, LONG_TEXT_COORDINATE),
                            fixture.requestedCoordinates())
            );
        });
    }

    @Test
    void testHandlePointerMovedFollowsPointerWithinCell() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            finishDelay(cellTooltip);

            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER.add(5.0d, 7.0d));

            assertAll(
                    () -> assertEquals(POINTER.getX() + 5.0d + CellTooltip.POINTER_OFFSET,
                            cellTooltip.tooltip().getAnchorX()),
                    () -> assertEquals(POINTER.getY() + 7.0d + CellTooltip.POINTER_OFFSET,
                            cellTooltip.tooltip().getAnchorY()),
                    () -> assertEquals(List.of(SHORT_TEXT_COORDINATE), fixture.requestedCoordinates())
            );
        });
    }

    @Test
    void testHandlePointerMovedChangesTextOfVisibleTooltipImmediately() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            Tooltip tooltip = cellTooltip.tooltip();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            finishDelay(cellTooltip);
            double shortTextWidth = tooltip.getWidth();
            double shortTextHeight = tooltip.getHeight();

            cellTooltip.handlePointerMoved(LONG_TEXT_COORDINATE, POINTER);

            assertAll(
                    () -> assertTrue(tooltip.isShowing()),
                    () -> assertEquals(Animation.Status.STOPPED, cellTooltip.showDelay().getStatus()),
                    () -> assertEquals(LONG_TEXT, tooltip.getText()),
                    () -> assertTrue(tooltip.getWidth() > shortTextWidth),
                    () -> assertTrue(tooltip.getHeight() > shortTextHeight)
            );
        });
    }

    @Test
    void testHandlePointerMovedKeepsTooltipAwayFromPointerInScreenCorner() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            Point2D pointer = new Point2D(screenBounds.getMaxX() - 2.0d, screenBounds.getMaxY() - 2.0d);
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, pointer);
            finishDelay(cellTooltip);
            Rectangle2D shortTextBounds = bounds(cellTooltip.tooltip());

            cellTooltip.handlePointerMoved(LONG_TEXT_COORDINATE, pointer);
            Rectangle2D longTextBounds = bounds(cellTooltip.tooltip());

            double expectedMaxX = pointer.getX() - CellTooltip.POINTER_OFFSET;
            double expectedMaxY = pointer.getY() - CellTooltip.POINTER_OFFSET;
            // JavaFX moves the window to whole pixels, while the width of the text is fractional
            assertAll(
                    () -> assertEquals(expectedMaxX, shortTextBounds.getMaxX(), PIXEL_TOLERANCE),
                    () -> assertEquals(expectedMaxY, shortTextBounds.getMaxY(), PIXEL_TOLERANCE),
                    () -> assertEquals(expectedMaxX, longTextBounds.getMaxX(), PIXEL_TOLERANCE),
                    () -> assertEquals(expectedMaxY, longTextBounds.getMaxY(), PIXEL_TOLERANCE)
            );
        });
    }

    @Test
    void testHandlePointerMovedKeepsTooltipNextToPointerWhenTextShrinks() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            Point2D pointer = new Point2D(Screen.getPrimary().getVisualBounds().getMaxX() - 2.0d, POINTER.getY());
            cellTooltip.handlePointerMoved(LONG_TEXT_COORDINATE, pointer);
            finishDelay(cellTooltip);

            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, pointer);

            // JavaFX moves the window to whole pixels, while the width of the text is fractional
            assertEquals(pointer.getX() - CellTooltip.POINTER_OFFSET, bounds(cellTooltip.tooltip()).getMaxX(),
                    PIXEL_TOLERANCE);
        });
    }

    @Test
    void testHandlePointerMovedHidesTooltipOverCellWithoutContent() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            finishDelay(cellTooltip);

            cellTooltip.handlePointerMoved(EMPTY_COORDINATE, POINTER);
            boolean showingOverEmptyCell = cellTooltip.tooltip().isShowing();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);

            assertAll(
                    () -> assertFalse(showingOverEmptyCell),
                    () -> assertFalse(cellTooltip.tooltip().isShowing()),
                    () -> assertEquals(Animation.Status.RUNNING, cellTooltip.showDelay().getStatus())
            );
        });
    }

    @Test
    void testHandlePointerMovedStopsDelayOverCellWithoutContent() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);

            cellTooltip.handlePointerMoved(EMPTY_COORDINATE, POINTER);

            assertEquals(Animation.Status.STOPPED, cellTooltip.showDelay().getStatus());
        });
    }

    @Test
    void testHide() {
        runWithFixture(fixture -> {
            CellTooltip cellTooltip = fixture.cellTooltip();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            cellTooltip.hide();
            Animation.Status delayStatusAfterHide = cellTooltip.showDelay().getStatus();
            cellTooltip.handlePointerMoved(SHORT_TEXT_COORDINATE, POINTER);
            finishDelay(cellTooltip);

            cellTooltip.hide();

            assertAll(
                    () -> assertEquals(Animation.Status.STOPPED, delayStatusAfterHide),
                    () -> assertFalse(cellTooltip.tooltip().isShowing()),
                    () -> assertEquals(List.of(SHORT_TEXT_COORDINATE, SHORT_TEXT_COORDINATE),
                            fixture.requestedCoordinates())
            );
        });
    }

    private record Fixture(CellTooltip cellTooltip, List<GridCoordinate> requestedCoordinates) {
    }

}
