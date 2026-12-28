package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.simulations.core.SimulationFactory;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.SimulationType;
import de.mkalb.etpetssim.simulations.core.model.SimulationConfig;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationExecutionMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStartMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationTerminationCheckMode;
import de.mkalb.etpetssim.simulations.etpets.viewmodel.EtpetsConfigViewModel;
import de.mkalb.etpetssim.simulations.lab.shared.LabColorMode;
import de.mkalb.etpetssim.simulations.lab.viewmodel.LabConfigViewModel;
import de.mkalb.etpetssim.simulations.rebounding.viewmodel.ReboundingConfigViewModel;
import de.mkalb.etpetssim.simulations.snake.viewmodel.SnakeConfigViewModel;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import de.mkalb.etpetssim.ui.ImageExport;
import de.mkalb.etpetssim.ui.InputDoubleIntRangeProperty;
import de.mkalb.etpetssim.ui.InputIntegerProperty;
import javafx.application.Platform;
import javafx.util.Subscription;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Manual utility that creates reproducible grid screenshots of all simulations. Each screenshot has a fixed
 * configuration, seed, and step count, so that repeated runs on the same machine create identical files. The list
 * {@code SCREENSHOTS} is the only record of these values; change or extend it to change or add a screenshot.
 *
 * <p>The images show the top left part of the grid and are written to {@code .exchange/screenshots} in the working
 * directory. The run stops at the first screenshot that cannot be created.
 *
 * <p>It needs no display. Run it from the repository root with
 * {@code app:testUtility "-PutilityClass=de.mkalb.etpetssim.simulations.core.view.ScreenshotRunner"}.
 */
public final class ScreenshotRunner {

    private static final int IMAGE_WIDTH = 800;
    private static final int IMAGE_HEIGHT = 400;
    private static final Path OUTPUT_DIRECTORY = Path.of(".exchange", "screenshots");
    private static final String LOCALE_CODE = "en_US";
    private static final long EXECUTION_TIMEOUT_SECONDS = 120;
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 10;
    private static final Consumer<AbstractConfigViewModel<?>> DEFAULT_SETTINGS = _ -> {
    };
    private static final List<Screenshot> SCREENSHOTS = List.of(
            new Screenshot("screenshot_etpets_01.png", SimulationType.ET_PETS, 1L, 500,
                    new GridSettings(CellShape.HEXAGON, 54, 23, 10, CellDisplayMode.CIRCLE_BORDERED),
                    settings(EtpetsConfigViewModel.class, config -> config.petCountProperty().setValue(15))),
            new Screenshot("screenshot_wator_01.png", SimulationType.WATOR, 1L, 300,
                    new GridSettings(CellShape.SQUARE, 200, 100, 4, CellDisplayMode.SHAPE),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_sugar_01.png", SimulationType.SUGARSCAPE, 1L, 50,
                    new GridSettings(CellShape.SQUARE, 80, 40, 10, CellDisplayMode.CIRCLE_BORDERED),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_langton_01.png", SimulationType.LANGTONS_ANT, 1L, 10_812,
                    new GridSettings(CellShape.SQUARE, 200, 100, 6, CellDisplayMode.SHAPE),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_snake_01.png", SimulationType.SNAKE, 1L, 1_000,
                    new GridSettings(CellShape.HEXAGON, 68, 29, 8, CellDisplayMode.SHAPE_BORDERED),
                    settings(SnakeConfigViewModel.class, config -> {
                        config.gridEdgeBehaviorProperty().setValue(GridEdgeBehavior.WRAP_XY);
                        config.verticalWallsProperty().setValue(4);
                        config.foodCellsProperty().setValue(30);
                        config.snakesProperty().setValue(10);
                    })),
            new Screenshot("screenshot_rebounding_01.png", SimulationType.REBOUND_ARENA, 1L, 50,
                    new GridSettings(CellShape.HEXAGON, 54, 24, 10, CellDisplayMode.CIRCLE),
                    settings(ReboundingConfigViewModel.class, config -> {
                        config.verticalWallsProperty().setValue(3);
                        config.rebounderPercentProperty().setValue(0.03d);
                    })),
            new Screenshot("screenshot_conway_01.png", SimulationType.CONWAYS_LIFE, 1L, 200,
                    new GridSettings(CellShape.SQUARE, 160, 80, 5, CellDisplayMode.SHAPE_BORDERED),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_forest_01.png", SimulationType.FOREST_FIRE, 3L, 247,
                    new GridSettings(CellShape.HEXAGON, 90, 40, 6, CellDisplayMode.CIRCLE_BORDERED),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_lab_01.png", SimulationType.SIMULATION_LAB, 1L, 0,
                    new GridSettings(CellShape.HEXAGON, 24, 16, 40, CellDisplayMode.SHAPE_BORDERED),
                    settings(LabConfigViewModel.class, config -> config.highlightedPercentProperty().setValue(0.0d))),
            new Screenshot("screenshot_lab_02.png", SimulationType.SIMULATION_LAB, 1L, 0,
                    new GridSettings(CellShape.TRIANGLE, 16, 8, 101, CellDisplayMode.SHAPE_BORDERED),
                    settings(LabConfigViewModel.class, config -> {
                        config.colorModeProperty().setValue(LabColorMode.GRAYSCALE);
                        config.highlightedPercentProperty().setValue(0.0d);
                    })));

