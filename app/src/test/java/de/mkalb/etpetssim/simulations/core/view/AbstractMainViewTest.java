package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.executor.StepTimingStatistics;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.conway.ConwayFactory;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConstraints;
import de.mkalb.etpetssim.simulations.conway.model.ConwaySimulationManager;
import de.mkalb.etpetssim.simulations.conway.model.ConwayStatistics;
import de.mkalb.etpetssim.simulations.conway.model.ConwayUserAction;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayUserActionContext;
import de.mkalb.etpetssim.simulations.conway.view.ConwayConfigView;
import de.mkalb.etpetssim.simulations.conway.view.ConwayObservationView;
import de.mkalb.etpetssim.simulations.conway.viewmodel.ConwayConfigViewModel;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.ConfigDependentChoices;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationExecutionMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationNotificationType;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStartMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStepEvent;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationTerminationCheckMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.snake.SnakeFactory;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.FXPaintFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import de.mkalb.etpetssim.ui.GridCanvasGeometry;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventTarget;
import javafx.event.EventType;
import javafx.geometry.Dimension2D;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.TraversalDirection;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class AbstractMainViewTest {

    private static final StepTimingStatistics STEP_TIMING =
            new StepTimingStatistics(2_000_000L, 1_000_000L, 3_000_000L, 4_500_000L, 1_500_000L);
    private static final GridCoordinate SELECTED_COORDINATE = new GridCoordinate(1, 2);
    private static final GridCoordinate MOVED_COORDINATE = new GridCoordinate(1, 3);
    private static final GridCoordinate SECOND_MOVED_COORDINATE = new GridCoordinate(1, 4);
    private static final long SLOW_DRAW_MILLIS = 100L;
    private static final String TOOL_ID_GLOBAL = "test.global";
    private static final String TOOL_ID_OPTION = "test.option";
    private static final String TOOL_ID_OTHER = "test.other";
    private static final String OPTION_LABEL_KEY = "conway.toolbar.pattern";
    private static final String OPTION_TOOLTIP_KEY = "conway.toolbar.pattern.tooltip";

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> createMainView() {
        return assertInstanceOf(AbstractMainView.class, ConwayFactory.createMainView());
    }

    private static RecordingMainView createRecordingMainView() {
        ObjectProperty<SimulationState> simulationState = new SimpleObjectProperty<>(SimulationState.READY);
        var entityDescriptorRegistry = GridEntityDescriptorRegistry.of(ConwayEntity.values());
        var configViewModel = new ConwayConfigViewModel(simulationState);
        var controlViewModel = new ControlViewModel(simulationState);
        controlViewModel.startModeProperty().setValue(SimulationStartMode.START_PAUSED);
        var observationViewModel = new ObservationViewModel<ConwayEntity, GridCell<ConwayEntity>, ConwayStatistics>();
        var viewModel = new MainViewModel<>(simulationState, configViewModel, controlViewModel, observationViewModel,
                ConwaySimulationManager::new, ReadableGridModel::getGridCell, new ConwayUserAction());
        return new RecordingMainView(viewModel, simulationState, configViewModel, controlViewModel,
                new ConwayObservationView(observationViewModel, entityDescriptorRegistry), entityDescriptorRegistry);
    }

    private static RecordingMainView startPausedAndAwaitInitialDraw() throws InterruptedException {
        return startPausedAndAwaitInitialDraw(ConwayConstraints.GRID_EDGE_BEHAVIOR_DEFAULT);
    }

    private static RecordingMainView startPausedAndAwaitInitialDraw(GridEdgeBehavior edgeBehavior)
            throws InterruptedException {
        return startPausedAndAwaitInitialDraw(
                configViewModel -> configViewModel.gridEdgeBehaviorProperty().setValue(edgeBehavior));
    }

    private static RecordingMainView startPausedAndAwaitInitialDraw(Consumer<ConwayConfigViewModel> configurer)
            throws InterruptedException {
        RecordingMainView view = FXTestSupport.supplyAndWaitNonNull(AbstractMainViewTest::createRecordingMainView);
        CountDownLatch initialDraw = view.expectDraws(1);
        FXTestSupport.runAndWait(() -> {
            configurer.accept(view.configViewModel());
            view.buildMainRegion();
            view.controlViewModel().requestActionButton();
        });
        assertTrue(initialDraw.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertEquals(SimulationState.PAUSED, view.viewModel.getSimulationState()));
        return view;
    }

    private static VBox simulationRegion(Region mainRegion) {
        SplitPane centerSplitPane = assertInstanceOf(SplitPane.class,
                assertInstanceOf(BorderPane.class, mainRegion).getCenter());
        return assertInstanceOf(VBox.class, centerSplitPane.getItems().getFirst());
    }

    private static HBox editToolBarToolsBox(Region mainRegion) {
        HBox editToolBarBox = assertInstanceOf(HBox.class, simulationRegion(mainRegion).getChildren().get(1));
        ArrowScrollPane toolsScrollPane = assertInstanceOf(ArrowScrollPane.class,
                editToolBarBox.getChildren().getLast());
        return assertInstanceOf(HBox.class, toolsScrollPane.scrollPane().getContent());
    }

    private static HBox controlHBox(Region mainRegion) {
        ScrollPane controlScrollPane = assertInstanceOf(ScrollPane.class,
                assertInstanceOf(BorderPane.class, mainRegion).getBottom());
        return assertInstanceOf(HBox.class, controlScrollPane.getContent());
    }

    private static Button exportImageButton(Region mainRegion) {
        HBox buttonBox = assertInstanceOf(HBox.class, controlHBox(mainRegion).getChildren().getFirst());
        return assertInstanceOf(Button.class, buttonBox.getChildren().get(2));
    }

    private static Label calculationTimeLabel(Region mainRegion) {
        VBox observationBox = assertInstanceOf(VBox.class, controlHBox(mainRegion).getChildren().getLast());
        return assertInstanceOf(Label.class, observationBox.getChildren().get(3));
    }

    private static SimulationStepEvent createStepEvent(boolean batchModeRunning, int stepCount, boolean finalStep) {
        return new SimulationStepEvent(batchModeRunning, stepCount, STEP_TIMING, finalStep);
    }

    private static ScrollPane canvasScrollPane(Region mainRegion) {
        return assertInstanceOf(ScrollPane.class, simulationRegion(mainRegion).getChildren().get(2));
    }

    private static StackPane canvasStackPane(Region mainRegion) {
        return assertInstanceOf(StackPane.class, canvasScrollPane(mainRegion).getContent());
    }

    private static RecordingMainView startWrappingAndAwaitInitialDraw(CellShape shape) throws InterruptedException {
        return startPausedAndAwaitInitialDraw(configViewModel -> {
            configViewModel.cellShapeProperty().setValue(shape);
            configViewModel.gridEdgeBehaviorProperty().setValue(GridEdgeBehavior.WRAP_XY);
            configViewModel.cellEdgeLengthProperty().setValue(20);
        });
    }

    private static boolean hasPaintedPixel(PixelReader pixelReader, int startX, int startY, int endX, int endY) {
        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                if (pixelReader.getColor(x, y).getOpacity() > 0.0d) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Scene createScene(RecordingMainView view) {
        Region mainRegion = view.buildMainRegion();
        Scene scene = new Scene(mainRegion, 1_200.0d, 900.0d);
        mainRegion.applyCss();
        mainRegion.layout();
        return scene;
    }

    private static void runWithStage(RecordingMainView view, Consumer<Stage> test) {
        FXTestSupport.runAndWait(() -> {
            Stage stage = new Stage();
            stage.setScene(createScene(view));
            try {
                test.accept(stage);
            } finally {
                view.shutdownSimulation();
                stage.close();
            }
        });
    }

    private static void runWithFocusedStage(RecordingMainView view, Runnable test) {
        runWithStage(view, stage -> {
            stage.show();
            stage.requestFocus();
            test.run();
        });
    }

    private static void fireMouseEvent(RecordingMainView view, EventType<MouseEvent> eventType, Point2D canvasPoint) {
        Point2D scenePoint = view.overlayCanvas().localToScene(canvasPoint);
        Point2D screenPoint = view.overlayCanvas().localToScreen(canvasPoint);
        boolean pressed = eventType.equals(MouseEvent.MOUSE_PRESSED);
        Event.fireEvent(view.overlayCanvas(), new MouseEvent(eventType, scenePoint.getX(), scenePoint.getY(),
                screenPoint.getX(), screenPoint.getY(), pressed ? MouseButton.PRIMARY : MouseButton.NONE,
                pressed ? 1 : 0, false, false, false, false, pressed, false, false, false, false, true, null));
    }

    private static Point2D cellCenter(RecordingMainView view, GridCoordinate coordinate) {
        CanvasPainters painters = view.painters();
        assertNotNull(painters);
        FXGridCanvasPainter painter = painters.overlay();
        return GridCanvasGeometry.computeCellCenter(coordinate, painter.cellDimension(),
                painter.gridStructure().cellShape());
    }

    private static void moveMouseToCell(RecordingMainView view, GridCoordinate coordinate) {
        fireMouseEvent(view, MouseEvent.MOUSE_MOVED, cellCenter(view, coordinate));
    }

    private static boolean isTooltipPending(RecordingMainView view) {
        return view.cellTooltip().showDelay().getStatus() == Animation.Status.RUNNING;
    }

    private static boolean isTooltipShowing(RecordingMainView view) {
        return view.cellTooltip().tooltip().isShowing();
    }

    private static void showTooltip(RecordingMainView view) {
        moveMouseToCell(view, SELECTED_COORDINATE);
        assertTrue(isTooltipPending(view));
        PauseTransition showDelay = view.cellTooltip().showDelay();
        showDelay.stop();
        showDelay.getOnFinished().handle(new ActionEvent());
        assertTrue(isTooltipShowing(view));
    }

    private static void pressAndRelease(EventTarget target, KeyCode keyCode) {
        for (EventType<KeyEvent> eventType : List.of(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) {
            Event.fireEvent(target, new KeyEvent(eventType, "", "", keyCode, false, false, false, false));
        }
    }

    private static GridStructure createStructure(GridEdgeBehavior edgeBehavior) {
        return new GridStructure(new GridTopology(CellShape.SQUARE, edgeBehavior), new GridSize(16, 16));
    }

    private static EntityRenderDescriptor createDescriptor(Color color) {
        return new EntityRenderDescriptor(
                new GridEntityDescriptor("test", "name", "description", null, null, null), color, null);
    }

    @ParameterizedTest
    @CsvSource({
            "3.0, 0.0",
            "4.0, 0.6931471805599453",
            "20.0, 2.302585092994046"
    })
    void testComputeStrokeLineWidth(double edgeLength, double expectedLineWidth) {
        CellDimension cellDimension = GridCanvasGeometry.computeCellDimension(edgeLength, CellShape.SQUARE);

        assertEquals(expectedLineWidth, AbstractMainView.computeStrokeLineWidth(cellDimension), 1.0e-12);
    }

    @ParameterizedTest
    @CsvSource({
            "TRIANGLE, 9.0, 0.0",
            "TRIANGLE, 10.0, 0.530065884050023",
            "SQUARE, 5.0, 0.0",
            "SQUARE, 6.0, 0.5493061443340549",
            "SQUARE, 20.0, 1.151292546497023",
            "HEXAGON, 3.0, 0.0",
            "HEXAGON, 4.0, 0.6212266624470001"
    })
    void testComputeCircleStrokeLineWidth(CellShape cellShape, double edgeLength, double expectedLineWidth) {
        CellDimension cellDimension = GridCanvasGeometry.computeCellDimension(edgeLength, cellShape);

        assertEquals(expectedLineWidth, AbstractMainView.computeCircleStrokeLineWidth(cellDimension), 1.0e-12);
    }

    @ParameterizedTest
    @CsvSource({
            "TRIANGLE, 3.0, false",
            "TRIANGLE, 4.0, true",
            "SQUARE, 1.0, false",
            "SQUARE, 2.0, true",
            "HEXAGON, 1.0, false",
            "HEXAGON, 2.0, true"
    })
    void testIsInnerCircleVisible(CellShape cellShape, double edgeLength, boolean expectedVisible) {
        CellDimension cellDimension = GridCanvasGeometry.computeCellDimension(edgeLength, cellShape);

        assertEquals(expectedVisible, AbstractMainView.isInnerCircleVisible(cellDimension));
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    @Test
    void testDrawSelectionMarkerDoesNotMarkRepeatedCell() throws InterruptedException {
        RecordingMainView view = startWrappingAndAwaitInitialDraw(CellShape.HEXAGON);

        FXTestSupport.runAndWait(() -> {
            CanvasPainters painters = view.painters();
            assertNotNull(painters);
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);

            AbstractMainView.drawSelectionMarker(painters.overlay(), GridCoordinate.ORIGIN, Color.RED);

            WritableImage snapshot = view.overlayCanvas().snapshot(parameters, null);
            PixelReader pixelReader = snapshot.getPixelReader();
            int width = (int) snapshot.getWidth();
            int height = (int) snapshot.getHeight();

            assertAll(
                    () -> assertTrue(hasPaintedPixel(pixelReader, 0, 0, 50, 50)),
                    () -> assertFalse(hasPaintedPixel(pixelReader, width - 10, 0, width, height)),
                    () -> assertFalse(hasPaintedPixel(pixelReader, 0, 50, width, height))
            );
            view.shutdownSimulation();
        });
    }

    @ParameterizedTest
    @CsvSource({"0.5, 1.0", "1.0, 1.0", "1.25, 2.0", "2.0, 2.0", "2.25, 3.0"})
    void testComputeTextureScale(double highestOutputScale, double expectedTextureScale) {
        assertEquals(expectedTextureScale, AbstractMainView.computeTextureScale(highestOutputScale), 0.000_001d);
    }

    @ParameterizedTest
    @CsvSource({
            "799.5, 600.2, 1.0, 800.0, 601.0",
            "6400.0, 4800.0, 0.5, 6400.0, 4800.0",
            "6400.0, 4800.0, 1.0, 6400.0, 4800.0",
            "6400.0, 4800.0, 1.25, 3200.0, 2400.0",
            "6400.0, 4800.0, 1.5, 3200.0, 2400.0",
            "6400.0, 4800.0, 2.0, 3200.0, 2400.0",
            "6400.0, 4800.0, 2.25, 2133.0, 1600.0",
            "7680.0, 4000.0, 1.0, 7680.0, 4000.0",
            "7680.0, 4001.0, 1.0, 6400.0, 4001.0",
            "3840.0, 2000.0, 1.25, 3840.0, 2000.0",
            "3840.0, 2001.0, 1.25, 3200.0, 2001.0",
            "8192.0, 100.0, 1.0, 8192.0, 100.0",
            "8193.0, 100.0, 1.0, 6400.0, 100.0",
            "100.0, 4096.0, 2.0, 100.0, 4096.0",
            "100.0, 4097.0, 2.0, 100.0, 2400.0"
    })
    void testComputeCanvasSize(double gridWidth, double gridHeight, double highestOutputScale, double expectedWidth,
                               double expectedHeight) {
        assertEquals(new Dimension2D(expectedWidth, expectedHeight),
                AbstractMainView.computeCanvasSize(new Dimension2D(gridWidth, gridHeight), highestOutputScale));
    }

    @ParameterizedTest
    @CsvSource({
            "500.0, 200.0, 1000.0, 0.5",
            "300.0, 200.0, 1000.0, 0.25",
            "50.0, 200.0, 1000.0, 0.0",
            "990.0, 200.0, 1000.0, 1.0",
            "1500.0, 200.0, 1000.0, 1.0",
            "50.0, 200.0, 200.0, 0.0",
            "50.0, 200.0, 100.0, 0.0"
    })
    void testComputeCenteredScrollValue(double center, double viewportLength, double contentLength,
                                        double expectedValue) {
        assertEquals(expectedValue,
                AbstractMainView.computeCenteredScrollValue(center, viewportLength, contentLength), 1.0e-9);
    }

    @ParameterizedTest
    @CsvSource({
            "400.0, 410.0, 0.5, 200.0, 1000.0, true",
            "590.0, 600.0, 0.5, 200.0, 1000.0, true",
            "395.0, 405.0, 0.5, 200.0, 1000.0, false",
            "595.0, 605.0, 0.5, 200.0, 1000.0, false",
            "0.0, 10.0, 1.0, 200.0, 100.0, true"
    })
    void testIsRangeVisible(double min, double max, double scrollValue, double viewportLength, double contentLength,
                            boolean expectedVisible) {
        assertEquals(expectedVisible,
                AbstractMainView.isRangeVisible(min, max, scrollValue, viewportLength, contentLength));
    }

    @Test
    void testBuildMainRegionUsesFixedInitialObservationWidth() {
        FXTestSupport.runAndWait(() -> {
            SimulationMainView view = ConwayFactory.createMainView();
            BorderPane mainRegion = assertInstanceOf(BorderPane.class, view.buildMainRegion());
            SplitPane centerSplitPane = assertInstanceOf(SplitPane.class, mainRegion.getCenter());
            Region observationRegion = assertInstanceOf(Region.class, centerSplitPane.getItems().get(1));
            new Scene(mainRegion, 1_200.0d, 900.0d);
            mainRegion.applyCss();
            mainRegion.layout();
            double initialWidth = observationRegion.getWidth();
            mainRegion.resize(1_600.0d, 900.0d);
            mainRegion.layout();

            assertAll(
                    () -> assertEquals(Orientation.HORIZONTAL, centerSplitPane.getOrientation()),
                    () -> assertEquals(2, centerSplitPane.getItems().size()),
                    () -> assertEquals(460.0d, initialWidth, 1.0d),
                    () -> assertEquals(460.0d, observationRegion.getWidth(), 1.0d)
            );
        });
    }

    @Test
    void testBuildMainRegionReturnsSameRegionWhenCalledRepeatedly() {
        FXTestSupport.runAndWait(() -> {
            SimulationMainView view = ConwayFactory.createMainView();

            var firstRegion = view.buildMainRegion();
            var secondRegion = view.buildMainRegion();

            assertSame(firstRegion, secondRegion);
        });
    }

    @Test
    void testBuildMainRegionMakesGridAccessible() {
        FXTestSupport.runAndWait(() -> {
            RecordingMainView view = createRecordingMainView();
            ScrollPane canvasScrollPane = canvasScrollPane(view.buildMainRegion());

            assertAll(
                    () -> assertTrue(canvasScrollPane.isFocusTraversable()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.SIMULATION_GRID_NAME),
                            canvasScrollPane.getAccessibleText())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testBuildMainRegionScrollsFocusedGridWithArrowKeys() {
        RecordingMainView view = FXTestSupport.supplyAndWaitNonNull(AbstractMainViewTest::createRecordingMainView);
        runWithStage(view, stage -> {
            stage.setWidth(800.0d);
            stage.setHeight(500.0d);
            stage.show();
            stage.requestFocus();
            Region mainRegion = view.buildMainRegion();
            mainRegion.applyCss();
            mainRegion.layout();
            ScrollPane canvasScrollPane = canvasScrollPane(mainRegion);
            canvasScrollPane.requestFocus();

            pressAndRelease(canvasScrollPane, KeyCode.RIGHT);
            pressAndRelease(canvasScrollPane, KeyCode.DOWN);
            double hValueAfterForward = canvasScrollPane.getHvalue();
            double vValueAfterForward = canvasScrollPane.getVvalue();
            pressAndRelease(canvasScrollPane, KeyCode.LEFT);
            pressAndRelease(canvasScrollPane, KeyCode.UP);

            assertAll(
                    () -> assertTrue(canvasScrollPane.isFocused()),
                    () -> assertTrue(hValueAfterForward > 0.0d),
                    () -> assertTrue(vValueAfterForward > 0.0d),
                    () -> assertEquals(0.0d, canvasScrollPane.getHvalue(), 1.0e-9),
                    () -> assertEquals(0.0d, canvasScrollPane.getVvalue(), 1.0e-9)
            );
        });
    }

    @Test
    void testBuildMainRegionShowsFocusBorderOfGridOnlyForKeyboardFocus() {
        RecordingMainView view = FXTestSupport.supplyAndWaitNonNull(AbstractMainViewTest::createRecordingMainView);
        runWithFocusedStage(view, () -> {
            Region mainRegion = view.buildMainRegion();
            Scene scene = mainRegion.getScene();
            scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
            ScrollPane canvasScrollPane = canvasScrollPane(mainRegion);

            canvasScrollPane.requestFocus();
            canvasScrollPane.requestFocusTraversal(TraversalDirection.NEXT);
            scene.getFocusOwner().requestFocusTraversal(TraversalDirection.PREVIOUS);
            mainRegion.applyCss();
            Node focusOwnerAfterTab = scene.getFocusOwner();
            Border borderAfterTab = canvasScrollPane.getBorder();
            fireMouseEvent(view, MouseEvent.MOUSE_PRESSED, new Point2D(10.0d, 10.0d));
            mainRegion.applyCss();
            Border borderAfterClick = canvasScrollPane.getBorder();

            assertAll(
                    () -> assertSame(canvasScrollPane, focusOwnerAfterTab),
                    () -> assertNotEquals(Color.TRANSPARENT, borderAfterTab.getStrokes().getFirst().getTopStroke()),
                    () -> assertSame(canvasScrollPane, scene.getFocusOwner()),
                    () -> assertEquals(Color.TRANSPARENT, borderAfterClick.getStrokes().getFirst().getTopStroke()),
                    () -> assertEquals(new Insets(2.0d), borderAfterTab.getInsets()),
                    () -> assertEquals(borderAfterTab.getInsets(), borderAfterClick.getInsets())
            );
        });
    }

    @Test
    void testBuildMainRegionRegistersEditModeShortcut() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            Scene scene = createScene(view);
            BooleanProperty editModeActive = view.viewModel.editModeActiveProperty();

            pressAndRelease(scene, KeyCode.F2);
            boolean activeAfterFirstPress = editModeActive.get();
            view.viewModel.selectedUserActionToolIdProperty().set(TOOL_ID_OTHER);
            pressAndRelease(scene, KeyCode.F2);
            boolean activeAfterSecondPress = editModeActive.get();
            view.controlViewModel().requestCancelButton();
            pressAndRelease(scene, KeyCode.F2);

            assertAll(
                    () -> assertTrue(activeAfterFirstPress),
                    () -> assertFalse(activeAfterSecondPress),
                    () -> assertEquals(SimulationUserActionDescriptor.SELECT_TOOL_ID,
                            view.viewModel.selectedUserActionToolIdProperty().get()),
                    () -> assertEquals(SimulationState.CANCELED, view.viewModel.getSimulationState()),
                    () -> assertFalse(editModeActive.get())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testBuildMainRegionRegistersActionAndCancelShortcuts() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            Scene scene = createScene(view);

            pressAndRelease(scene, KeyCode.F5);
            SimulationState stateAfterResume = view.viewModel.getSimulationState();
            pressAndRelease(scene, KeyCode.F5);
            SimulationState stateAfterPause = view.viewModel.getSimulationState();
            pressAndRelease(scene, KeyCode.F6);

            assertAll(
                    () -> assertEquals(SimulationState.RUNNING_TIMED, stateAfterResume),
                    () -> assertEquals(SimulationState.PAUSED, stateAfterPause),
                    () -> assertEquals(SimulationState.CANCELED, view.viewModel.getSimulationState())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testBuildMainRegionStartsWithUncommittedSpinnerValue() throws InterruptedException {
        RecordingMainView view = FXTestSupport.supplyAndWaitNonNull(AbstractMainViewTest::createRecordingMainView);
        CountDownLatch initialDraw = view.expectDraws(1);
        FXTestSupport.runAndWait(() -> {
            Scene scene = createScene(view);
            Spinner<?> widthSpinner = assertInstanceOf(Spinner.class, scene.getRoot().lookup(".spinner"));
            widthSpinner.requestFocus();
            widthSpinner.getEditor().setText("48");

            pressAndRelease(widthSpinner, KeyCode.F5);
        });

        assertTrue(initialDraw.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            assertEquals(48, view.viewModel.getCurrentConfig().gridWidth());
            view.shutdownSimulation();
        });
    }

    @Test
    void testBuildMainRegionRegistersConfigShortcut() {
        FXTestSupport.runAndWait(() -> {
            RecordingMainView view = createRecordingMainView();
            Scene scene = createScene(view);
            List<TitledPane> panes = scene.getRoot().lookupAll("." + FXStyleClasses.CONFIG_TITLEDPANE).stream()
                    .map(TitledPane.class::cast)
                    .toList();
            boolean expandedBefore = panes.stream().anyMatch(TitledPane::isExpanded);

            pressAndRelease(scene, KeyCode.F9);

            assertAll(
                    () -> assertTrue(expandedBefore),
                    () -> assertTrue(panes.stream().noneMatch(TitledPane::isExpanded))
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testBuildMainRegionRegistersExportShortcut() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            Scene scene = createScene(view);
            AtomicInteger exportCount = new AtomicInteger();
            exportImageButton(view.buildMainRegion()).setOnAction(_ -> exportCount.incrementAndGet());

            pressAndRelease(scene, KeyCode.F12);
            pressAndRelease(scene, KeyCode.F12);

            assertEquals(2, exportCount.get());
            view.shutdownSimulation();
        });
    }

    @ParameterizedTest
    @CsvSource({
            "simulation.toolbar.edit.hide.tooltip, F2",
            "simulation.toolbar.edit.show.tooltip, F2",
            "control.start.tooltip, F5",
            "control.pause.tooltip, F5",
            "control.resume.tooltip, F5",
            "control.cancel.tooltip, F6",
            "config.sections.collapse.tooltip, F9",
            "config.sections.expand.tooltip, F9",
            "control.exportimage.tooltip, F12"
    })
    void testBuildMainRegionNamesShortcutsInTooltips(String tooltipKey, KeyCode keyCode) {
        for (AppLocalization.CountryLocale countryLocale : AppLocalization.CountryLocale.values()) {
            String tooltip = AppResources.getBundle(countryLocale.countryLocale()).orElseThrow()
                    .getString(tooltipKey);

            assertTrue(tooltip.endsWith("(" + keyCode.getName() + ")"), tooltip);
        }
    }

    @Test
    void testShutdownSimulationUnregistersShortcuts() {
        FXTestSupport.runAndWait(() -> {
            RecordingMainView view = createRecordingMainView();
            Scene scene = createScene(view);
            view.shutdownSimulation();
            List<TitledPane> panes = scene.getRoot().lookupAll("." + FXStyleClasses.CONFIG_TITLEDPANE).stream()
                    .map(TitledPane.class::cast)
                    .toList();

            pressAndRelease(scene, KeyCode.F9);

            assertTrue(panes.stream().anyMatch(TitledPane::isExpanded));
        });
    }

    @Test
    void testShutdownSimulationUnregistersNotificationListener() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            view.buildMainRegion();
            boolean registeredBeforeShutdown = view.hasNotificationListener();

            view.shutdownSimulation();

            assertAll(
                    () -> assertTrue(registeredBeforeShutdown),
                    () -> assertFalse(view.hasNotificationListener())
            );
        });
    }

    @Test
    void testShutdownSimulationUnregistersObservationListener() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            AbstractObservationView<?, ?, ?> observationView = view.observationView;
            boolean registeredBeforeShutdown = observationView.hasSelectedGridCellListener();

            view.shutdownSimulation();

            assertAll(
                    () -> assertTrue(registeredBeforeShutdown),
                    () -> assertFalse(observationView.hasSelectedGridCellListener())
            );
        });
    }

    @Test
    void testShutdownSimulationForwardsViewModelShutdownHandle() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel = view.viewModel;

            SimulationShutdownHandle shutdownHandle = view.shutdownSimulation();

            assertSame(shutdownHandle, viewModel.shutdownSimulation());
        });
    }

    @Test
    void testShutdownSimulationRemainsIdempotentAfterRepeatedBuild() {
        FXTestSupport.runAndWait(() -> {
            SimulationMainView view = ConwayFactory.createMainView();
            view.buildMainRegion();
            view.buildMainRegion();

            SimulationShutdownHandle firstShutdownHandle = view.shutdownSimulation();
            SimulationShutdownHandle secondShutdownHandle = view.shutdownSimulation();

            assertSame(firstShutdownHandle, secondShutdownHandle);
        });
    }

    @Test
    void testCreateOptionPanel() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            HBox optionBox = new HBox();

            HBox optionPanel = view.createOptionPanel(optionBox);

            assertAll(
                    () -> assertEquals(List.of(optionBox), optionPanel.getChildren()),
                    () -> assertEquals(List.of(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_PANEL_HBOX),
                            optionPanel.getStyleClass())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testCreateChoiceOptionBox() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            ObjectProperty<String> selectedToolId = new SimpleObjectProperty<>(TOOL_ID_OTHER);
            InputChoiceProperty<String> choiceProperty = InputChoiceProperty.ofList(
                    "first", List.of("first", "second"), String::toUpperCase);

            HBox optionBox = view.createChoiceOptionBox(choiceProperty, OPTION_LABEL_KEY, OPTION_TOOLTIP_KEY,
                    TOOL_ID_OPTION, selectedToolId);
            boolean disabledForOtherTool = optionBox.isDisabled();
            selectedToolId.set(TOOL_ID_OPTION);

            assertAll(
                    () -> assertTrue(disabledForOtherTool),
                    () -> assertFalse(optionBox.isDisabled()),
                    () -> assertEquals(List.of(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_HBOX),
                            optionBox.getStyleClass()),
                    () -> assertTrue(optionBox.getChildren().getFirst().getStyleClass()
                            .contains(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_LABEL))
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testCreateConfigDependentChoiceOptionBox() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            ObjectProperty<String> selectedToolId = new SimpleObjectProperty<>(TOOL_ID_OPTION);
            ConfigDependentChoices<String> choices = new ConfigDependentChoices<>();

            HBox optionBox = view.createConfigDependentChoiceOptionBox(choices, String::toUpperCase,
                    OPTION_LABEL_KEY, OPTION_TOOLTIP_KEY, TOOL_ID_OPTION, selectedToolId);
            ComboBox<?> comboBox = assertInstanceOf(ComboBox.class, optionBox.getChildren().get(1));
            boolean visibleWithoutChoices = optionBox.isVisible() || optionBox.isManaged();
            choices.updateAvailableChoices(List.of("first", "second"));
            Object comboBoxValueAfterUpdate = comboBox.getValue();
            comboBox.getSelectionModel().select(1);
            String selectedChoiceAfterComboBoxSelection = choices.getSelectedChoice();
            selectedToolId.set(TOOL_ID_OTHER);

            assertAll(
                    () -> assertFalse(visibleWithoutChoices),
                    () -> assertTrue(optionBox.isVisible()),
                    () -> assertTrue(optionBox.isManaged()),
                    () -> assertEquals("first", comboBoxValueAfterUpdate),
                    () -> assertEquals("second", selectedChoiceAfterComboBoxSelection),
                    () -> assertTrue(optionBox.isDisabled()),
                    () -> assertEquals(List.of(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_HBOX),
                            optionBox.getStyleClass())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testCreateConfigDependentChoiceOptionBoxKeepsSelectionAfterUpdate() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            ConfigDependentChoices<String> choices = new ConfigDependentChoices<>();
            choices.updateAvailableChoices(List.of("first", "second"));
            HBox optionBox = view.createConfigDependentChoiceOptionBox(choices, String::toUpperCase,
                    OPTION_LABEL_KEY, OPTION_TOOLTIP_KEY, TOOL_ID_OPTION, new SimpleObjectProperty<>(TOOL_ID_OPTION));
            ComboBox<?> comboBox = assertInstanceOf(ComboBox.class, optionBox.getChildren().get(1));
            comboBox.getSelectionModel().select(1);

            choices.updateAvailableChoices(List.of("third", "second"));
            String selectedChoiceAfterUpdate = choices.getSelectedChoice();
            Object comboBoxValueAfterUpdate = comboBox.getValue();
            choices.updateAvailableChoices(List.of());

            assertAll(
                    () -> assertEquals("second", selectedChoiceAfterUpdate),
                    () -> assertEquals("second", comboBoxValueAfterUpdate),
                    () -> assertNull(choices.getSelectedChoice()),
                    () -> assertNull(comboBox.getValue()),
                    () -> assertFalse(optionBox.isVisible()),
                    () -> assertFalse(optionBox.isManaged())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testFindGridCoordinateReturnsEmptyResultForRepeatedCell() throws InterruptedException {
        RecordingMainView view = startWrappingAndAwaitInitialDraw(CellShape.HEXAGON);

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(Optional.of(GridCoordinate.ORIGIN),
                            view.findGridCoordinate(new Point2D(20.0d, 17.0d))),
                    () -> assertEquals(Optional.empty(), view.findGridCoordinate(
                            new Point2D(view.overlayCanvas().getWidth() - 4.0d, 17.0d)))
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testComputeBrightnessVariantsMap() {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();

            assertAll(
                    () -> assertEquals(FXPaintFactory.computeBrightnessVariantsMap(Color.RED, 0, 10, 5, 0.5d),
                            view.computeBrightnessVariantsMap(createDescriptor(Color.RED), 0, 10, 5, 0.5d)),
                    () -> assertNull(view.computeBrightnessVariantsMap(createDescriptor(null), 0, 10, 5, 0.5d))
            );
            view.shutdownSimulation();
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SHAPE, 2.0, SHAPE",
            "SHAPE_BORDERED, 2.0, SHAPE_BORDERED",
            "CIRCLE, 2.0, CIRCLE",
            "CIRCLE_BORDERED, 2.0, CIRCLE_BORDERED",
            "EMOJI, 2.0, CIRCLE",
            "SHAPE, 1.0, SHAPE",
            "SHAPE_BORDERED, 1.0, SHAPE_BORDERED",
            "CIRCLE, 1.0, SHAPE",
            "CIRCLE_BORDERED, 1.0, SHAPE_BORDERED",
            "EMOJI, 1.0, SHAPE"
    })
    void testResolveCellDisplayModeWithoutEmojiFont(CellDisplayMode cellDisplayMode, double edgeLength,
                                                    CellDisplayMode expectedMode) {
        CellDimension cellDimension = GridCanvasGeometry.computeCellDimension(edgeLength, CellShape.SQUARE);
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();

            assertEquals(expectedMode, view.resolveCellDisplayMode(cellDisplayMode, cellDimension));
            view.shutdownSimulation();
        });
    }

    @ParameterizedTest
    @CsvSource({
            "TRIANGLE, 18.0, SYMBOL",
            "TRIANGLE, 17.0, CIRCLE",
            "TRIANGLE, 3.0, SHAPE",
            "SQUARE, 10.0, SYMBOL",
            "SQUARE, 9.0, CIRCLE",
            "SQUARE, 2.0, CIRCLE",
            "SQUARE, 1.0, SHAPE",
            "HEXAGON, 6.0, SYMBOL",
            "HEXAGON, 5.0, CIRCLE",
            "HEXAGON, 1.0, SHAPE"
    })
    void testResolveCellDisplayModeForSymbol(CellShape cellShape, double edgeLength, CellDisplayMode expectedMode) {
        CellDimension cellDimension = GridCanvasGeometry.computeCellDimension(edgeLength, cellShape);
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();

            assertEquals(expectedMode, view.resolveCellDisplayMode(CellDisplayMode.SYMBOL, cellDimension));
            view.shutdownSimulation();
        });
    }

    @Test
    void testResolveCellDisplayModeKeepsEmojiWithEmojiFont() {
        CellDimension cellDimension = GridCanvasGeometry.computeCellDimension(1.0d, CellShape.SQUARE);
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            view.cellEmojiFont = Font.getDefault();

            assertEquals(CellDisplayMode.EMOJI, view.resolveCellDisplayMode(CellDisplayMode.EMOJI, cellDimension));
            view.shutdownSimulation();
        });
    }

    @ParameterizedTest
    @CsvSource({
            "BLOCK_XY, 6.0, 6.0",
            "WRAP_XY, 0.0, 0.0",
            "ABSORB_XY, 6.0, 6.0",
            "BLOCK_X_WRAP_Y, 0.0, 6.0",
            "WRAP_X_BLOCK_Y, 6.0, 0.0"
    })
    void testUpdateCanvasBorder(GridEdgeBehavior edgeBehavior, double expectedTopBottom, double expectedLeftRight) {
        FXTestSupport.runAndWait(() -> {
            AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = createMainView();
            Region mainRegion = view.buildMainRegion();
            Scene scene = new Scene(mainRegion, 1_200.0d, 900.0d);
            scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
            mainRegion.applyCss();
            mainRegion.layout();
            StackPane canvasStackPane = canvasStackPane(mainRegion);

            view.updateCanvasBorder(createStructure(GridEdgeBehavior.BLOCK_XY));
            mainRegion.applyCss();
            view.updateCanvasBorder(createStructure(edgeBehavior));
            mainRegion.applyCss();

            assertEquals(new Insets(expectedTopBottom, expectedLeftRight, expectedTopBottom, expectedLeftRight),
                    canvasStackPane.getInsets());
            view.shutdownSimulation();
        });
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    @Test
    void testCreateCanvasSnapshot() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw(GridEdgeBehavior.BLOCK_XY);

        FXTestSupport.runAndWait(() -> {
            Region mainRegion = view.buildMainRegion();
            Scene scene = new Scene(mainRegion, 1_200.0d, 900.0d);
            scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
            mainRegion.applyCss();
            mainRegion.layout();
            CanvasPainters painters = view.painters();
            assertNotNull(painters);
            painters.base().fillCanvasBackground(Color.BLUE);
            painters.dynamic().drawPixelDirect(5, 5, Color.LIME);
            painters.overlay().fillCanvasBackground(Color.RED);
            Insets borderInsets = canvasStackPane(mainRegion).getInsets();

            WritableImage snapshot = view.createCanvasSnapshot();

            PixelReader pixelReader = snapshot.getPixelReader();
            int lastX = (int) snapshot.getWidth() - 1;
            int lastY = (int) snapshot.getHeight() - 1;
            assertAll(
                    () -> assertTrue(borderInsets.getTop() > 0.0d),
                    () -> assertEquals(view.overlayCanvas().getWidth(), snapshot.getWidth(), 0.0d),
                    () -> assertEquals(view.overlayCanvas().getHeight(), snapshot.getHeight(), 0.0d),
                    () -> assertEquals(Color.BLUE, pixelReader.getColor(0, 0)),
                    () -> assertEquals(Color.LIME, pixelReader.getColor(5, 5)),
                    () -> assertEquals(Color.BLUE, pixelReader.getColor(lastX, lastY))
            );
            view.shutdownSimulation();
        });
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    @ParameterizedTest
    @CsvSource({"TRIANGLE, 4, 30", "HEXAGON, 17, 52"})
    void testCreateCanvasSnapshotContainsRepeatedCells(CellShape shape, int baseCellY, int dynamicCellY)
            throws InterruptedException {
        RecordingMainView view = startWrappingAndAwaitInitialDraw(shape);

        FXTestSupport.runAndWait(() -> {
            CanvasPainters painters = view.painters();
            assertNotNull(painters);
            painters.dynamic().clearCanvasBackground();
            painters.base().drawCell(GridCoordinate.ORIGIN, Color.BLUE, null, 0.0d);
            painters.dynamic().drawCell(new GridCoordinate(0, 1), Color.RED, null, 0.0d);

            WritableImage snapshot = view.createCanvasSnapshot();
            PixelReader pixelReader = snapshot.getPixelReader();
            int repeatedX = (int) snapshot.getWidth() - 4;

            assertAll(
                    () -> assertEquals(Color.BLUE, pixelReader.getColor(12, baseCellY)),
                    () -> assertEquals(Color.BLUE, pixelReader.getColor(repeatedX, baseCellY)),
                    () -> assertEquals(Color.RED, pixelReader.getColor(12, dynamicCellY)),
                    () -> assertEquals(Color.RED, pixelReader.getColor(repeatedX, dynamicCellY))
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSelectedGridCellChanged() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            view.viewModel.updateClickedCoordinate(SELECTED_COORDINATE);

            assertEquals(List.of(SELECTED_COORDINATE), view.selectedCoordinates());
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleAgentSelected() throws InterruptedException {
        CountDownLatch paused = new CountDownLatch(1);
        AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> view = FXTestSupport.supplyAndWaitNonNull(
                () -> assertInstanceOf(AbstractMainView.class, SnakeFactory.createMainView()));
        Scene scene = FXTestSupport.supplyAndWaitNonNull(() -> {
            Scene snakeScene = new Scene(view.buildMainRegion(), 1_100.0d, 420.0d);
            view.viewModel.simulationStateProperty().addListener((_, _, state) -> {
                if (state == SimulationState.RUNNING_TIMED) {
                    Platform.runLater(() -> {
                        pressAndRelease(snakeScene, KeyCode.F5);
                        paused.countDown();
                    });
                }
            });
            snakeScene.getRoot().applyCss();
            snakeScene.getRoot().layout();
            snakeScene.getRoot().lookupAll(".text-field").stream()
                    .map(node -> assertInstanceOf(TextField.class, node))
                    .filter(field -> AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_PROMPT)
                            .equals(field.getPromptText()))
                    .findFirst()
                    .orElseThrow()
                    .setText("1");
            pressAndRelease(snakeScene, KeyCode.F5);
            return snakeScene;
        });
        assertTrue(paused.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            pressAndRelease(scene, KeyCode.F2);
            view.viewModel.selectedUserActionToolIdProperty().set("snake.removeSnake");
            assertTrue(view.viewModel.editModeActiveProperty().get());
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            scene.getRoot().lookupAll("." + FXStyleClasses.OBSERVATION_TITLEDPANE).stream()
                    .map(TitledPane.class::cast)
                    .forEach(pane -> {
                        pane.setAnimated(false);
                        pane.setExpanded(true);
                    });
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            TableView<?> table = assertInstanceOf(TableView.class,
                    scene.getRoot().lookup("." + FXStyleClasses.OBSERVATION_AGENT_TABLEVIEW));
            ScrollPane canvasScrollPane = assertInstanceOf(ScrollPane.class,
                    simulationRegion(view.buildMainRegion()).getChildren().get(2));
            var painters = view.painters();
            assertNotNull(painters);
            FXGridCanvasPainter painter = painters.overlay();
            int agentCount = table.getItems().size();
            List<Double> scrollValues = new ArrayList<>();

            for (int i = 0; i < agentCount; i++) {
                AgentOverviewRow row = assertInstanceOf(AgentOverviewRow.class, table.getItems().get(i));
                table.getSelectionModel().select(i);
                scrollValues.add(canvasScrollPane.getVvalue());
                GridCellView<?> selectedCell = view.viewModel.selectedGridCellProperty().get();
                assertNotNull(selectedCell);
                GridCoordinate selectedCoordinate = selectedCell.coordinate();

                Rectangle2D bounds = GridCanvasGeometry.computeCellBounds(row.coordinate(), painter.cellDimension(),
                        painter.gridStructure().cellShape());
                double minY = view.overlayCanvas().getLayoutY() + bounds.getMinY();
                assertAll(
                        () -> assertEquals(row.coordinate(), selectedCoordinate),
                        () -> assertTrue(AbstractMainView.isRangeVisible(minY, minY + bounds.getHeight(),
                                canvasScrollPane.getVvalue(), canvasScrollPane.getViewportBounds().getHeight(),
                                canvasStackPane(view.buildMainRegion()).getHeight()))
                );
            }

            assertAll(
                    () -> assertTrue(agentCount > 1),
                    () -> assertEquals(agentCount, table.getItems().size()),
                    () -> assertTrue(scrollValues.stream().distinct().count() > 1L)
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testApplyGlobalUserActionAndRedraw() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            Button globalButton = assertInstanceOf(Button.class,
                    editToolBarToolsBox(view.buildMainRegion()).getChildren().get(1));

            globalButton.fire();

            assertAll(
                    () -> assertEquals(List.of(new DrawCall(0, Integer.MIN_VALUE), new DrawCall(0, 0)),
                            view.drawCalls()),
                    () -> assertEquals(0L,
                            view.viewModel.getCurrentGridModel().countEntities(ConwayEntity.ALIVE::equals))
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationInitialized() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            CanvasPainters painters = view.painters();
            assertNotNull(painters);
            FXGridCanvasPainter basePainter = painters.base();
            Region mainRegion = view.buildMainRegion();
            assertAll(
                    () -> assertEquals(List.of(view.viewModel.getCurrentConfig()), view.initializedConfigs()),
                    () -> assertEquals(List.of(basePainter.cellDimension()), view.initializedCellDimensions()),
                    () -> assertEquals(List.of(new DrawCall(0, Integer.MIN_VALUE)), view.drawCalls()),
                    () -> assertEquals(Math.ceil(basePainter.gridDimension2D().getWidth()),
                            view.overlayCanvas().getWidth(), 0.0d),
                    () -> assertEquals(Math.ceil(basePainter.gridDimension2D().getHeight()),
                            view.overlayCanvas().getHeight(), 0.0d),
                    () -> assertEquals(2, editToolBarToolsBox(mainRegion).getChildren().size()),
                    () -> assertTrue(simulationRegion(mainRegion).getChildren().get(1).isVisible())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationInitializedLimitsCanvasSize() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw(configViewModel -> {
            configViewModel.gridWidthProperty().setValue(200);
            configViewModel.gridHeightProperty().setValue(100);
            configViewModel.cellEdgeLengthProperty().setValue(50);
        });

        FXTestSupport.runAndWait(() -> {
            CanvasPainters painters = view.painters();
            assertNotNull(painters);
            Dimension2D gridDimension = painters.base().gridDimension2D();
            assertAll(
                    () -> assertTrue(view.overlayCanvas().getWidth() < gridDimension.getWidth()),
                    () -> assertTrue(view.overlayCanvas().getHeight() < gridDimension.getHeight()),
                    () -> assertEquals(SimulationNotificationType.CANVAS_SIZE_LIMIT,
                            view.viewModel.notificationTypeProperty().get())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationInitializedUpdatesCanvasBorderAfterRestart() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();
        CountDownLatch secondDraw = view.expectDraws(1);

        List<String> styleClassesAfterFirstStart = FXTestSupport.supplyAndWaitNonNull(() -> {
            List<String> styleClasses = List.copyOf(canvasStackPane(view.buildMainRegion()).getStyleClass());
            view.controlViewModel().requestCancelButton();
            view.configViewModel().gridEdgeBehaviorProperty().setValue(GridEdgeBehavior.BLOCK_XY);
            view.controlViewModel().requestActionButton();
            return styleClasses;
        });

        assertTrue(secondDraw.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(), styleClassesAfterFirstStart),
                    () -> assertEquals(List.of(FXStyleClasses.SIMULATION_BLOCKED_X_STACKPANE,
                                    FXStyleClasses.SIMULATION_BLOCKED_Y_STACKPANE),
                            canvasStackPane(view.buildMainRegion()).getStyleClass())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationInitializedEnablesImageExport() throws InterruptedException {
        boolean disabledBeforeStart = FXTestSupport.supplyAndWaitNonNull(() -> {
            RecordingMainView view = createRecordingMainView();
            boolean disabled = exportImageButton(view.buildMainRegion()).isDisabled();
            view.shutdownSimulation();
            return disabled;
        });
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            Button exportImageButton = exportImageButton(view.buildMainRegion());
            boolean disabledAfterInitialDraw = exportImageButton.isDisabled();
            view.shutdownSimulation();

            assertAll(
                    () -> assertTrue(disabledBeforeStart),
                    () -> assertFalse(disabledAfterInitialDraw),
                    () -> assertTrue(exportImageButton.isDisabled())
            );
        });
    }

    @Test
    void testHandleSimulationResetDisablesImageExport() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();
        CountDownLatch secondDraw = view.expectDraws(1);

        boolean disabledAfterReset = FXTestSupport.supplyAndWaitNonNull(() -> {
            view.controlViewModel().requestCancelButton();
            view.controlViewModel().requestActionButton();
            return exportImageButton(view.buildMainRegion()).isDisabled();
        });

        assertTrue(secondDraw.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            boolean disabledAfterSecondDraw = exportImageButton(view.buildMainRegion()).isDisabled();
            view.shutdownSimulation();

            assertAll(
                    () -> assertTrue(disabledAfterReset),
                    () -> assertFalse(disabledAfterSecondDraw)
            );
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testHandleSimulationStepShowsCalculationTimeUntilReset(boolean batchModeRunning) throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            Label label = calculationTimeLabel(view.buildMainRegion());
            String textBeforeStep = label.getText();
            view.handleSimulationStep(createStepEvent(batchModeRunning, 3, false));
            String textAfterStep = label.getText();
            view.shutdownSimulation();

            String unknownText = AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_VALUE_UNKNOWN);
            assertAll(
                    () -> assertEquals(unknownText, textBeforeStep),
                    () -> assertEquals(AppLocalization.getFormattedText(
                            SimulationLocalizationKeys.CONTROL_CALCULATION_TIME_VALUE, 1.5d), textAfterStep),
                    () -> assertEquals(unknownText, label.getText())
            );
        });
    }

    @Test
    void testHandleSimulationStepKeepsLastDrawnStepWhileBatchRuns() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            view.handleSimulationStep(createStepEvent(true, 50, false));

            assertAll(
                    () -> assertEquals(0, view.lastDrawnStepCount()),
                    () -> assertEquals(List.of(new DrawCall(0, Integer.MIN_VALUE)), view.drawCalls())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationStepDrawsFinalBatchStep() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();
        CountDownLatch finalDraw = view.expectDraws(1);

        FXTestSupport.runAndWait(() -> {
            ControlViewModel controlViewModel = view.controlViewModel();
            controlViewModel.simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
            controlViewModel.stepCountProperty().setValue(3);
            controlViewModel.terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.UNCHECKED);
            controlViewModel.requestActionButton();
        });

        assertTrue(finalDraw.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            assertEquals(List.of(new DrawCall(0, Integer.MIN_VALUE), new DrawCall(3, 0)), view.drawCalls());
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationStepKeepsMarkerWhileDrawsAreSkipped() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            ControlViewModel controlViewModel = view.controlViewModel();
            controlViewModel.simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            controlViewModel.stepDurationProperty().setValue(50);
            controlViewModel.requestActionButton();
            var selectedGridCell = view.viewModel.selectedGridCellProperty();
            CanvasPainters painters = view.painters();
            assertNotNull(painters);
            view.setDrawDurationMillis(SLOW_DRAW_MILLIS);

            selectedGridCell.set(new GridCell<>(MOVED_COORDINATE, ConwayEntity.ALIVE));
            List<GridCoordinate> markedBeforeDraw = List.copyOf(view.selectedCoordinates());
            for (int stepCount = 1; stepCount <= 2; stepCount++) {
                view.handleSimulationStep(createStepEvent(false, stepCount, false));
            }
            List<GridCoordinate> markedAfterDraws = List.copyOf(view.selectedCoordinates());
            painters.overlay().drawPixelDirect(200, 200, Color.LIME);
            selectedGridCell.set(new GridCell<>(SECOND_MOVED_COORDINATE, ConwayEntity.ALIVE));
            view.handleSimulationStep(createStepEvent(false, 3, false));
            int lastDrawnStepWhileSkipped = view.lastDrawnStepCount();
            List<GridCoordinate> markedWhileSkipped = List.copyOf(view.selectedCoordinates());
            Color overlayColorWhileSkipped =
                    view.overlayCanvas().snapshot(null, null).getPixelReader().getColor(200, 200);
            view.handleSimulationStep(createStepEvent(false, 4, true));

            assertAll(
                    () -> assertEquals(List.of(), markedBeforeDraw),
                    () -> assertEquals(List.of(MOVED_COORDINATE, MOVED_COORDINATE), markedAfterDraws),
                    () -> assertEquals(2, lastDrawnStepWhileSkipped),
                    () -> assertEquals(markedAfterDraws, markedWhileSkipped),
                    () -> assertEquals(Color.LIME, overlayColorWhileSkipped),
                    () -> assertEquals(SECOND_MOVED_COORDINATE, view.selectedCoordinates().getLast()),
                    () -> assertEquals(3, view.selectedCoordinates().size())
            );
            view.shutdownSimulation();
        });
    }

    @Test
    void testHandleSimulationStepClearsMarkerWhenSelectionEnds() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        FXTestSupport.runAndWait(() -> {
            ControlViewModel controlViewModel = view.controlViewModel();
            controlViewModel.simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            controlViewModel.stepDurationProperty().setValue(50);
            controlViewModel.requestActionButton();
            var selectedGridCell = view.viewModel.selectedGridCellProperty();
            view.setDrawDurationMillis(SLOW_DRAW_MILLIS);
            selectedGridCell.set(new GridCell<>(MOVED_COORDINATE, ConwayEntity.ALIVE));
            for (int stepCount = 1; stepCount <= 2; stepCount++) {
                view.handleSimulationStep(createStepEvent(false, stepCount, false));
            }

            selectedGridCell.set(null);
            List<GridCoordinate> clearedBeforeStep = List.copyOf(view.clearedCoordinates());
            view.handleSimulationStep(createStepEvent(false, 3, false));
            int lastDrawnStepWhileSkipped = view.lastDrawnStepCount();
            List<GridCoordinate> clearedWhileSkipped = List.copyOf(view.clearedCoordinates());
            view.handleSimulationStep(createStepEvent(false, 4, true));

            assertAll(
                    () -> assertEquals(List.of(), clearedBeforeStep),
                    () -> assertEquals(2, lastDrawnStepWhileSkipped),
                    () -> assertEquals(List.of(), clearedWhileSkipped),
                    () -> assertEquals(List.of(MOVED_COORDINATE), view.clearedCoordinates())
            );
            view.shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(SimulationState.class)
    void testHandleMouseMovedShowsTooltipOnlyInSelectionStates(SimulationState state) throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithFocusedStage(view, () -> {
            view.simulationState().set(state);

            moveMouseToCell(view, SELECTED_COORDINATE);

            boolean expected = EnumSet.of(SimulationState.PAUSED, SimulationState.CANCELED, SimulationState.FINISHED)
                    .contains(state);
            assertEquals(expected, isTooltipPending(view));
        });
    }

    @Test
    void testHandleMouseMovedShowsNoTooltipInEditMode() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithFocusedStage(view, () -> {
            view.viewModel.editModeActiveProperty().set(true);
            moveMouseToCell(view, SELECTED_COORDINATE);
            boolean pendingInEditMode = isTooltipPending(view);
            view.viewModel.editModeActiveProperty().set(false);
            moveMouseToCell(view, SELECTED_COORDINATE);

            assertAll(
                    () -> assertFalse(pendingInEditMode),
                    () -> assertTrue(isTooltipPending(view))
            );
        });
    }

    @Test
    void testHandleMouseMovedShowsNoTooltipWithoutWindowFocus() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithStage(view, _ -> {
            moveMouseToCell(view, SELECTED_COORDINATE);

            assertFalse(isTooltipPending(view));
        });
    }

    @Test
    void testHandleMouseMovedFormatsTooltipOncePerCell() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithFocusedStage(view, () -> {
            Point2D center = cellCenter(view, SELECTED_COORDINATE);

            fireMouseEvent(view, MouseEvent.MOUSE_MOVED, center);
            fireMouseEvent(view, MouseEvent.MOUSE_MOVED, center.add(1.0d, 0.0d));
            fireMouseEvent(view, MouseEvent.MOUSE_MOVED, center.add(0.0d, 1.0d));
            moveMouseToCell(view, MOVED_COORDINATE);

            assertEquals(List.of(SELECTED_COORDINATE, MOVED_COORDINATE), view.tooltipCoordinates());
        });
    }

    @ParameterizedTest
    @EnumSource(TooltipHideTrigger.class)
    void testRegisterCellTooltipHidesTooltip(TooltipHideTrigger trigger) throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithFocusedStage(view, () -> {
            showTooltip(view);

            trigger.action.accept(view);

            assertAll(
                    () -> assertFalse(isTooltipShowing(view)),
                    () -> assertFalse(isTooltipPending(view))
            );
        });
    }

    @ParameterizedTest
    @EnumSource(value = TooltipHideTrigger.class, names = {"POINTER_LEAVES_GRID", "POINTER_LEAVES_CANVAS",
            "SCROLLED_HORIZONTALLY", "SCROLLED_VERTICALLY", "CANVAS_MOVED", "EDIT_MODE_ACTIVATED"})
    void testRegisterCellTooltipIgnoresTriggerAfterShutdown(TooltipHideTrigger trigger) throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithFocusedStage(view, () -> {
            view.shutdownSimulation();
            PauseTransition showDelay = view.cellTooltip().showDelay();
            showDelay.playFromStart();

            trigger.action.accept(view);

            boolean pending = isTooltipPending(view);
            showDelay.stop();
            assertTrue(pending);
        });
    }

    @Test
    void testRegisterCellTooltipShowsTooltipAgainAfterNextMovement() throws InterruptedException {
        RecordingMainView view = startPausedAndAwaitInitialDraw();

        runWithFocusedStage(view, () -> {
            showTooltip(view);

            TooltipHideTrigger.MOUSE_PRESSED.action.accept(view);
            showTooltip(view);

            assertEquals(List.of(SELECTED_COORDINATE, SELECTED_COORDINATE), view.tooltipCoordinates());
        });
    }

    @Test
    void testRegisterNotificationListener() {
        FXTestSupport.runAndWait(() -> {
            RecordingMainView view = createRecordingMainView();
            Label notificationLabel = assertInstanceOf(Label.class,
                    simulationRegion(view.buildMainRegion()).getChildren().getFirst());
            boolean visibleInitially = notificationLabel.isVisible() || notificationLabel.isManaged();

            view.viewModel.setNotificationType(SimulationNotificationType.TIMEOUT);
            String textWithNotification = notificationLabel.getText();
            boolean visibleWithNotification = notificationLabel.isVisible() && notificationLabel.isManaged();
            view.viewModel.setNotificationType(SimulationNotificationType.NONE);

            assertAll(
                    () -> assertFalse(visibleInitially),
                    () -> assertEquals(AppLocalization.getText(SimulationNotificationType.TIMEOUT.resourceKey()),
                            textWithNotification),
                    () -> assertTrue(visibleWithNotification),
                    () -> assertNull(notificationLabel.getText()),
                    () -> assertFalse(notificationLabel.isVisible()),
                    () -> assertFalse(notificationLabel.isManaged())
            );
            view.shutdownSimulation();
        });
    }

    private enum TooltipHideTrigger {
        POINTER_LEAVES_GRID(view -> fireMouseEvent(view, MouseEvent.MOUSE_MOVED, new Point2D(-5.0d, -5.0d))),
        POINTER_LEAVES_CANVAS(view -> fireMouseEvent(view, MouseEvent.MOUSE_EXITED, new Point2D(-5.0d, -5.0d))),
        MOUSE_PRESSED(view -> fireMouseEvent(view, MouseEvent.MOUSE_PRESSED, cellCenter(view, SELECTED_COORDINATE))),
        SCROLLED_HORIZONTALLY(view -> canvasScrollPane(view.buildMainRegion()).setHvalue(0.5d)),
        SCROLLED_VERTICALLY(view -> canvasScrollPane(view.buildMainRegion()).setVvalue(0.5d)),
        CANVAS_MOVED(view -> canvasScrollPane(view.buildMainRegion()).setTranslateY(10.0d)),

        STATE_CHANGED(view -> view.controlViewModel().requestCancelButton()),
        RESET(view -> {
            view.controlViewModel().requestCancelButton();
            showTooltip(view);
            view.controlViewModel().requestActionButton();
        }),
        EDIT_MODE_ACTIVATED(view -> view.viewModel.editModeActiveProperty().set(true)),
        USER_ACTION_APPLIED(view -> assertInstanceOf(Button.class,
                editToolBarToolsBox(view.buildMainRegion()).getChildren().get(1)).fire()),
        SHUT_DOWN(RecordingMainView::shutdownSimulation);

        private final Consumer<RecordingMainView> action;

        TooltipHideTrigger(Consumer<RecordingMainView> action) {
            this.action = action;
        }

    }

    private record DrawCall(int stepCount, int lastDrawnStepCount) {
    }

    private static final class RecordingMainView extends AbstractMainView<
            ConwayEntity,
            GridCell<ConwayEntity>,
            WritableGridModel<ConwayEntity>,
            ConwayConfig,
            ConwayStatistics,
            ConwaySimulationManager,
            ConwayUserActionContext,
            ConwayObservationView> {

        private final ObjectProperty<SimulationState> simulationState;
        private final ConwayConfigViewModel configViewModel;
        private final ControlViewModel controlViewModel;
        private final List<ConwayConfig> initializedConfigs = new ArrayList<>();
        private final List<CellDimension> initializedCellDimensions = new ArrayList<>();
        private final List<DrawCall> drawCalls = new ArrayList<>();
        private final List<GridCoordinate> selectedCoordinates = new ArrayList<>();
        private final List<GridCoordinate> clearedCoordinates = new ArrayList<>();
        private final List<GridCoordinate> tooltipCoordinates = new ArrayList<>();
        private volatile CountDownLatch drawLatch = new CountDownLatch(0);
        private long drawDurationMillis;

        RecordingMainView(MainViewModel<ConwayEntity, GridCell<ConwayEntity>, WritableGridModel<ConwayEntity>,
                                  ConwayConfig, ConwayStatistics, ConwaySimulationManager,
                                  ConwayUserActionContext> viewModel,
                          ObjectProperty<SimulationState> simulationState,
                          ConwayConfigViewModel configViewModel,
                          ControlViewModel controlViewModel,
                          ConwayObservationView observationView,
                          GridEntityDescriptorRegistry entityDescriptorRegistry) {
            super(viewModel, new ConwayConfigView(configViewModel), new ControlView(controlViewModel), observationView,
                    entityDescriptorRegistry);
            this.simulationState = simulationState;
            this.configViewModel = configViewModel;
            this.controlViewModel = controlViewModel;
        }

        ObjectProperty<SimulationState> simulationState() {
            return simulationState;
        }

        ConwayConfigViewModel configViewModel() {
            return configViewModel;
        }

        ControlViewModel controlViewModel() {
            return controlViewModel;
        }

        CountDownLatch expectDraws(int count) {
            CountDownLatch latch = new CountDownLatch(count);
            drawLatch = latch;
            return latch;
        }

        void setDrawDurationMillis(long drawDurationMillis) {
            this.drawDurationMillis = drawDurationMillis;
        }

        List<ConwayConfig> initializedConfigs() {
            return initializedConfigs;
        }

        List<CellDimension> initializedCellDimensions() {
            return initializedCellDimensions;
        }

        List<DrawCall> drawCalls() {
            return drawCalls;
        }

        List<GridCoordinate> selectedCoordinates() {
            return selectedCoordinates;
        }

        List<GridCoordinate> clearedCoordinates() {
            return clearedCoordinates;
        }

        List<GridCoordinate> tooltipCoordinates() {
            return tooltipCoordinates;
        }

        @NonNull
        @Override
        protected Optional<String> formatCellTooltip(@NonNull GridCell<ConwayEntity> gridCell) {
            tooltipCoordinates.add(gridCell.coordinate());
            return Optional.of(gridCell.coordinate().toDisplayString());
        }

        @NonNull
        @Override
        protected List<SimulationUserActionDescriptor<ConwayUserActionContext>> createUserActionDescriptors() {
            return List.of(new SimulationUserActionDescriptor<>(TOOL_ID_GLOBAL,
                    ConwayUserActionContext.FixedAction.CLEAR_GRID, SimulationUserActionScope.GLOBAL,
                    "conway.toolbar.cleargrid", "conway.toolbar.cleargrid.tooltip"));
        }

        @Override
        protected void handleSelectedGridCellChanged(@NonNull FXGridCanvasPainter painter,
                                                     GridCell<ConwayEntity> oldGridCell,
                                                     GridCell<ConwayEntity> newGridCell) {
            if (newGridCell != null) {
                selectedCoordinates.add(newGridCell.coordinate());
            } else if (oldGridCell != null) {
                clearedCoordinates.add(oldGridCell.coordinate());
            }
        }

        @Override
        protected void initializeSimulation(@NonNull CanvasPainters painters,
                                            @NonNull ConwayConfig config,
                                            @NonNull CellDimension cellDimension) {
            initializedConfigs.add(config);
            initializedCellDimensions.add(cellDimension);
        }

        @Override
        protected void drawSimulation(@NonNull CanvasPainters painters,
                                      @NonNull WritableGridModel<ConwayEntity> currentGridModel,
                                      int stepCount,
                                      int lastDrawnStepCount) {
            long endNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(drawDurationMillis);
            while (System.nanoTime() < endNanos) {
                Thread.onSpinWait();
            }
            drawCalls.add(new DrawCall(stepCount, lastDrawnStepCount));
            drawLatch.countDown();
        }

    }

}
