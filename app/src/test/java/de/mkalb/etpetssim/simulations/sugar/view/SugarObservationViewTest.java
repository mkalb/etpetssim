package de.mkalb.etpetssim.simulations.sugar.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.sugar.model.SugarCell;
import de.mkalb.etpetssim.simulations.sugar.model.SugarStatistics;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class SugarObservationViewTest {

    private static final GridCoordinate COORDINATE = new GridCoordinate(1, 2);
    private static final int STEP_COUNT = 11;

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static SugarObservationView createView() {
        var structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(16, 16));
        var statistics = new SugarStatistics(structure);
        statistics.setStepCount(STEP_COUNT);
        var viewModel = new ObservationViewModel<SugarEntity, SugarCell, SugarStatistics>();
        viewModel.setStatistics(statistics);
        return new SugarObservationView(viewModel,
                GridEntityDescriptorRegistry.of(EntityDescriptors.values()),
                () -> {
                    throw new IllegalStateException("No cell is selected");
                });
    }

    @Test
    void testFormatCellTooltip() {
        FXTestSupport.runAndWait(() -> {
            SugarObservationView view = createView();
            Sugar sugar = new Sugar(4, 3);

            assertAll(
                    () -> assertEquals(Optional.of("Agent\nEnergy: 1,234\nAge: 8\nVision: 3\nMetabolism: 2"),
                            view.formatCellTooltip(
                                    new SugarCell(COORDINATE, sugar, new Agent(3, 2, 80, 1_234, 2)))),
                    () -> assertEquals(Optional.empty(),
                            view.formatCellTooltip(new SugarCell(COORDINATE, sugar, NoAgent.NO_AGENT)))
            );
        });
    }

}