    private ScreenshotRunner() {
    }

    /**
     * Creates all screenshots and prints the file, seed, and step count of each image.
     * Ends the process with a non-zero exit code if a screenshot cannot be created.
     */
    @SuppressWarnings("CallToSystemExit")
    static void main() {
        Locale.setDefault(Locale.ROOT);
        String currentTask = "initialization";
        try {
            AppLogger.initialize(AppLogger.LogLevel.WARN, true, null);
            AppLocalization.initialize(LOCALE_CODE);
            FXTestSupport.ensureStarted();
            Files.createDirectories(OUTPUT_DIRECTORY);
            for (Screenshot screenshot : SCREENSHOTS) {
                currentTask = screenshot.fileName();
                createScreenshot(screenshot);
            }
        } catch (IOException | RuntimeException | Error e) {
            AppLogger.error(e, "ScreenshotRunner: Failed to create screenshots: " + currentTask);
            System.exit(1);
        }
        Platform.exit();
    }

    private static <VM extends AbstractConfigViewModel<?>> Consumer<AbstractConfigViewModel<?>> settings(
            Class<VM> configViewModelClass, Consumer<VM> settings) {
        return configViewModel -> settings.accept(configViewModelClass.cast(configViewModel));
    }

    private static void createScreenshot(Screenshot screenshot) throws IOException {
        Path file = OUTPUT_DIRECTORY.resolve(screenshot.fileName());
        ImageExport.writePng(createImage(screenshot), file);
        System.out.printf(Locale.ROOT, "%-50s seed=%d, steps=%d%n", file, screenshot.seed(), screenshot.stepCount());
    }

    private static BufferedImage createImage(Screenshot screenshot) {
        var mainView = FXTestSupport.supplyAndWaitNonNull(() -> createMainView(screenshot.simulationType()));
        try {
            FXTestSupport.runAndWait(() -> configureAndBuildMainRegion(mainView, screenshot));
            executeSimulation(mainView.viewModel, screenshot.stepCount());
            return FXTestSupport.supplyAndWaitNonNull(() -> createCroppedSnapshot(mainView, screenshot.stepCount()));
        } finally {
            shutdownSimulation(mainView, screenshot.simulationType());
        }
    }

    private static AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> createMainView(SimulationType simulationType) {
        return (AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?>) SimulationFactory.createMainView(simulationType);
    }

    private static void configureAndBuildMainRegion(AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> mainView,
                                                    Screenshot screenshot) {
        AbstractConfigViewModel<?> configViewModel = mainView.viewModel.getConfigViewModel();
        applyConfigSettings(configViewModel, screenshot);
        applyControlSettings(mainView.viewModel.getControlViewModel(), screenshot.stepCount());

        checkGridInputs(configViewModel);
        SimulationConfig config = configViewModel.createConfig();
        if (!config.isValid()) {
            throw new IllegalStateException("config must be valid, but was: " + config);
        }
        mainView.buildMainRegion();
        SimulationConfig builtConfig = configViewModel.createConfig();
        if (!config.equals(builtConfig)) {
            throw new IllegalStateException("config must not be adjusted by the controls, but was: config=" + config
                    + ", builtConfig=" + builtConfig);
        }
    }

    private static void checkGridInputs(AbstractConfigViewModel<?> configViewModel) {
        InputIntegerProperty gridWidth = configViewModel.gridWidthProperty();
        InputIntegerProperty gridHeight = configViewModel.gridHeightProperty();
        InputDoubleIntRangeProperty cellEdgeLength = configViewModel.cellEdgeLengthProperty();
        checkGridInput("gridWidth", gridWidth.getValue(), gridWidth.adjustValue(gridWidth.getValue()));
        checkGridInput("gridHeight", gridHeight.getValue(), gridHeight.adjustValue(gridHeight.getValue()));
        checkGridInput("cellEdgeLength", cellEdgeLength.getValue(),
                cellEdgeLength.adjustValue(cellEdgeLength.getValue()));
    }

    private static void checkGridInput(String name, Number value, Number adjustedValue) {
        if (!value.equals(adjustedValue)) {
            throw new IllegalStateException(name + " must match the valid range and step, but was: " + value);
        }
    }

