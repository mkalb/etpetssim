package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.simulations.core.SimulationFactory;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.SimulationType;
import de.mkalb.etpetssim.simulations.core.model.SimulationConfig;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtrema;
import de.mkalb.etpetssim.simulations.core.model.StatisticsSample;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationExecutionMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStartMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationTerminationCheckMode;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import de.mkalb.etpetssim.ui.ImageExport;
import de.mkalb.etpetssim.ui.InputDoubleIntRangeProperty;
import de.mkalb.etpetssim.ui.InputIntegerProperty;
import javafx.application.Platform;
import javafx.geometry.Dimension2D;
import javafx.scene.canvas.Canvas;
import javafx.util.Subscription;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

final class HeadlessSimulationTestSupport implements AutoCloseable {

    private static final String LOCALE_CODE = "en_US";
    private static final long EXECUTION_TIMEOUT_SECONDS = 120;
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 10;

    private final SimulationType simulationType;
    private final AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> mainView;
    private final MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel;

    HeadlessSimulationTestSupport(SimulationType simulationType) {
        this.simulationType = simulationType;
        mainView = FXTestSupport.supplyAndWaitNonNull(() -> createMainView(simulationType));
        viewModel = mainView.viewModel;
    }

    static void initializeApplication() {
        AppLogger.initialize(AppLogger.LogLevel.WARN, true, null);
        AppLocalization.initialize(LOCALE_CODE);
        FXTestSupport.ensureStarted();
    }

    private static AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?> createMainView(SimulationType simulationType) {
        return (AbstractMainView<?, ?, ?, ?, ?, ?, ?, ?>) SimulationFactory.createMainView(simulationType);
    }

    private static void checkGridInputs(AbstractConfigViewModel<?> configViewModel) {
        checkGridInput("gridWidth", configViewModel.gridWidthProperty());
        checkGridInput("gridHeight", configViewModel.gridHeightProperty());
        InputDoubleIntRangeProperty cellEdgeLength = configViewModel.cellEdgeLengthProperty();
        double edgeLength = cellEdgeLength.getValue();
        if (Double.compare(edgeLength, cellEdgeLength.adjustValue(edgeLength)) != 0) {
            throw new RejectedRunException("cellEdgeLength must be a whole number in [" + cellEdgeLength.min()
                    + ", " + cellEdgeLength.max() + "], but was: " + edgeLength);
        }
    }

    private static void checkGridInput(String name, InputIntegerProperty input) {
        int value = input.getValue();
        if (value != input.adjustValue(value)) {
            throw new RejectedRunException(name + " must be in [" + input.min() + ", " + input.max()
                    + "] and a multiple of " + input.step() + " from the minimum, but was: " + value);
        }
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

    @Override
    public void close() {
        SimulationShutdownHandle shutdownHandle = FXTestSupport.supplyAndWaitNonNull(mainView::shutdownSimulation);
        try {
            if (!shutdownHandle.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                AppLogger.warn("HeadlessSimulationTestSupport: Simulation did not terminate in time: "
                        + simulationType);
                shutdownHandle.shutdownNow();
            }
        } catch (InterruptedException _) {
            shutdownHandle.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    void configure(long seed, Consumer<AbstractConfigViewModel<?>> settings) {
        FXTestSupport.runAndWait(() -> {
            AbstractConfigViewModel<?> configViewModel = viewModel.getConfigViewModel();
            configViewModel.seedProperty().stringProperty().set(Long.toString(seed));
            settings.accept(configViewModel);
            checkGridInputs(configViewModel);
            SimulationConfig config = configViewModel.createConfig();
            if (!config.isValid()) {
                throw new RejectedRunException("config must be valid, but was: " + config + ", validationMessage="
                        + configViewModel.configValidationMessageProperty().get());
            }
            mainView.buildMainRegion();
            SimulationConfig builtConfig = configViewModel.createConfig();
            if (!config.equals(builtConfig)) {
                throw new RejectedRunException("config must not be adjusted by the controls, but was: config="
                        + config + ", builtConfig=" + builtConfig);
            }
        });
    }

    void startPaused(SimulationTerminationCheckMode terminationCheckMode) {
        requestActionAndAwaitPause(controlViewModel -> {
            controlViewModel.simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
            controlViewModel.terminationCheckModeProperty().setValue(terminationCheckMode);
            controlViewModel.startModeProperty().setValue(SimulationStartMode.START_PAUSED);
        });
    }

    void executeBatch(int batchStepCount) {
        requestActionAndAwaitPause(controlViewModel ->
                controlViewModel.stepCountProperty().setValue(batchStepCount));
    }

    int maxBatchStepCount() {
        return viewModel.getControlViewModel().stepCountProperty().max();
    }

    int stepCount() {
        return FXTestSupport.supplyAndWaitNonNull(viewModel::getStepCount);
    }

    boolean isSimulationFinished() {
        return FXTestSupport.supplyAndWaitNonNull(viewModel::isSimulationFinished);
    }

    SimulationConfig currentConfig() {
        return FXTestSupport.supplyAndWaitNonNull(viewModel::getCurrentConfig);
    }

    List<StatisticsSample> statisticsHistory() {
        return FXTestSupport.supplyAndWaitNonNull(
                () -> mainView.observationView.viewModel.statisticsHistoryProperty().get());
    }

    StatisticsExtrema statisticsExtrema() {
        return FXTestSupport.supplyAndWaitNonNull(mainView.observationView.viewModel::getStatisticsExtrema);
    }

    void checkCanvasSize() {
        FXTestSupport.runAndWait(() -> {
            CanvasPainters painters = Objects.requireNonNull(mainView.painters());
            Dimension2D gridDimension = painters.base().gridDimension2D();
            Canvas canvas = mainView.overlayCanvas();
            if ((canvas.getWidth() < gridDimension.getWidth()) || (canvas.getHeight() < gridDimension.getHeight())) {
                throw new RejectedRunException("grid must fit into the canvas size limit, but was: grid="
                        + Math.ceil(gridDimension.getWidth()) + " x " + Math.ceil(gridDimension.getHeight())
                        + " px, canvas=" + canvas.getWidth() + " x " + canvas.getHeight() + " px");
            }
        });
    }

    BufferedImage createSnapshot(int expectedStepCount) {
        return FXTestSupport.supplyAndWaitNonNull(() -> {
            if (mainView.lastDrawnStepCount() != expectedStepCount) {
                throw new IllegalStateException("lastDrawnStepCount must be " + expectedStepCount + ", but was: "
                        + mainView.lastDrawnStepCount());
            }
            BufferedImage snapshot = ImageExport.toBufferedImage(mainView.createCanvasSnapshot());
            if (ImageExport.hasTransparentPixels(snapshot)) {
                throw new IllegalStateException("Unable to render snapshot: transparent pixels found");
            }
            return snapshot;
        });
    }

    private void requestActionAndAwaitPause(Consumer<ControlViewModel> controlSettings) {
        CountDownLatch executionEnded = new CountDownLatch(1);
        Subscription subscription = FXTestSupport.supplyAndWaitNonNull(() -> {
            Subscription stateSubscription = viewModel.simulationStateProperty().subscribe((_, newState) -> {
                if (isExecutionEnded(newState)) {
                    Platform.runLater(executionEnded::countDown);
                }
            });
            ControlViewModel controlViewModel = viewModel.getControlViewModel();
            controlSettings.accept(controlViewModel);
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

    static final class RejectedRunException extends RuntimeException {

        RejectedRunException(String message) {
            super(message);
        }

    }

}
