package de.mkalb.etpetssim.simulations.core.viewmodel;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.DefaultSimulationExecutor;
import de.mkalb.etpetssim.engine.executor.SimulationExecutor;
import de.mkalb.etpetssim.engine.executor.StepTimingStatistics;
import de.mkalb.etpetssim.engine.executor.SynchronousStepRunner;
import de.mkalb.etpetssim.engine.executor.TimedSimulationExecutor;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.conway.model.ConwaySimulationManager;
import de.mkalb.etpetssim.simulations.conway.model.ConwayStatistics;
import de.mkalb.etpetssim.simulations.conway.model.ConwayStepLogic;
import de.mkalb.etpetssim.simulations.conway.model.ConwayTerminationCondition;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayUserActionContext;
import de.mkalb.etpetssim.simulations.conway.viewmodel.ConwayConfigViewModel;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.model.AbstractSimulationManager;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.core.model.SimulationInitializationCancellation;
import de.mkalb.etpetssim.simulations.core.model.SimulationUserAction;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtrema;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class MainViewModelTest {

    private static final GridCoordinate SELECTED_COORDINATE = new GridCoordinate(1, 2);
    private static final GridCoordinate COORDINATE_OUTSIDE_GRID = new GridCoordinate(100_000, 100_000);
    private static final String TOOL_ID_CELL = "test.cell";
    private static final String TOOL_ID_GLOBAL = "test.global";

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static Fixture createFixture() {
        return createFixture(ConwaySimulationManager::new, Executors.newSingleThreadExecutor());
    }

    private static Fixture createFixture(
            BiFunction<ConwayConfig, SimulationInitializationCancellation,
                    AbstractSimulationManager<ConwayEntity, WritableGridModel<ConwayEntity>, ConwayConfig,
                            ConwayStatistics>> simulationManagerFactory,
            ExecutorService lifecycleExecutor) {
        ObjectProperty<SimulationState> simulationState =
                new SimpleObjectProperty<>(SimulationState.READY);
        var configViewModel = new ConwayConfigViewModel(simulationState);
        var controlViewModel = new ControlViewModel(simulationState);
        controlViewModel.startModeProperty().setValue(SimulationStartMode.START_PAUSED);
        var observationViewModel = new ObservationViewModel<ConwayEntity, GridCell<ConwayEntity>, ConwayStatistics>();
        var userAction = new RecordingUserAction();
        List<Boolean> agentRowReadsOnFxThread = Collections.synchronizedList(new ArrayList<>());
        return new Fixture(
                new MainViewModel<>(
                        simulationState,
                        configViewModel,
                        controlViewModel,
                        observationViewModel,
                        simulationManagerFactory,
                        ReadableGridModel::getGridCell,
                        userAction,
                        (model, stepCount) -> {
                            agentRowReadsOnFxThread.add(Platform.isFxApplicationThread());
                            return createAgentRows(model, stepCount);
                        },
                        lifecycleExecutor),
                simulationState, configViewModel, controlViewModel, observationViewModel, userAction,
                agentRowReadsOnFxThread);
    }

    private static List<AgentOverviewRow> createAgentRows(WritableGridModel<ConwayEntity> model, int stepCount) {
        return List.of(new AgentOverviewRow(1L, SELECTED_COORDINATE, "test.status",
                List.of(stepCount, Math.toIntExact(model.countEntities(ConwayEntity.ALIVE::equals)))));
    }

    private static List<Integer> agentRowSteps(Fixture fixture) {
        return fixture.observationViewModel().agentRowsProperty().get().stream()
                .map(row -> row.values().getFirst())
                .toList();
    }

    private static Fixture createFixtureCapturingManager(
            AtomicReference<ConwaySimulationManager> manager) {
        return FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            var createdManager = new ConwaySimulationManager(config, cancellation);
            manager.set(createdManager);
            return createdManager;
        }, Executors.newSingleThreadExecutor()));
    }

    private static Fixture createPausedFixture() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        startAndAwaitInitialization(fixture);
        return fixture;
    }

    private static SimulationUserActionDescriptor<ConwayUserActionContext> createDescriptor(
            String toolId, SimulationUserActionScope scope) {
        return new SimulationUserActionDescriptor<>(toolId, ConwayUserActionContext.FixedAction.CLEAR_GRID, scope,
                "test.toolbar.tool", "test.toolbar.tool.tooltip");
    }

    private static List<SimulationUserActionDescriptor<ConwayUserActionContext>> createDescriptors() {
        return List.of(
                createDescriptor(TOOL_ID_GLOBAL, SimulationUserActionScope.GLOBAL),
                createDescriptor(TOOL_ID_CELL, SimulationUserActionScope.SELECTED_CELL));
    }

    private static Fixture createFixtureWithFailingStep(Runnable stepFailure) {
        return FXTestSupport.supplyAndWaitNonNull(() -> createFixture(
                (config, _) -> new StubSimulationManager(config, stepFailure, Integer.MAX_VALUE),
                Executors.newSingleThreadExecutor()));
    }

    private static Fixture createFixtureWithStepLimit(int stepLimit) {
        return FXTestSupport.supplyAndWaitNonNull(() -> createFixture(
                (config, _) -> new StubSimulationManager(config, () -> {}, stepLimit),
                Executors.newSingleThreadExecutor()));
    }

    private static void configureRun(Fixture fixture, SimulationExecutionMode executionMode,
                                     SimulationTerminationCheckMode terminationCheckMode, double alivePercent) {
        FXTestSupport.runAndWait(() -> {
            fixture.configViewModel().seedProperty().stringProperty().set("1");
            fixture.configViewModel().alivePercentProperty().setValue(alivePercent);
            fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(executionMode);
            fixture.controlViewModel().stepDurationProperty().setValue(50);
            fixture.controlViewModel().stepCountProperty().setValue(4);
            fixture.controlViewModel().terminationCheckModeProperty().setValue(terminationCheckMode);
        });
    }

    private static void requestActionAndAwaitState(Fixture fixture, SimulationState state)
            throws InterruptedException {
        AtomicReference<CountDownLatch> stateReached = new AtomicReference<>();
        FXTestSupport.runAndWait(() -> {
            stateReached.set(createStateLatch(fixture, state));
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(stateReached.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
    }

    private static SimulationNotificationType currentNotificationType(Fixture fixture) {
        return FXTestSupport.supplyAndWaitNonNull(fixture.mainViewModel().notificationTypeProperty()::get);
    }

    private static void spinFor(long millis) {
        long startNanos = System.nanoTime();
        while ((System.nanoTime() - startNanos) < TimeUnit.MILLISECONDS.toNanos(millis)) {
            Thread.onSpinWait();
        }
    }

    private static void startAndAwaitError(Fixture fixture, List<SimulationState> states) throws InterruptedException {
        AtomicReference<CountDownLatch> errorReached = new AtomicReference<>();
        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            errorReached.set(createStateLatch(fixture, SimulationState.ERROR));
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(errorReached.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.ERROR, fixture.mainViewModel().getSimulationState()),
                () -> assertEquals(SimulationNotificationType.EXCEPTION,
                        fixture.mainViewModel().notificationTypeProperty().get())
        ));
    }

    private static void configureBatch(Fixture fixture) {
        fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
        fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
        fixture.controlViewModel().stepCountProperty().setValue(10);
        fixture.controlViewModel().terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.UNCHECKED);
    }

    private static void startAndAwaitInitialization(Fixture fixture) throws InterruptedException {
        CountDownLatch initializationCompleted = new CountDownLatch(1);
        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationInitializedListener(initializationCompleted::countDown);
            fixture.controlViewModel().requestActionButton();
            assertEquals(SimulationState.INITIALIZING, fixture.mainViewModel().getSimulationState());
        });
        assertTrue(initializationCompleted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
    }

    private static void recordStates(Fixture fixture, List<SimulationState> states) {
        fixture.mainViewModel().simulationStateProperty().addListener((_, _, newState) -> states.add(newState));
    }

    private static CountDownLatch createStateLatch(Fixture fixture, SimulationState awaitedState) {
        CountDownLatch awaitedStateReached = new CountDownLatch(1);
        fixture.mainViewModel().simulationStateProperty().addListener((_, _, newState) -> {
            if (newState == awaitedState) {
                awaitedStateReached.countDown();
            }
        });
        return awaitedStateReached;
    }

    private static void startBatchAndRunOnFirstBatchStep(Fixture fixture, Runnable action) {
        AtomicBoolean actionRun = new AtomicBoolean();
        fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
        fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
        fixture.controlViewModel().stepCountProperty().setValue(10_000);
        fixture.controlViewModel().terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.UNCHECKED);
        fixture.mainViewModel().setSimulationStepListener(event -> {
            if (event.batchModeRunning()
                    && (fixture.mainViewModel().getSimulationState() == SimulationState.RUNNING_BATCH)
                    && !actionRun.getAndSet(true)) {
                action.run();
            }
        });
        fixture.controlViewModel().requestActionButton();
    }

    private static List<SimulationState> statesFrom(List<SimulationState> states, SimulationState firstState) {
        return List.copyOf(states.subList(states.indexOf(firstState), states.size()));
    }

    private static void awaitRelease(CountDownLatch release) {
        try {
            release.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Unable to await the release: interrupted", e);
        }
    }

    @Test
    void testSetSimulationResetListenerRunsOnStartAndShutdown() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        AtomicInteger resetCallCount = new AtomicInteger();

        FXTestSupport
                .runAndWait(() -> fixture.mainViewModel().setSimulationResetListener(resetCallCount::incrementAndGet));
        startAndAwaitInitialization(fixture);
        FXTestSupport.runAndWait(() -> {
            assertEquals(1, resetCallCount.get());
            fixture.mainViewModel().shutdownSimulation();
            assertEquals(2, resetCallCount.get());
        });
    }

    @Test
    void testSetNotificationType() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setNotificationType(SimulationNotificationType.TIMEOUT);

            assertEquals(SimulationNotificationType.TIMEOUT, fixture.mainViewModel().notificationTypeProperty().get());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testGetStructure() throws InterruptedException {
        AtomicReference<ConwaySimulationManager> manager = new AtomicReference<>();
        Fixture fixture = createFixtureCapturingManager(manager);
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> {
            assertSame(manager.get().structure(), fixture.mainViewModel().getStructure());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testGetCellEdgeLength() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        FXTestSupport.runAndWait(() -> fixture.configViewModel().cellEdgeLengthProperty().setValue(17.0d));
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> {
            assertEquals(17.0d, fixture.mainViewModel().getCellEdgeLength(), 0.0d);
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @Test
    void testShutdownSimulationSuppressesStaleInitializationCompletion() throws InterruptedException {
        CountDownLatch constructionStarted = new CountDownLatch(1);
        CountDownLatch releaseConstruction = new CountDownLatch(1);
        AtomicBoolean initializationCompleted = new AtomicBoolean();
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, _) -> {
            constructionStarted.countDown();
            boolean interrupted = false;
            while (releaseConstruction.getCount() > 0L) {
                try {
                    releaseConstruction.await();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (interrupted) {
                Thread.interrupted();
            }
            return new ConwaySimulationManager(config);
        }, lifecycleExecutor));

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationInitializedListener(() -> initializationCompleted.set(true));
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(constructionStarted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        SimulationShutdownHandle shutdownHandle = FXTestSupport.supplyAndWaitNonNull(
                fixture.mainViewModel()::shutdownSimulation);
        releaseConstruction.countDown();
        assertTrue(shutdownHandle.awaitTermination(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.SHUTTING_DOWN, fixture.mainViewModel().getSimulationState()),
                () -> assertFalse(fixture.mainViewModel().hasSimulationManager()),
                () -> assertFalse(initializationCompleted.get())
        ));
    }

    @Test
    void testShutdownSimulationReturnsSameShutdownHandle() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        SimulationShutdownHandle firstShutdownHandle = FXTestSupport.supplyAndWaitNonNull(
                fixture.mainViewModel()::shutdownSimulation);
        SimulationShutdownHandle secondShutdownHandle = FXTestSupport.supplyAndWaitNonNull(
                fixture.mainViewModel()::shutdownSimulation);

        assertAll(
                () -> assertSame(firstShutdownHandle, secondShutdownHandle),
                () -> assertTrue(firstShutdownHandle.awaitTermination(FXTestSupport.DEFAULT_TIMEOUT_SECONDS,
                        TimeUnit.SECONDS))
        );
    }

    @Test
    void testShutdownSimulationRemainsIdempotentWhenResetListenerFails() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> fixture.mainViewModel().setSimulationResetListener(
                () -> {
                    throw new IllegalStateException("Test reset listener failure");
                }));
        SimulationShutdownHandle firstShutdownHandle = FXTestSupport.supplyAndWaitNonNull(
                fixture.mainViewModel()::shutdownSimulation);
        SimulationShutdownHandle secondShutdownHandle = FXTestSupport.supplyAndWaitNonNull(
                fixture.mainViewModel()::shutdownSimulation);

        assertAll(
                () -> assertSame(firstShutdownHandle, secondShutdownHandle),
                () -> assertTrue(firstShutdownHandle.awaitTermination(FXTestSupport.DEFAULT_TIMEOUT_SECONDS,
                        TimeUnit.SECONDS))
        );
    }

    @Test
    void testShutdownSimulationDoesNotWaitForInitializationWorker() throws InterruptedException {
        CountDownLatch constructionStarted = new CountDownLatch(1);
        CountDownLatch releaseConstruction = new CountDownLatch(1);
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            constructionStarted.countDown();
            boolean interrupted = false;
            while (releaseConstruction.getCount() > 0L) {
                try {
                    releaseConstruction.await();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
            return new ConwaySimulationManager(config, cancellation);
        }, lifecycleExecutor));

        FXTestSupport.runAndWait(fixture.controlViewModel()::requestActionButton);
        assertTrue(constructionStarted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().shutdownSimulation();
            fixture.mainViewModel().shutdownSimulation();
            assertEquals(SimulationState.SHUTTING_DOWN, fixture.mainViewModel().getSimulationState());
        });

        assertTrue(lifecycleExecutor.isShutdown());
        assertFalse(lifecycleExecutor.isTerminated());
        releaseConstruction.countDown();
        assertTrue(lifecycleExecutor.awaitTermination(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
    }

    @Test
    void testShutdownSimulationClearsHistoryAndExtrema() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().shutdownSimulation();

            assertAll(
                    () -> assertEquals(SimulationState.SHUTTING_DOWN, fixture.mainViewModel().getSimulationState()),
                    () -> assertEquals(List.of(), fixture.observationViewModel().statisticsHistoryProperty().get()),
                    () -> assertEquals(StatisticsExtrema.empty(), fixture.observationViewModel().getStatisticsExtrema())
            );
        });
    }

    @Test
    void testShutdownSimulationKeepsShuttingDownWhenRunningBatchCompletes() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        List<SimulationState> states = new ArrayList<>();
        AtomicReference<SimulationShutdownHandle> shutdownHandle = new AtomicReference<>();
        CountDownLatch shutdownRequested = new CountDownLatch(1);

        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            startBatchAndRunOnFirstBatchStep(fixture, () -> {
                shutdownHandle.set(fixture.mainViewModel().shutdownSimulation());
                shutdownRequested.countDown();
            });
        });

        assertTrue(shutdownRequested.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(shutdownHandle.get().awaitTermination(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertEquals(
                List.of(SimulationState.RUNNING_BATCH, SimulationState.SHUTTING_DOWN),
                statesFrom(states, SimulationState.RUNNING_BATCH)));
    }

    @Test
    void testShutdownSimulationReleasesViewCallbacks() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationInitializedListener(() -> {});
            fixture.mainViewModel().setSimulationStepListener(_ -> {});
            fixture.mainViewModel().setSimulationResetListener(() -> {});
            assertTrue(fixture.mainViewModel().hasViewListeners());

            fixture.mainViewModel().shutdownSimulation();

            assertFalse(fixture.mainViewModel().hasViewListeners());
        });
    }

    @Test
    void testGetCurrentConfig() throws InterruptedException {
        AtomicReference<ConwaySimulationManager> manager = new AtomicReference<>();
        Fixture fixture = createFixtureCapturingManager(manager);
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> {
            assertSame(manager.get().config(), fixture.mainViewModel().getCurrentConfig());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHasSimulationManager() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        boolean managerBeforeStart = FXTestSupport.supplyAndWaitNonNull(fixture.mainViewModel()::hasSimulationManager);
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertFalse(managerBeforeStart),
                    () -> assertTrue(fixture.mainViewModel().hasSimulationManager())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testGetCurrentGridModel() throws InterruptedException {
        AtomicReference<ConwaySimulationManager> manager = new AtomicReference<>();
        Fixture fixture = createFixtureCapturingManager(manager);
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> {
            assertSame(manager.get().currentGridModel(), fixture.mainViewModel().getCurrentGridModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testGetStepCount() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            assertEquals(0, fixture.mainViewModel().getStepCount());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @CsvSource({"0.0, true", "0.3, false"})
    void testIsSimulationFinished(double alivePercent, boolean expected) throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        configureRun(fixture, SimulationExecutionMode.BATCH_SINGLE, SimulationTerminationCheckMode.UNCHECKED,
                alivePercent);

        requestActionAndAwaitState(fixture, SimulationState.PAUSED);

        FXTestSupport.runAndWait(() -> {
            assertEquals(expected, fixture.mainViewModel().isSimulationFinished());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testUpdateClickedCoordinate() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().updateClickedCoordinate(SELECTED_COORDINATE);

            var expectedEntity = fixture.mainViewModel().getCurrentGridModel().getEntity(SELECTED_COORDINATE);
            var selectedCell = fixture.mainViewModel().selectedGridCellProperty().get();
            assertAll(
                    () -> assertEquals(new GridCell<>(SELECTED_COORDINATE, expectedEntity), selectedCell),
                    () -> assertEquals(selectedCell, fixture.observationViewModel().selectedGridCellProperty().get()),
                    () -> assertEquals(1L, fixture.observationViewModel().getSelectedAgentId())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testUpdateClickedCoordinateIgnoresClickWithoutSimulationManager() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().updateClickedCoordinate(SELECTED_COORDINATE);

            assertNull(fixture.mainViewModel().selectedGridCellProperty().get());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testUpdateClickedCoordinateSelectsCellClickedDuringRun() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            var mainViewModel = fixture.mainViewModel();
            fixture.controlViewModel().requestActionButton();
            mainViewModel.updateClickedCoordinate(SELECTED_COORDINATE);
            boolean selectedDuringRun = mainViewModel.selectedGridCellProperty().get() != null;
            mainViewModel.updateClickedCoordinate(SELECTED_COORDINATE);
            fixture.controlViewModel().requestActionButton();
            mainViewModel.updateClickedCoordinate(SELECTED_COORDINATE);
            var selectedCell = mainViewModel.selectedGridCellProperty().get();
            assertNotNull(selectedCell);
            GridCoordinate selectedCoordinate = selectedCell.coordinate();

            assertAll(
                    () -> assertFalse(selectedDuringRun),
                    () -> assertEquals(SELECTED_COORDINATE, selectedCoordinate)
            );
            mainViewModel.shutdownSimulation();
        });
    }

    @Test
    void testUpdateClickedCoordinateClearsSelectionWhenCellLookupFails() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().updateClickedCoordinate(SELECTED_COORDINATE);

            fixture.mainViewModel().updateClickedCoordinate(COORDINATE_OUTSIDE_GRID);

            assertAll(
                    () -> assertNull(fixture.mainViewModel().selectedGridCellProperty().get()),
                    () -> assertNull(fixture.observationViewModel().getSelectedAgentId())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(SimulationState.class)
    void testFindSelectableGridCell(SimulationState state) throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            var mainViewModel = fixture.mainViewModel();
            var expectedCell = mainViewModel.getCurrentGridModel().getGridCell(SELECTED_COORDINATE);
            fixture.simulationState().set(state);

            var foundCell = mainViewModel.findSelectableGridCell(SELECTED_COORDINATE);

            boolean selectable = EnumSet.of(SimulationState.PAUSED, SimulationState.CANCELED,
                    SimulationState.FINISHED).contains(state);
            assertAll(
                    () -> assertEquals(selectable ? Optional.of(expectedCell) : Optional.empty(), foundCell),
                    () -> assertNull(mainViewModel.selectedGridCellProperty().get()),
                    () -> assertNull(fixture.observationViewModel().getSelectedAgentId())
            );
            mainViewModel.shutdownSimulation();
        });
    }

    @Test
    void testFindSelectableGridCellKeepsSelection() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            var mainViewModel = fixture.mainViewModel();
            mainViewModel.updateClickedCoordinate(SELECTED_COORDINATE);
            var selectedCell = mainViewModel.selectedGridCellProperty().get();

            mainViewModel.findSelectableGridCell(new GridCoordinate(3, 4));

            assertSame(selectedCell, mainViewModel.selectedGridCellProperty().get());
            mainViewModel.shutdownSimulation();
        });
    }

    @Test
    void testFindSelectableGridCellReturnsEmptyWithoutSimulationManager() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> {
            fixture.simulationState().set(SimulationState.PAUSED);

            assertEquals(Optional.empty(), fixture.mainViewModel().findSelectableGridCell(SELECTED_COORDINATE));
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplyUserAction() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().getCurrentGridModel().setEntity(SELECTED_COORDINATE, ConwayEntity.DEAD);
            fixture.mainViewModel().updateClickedCoordinate(SELECTED_COORDINATE);

            boolean applied = fixture.mainViewModel().applyUserAction(ConwayUserActionContext.FixedAction.CLEAR_GRID);

            assertAll(
                    () -> assertTrue(applied),
                    () -> assertEquals(List.of(ConwayUserActionContext.FixedAction.CLEAR_GRID),
                            fixture.userAction().contexts()),
                    () -> assertEquals(List.of(new GridCell<>(SELECTED_COORDINATE, ConwayEntity.DEAD)),
                            fixture.userAction().selectedCells()),
                    () -> assertEquals(new GridCell<>(SELECTED_COORDINATE, ConwayEntity.ALIVE),
                            fixture.mainViewModel().selectedGridCellProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplyUserActionPassesNoCellWithoutSelection() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            boolean applied = fixture.mainViewModel().applyUserAction(ConwayUserActionContext.FixedAction.CLEAR_GRID);

            assertAll(
                    () -> assertTrue(applied),
                    () -> assertEquals(1, fixture.userAction().contexts().size()),
                    () -> assertEquals(List.of(), fixture.userAction().selectedCells()),
                    () -> assertNull(fixture.mainViewModel().selectedGridCellProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplyUserActionReturnsFalseWithoutSimulationManager() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> {
            boolean applied = fixture.mainViewModel().applyUserAction(ConwayUserActionContext.FixedAction.CLEAR_GRID);

            assertAll(
                    () -> assertFalse(applied),
                    () -> assertEquals(0, fixture.userAction().contexts().size())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplyUserActionReturnsFalseWhenNotPaused() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().requestCancelButton();

            boolean applied = fixture.mainViewModel().applyUserAction(ConwayUserActionContext.FixedAction.CLEAR_GRID);

            assertAll(
                    () -> assertEquals(SimulationState.CANCELED, fixture.mainViewModel().getSimulationState()),
                    () -> assertFalse(applied),
                    () -> assertEquals(0, fixture.userAction().contexts().size())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplyUserActionWithDescriptor() throws InterruptedException {
        Fixture fixture = createPausedFixture();
        var descriptor = createDescriptor(TOOL_ID_GLOBAL, SimulationUserActionScope.GLOBAL);

        FXTestSupport.runAndWait(() -> {
            boolean applied = fixture.mainViewModel().applyUserAction(descriptor);

            assertAll(
                    () -> assertTrue(applied),
                    () -> assertEquals(List.of(ConwayUserActionContext.FixedAction.CLEAR_GRID),
                            fixture.userAction().contexts())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplyUserActionWithDescriptorReturnsFalseForEmptyContext() throws InterruptedException {
        Fixture fixture = createPausedFixture();
        var descriptor = new SimulationUserActionDescriptor<ConwayUserActionContext>(TOOL_ID_GLOBAL,
                SimulationUserActionScope.GLOBAL, "test.toolbar.tool", "test.toolbar.tool.tooltip", Optional::empty);

        FXTestSupport.runAndWait(() -> {
            boolean applied = fixture.mainViewModel().applyUserAction(descriptor);

            assertAll(
                    () -> assertFalse(applied),
                    () -> assertEquals(0, fixture.userAction().contexts().size())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplySelectedCellUserAction() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().editModeActiveProperty().set(true);
            fixture.mainViewModel().selectedUserActionToolIdProperty().set(TOOL_ID_CELL);
            fixture.mainViewModel().updateClickedCoordinate(SELECTED_COORDINATE);

            boolean applied = fixture.mainViewModel().applySelectedCellUserAction(createDescriptors());

            assertAll(
                    () -> assertTrue(applied),
                    () -> assertEquals(1, fixture.userAction().contexts().size()),
                    () -> assertEquals(SELECTED_COORDINATE,
                            fixture.userAction().selectedCells().getFirst().coordinate())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testApplySelectedCellUserActionReturnsFalseWithoutPrecondition() throws InterruptedException {
        Fixture fixture = createPausedFixture();
        var descriptors = createDescriptors();

        FXTestSupport.runAndWait(() -> {
            var mainViewModel = fixture.mainViewModel();
            mainViewModel.selectedUserActionToolIdProperty().set(TOOL_ID_CELL);
            mainViewModel.updateClickedCoordinate(SELECTED_COORDINATE);
            boolean appliedWithoutEditMode = mainViewModel.applySelectedCellUserAction(descriptors);

            mainViewModel.editModeActiveProperty().set(true);
            mainViewModel.selectedUserActionToolIdProperty().set(TOOL_ID_GLOBAL);
            boolean appliedWithGlobalTool = mainViewModel.applySelectedCellUserAction(descriptors);

            mainViewModel.selectedUserActionToolIdProperty().set(TOOL_ID_CELL);
            mainViewModel.selectedGridCellProperty().set(null);
            boolean appliedWithoutSelectedCell = mainViewModel.applySelectedCellUserAction(descriptors);

            assertAll(
                    () -> assertFalse(appliedWithoutEditMode),
                    () -> assertFalse(appliedWithGlobalTool),
                    () -> assertFalse(appliedWithoutSelectedCell),
                    () -> assertEquals(0, fixture.userAction().contexts().size())
            );
            mainViewModel.shutdownSimulation();
        });
    }

    @Test
    void testHandleButtonRequestResetsActionRequestWhenHandlingFails() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationResetListener(() -> {
                throw new IllegalStateException("Test reset listener failure");
            });
            fixture.controlViewModel().requestActionButton();
            boolean requestedAfterFailure = fixture.controlViewModel().actionButtonRequestedProperty().get();
            SimulationState stateAfterFailure = fixture.mainViewModel().getSimulationState();

            fixture.mainViewModel().setSimulationResetListener(() -> {});
            fixture.controlViewModel().requestActionButton();

            assertAll(
                    () -> assertFalse(requestedAfterFailure),
                    () -> assertEquals(SimulationState.READY, stateAfterFailure),
                    () -> assertEquals(SimulationState.INITIALIZING, fixture.mainViewModel().getSimulationState())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleButtonRequestResetsCancelRequestWhenHandlingFails() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().stepDurationProperty().setValue(2_000);
            fixture.controlViewModel().requestActionButton();
            fixture.mainViewModel().setSimulationStepListener(_ -> {
                throw new IllegalStateException("Test step listener failure");
            });

            fixture.controlViewModel().requestCancelButton();

            assertAll(
                    () -> assertFalse(fixture.controlViewModel().cancelButtonRequestedProperty().get()),
                    () -> assertEquals(SimulationState.CANCELED, fixture.mainViewModel().getSimulationState()),
                    () -> assertFalse(fixture.mainViewModel().isTimerRunning())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleCancelButtonCancelsInitialization() throws InterruptedException {
        CountDownLatch constructionStarted = new CountDownLatch(1);
        CountDownLatch constructionEnded = new CountDownLatch(1);
        AtomicBoolean managerCreated = new AtomicBoolean();
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            try {
                constructionStarted.countDown();
                try {
                    new CountDownLatch(1).await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                ConwaySimulationManager manager = new ConwaySimulationManager(config, cancellation);
                managerCreated.set(true);
                return manager;
            } finally {
                constructionEnded.countDown();
            }
        }, lifecycleExecutor));
        List<SimulationState> states = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(constructionStarted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(fixture.controlViewModel()::requestCancelButton);
        assertTrue(constructionEnded.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(List.of(SimulationState.INITIALIZING, SimulationState.CANCELED),
                        statesFrom(states, SimulationState.INITIALIZING)),
                () -> assertFalse(managerCreated.get()),
                () -> assertFalse(fixture.mainViewModel().hasSimulationManager())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
        assertTrue(lifecycleExecutor.awaitTermination(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
    }

    @Test
    void testHandleCancelButtonCancelsRunningBatch() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        List<SimulationState> states = new ArrayList<>();
        AtomicReference<CountDownLatch> canceled = new AtomicReference<>();
        AtomicReference<SimulationState> stateAfterRequest = new AtomicReference<>();

        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            canceled.set(createStateLatch(fixture, SimulationState.CANCELED));
            startBatchAndRunOnFirstBatchStep(fixture, () -> {
                fixture.controlViewModel().requestCancelButton();
                stateAfterRequest.set(fixture.mainViewModel().getSimulationState());
            });
        });

        assertTrue(canceled.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.CANCELLING_BATCH, stateAfterRequest.get()),
                () -> assertEquals(
                        List.of(SimulationState.RUNNING_BATCH, SimulationState.CANCELLING_BATCH,
                                SimulationState.CANCELED),
                        statesFrom(states, SimulationState.RUNNING_BATCH)),
                () -> assertEquals(SimulationNotificationType.NONE,
                        fixture.mainViewModel().notificationTypeProperty().get())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleCancelButtonCancelsRunningTimerWithFinalStep() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        List<SimulationState> states = new ArrayList<>();
        List<SimulationStepEvent> events = new ArrayList<>();
        CountDownLatch firstStep = new CountDownLatch(1);

        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().stepDurationProperty().setValue(50);
            fixture.mainViewModel().setSimulationStepListener(event -> {
                events.add(event);
                firstStep.countDown();
            });
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(firstStep.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().requestCancelButton();
            assertAll(
                    () -> assertEquals(
                            List.of(SimulationState.RUNNING_TIMED, SimulationState.CANCELED),
                            statesFrom(states, SimulationState.RUNNING_TIMED)),
                    () -> assertTrue(events.getLast().finalStep()),
                    () -> assertFalse(events.getLast().batchModeRunning()),
                    () -> assertEquals(SimulationNotificationType.NONE,
                            fixture.mainViewModel().notificationTypeProperty().get())
            );
        });
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleCancelButtonClearsEndNotification() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        configureRun(fixture, SimulationExecutionMode.BATCH_SINGLE, SimulationTerminationCheckMode.CHECKED, 0.0d);
        requestActionAndAwaitState(fixture, SimulationState.PAUSED);
        SimulationNotificationType notificationAtEnd = currentNotificationType(fixture);

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().requestCancelButton();

            assertAll(
                    () -> assertEquals(SimulationNotificationType.SIMULATION_ENDED, notificationAtEnd),
                    () -> assertEquals(SimulationNotificationType.NONE,
                            fixture.mainViewModel().notificationTypeProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleStartActionForwardsInitialHistoryAndExtrema() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        startAndAwaitInitialization(fixture);

        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.PAUSED, fixture.mainViewModel().getSimulationState()),
                () -> assertEquals(1, fixture.observationViewModel().statisticsHistoryProperty().get().size()),
                () -> assertEquals(0L, fixture.observationViewModel().statisticsHistoryProperty().get().getFirst()
                        .stepCount()),
                () -> assertFalse(fixture.observationViewModel().getStatisticsExtrema().minimumValues().isEmpty()),
                () -> assertFalse(fixture.observationViewModel().getStatisticsExtrema().maximumValues().isEmpty())
        ));

        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionInitializesOffJavaFxThread() throws InterruptedException {
        CountDownLatch constructionStarted = new CountDownLatch(1);
        CountDownLatch releaseConstruction = new CountDownLatch(1);
        AtomicBoolean constructedOnFxThread = new AtomicBoolean();
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            constructedOnFxThread.set(Platform.isFxApplicationThread());
            constructionStarted.countDown();
            awaitRelease(releaseConstruction);
            return new ConwaySimulationManager(config, cancellation);
        }, lifecycleExecutor));
        CountDownLatch initializationCompleted = new CountDownLatch(1);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationInitializedListener(initializationCompleted::countDown);
            fixture.controlViewModel().requestActionButton();
            assertAll(
                    () -> assertEquals(SimulationState.INITIALIZING, fixture.mainViewModel().getSimulationState()),
                    () -> assertFalse(fixture.mainViewModel().hasSimulationManager())
            );
        });

        assertTrue(constructionStarted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertFalse(constructedOnFxThread.get());
        releaseConstruction.countDown();
        assertTrue(initializationCompleted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertEquals(SimulationState.PAUSED,
                fixture.mainViewModel().getSimulationState()));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionRetainsCapturedTimedSettings() throws InterruptedException {
        CountDownLatch constructionStarted = new CountDownLatch(1);
        CountDownLatch releaseConstruction = new CountDownLatch(1);
        CountDownLatch initializationCompleted = new CountDownLatch(1);
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            constructionStarted.countDown();
            awaitRelease(releaseConstruction);
            return new ConwaySimulationManager(config, cancellation);
        }, lifecycleExecutor));

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().stepDurationProperty().setValue(2_000);
            fixture.mainViewModel().setSimulationInitializedListener(initializationCompleted::countDown);
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(constructionStarted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().simulationExecutionModeProperty()
                    .setValue(SimulationExecutionMode.BATCH_CONTINUOUS);
            fixture.controlViewModel().stepDurationProperty().setValue(50);
        });
        releaseConstruction.countDown();
        assertTrue(initializationCompleted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.RUNNING_TIMED, fixture.mainViewModel().getSimulationState()),
                () -> assertEquals(600L, fixture.mainViewModel().getThrottleDrawMillis())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionRetainsCapturedBatchSettings() throws InterruptedException {
        CountDownLatch constructionStarted = new CountDownLatch(1);
        CountDownLatch releaseConstruction = new CountDownLatch(1);
        CountDownLatch batchCompleted = new CountDownLatch(1);
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            constructionStarted.countDown();
            awaitRelease(releaseConstruction);
            return new ConwaySimulationManager(config, cancellation);
        }, lifecycleExecutor));

        FXTestSupport.runAndWait(() -> {
            fixture.configViewModel().alivePercentProperty().setValue(0.0d);
            fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
            fixture.controlViewModel().stepCountProperty().setValue(4);
            fixture.controlViewModel().terminationCheckModeProperty()
                    .setValue(SimulationTerminationCheckMode.UNCHECKED);
            fixture.mainViewModel().simulationStateProperty().addListener((_, _, newState) -> {
                if (newState == SimulationState.PAUSED) {
                    batchCompleted.countDown();
                }
            });
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(constructionStarted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().simulationExecutionModeProperty()
                    .setValue(SimulationExecutionMode.BATCH_CONTINUOUS);
            fixture.controlViewModel().stepCountProperty().setValue(1);
            fixture.controlViewModel().terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.CHECKED);
        });
        releaseConstruction.countDown();
        assertTrue(batchCompleted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.PAUSED, fixture.mainViewModel().getSimulationState()),
                () -> assertEquals(4, fixture.mainViewModel().getStepCount())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionTransitionsToErrorWhenManagerFails() throws InterruptedException {
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((_, _) -> {
            throw new IllegalStateException("Test initialization failure");
        }, lifecycleExecutor));
        CountDownLatch failureHandled = new CountDownLatch(1);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().simulationStateProperty().addListener((_, _, newState) -> {
                if (newState == SimulationState.ERROR) {
                    failureHandled.countDown();
                }
            });
            fixture.controlViewModel().requestActionButton();
        });

        assertTrue(failureHandled.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.ERROR, fixture.mainViewModel().getSimulationState()),
                () -> assertEquals(SimulationNotificationType.EXCEPTION,
                        fixture.mainViewModel().notificationTypeProperty().get()),
                () -> assertFalse(fixture.mainViewModel().hasSimulationManager())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionTransitionsToErrorWhenManagerThrowsError() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((_, _) -> {
            throw new OutOfMemoryError("Test initialization error");
        }, Executors.newSingleThreadExecutor()));
        List<SimulationState> states = new ArrayList<>();

        startAndAwaitError(fixture, states);
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(List.of(SimulationState.INITIALIZING, SimulationState.ERROR), states),
                () -> assertFalse(fixture.mainViewModel().hasSimulationManager())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionTransitionsToErrorWhenListenerFails() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        CountDownLatch failureHandled = new CountDownLatch(1);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationInitializedListener(() -> {
                throw new IllegalStateException("Test initialized listener failure");
            });
            fixture.mainViewModel().simulationStateProperty().addListener((_, _, newState) -> {
                if (newState == SimulationState.ERROR) {
                    failureHandled.countDown();
                }
            });
            fixture.controlViewModel().requestActionButton();
        });

        assertTrue(failureHandled.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.ERROR, fixture.mainViewModel().getSimulationState()),
                () -> assertEquals(SimulationNotificationType.EXCEPTION,
                        fixture.mainViewModel().notificationTypeProperty().get()),
                () -> assertFalse(fixture.mainViewModel().hasSimulationManager())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleStartActionTransitionsToErrorForInvalidConfig() {
        AtomicInteger factoryCallCount = new AtomicInteger();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createFixture((config, cancellation) -> {
            factoryCallCount.incrementAndGet();
            return new ConwaySimulationManager(config, cancellation);
        }, Executors.newSingleThreadExecutor()));

        FXTestSupport.runAndWait(() -> {
            fixture.configViewModel().gridWidthProperty().setValue(0);

            fixture.controlViewModel().requestActionButton();

            assertAll(
                    () -> assertEquals(SimulationState.ERROR, fixture.mainViewModel().getSimulationState()),
                    () -> assertEquals(SimulationNotificationType.INVALID_CONFIG,
                            fixture.mainViewModel().notificationTypeProperty().get()),
                    () -> assertFalse(fixture.mainViewModel().hasSimulationManager()),
                    () -> assertEquals(0, factoryCallCount.get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(SimulationExecutionMode.class)
    void testHandleStartActionClearsEndNotificationAfterStepLimit(SimulationExecutionMode executionMode)
            throws InterruptedException {
        Fixture fixture = createFixtureWithStepLimit(2);
        configureRun(fixture, executionMode, SimulationTerminationCheckMode.UNCHECKED, 0.0d);
        requestActionAndAwaitState(fixture, SimulationState.FINISHED);
        SimulationNotificationType notificationAtEnd = currentNotificationType(fixture);

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().requestActionButton();

            assertAll(
                    () -> assertEquals(SimulationNotificationType.SIMULATION_ENDED, notificationAtEnd),
                    () -> assertEquals(SimulationState.INITIALIZING, fixture.mainViewModel().getSimulationState()),
                    () -> assertEquals(SimulationNotificationType.NONE,
                            fixture.mainViewModel().notificationTypeProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandlePauseActionPausesRunningBatch() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        List<SimulationState> states = new ArrayList<>();
        AtomicReference<CountDownLatch> paused = new AtomicReference<>();
        AtomicReference<SimulationState> stateAfterRequest = new AtomicReference<>();

        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            paused.set(createStateLatch(fixture, SimulationState.PAUSED));
            startBatchAndRunOnFirstBatchStep(fixture, () -> {
                fixture.controlViewModel().requestActionButton();
                stateAfterRequest.set(fixture.mainViewModel().getSimulationState());
            });
        });

        assertTrue(paused.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(SimulationState.PAUSING_BATCH, stateAfterRequest.get()),
                () -> assertEquals(
                        List.of(SimulationState.RUNNING_BATCH, SimulationState.PAUSING_BATCH, SimulationState.PAUSED),
                        statesFrom(states, SimulationState.RUNNING_BATCH)),
                () -> assertEquals(SimulationNotificationType.NONE,
                        fixture.mainViewModel().notificationTypeProperty().get())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testHandleResumeActionStartsTimer() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setNotificationType(SimulationNotificationType.TIMEOUT);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().stepDurationProperty().setValue(2_000);

            fixture.controlViewModel().requestActionButton();

            assertAll(
                    () -> assertEquals(SimulationState.RUNNING_TIMED, fixture.mainViewModel().getSimulationState()),
                    () -> assertTrue(fixture.mainViewModel().isTimerRunning()),
                    () -> assertEquals(600L, fixture.mainViewModel().getThrottleDrawMillis()),
                    () -> assertEquals(SimulationNotificationType.NONE,
                            fixture.mainViewModel().notificationTypeProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleResumeActionExecutesBatch() throws InterruptedException {
        Fixture fixture = createPausedFixture();
        List<SimulationState> states = new ArrayList<>();
        AtomicReference<CountDownLatch> paused = new AtomicReference<>();

        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            fixture.controlViewModel().stepCountProperty().setValue(4);
            recordStates(fixture, states);
            paused.set(createStateLatch(fixture, SimulationState.PAUSED));

            fixture.controlViewModel().requestActionButton();
        });

        assertTrue(paused.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(SimulationState.RUNNING_BATCH, SimulationState.PAUSED), states),
                    () -> assertEquals(4, fixture.mainViewModel().getStepCount())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(SimulationExecutionMode.class)
    void testHandleResumeActionClearsEndNotificationUntilNextEnd(SimulationExecutionMode executionMode)
            throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        List<SimulationNotificationType> notifications = new ArrayList<>();
        configureRun(fixture, executionMode, SimulationTerminationCheckMode.CHECKED, 0.0d);
        FXTestSupport.runAndWait(() -> fixture.mainViewModel().notificationTypeProperty()
                .addListener((_, _, newType) -> notifications.add(newType)));

        requestActionAndAwaitState(fixture, SimulationState.PAUSED);
        requestActionAndAwaitState(fixture, SimulationState.PAUSED);

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(SimulationNotificationType.SIMULATION_ENDED,
                                    SimulationNotificationType.NONE, SimulationNotificationType.SIMULATION_ENDED),
                            notifications),
                    () -> assertEquals(2, fixture.mainViewModel().getStepCount())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testExecuteTimerStepPausesWhenFinishedWithTerminationCheck() throws InterruptedException {
        AtomicReference<ConwaySimulationManager> manager = new AtomicReference<>();
        Fixture fixture = createFixtureCapturingManager(manager);
        List<SimulationState> states = new ArrayList<>();
        List<SimulationStepEvent> events = new ArrayList<>();
        AtomicReference<CountDownLatch> paused = new AtomicReference<>();

        FXTestSupport.runAndWait(() -> {
            fixture.configViewModel().alivePercentProperty().setValue(0.0d);
            fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().stepDurationProperty().setValue(50);
            fixture.controlViewModel().terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.CHECKED);
            fixture.mainViewModel().setSimulationStepListener(events::add);
            recordStates(fixture, states);
            paused.set(createStateLatch(fixture, SimulationState.PAUSED));

            fixture.controlViewModel().requestActionButton();
        });

        assertTrue(paused.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            StepTimingStatistics timing = manager.get().stepTimingStatistics();
            assertAll(
                    () -> assertEquals(List.of(SimulationState.RUNNING_TIMED, SimulationState.PAUSED),
                            statesFrom(states, SimulationState.RUNNING_TIMED)),
                    () -> assertEquals(List.of(new SimulationStepEvent(false, 1, timing, false),
                            new SimulationStepEvent(false, 1, timing, true)), events),
                    () -> assertFalse(fixture.mainViewModel().isTimerRunning()),
                    () -> assertEquals(SimulationNotificationType.SIMULATION_ENDED,
                            fixture.mainViewModel().notificationTypeProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testExecuteTimerStepShowsNoEndWithoutTerminationCheck() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        AtomicReference<CountDownLatch> paused = new AtomicReference<>();
        configureRun(fixture, SimulationExecutionMode.TIMED, SimulationTerminationCheckMode.UNCHECKED, 0.0d);

        FXTestSupport.runAndWait(() -> {
            paused.set(createStateLatch(fixture, SimulationState.PAUSED));
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (!event.finalStep()) {
                    fixture.controlViewModel().requestActionButton();
                }
            });
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(paused.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        assertEquals(SimulationNotificationType.NONE, currentNotificationType(fixture));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testExecuteTimerStepKeepsTimeoutNotification() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        configureRun(fixture, SimulationExecutionMode.TIMED, SimulationTerminationCheckMode.CHECKED, 0.3d);
        FXTestSupport.runAndWait(() -> fixture.mainViewModel().setSimulationStepListener(_ -> spinFor(50L)));

        requestActionAndAwaitState(fixture, SimulationState.PAUSED);

        assertEquals(SimulationNotificationType.TIMEOUT, currentNotificationType(fixture));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testExecuteTimerStepTransitionsToErrorWhenStepFails() throws InterruptedException {
        Fixture fixture = createFixtureWithFailingStep(() -> {
            throw new ArithmeticException("Test timer step failure");
        });
        List<SimulationState> states = new ArrayList<>();
        List<SimulationStepEvent> events = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().startModeProperty().setValue(SimulationStartMode.START_IMMEDIATELY);
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().stepDurationProperty().setValue(50);
            fixture.mainViewModel().setSimulationStepListener(events::add);
        });
        startAndAwaitError(fixture, states);
        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(
                        List.of(SimulationState.RUNNING_TIMED, SimulationState.ERROR),
                        statesFrom(states, SimulationState.RUNNING_TIMED)),
                () -> assertFalse(fixture.mainViewModel().isTimerRunning()),
                () -> assertTrue(events.getLast().finalStep())
        ));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testExecuteBatchStepsCreatesEventsWithTimingOfTheirStep() throws InterruptedException {
        AtomicReference<ConwaySimulationManager> manager = new AtomicReference<>();
        Fixture fixture = createFixtureCapturingManager(manager);
        List<SimulationStepEvent> events = new ArrayList<>();
        AtomicReference<CountDownLatch> paused = new AtomicReference<>();

        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            fixture.mainViewModel().setSimulationStepListener(events::add);
            paused.set(createStateLatch(fixture, SimulationState.PAUSED));

            fixture.controlViewModel().requestActionButton();
        });

        assertTrue(paused.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            List<SimulationStepEvent> expectedEvents = new ArrayList<>();
            for (var sample : manager.get().statisticsHistory()) {
                if (sample.stepCount() > 0) {
                    expectedEvents.add(new SimulationStepEvent(true, sample.stepCount(),
                            sample.stepTimingStatistics(), false));
                }
            }
            expectedEvents.add(new SimulationStepEvent(false, 10, manager.get().stepTimingStatistics(), true));

            assertEquals(expectedEvents, events);
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(SimulationTerminationCheckMode.class)
    void testExecuteBatchStepsShowsNoEndWhenBatchCompletes(SimulationTerminationCheckMode terminationCheckMode)
            throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        double alivePercent = (terminationCheckMode == SimulationTerminationCheckMode.CHECKED) ? 0.3d : 0.0d;
        configureRun(fixture, SimulationExecutionMode.BATCH_SINGLE, terminationCheckMode, alivePercent);

        requestActionAndAwaitState(fixture, SimulationState.PAUSED);

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(4, fixture.mainViewModel().getStepCount()),
                    () -> assertEquals(SimulationNotificationType.NONE,
                            fixture.mainViewModel().notificationTypeProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(value = SimulationState.class, names = {"PAUSED", "CANCELED"})
    void testExecuteBatchStepsHandlesEndAfterUserRequest(SimulationState finalState) throws InterruptedException {
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(
                () -> createFixture(ConwaySimulationManager::new, lifecycleExecutor));
        configureRun(fixture, SimulationExecutionMode.BATCH_SINGLE, SimulationTerminationCheckMode.CHECKED, 0.0d);
        FXTestSupport.runAndWait(() -> fixture.controlViewModel().startModeProperty()
                .setValue(SimulationStartMode.START_PAUSED));
        startAndAwaitInitialization(fixture);
        CountDownLatch batchExecuted = new CountDownLatch(1);
        List<SimulationState> states = new ArrayList<>();
        SimulationState stateBeforeEnd = (finalState == SimulationState.PAUSED)
                ? SimulationState.PAUSING_BATCH : SimulationState.CANCELLING_BATCH;
        SimulationNotificationType expectedNotification = (finalState == SimulationState.PAUSED)
                ? SimulationNotificationType.SIMULATION_ENDED : SimulationNotificationType.NONE;

        FXTestSupport.runAndWait(() -> {
            recordStates(fixture, states);
            fixture.controlViewModel().requestActionButton();
            lifecycleExecutor.execute(batchExecuted::countDown);
            awaitRelease(batchExecuted);
            if (finalState == SimulationState.PAUSED) {
                fixture.controlViewModel().requestActionButton();
            } else {
                fixture.controlViewModel().requestCancelButton();
            }
        });

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(SimulationState.RUNNING_BATCH, stateBeforeEnd, finalState), states),
                    () -> assertEquals(expectedNotification, fixture.mainViewModel().notificationTypeProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testExecuteBatchStepsTransitionsToErrorWhenStepFails() throws InterruptedException {
        Fixture fixture = createFixtureWithFailingStep(() -> {
            throw new ArithmeticException("Test batch step failure");
        });
        List<SimulationState> states = new ArrayList<>();

        FXTestSupport.runAndWait(() -> configureBatch(fixture));
        startAndAwaitError(fixture, states);
        FXTestSupport.runAndWait(() -> assertEquals(
                List.of(SimulationState.RUNNING_BATCH, SimulationState.ERROR),
                statesFrom(states, SimulationState.RUNNING_BATCH)));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testExecuteBatchStepsTransitionsToErrorWhenStepThrowsError() throws InterruptedException {
        Fixture fixture = createFixtureWithFailingStep(() -> {
            throw new StackOverflowError("Test batch step error");
        });
        List<SimulationState> states = new ArrayList<>();

        FXTestSupport.runAndWait(() -> configureBatch(fixture));
        startAndAwaitError(fixture, states);
        FXTestSupport.runAndWait(() -> assertEquals(
                List.of(SimulationState.RUNNING_BATCH, SimulationState.ERROR),
                statesFrom(states, SimulationState.RUNNING_BATCH)));
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testExecuteBatchStepsHandlesActionRequestedWhenPaused() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        List<SimulationState> states = new ArrayList<>();
        CountDownLatch pausedTwice = new CountDownLatch(2);

        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            recordStates(fixture, states);
            fixture.mainViewModel().simulationStateProperty().addListener((_, _, newState) -> {
                if (newState == SimulationState.PAUSED) {
                    pausedTwice.countDown();
                    if (pausedTwice.getCount() == 1L) {
                        Platform.runLater(fixture.controlViewModel()::requestActionButton);
                    }
                }
            });
            fixture.controlViewModel().requestActionButton();
        });

        assertTrue(pausedTwice.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(SimulationState.RUNNING_BATCH, SimulationState.PAUSED,
                                    SimulationState.RUNNING_BATCH, SimulationState.PAUSED),
                            statesFrom(states, SimulationState.RUNNING_BATCH)),
                    () -> assertEquals(20, fixture.mainViewModel().getStepCount())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(value = SimulationState.class, names = {"PAUSED", "CANCELED"})
    void testCancelBatchEndsBatchBeforeTaskStarts(SimulationState finalState) throws InterruptedException {
        ExecutorService lifecycleExecutor = Executors.newSingleThreadExecutor();
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(
                () -> createFixture(ConwaySimulationManager::new, lifecycleExecutor));
        startAndAwaitInitialization(fixture);
        CountDownLatch releaseExecutor = new CountDownLatch(1);
        lifecycleExecutor.execute(() -> awaitRelease(releaseExecutor));
        SimulationState stateBeforeEnd = (finalState == SimulationState.PAUSED)
                ? SimulationState.PAUSING_BATCH : SimulationState.CANCELLING_BATCH;
        List<SimulationState> states = new ArrayList<>();
        List<SimulationStepEvent> events = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            recordStates(fixture, states);
            fixture.mainViewModel().setSimulationStepListener(events::add);
            fixture.controlViewModel().requestActionButton();
            fixture.observationViewModel().agentOverviewExpandedProperty().set(true);
            if (finalState == SimulationState.PAUSED) {
                fixture.controlViewModel().requestActionButton();
            } else {
                fixture.controlViewModel().requestCancelButton();
            }
        });
        releaseExecutor.countDown();
        CountDownLatch executorIdle = new CountDownLatch(1);
        lifecycleExecutor.execute(executorIdle::countDown);
        assertTrue(executorIdle.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(SimulationState.RUNNING_BATCH, stateBeforeEnd, finalState), states),
                    () -> assertEquals(0, fixture.mainViewModel().getStepCount()),
                    () -> assertEquals(1, fixture.observationViewModel().statisticsHistoryProperty().get().size()),
                    () -> assertEquals(List.of(new SimulationStepEvent(false, 0, StepTimingStatistics.empty(), true)),
                            events),
                    () -> assertEquals(List.of(0), agentRowSteps(fixture)),
                    () -> assertFalse(fixture.observationViewModel().agentRowsPendingProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleAgentOverviewExpanded() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            ObservationViewModel<?, ?, ?> observationViewModel = fixture.observationViewModel();
            List<Integer> collapsedSteps = agentRowSteps(fixture);
            observationViewModel.agentOverviewExpandedProperty().set(true);
            List<Integer> expandedSteps = agentRowSteps(fixture);
            observationViewModel.agentOverviewExpandedProperty().set(false);

            assertAll(
                    () -> assertEquals(List.of(), collapsedSteps),
                    () -> assertEquals(List.of(0), expandedSteps),
                    () -> assertEquals(List.of(), agentRowSteps(fixture)),
                    () -> assertTrue(observationViewModel.agentSelectionEnabledProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleAgentOverviewExpandedWaitsForBatchRun() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        ObservationViewModel<?, ?, ?> observationViewModel = fixture.observationViewModel();
        AtomicReference<CountDownLatch> paused = new AtomicReference<>();
        List<Boolean> pendingStates = new ArrayList<>();
        List<List<Integer>> batchSteps = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            paused.set(createStateLatch(fixture, SimulationState.PAUSED));
            startBatchAndRunOnFirstBatchStep(fixture, () -> {
                observationViewModel.agentOverviewExpandedProperty().set(true);
                pendingStates.add(observationViewModel.agentRowsPendingProperty().get());
                pendingStates.add(observationViewModel.agentSelectionEnabledProperty().get());
                batchSteps.add(agentRowSteps(fixture));
                fixture.controlViewModel().requestActionButton();
            });
        });
        assertTrue(paused.get().await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            assertAll(
                    () -> assertEquals(List.of(true, false), pendingStates),
                    () -> assertEquals(List.of(List.of()), batchSteps),
                    () -> assertFalse(observationViewModel.agentRowsPendingProperty().get()),
                    () -> assertEquals(List.of(fixture.mainViewModel().getStepCount()), agentRowSteps(fixture))
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHandleAgentOverviewExpandedStaysEmptyAfterError() throws InterruptedException {
        Fixture fixture = createFixtureWithFailingStep(() -> {
            throw new ArithmeticException("Test batch step failure");
        });
        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            fixture.observationViewModel().agentOverviewExpandedProperty().set(true);
        });
        startAndAwaitError(fixture, new ArrayList<>());

        FXTestSupport.runAndWait(() -> {
            List<Integer> stepsAfterError = agentRowSteps(fixture);
            fixture.observationViewModel().agentOverviewExpandedProperty().set(false);
            fixture.observationViewModel().agentOverviewExpandedProperty().set(true);

            assertAll(
                    () -> assertEquals(List.of(0), stepsAfterError),
                    () -> assertEquals(List.of(), agentRowSteps(fixture)),
                    () -> assertFalse(fixture.observationViewModel().agentRowsPendingProperty().get())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testUpdateAgentsFollowsStepsActionsAndRestart() throws InterruptedException {
        Fixture fixture = createPausedFixture();
        CountDownLatch stepExecuted = new CountDownLatch(1);
        List<Integer> stepsAtEvent = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            fixture.observationViewModel().agentOverviewExpandedProperty().set(true);
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (stepExecuted.getCount() > 0L) {
                    stepsAtEvent.addAll(agentRowSteps(fixture));
                    stepsAtEvent.add(event.stepCount());
                    stepExecuted.countDown();
                }
            });
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(stepExecuted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().requestActionButton();
            var model = fixture.mainViewModel().getCurrentGridModel();
            model.setEntity(SELECTED_COORDINATE, ConwayEntity.DEAD);
            fixture.mainViewModel().updateClickedCoordinate(SELECTED_COORDINATE);
            fixture.mainViewModel().applyUserAction(ConwayUserActionContext.FixedAction.CLEAR_GRID);

            assertAll(
                    () -> assertEquals(List.of(1, 1), stepsAtEvent),
                    () -> assertEquals(createAgentRows(model, fixture.mainViewModel().getStepCount()),
                            fixture.observationViewModel().agentRowsProperty().get())
            );
            fixture.controlViewModel().requestCancelButton();
        });
        startAndAwaitInitialization(fixture);
        FXTestSupport.runAndWait(() -> {
            assertEquals(List.of(0), agentRowSteps(fixture));
            fixture.mainViewModel().shutdownSimulation();
            assertEquals(List.of(), agentRowSteps(fixture));
        });
    }

    @Test
    void testUpdateAgentsSkipsStepsWhileCollapsed() throws InterruptedException {
        Fixture fixture = createPausedFixture();
        CountDownLatch stepExecuted = new CountDownLatch(1);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().setSimulationStepListener(_ -> stepExecuted.countDown());
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(stepExecuted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            assertEquals(List.of(), fixture.agentRowReadsOnFxThread());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @EnumSource(value = SimulationState.class, names = {"PAUSED", "CANCELED"})
    void testUpdateAgentsKeepsRowsDuringBatch(SimulationState finalState) throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        CountDownLatch batchCompleted = new CountDownLatch(1);
        List<Integer> stepsDuringBatch = new ArrayList<>();
        List<Integer> readCountsDuringBatch = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            fixture.observationViewModel().agentOverviewExpandedProperty().set(true);
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (event.finalStep()) {
                    batchCompleted.countDown();
                } else if (stepsDuringBatch.isEmpty()) {
                    stepsDuringBatch.addAll(agentRowSteps(fixture));
                    readCountsDuringBatch.add(fixture.agentRowReadsOnFxThread().size());
                    if (finalState == SimulationState.CANCELED) {
                        fixture.controlViewModel().requestCancelButton();
                    }
                }
            });
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(batchCompleted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            int stepCount = fixture.mainViewModel().getStepCount();
            assertAll(
                    () -> assertEquals(finalState, fixture.mainViewModel().getSimulationState()),
                    () -> assertTrue(stepCount > 0),
                    () -> assertEquals(List.of(0), stepsDuringBatch),
                    () -> assertEquals(List.of(1), readCountsDuringBatch),
                    () -> assertEquals(List.of(stepCount), agentRowSteps(fixture)),
                    () -> assertEquals(List.of(true, true), fixture.agentRowReadsOnFxThread())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testUpdateAgentsFollowsContinuousBatches() throws InterruptedException {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(MainViewModelTest::createFixture);
        ObservationViewModel<?, ?, ?> observationViewModel = fixture.observationViewModel();
        CountDownLatch batchesCompleted = new CountDownLatch(2);
        List<Boolean> pendingStates = new ArrayList<>();
        List<Integer> steps = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            configureBatch(fixture);
            fixture.controlViewModel().simulationExecutionModeProperty()
                    .setValue(SimulationExecutionMode.BATCH_CONTINUOUS);
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (!observationViewModel.isAgentOverviewExpanded()) {
                    observationViewModel.agentOverviewExpandedProperty().set(true);
                    pendingStates.add(observationViewModel.agentRowsPendingProperty().get());
                } else if (event.finalStep() && (batchesCompleted.getCount() > 0L)) {
                    pendingStates.add(observationViewModel.agentRowsPendingProperty().get());
                    steps.addAll(agentRowSteps(fixture));
                    batchesCompleted.countDown();
                }
            });
            fixture.controlViewModel().requestActionButton();
        });
        assertTrue(batchesCompleted.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().shutdownSimulation();
            assertAll(
                    () -> assertEquals(List.of(true, false, false), pendingStates),
                    () -> assertEquals(List.of(10, 20), steps),
                    () -> assertFalse(fixture.agentRowReadsOnFxThread().contains(false))
            );
        });
    }

    private record Fixture(
            MainViewModel<
                    ConwayEntity,
                    GridCell<ConwayEntity>,
                    WritableGridModel<ConwayEntity>,
                    ConwayConfig,
                    ConwayStatistics,
                    AbstractSimulationManager<ConwayEntity, WritableGridModel<ConwayEntity>, ConwayConfig,
                            ConwayStatistics>,
                    ConwayUserActionContext> mainViewModel,
            ObjectProperty<SimulationState> simulationState,
            ConwayConfigViewModel configViewModel,
            ControlViewModel controlViewModel,
            ObservationViewModel<ConwayEntity, GridCell<ConwayEntity>, ConwayStatistics> observationViewModel,
            RecordingUserAction userAction,
            List<Boolean> agentRowReadsOnFxThread) {
    }

    private static final class RecordingUserAction implements SimulationUserAction<ConwayEntity,
            WritableGridModel<ConwayEntity>, ConwayConfig, ConwayStatistics,
            AbstractSimulationManager<ConwayEntity, WritableGridModel<ConwayEntity>, ConwayConfig, ConwayStatistics>,
            ConwayUserActionContext> {

        private final List<ConwayUserActionContext> contexts = new ArrayList<>();
        private final List<GridCellView<ConwayEntity>> selectedCells = new ArrayList<>();

        @Override
        public void apply(
                @NonNull AbstractSimulationManager<ConwayEntity, WritableGridModel<ConwayEntity>, ConwayConfig,
                        ConwayStatistics> manager,
                @NonNull ConwayUserActionContext context,
                GridCellView<ConwayEntity> selectedCell) {
            contexts.add(context);
            if (selectedCell != null) {
                selectedCells.add(selectedCell);
                manager.currentGridModel().setEntity(selectedCell.coordinate(), ConwayEntity.ALIVE);
            }
        }

        List<ConwayUserActionContext> contexts() {
            return contexts;
        }

        List<GridCellView<ConwayEntity>> selectedCells() {
            return selectedCells;
        }

    }

    private static final class StubSimulationManager
            extends AbstractSimulationManager<ConwayEntity, WritableGridModel<ConwayEntity>, ConwayConfig,
            ConwayStatistics> {

        private final GridStructure structure;
        private final ConwayStatistics statistics;
        private final TimedSimulationExecutor<ConwayEntity, WritableGridModel<ConwayEntity>> executor;
        private final Runnable stepFailure;

        StubSimulationManager(ConwayConfig config, Runnable stepFailure, int stepLimit) {
            super(config, List.of());
            structure = config.createGridStructure();
            statistics = new ConwayStatistics(structure);
            var model = new SparseGridModel<>(structure, ConwayEntity.DEAD);
            var runner = new SynchronousStepRunner<>(model, new ConwayStepLogic(structure, config));
            executor = new TimedSimulationExecutor<>(new LimitedSimulationExecutor(
                    new DefaultSimulationExecutor<>(runner, runner::currentGridModel,
                            new ConwayTerminationCondition(), statistics), stepLimit));
            this.stepFailure = stepFailure;
        }

        @NonNull
        @Override
        public GridStructure structure() {
            return structure;
        }

        @NonNull
        @Override
        public ConwayStatistics statistics() {
            return statistics;
        }

        @Override
        protected void updateStatistics() {
            if (executor.stepCount() > 0) {
                stepFailure.run();
            }
        }

        @NonNull
        @Override
        protected TimedSimulationExecutor<ConwayEntity, WritableGridModel<ConwayEntity>> executor() {
            return executor;
        }

    }

    private record LimitedSimulationExecutor(
            SimulationExecutor<ConwayEntity, WritableGridModel<ConwayEntity>> delegate,
            int stepLimit)
            implements SimulationExecutor<ConwayEntity, WritableGridModel<ConwayEntity>> {

        @NonNull
        @Override
        public WritableGridModel<ConwayEntity> currentGridModel() {
            return delegate.currentGridModel();
        }

        @Override
        public int stepCount() {
            return delegate.stepCount();
        }

        @Override
        public boolean isFinished() {
            return delegate.isFinished();
        }

        @Override
        public void executeStep() {
            delegate.executeStep();
        }

        @Override
        public boolean isExecutorFinished() {
            return delegate.stepCount() >= stepLimit;
        }

    }

}