    private static void applyConfigSettings(AbstractConfigViewModel<?> configViewModel, Screenshot screenshot) {
        GridSettings gridSettings = screenshot.gridSettings();
        configViewModel.cellShapeProperty().setValue(gridSettings.cellShape());
        configViewModel.gridWidthProperty().setValue(gridSettings.gridWidth());
        configViewModel.gridHeightProperty().setValue(gridSettings.gridHeight());
        configViewModel.cellEdgeLengthProperty().setValue(gridSettings.cellEdgeLength());
        configViewModel.cellDisplayModeProperty().setValue(gridSettings.cellDisplayMode());
        configViewModel.seedProperty().stringProperty().set(Long.toString(screenshot.seed()));
        screenshot.furtherSettings().accept(configViewModel);
    }

    private static void applyControlSettings(ControlViewModel controlViewModel, int stepCount) {
        controlViewModel.simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
        controlViewModel.terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.UNCHECKED);
        controlViewModel.startModeProperty().setValue((stepCount == 0)
                ? SimulationStartMode.START_PAUSED : SimulationStartMode.START_IMMEDIATELY);
    }

    private static void executeSimulation(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel, int stepCount) {
        int maxBatchStepCount = viewModel.getControlViewModel().stepCountProperty().max();
        int remainingStepCount = stepCount;
        do {
            int batchStepCount = Math.min(remainingStepCount, maxBatchStepCount);
            requestActionAndAwaitPause(viewModel, batchStepCount);
            remainingStepCount -= batchStepCount;
        } while (remainingStepCount > 0);
    }

    private static void requestActionAndAwaitPause(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel, int batchStepCount) {
        CountDownLatch executionEnded = new CountDownLatch(1);
        Subscription subscription = FXTestSupport.supplyAndWaitNonNull(() -> {
            Subscription stateSubscription = viewModel.simulationStateProperty().subscribe((_, newState) -> {
                if (isExecutionEnded(newState)) {
                    Platform.runLater(executionEnded::countDown);
                }
            });
            ControlViewModel controlViewModel = viewModel.getControlViewModel();
            if (batchStepCount > 0) {
                controlViewModel.stepCountProperty().setValue(batchStepCount);
            }
            controlViewModel.requestActionButton();
            return stateSubscription;
        });
        boolean endedInTime = await(executionEnded);
        FXTestSupport.runAndWait(() -> {
            subscription.unsubscribe();
            if (!endedInTime || (viewModel.getSimulationState() != SimulationState.PAUSED)) {
                throw new IllegalStateException("Unable to execute simulation: state=" + viewModel.getSimulationState()
                        + ", notification=" + viewModel.notificationTypeProperty().get()
                        + ", timedOut=" + !endedInTime);
            }
        });
    }

    private static boolean isExecutionEnded(SimulationState simulationState) {
        return switch (simulationState) {
            case PAUSED, CANCELED, FINISHED, ERROR, SHUTTING_DOWN -> true;
            case READY, INITIALIZING, RUNNING_TIMED, RUNNING_BATCH, PAUSING_BATCH, CANCELLING_BATCH -> false;
        };
    }

    private static boolean await(CountDownLatch latch) {
        try {
            return latch.await(EXECUTION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Unable to wait for the simulation: interrupted", e);
        }
    }

    private static BufferedImage createCroppedSnapshot(AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> mainView,
                                                       int stepCount) {
        if (mainView.lastDrawnStepCount() != stepCount) {
            throw new IllegalStateException("lastDrawnStepCount must be " + stepCount + ", but was: "
                    + mainView.lastDrawnStepCount());
        }
        BufferedImage snapshot = ImageExport.toBufferedImage(mainView.createCanvasSnapshot());
        if ((snapshot.getWidth() < IMAGE_WIDTH) || (snapshot.getHeight() < IMAGE_HEIGHT)) {
            throw new IllegalStateException("snapshot must be at least " + IMAGE_WIDTH + " x " + IMAGE_HEIGHT
                    + " px, but was: " + snapshot.getWidth() + " x " + snapshot.getHeight() + " px");
        }
        if (ImageExport.hasTransparentPixels(snapshot)) {
            throw new IllegalStateException("Unable to render snapshot: transparent pixels found");
        }
        return snapshot.getSubimage(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    private static void shutdownSimulation(SimulationMainView mainView, SimulationType simulationType) {
        SimulationShutdownHandle shutdownHandle = FXTestSupport.supplyAndWaitNonNull(mainView::shutdownSimulation);
        try {
            if (!shutdownHandle.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                AppLogger.warn("ScreenshotRunner: Simulation did not terminate in time: " + simulationType);
                shutdownHandle.shutdownNow();
            }
        } catch (InterruptedException _) {
            shutdownHandle.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private record GridSettings(CellShape cellShape, int gridWidth, int gridHeight, int cellEdgeLength,
                                CellDisplayMode cellDisplayMode) {
    }

    private record Screenshot(String fileName, SimulationType simulationType, long seed, int stepCount,
                              GridSettings gridSettings,
                              Consumer<AbstractConfigViewModel<?>> furtherSettings) {
    }

}
