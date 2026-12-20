package de.mkalb.etpetssim.simulations.core.viewmodel;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsAgentOverview;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsCell;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConfig;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsGridModel;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsSimulationManager;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsStatistics;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsUserAction;
import de.mkalb.etpetssim.simulations.etpets.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsUserActionContext;
import de.mkalb.etpetssim.simulations.etpets.viewmodel.EtpetsConfigViewModel;
import de.mkalb.etpetssim.simulations.snake.model.SnakeAgentOverview;
import de.mkalb.etpetssim.simulations.snake.model.SnakeConfig;
import de.mkalb.etpetssim.simulations.snake.model.SnakeSimulationManager;
import de.mkalb.etpetssim.simulations.snake.model.SnakeStatistics;
import de.mkalb.etpetssim.simulations.snake.model.SnakeUserAction;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeUserActionContext;
import de.mkalb.etpetssim.simulations.snake.viewmodel.SnakeConfigViewModel;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class AgentFollowingTest {

    private static final GridCoordinate START = new GridCoordinate(10, 10);
    private static final GridCoordinate OTHER_COORDINATE = new GridCoordinate(15, 15);
    private static final long EGG_ID = 500L;

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        FXTestSupport.ensureStarted();
    }

    private static SnakeFixture createSnakeFixture(SnakeDeathMode deathMode) throws InterruptedException {
        AtomicInteger rowReads = new AtomicInteger();
        SnakeFixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> {
            ObjectProperty<SimulationState> simulationState = new SimpleObjectProperty<>(SimulationState.READY);
            var configViewModel = new SnakeConfigViewModel(simulationState);
            configViewModel.verticalWallsProperty().setValue(0);
            configViewModel.foodCellsProperty().setValue(0);
            configViewModel.snakesProperty().setValue(0);
            configViewModel.deathModeProperty().setValue(deathMode);
            var controlViewModel = createControlViewModel(simulationState);
            var observationViewModel =
                    new ObservationViewModel<SnakeEntity, GridCell<SnakeEntity>, SnakeStatistics>();
            return new SnakeFixture(new MainViewModel<>(simulationState, configViewModel, controlViewModel,
                    observationViewModel, SnakeSimulationManager::new, ReadableGridModel::getGridCell,
                    new SnakeUserAction(), (model, _) -> createCountedRows(model, rowReads)),
                    controlViewModel, observationViewModel, rowReads);
        });
        startPaused(fixture.mainViewModel(), fixture.controlViewModel());
        return fixture;
    }

    private static List<AgentOverviewRow> createCountedRows(ReadableGridModel<SnakeEntity> model,
                                                            AtomicInteger rowReads) {
        rowReads.incrementAndGet();
        return SnakeAgentOverview.createRows(model);
    }

    private static EtpetsFixture createEtpetsFixture() throws InterruptedException {
        EtpetsFixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> {
            ObjectProperty<SimulationState> simulationState = new SimpleObjectProperty<>(SimulationState.READY);
            var configViewModel = new EtpetsConfigViewModel(simulationState);
            configViewModel.petCountProperty().setValue(0);
            var controlViewModel = createControlViewModel(simulationState);
            var observationViewModel = new ObservationViewModel<EtpetsEntity, EtpetsCell, EtpetsStatistics>();
            return new EtpetsFixture(new MainViewModel<>(simulationState, configViewModel, controlViewModel,
                    observationViewModel, EtpetsSimulationManager::new, EtpetsCell::from, new EtpetsUserAction(),
                    EtpetsAgentOverview::createRows), controlViewModel, observationViewModel);
        });
        startPaused(fixture.mainViewModel(), fixture.controlViewModel());
        return fixture;
    }

    private static ControlViewModel createControlViewModel(ObjectProperty<SimulationState> simulationState) {
        var controlViewModel = new ControlViewModel(simulationState);
        controlViewModel.startModeProperty().setValue(SimulationStartMode.START_PAUSED);
        controlViewModel.simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);
        controlViewModel.stepCountProperty().setValue(1);
        controlViewModel.terminationCheckModeProperty().setValue(SimulationTerminationCheckMode.UNCHECKED);
        return controlViewModel;
    }

    private static void startPaused(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel, ControlViewModel controlViewModel)
            throws InterruptedException {
        requestActionAndAwaitState(viewModel, controlViewModel, SimulationState.PAUSED);
    }

    private static void executeBatch(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel, ControlViewModel controlViewModel)
            throws InterruptedException {
        requestActionAndAwaitState(viewModel, controlViewModel, SimulationState.PAUSED);
    }

    private static void requestActionAndAwaitState(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel,
                                                   ControlViewModel controlViewModel,
                                                   SimulationState awaitedState) throws InterruptedException {
        AtomicReference<CountDownLatch> stateReached = new AtomicReference<>();
        FXTestSupport.runAndWait(() -> {
            stateReached.set(createStateLatch(viewModel, awaitedState));
            controlViewModel.requestActionButton();
        });
        await(stateReached.get());
    }

    private static CountDownLatch createStateLatch(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel,
                                                   SimulationState awaitedState) {
        CountDownLatch stateReached = new CountDownLatch(1);
        viewModel.simulationStateProperty().addListener((_, _, state) -> {
            if (state == awaitedState) {
                stateReached.countDown();
            }
        });
        return stateReached;
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
    }

    private static long addSnakeAndSelectIt(SnakeFixture fixture) {
        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().updateClickedCoordinate(START);
            fixture.mainViewModel().applyUserAction(
                    new SnakeUserActionContext.AddSnake(SnakeMoveStrategies.strategies().getFirst()));
        });
        return Objects.requireNonNull(fixture.observationViewModel().getSelectedAgentId());
    }

    private static GridCell<SnakeEntity> requireSelectedCell(SnakeFixture fixture) {
        return Objects.requireNonNull(fixture.mainViewModel().selectedGridCellProperty().get());
    }

    private static void encloseWithWalls(SnakeFixture fixture) {
        FXTestSupport.runAndWait(() -> {
            var model = fixture.mainViewModel().getCurrentGridModel();
            for (int x = START.x() - 1; x <= (START.x() + 1); x++) {
                for (int y = START.y() - 1; y <= (START.y() + 1); y++) {
                    GridCoordinate coordinate = new GridCoordinate(x, y);
                    if (!coordinate.equals(START)) {
                        model.setEntity(coordinate, TerrainConstant.WALL);
                    }
                }
            }
        });
    }

    private static void setAgentAndSelectIt(EtpetsFixture fixture, AgentEntity agent) {
        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().getCurrentGridModel().agentModel().setEntity(START, agent);
            fixture.mainViewModel().updateClickedCoordinate(START);
        });
    }

    private static PetTraits createTraits() {
        return new PetTraits(150, 1.0d, 60, 200);
    }

    private static void assertSnakeFollowed(SnakeFixture fixture, long expectedId) {
        List<AgentOverviewRow> rows =
                SnakeAgentOverview.createRows(fixture.mainViewModel().getCurrentGridModel());
        GridCell<SnakeEntity> selectedCell = fixture.mainViewModel().selectedGridCellProperty().get();
        assertNotNull(selectedCell);
        SnakeHead head = assertInstanceOf(SnakeHead.class, selectedCell.entity());
        assertAll(
                () -> assertEquals(expectedId, fixture.observationViewModel().getSelectedAgentId()),
                () -> assertEquals(expectedId, head.id()),
                () -> assertEquals(rows.getFirst().coordinate(), selectedCell.coordinate())
        );
    }

    private static void assertNothingSelected(MainViewModel<?, ?, ?, ?, ?, ?, ?> viewModel,
                                              ObservationViewModel<?, ?, ?> observationViewModel) {
        assertAll(
                () -> assertNull(viewModel.selectedGridCellProperty().get()),
                () -> assertNull(observationViewModel.selectedGridCellProperty().get()),
                () -> assertNull(observationViewModel.getSelectedAgentId())
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testSnakeIsFollowedAcrossBatchRuns(boolean overviewExpanded) throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        long id = addSnakeAndSelectIt(fixture);
        FXTestSupport.runAndWait(
                () -> fixture.observationViewModel().agentOverviewExpandedProperty().set(overviewExpanded));

        for (int i = 0; i < 3; i++) {
            GridCoordinate previousCoordinate = FXTestSupport.supplyAndWaitNonNull(
                    () -> requireSelectedCell(fixture).coordinate());
            int readsBefore = fixture.rowReads().get();
            executeBatch(fixture.mainViewModel(), fixture.controlViewModel());
            FXTestSupport.runAndWait(() -> {
                int reads = fixture.rowReads().get() - readsBefore;
                assertSnakeFollowed(fixture, id);
                assertAll(
                        () -> assertNotEquals(previousCoordinate, requireSelectedCell(fixture).coordinate()),
                        () -> assertEquals(1, reads)
                );
            });
        }
        FXTestSupport.runAndWait(fixture.mainViewModel()::shutdownSimulation);
    }

    @Test
    void testSnakeIsFollowedInTimedModeUntilRestart() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        long id = addSnakeAndSelectIt(fixture);
        CountDownLatch stepsExecuted = new CountDownLatch(3);

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (!event.finalStep()) {
                    fixture.mainViewModel().updateClickedCoordinate(OTHER_COORDINATE);
                }
                assertSnakeFollowed(fixture, id);
                stepsExecuted.countDown();
            });
            fixture.controlViewModel().requestActionButton();
            assertSnakeFollowed(fixture, id);
        });
        await(stepsExecuted);

        FXTestSupport.runAndWait(() -> {
            assertEquals(SimulationState.RUNNING_TIMED, fixture.mainViewModel().getSimulationState());
            fixture.controlViewModel().requestActionButton();
            assertEquals(SimulationState.PAUSED, fixture.mainViewModel().getSimulationState());
            assertSnakeFollowed(fixture, id);
            fixture.controlViewModel().requestCancelButton();
            assertEquals(SimulationState.CANCELED, fixture.mainViewModel().getSimulationState());
            assertSnakeFollowed(fixture, id);
            fixture.controlViewModel().requestActionButton();
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testSnakeStaysSelectedWhenTimedRunIsCanceled() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        long id = addSnakeAndSelectIt(fixture);

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.controlViewModel().requestActionButton();
            fixture.controlViewModel().requestCancelButton();

            assertEquals(SimulationState.CANCELED, fixture.mainViewModel().getSimulationState());
            assertSnakeFollowed(fixture, id);
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testSnakeStaysSelectedWhenRunningBatchIsStopped(boolean canceled) throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        long id = addSnakeAndSelectIt(fixture);
        SimulationState finalState = canceled ? SimulationState.CANCELED : SimulationState.PAUSED;
        AtomicReference<CountDownLatch> stopped = new AtomicReference<>();
        List<Integer> readsDuringBatch = new ArrayList<>();

        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().stepCountProperty().setValue(10_000);
            stopped.set(createStateLatch(fixture.mainViewModel(), finalState));
            int readsBefore = fixture.rowReads().get();
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (event.batchModeRunning() && readsDuringBatch.isEmpty()) {
                    if (canceled) {
                        fixture.controlViewModel().requestCancelButton();
                    } else {
                        fixture.controlViewModel().requestActionButton();
                    }
                    readsDuringBatch.add(fixture.rowReads().get() - readsBefore);
                }
            });
            fixture.controlViewModel().requestActionButton();
        });
        await(stopped.get());

        FXTestSupport.runAndWait(() -> {
            assertEquals(List.of(0), readsDuringBatch);
            assertSnakeFollowed(fixture, id);
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testSnakeStaysSelectedAfterDeathAndRespawn() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        long id = addSnakeAndSelectIt(fixture);
        encloseWithWalls(fixture);

        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());
        FXTestSupport.runAndWait(() -> {
            assertSnakeFollowed(fixture, id);
            GridCell<SnakeEntity> cell = requireSelectedCell(fixture);
            assertAll(
                    () -> assertEquals(START, cell.coordinate()),
                    () -> assertTrue(assertInstanceOf(SnakeHead.class, cell.entity()).isDead())
            );
        });

        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());
        FXTestSupport.runAndWait(() -> {
            assertSnakeFollowed(fixture, id);
            GridCell<SnakeEntity> cell = requireSelectedCell(fixture);
            assertFalse(assertInstanceOf(SnakeHead.class, cell.entity()).isDead());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testSelectionEndsWhenDeadSnakeLeavesGrid() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.PERMADEATH);
        long id = addSnakeAndSelectIt(fixture);
        encloseWithWalls(fixture);

        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());
        FXTestSupport.runAndWait(() -> assertSnakeFollowed(fixture, id));
        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());

        FXTestSupport.runAndWait(() -> {
            assertEquals(List.of(), SnakeAgentOverview.createRows(fixture.mainViewModel().getCurrentGridModel()));
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testCellStaysSelectedUntilResumeWhenSnakeIsRemoved() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        addSnakeAndSelectIt(fixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().applyUserAction(SnakeUserActionContext.FixedAction.REMOVE_SNAKE);
            assertAll(
                    () -> assertEquals(new GridCell<>(START, TerrainConstant.GROUND),
                            fixture.mainViewModel().selectedGridCellProperty().get()),
                    () -> assertNull(fixture.observationViewModel().getSelectedAgentId())
            );
        });
        int readsBefore = fixture.rowReads().get();
        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());

        FXTestSupport.runAndWait(() -> {
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            assertEquals(readsBefore, fixture.rowReads().get());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testCellWithoutAgentIsClearedOnCancel() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        addSnakeAndSelectIt(fixture);

        FXTestSupport.runAndWait(() -> {
            fixture.mainViewModel().updateClickedCoordinate(OTHER_COORDINATE);
            GridCoordinate selectedCoordinate = requireSelectedCell(fixture).coordinate();
            fixture.controlViewModel().requestCancelButton();

            assertEquals(OTHER_COORDINATE, selectedCoordinate);
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testSelectionEndsWithError() throws InterruptedException {
        SnakeFixture fixture = createSnakeFixture(SnakeDeathMode.RESPAWN);
        addSnakeAndSelectIt(fixture);
        FXTestSupport.runAndWait(() -> {
            fixture.controlViewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            fixture.mainViewModel().setSimulationStepListener(event -> {
                if (!event.finalStep()) {
                    throw new IllegalStateException("Test step listener failure");
                }
            });
        });

        requestActionAndAwaitState(fixture.mainViewModel(), fixture.controlViewModel(), SimulationState.ERROR);

        FXTestSupport.runAndWait(() -> {
            assertEquals(SimulationState.ERROR, fixture.mainViewModel().getSimulationState());
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testHatchedPetStaysSelected() throws InterruptedException {
        EtpetsFixture fixture = createEtpetsFixture();
        setAgentAndSelectIt(fixture, new PetEgg(EGG_ID, 1L, 2L, new PetGenome(createTraits()), 0, 1));

        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());

        FXTestSupport.runAndWait(() -> {
            EtpetsCell cell = fixture.mainViewModel().selectedGridCellProperty().get();
            assertNotNull(cell);
            assertAll(
                    () -> assertEquals(START, cell.coordinate()),
                    () -> assertEquals(EGG_ID, assertInstanceOf(Pet.class, cell.agentEntity()).id()),
                    () -> assertEquals(EGG_ID, fixture.observationViewModel().getSelectedAgentId())
            );
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testDeadPetStaysSelectedUntilItLeavesGrid() throws InterruptedException {
        EtpetsFixture fixture = createEtpetsFixture();
        setAgentAndSelectIt(fixture, new Pet(EGG_ID, null, null, 0, 1, createTraits()));

        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());
        FXTestSupport.runAndWait(() -> {
            EtpetsCell cell = fixture.mainViewModel().selectedGridCellProperty().get();
            assertNotNull(cell);
            assertAll(
                    () -> assertEquals(START, cell.coordinate()),
                    () -> assertTrue(assertInstanceOf(Pet.class, cell.agentEntity()).isDead()),
                    () -> assertEquals(EGG_ID, fixture.observationViewModel().getSelectedAgentId())
            );
        });
        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());

        FXTestSupport.runAndWait(() -> {
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    @Test
    void testCellStaysSelectedUntilResumeWhenPetIsRemoved() throws InterruptedException {
        EtpetsFixture fixture = createEtpetsFixture();
        setAgentAndSelectIt(fixture, new Pet(EGG_ID, null, null, 0, 100, createTraits()));

        FXTestSupport.runAndWait(() -> {
            Long selectedIdBefore = fixture.observationViewModel().getSelectedAgentId();
            fixture.mainViewModel().applyUserAction(EtpetsUserActionContext.FixedAction.REMOVE_AGENT);

            EtpetsCell cell = fixture.mainViewModel().selectedGridCellProperty().get();
            assertNotNull(cell);
            assertAll(
                    () -> assertEquals(EGG_ID, selectedIdBefore),
                    () -> assertEquals(START, cell.coordinate()),
                    () -> assertFalse(cell.agentEntity() instanceof Pet),
                    () -> assertNull(fixture.observationViewModel().getSelectedAgentId())
            );
        });
        executeBatch(fixture.mainViewModel(), fixture.controlViewModel());

        FXTestSupport.runAndWait(() -> {
            assertNothingSelected(fixture.mainViewModel(), fixture.observationViewModel());
            fixture.mainViewModel().shutdownSimulation();
        });
    }

    private record SnakeFixture(
            MainViewModel<SnakeEntity, GridCell<SnakeEntity>, WritableGridModel<SnakeEntity>, SnakeConfig,
                    SnakeStatistics, SnakeSimulationManager, SnakeUserActionContext> mainViewModel,
            ControlViewModel controlViewModel,
            ObservationViewModel<SnakeEntity, GridCell<SnakeEntity>, SnakeStatistics> observationViewModel,
            AtomicInteger rowReads) {
    }

    private record EtpetsFixture(
            MainViewModel<EtpetsEntity, EtpetsCell, EtpetsGridModel, EtpetsConfig, EtpetsStatistics,
                    EtpetsSimulationManager, EtpetsUserActionContext> mainViewModel,
            ControlViewModel controlViewModel,
            ObservationViewModel<EtpetsEntity, EtpetsCell, EtpetsStatistics> observationViewModel) {
    }

}
