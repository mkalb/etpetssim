package de.mkalb.etpetssim.simulations.lab.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStartMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.lab.model.LabSimulationManager;
import de.mkalb.etpetssim.simulations.lab.model.LabStatistics;
import de.mkalb.etpetssim.simulations.lab.model.LabUserAction;
import de.mkalb.etpetssim.simulations.lab.model.entity.LabEntity;
import de.mkalb.etpetssim.simulations.lab.viewmodel.LabConfigViewModel;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.SimpleObjectProperty;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class LabMainViewTest {

    private static final GridCoordinate SELECTED_COORDINATE = new GridCoordinate(4, 4);
    private static final GridCoordinate NEIGHBOR_COORDINATE = new GridCoordinate(4, 3);
    private static final GridCoordinate DISTANT_COORDINATE = new GridCoordinate(14, 9);

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static Fixture createPausedFixture() throws InterruptedException {
        CountDownLatch paused = new CountDownLatch(1);
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> {
            var simulationState = new SimpleObjectProperty<>(SimulationState.READY);
            simulationState.subscribe(state -> {
                if (state == SimulationState.PAUSED) {
                    paused.countDown();
                }
            });
            var entityDescriptorRegistry = GridEntityDescriptorRegistry.of(LabEntity.values());
            var configViewModel = new LabConfigViewModel(simulationState);
            var controlViewModel = new ControlViewModel(simulationState);
            controlViewModel.startModeProperty().setValue(SimulationStartMode.START_PAUSED);
            var observationViewModel = new ObservationViewModel<LabEntity, GridCell<LabEntity>, LabStatistics>();
            var viewModel = new MainViewModel<>(simulationState, configViewModel, controlViewModel,
                    observationViewModel, LabSimulationManager::new, ReadableGridModel::getGridCell,
                    new LabUserAction());
            var mainView = new LabMainView(viewModel, entityDescriptorRegistry, new LabConfigView(configViewModel),
                    new ControlView(controlViewModel),
                    new LabObservationView(observationViewModel, entityDescriptorRegistry));
            mainView.buildMainRegion();
            controlViewModel.requestActionButton();
            return new Fixture(mainView, viewModel::updateClickedCoordinate);
        });
        assertTrue(paused.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        return fixture;
    }

    @Test
    void testFormatCellTooltip() throws InterruptedException {
        Fixture fixture = createPausedFixture();

        FXTestSupport.runAndWait(() -> {
            LabMainView view = fixture.view();
            GridCell<LabEntity> neighborCell = new GridCell<>(NEIGHBOR_COORDINATE, LabEntity.NORMAL);
            GridCell<LabEntity> distantCell = new GridCell<>(DISTANT_COORDINATE, LabEntity.HIGHLIGHTED);
            Optional<String> textWithoutSelection = view.formatCellTooltip(neighborCell);
            fixture.cellSelector().accept(SELECTED_COORDINATE);

            assertAll(
                    () -> assertEquals(Optional.of("Normal"), textWithoutSelection),
                    () -> assertEquals(Optional.of("Normal\nRing: 1, dx/dy: [+0, -1]"),
                            view.formatCellTooltip(neighborCell)),
                    () -> assertEquals(Optional.of("Highlighted\nRing: > 5, dx/dy: [+10, +5]"),
                            view.formatCellTooltip(distantCell))
            );
            view.shutdownSimulation();
        });
    }

    private record Fixture(LabMainView view, Consumer<GridCoordinate> cellSelector) {
    }

}
