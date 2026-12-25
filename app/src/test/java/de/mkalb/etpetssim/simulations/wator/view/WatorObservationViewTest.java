package de.mkalb.etpetssim.simulations.wator.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.wator.model.WatorStatistics;
import de.mkalb.etpetssim.simulations.wator.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.wator.model.entity.Fish;
import de.mkalb.etpetssim.simulations.wator.model.entity.Shark;
import de.mkalb.etpetssim.simulations.wator.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;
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
final class WatorObservationViewTest {

    private static final GridCoordinate COORDINATE = new GridCoordinate(1, 2);
    private static final int STEP_COUNT = 11;

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static WatorObservationView createView() {
        var structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(16, 16));
        var statistics = new WatorStatistics(structure);
        statistics.setStepCount(STEP_COUNT);
        var viewModel = new ObservationViewModel<WatorEntity, GridCell<WatorEntity>, WatorStatistics>();
        viewModel.setStatistics(statistics);
        return new WatorObservationView(viewModel,
                GridEntityDescriptorRegistry.of(EntityDescriptors.values()));
    }

    @Test
    void testFormatCellTooltip() {
        FXTestSupport.runAndWait(() -> {
            WatorObservationView view = createView();
            Fish fish = new Fish(1L, 3);
            Shark shark = new Shark(2L, 5, 1_234);
            shark.reproduce(new Shark(3L, 9, 10));

            assertAll(
                    () -> assertEquals(Optional.of("Fish\nAge: 7\nOffspring: 0"),
                            view.formatCellTooltip(new GridCell<>(COORDINATE, fish))),
                    () -> assertEquals(Optional.of("Shark\nAge: 5\nEnergy: 1,234\nOffspring: 1"),
                            view.formatCellTooltip(new GridCell<>(COORDINATE, shark))),
                    () -> assertEquals(Optional.empty(),
                            view.formatCellTooltip(new GridCell<>(COORDINATE, TerrainConstant.WATER)))
            );
        });
    }

}
