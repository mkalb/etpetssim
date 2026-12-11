package de.mkalb.etpetssim.simulations.rebounding.viewmodel;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConfig;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints;
import de.mkalb.etpetssim.simulations.rebounding.shared.ReboundingUserActionContext;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReboundingEditToolBarViewModelTest {

    private static ReboundingConfig createConfig(NeighborhoodMode neighborhoodMode) {
        return new ReboundingConfig(
                CellShape.SQUARE,
                ReboundingConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                ReboundingConstraints.GRID_WIDTH_DEFAULT,
                ReboundingConstraints.GRID_HEIGHT_DEFAULT,
                ReboundingConstraints.CELL_EDGE_LENGTH_DEFAULT,
                ReboundingConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                ReboundingConstraints.VERTICAL_WALLS_DEFAULT,
                ReboundingConstraints.REBOUNDER_PERCENT_DEFAULT,
                neighborhoodMode
        );
    }

    @Test
    void testUpdateAvailableDirections() {
        ReboundingEditToolBarViewModel viewModel = new ReboundingEditToolBarViewModel();

        viewModel.updateAvailableDirections(createConfig(NeighborhoodMode.EDGES_AND_VERTICES));

        var directionChoices = viewModel.directionChoices();
        assertAll(
                () -> assertEquals(CellNeighborhoods.directionRing(NeighborhoodMode.EDGES_AND_VERTICES,
                        CellShape.SQUARE), directionChoices.availableChoices()),
                () -> assertEquals(directionChoices.availableChoices().getFirst(),
                        directionChoices.getSelectedChoice())
        );
    }

    @Test
    void testUpdateAvailableDirectionsKeepsAvailableSelection() {
        ReboundingEditToolBarViewModel viewModel = new ReboundingEditToolBarViewModel();
        viewModel.updateAvailableDirections(createConfig(NeighborhoodMode.EDGES_AND_VERTICES));
        viewModel.directionChoices().setSelectedChoice(CompassDirection.E);

        viewModel.updateAvailableDirections(createConfig(NeighborhoodMode.EDGES_ONLY));

        assertEquals(CompassDirection.E, viewModel.directionChoices().getSelectedChoice());
    }

    @Test
    void testUpdateAvailableDirectionsSelectsFirstDirectionForUnavailableSelection() {
        ReboundingEditToolBarViewModel viewModel = new ReboundingEditToolBarViewModel();
        viewModel.updateAvailableDirections(createConfig(NeighborhoodMode.EDGES_AND_VERTICES));
        viewModel.directionChoices().setSelectedChoice(CompassDirection.NE);

        viewModel.updateAvailableDirections(createConfig(NeighborhoodMode.EDGES_ONLY));

        assertEquals(viewModel.directionChoices().availableChoices().getFirst(),
                viewModel.directionChoices().getSelectedChoice());
    }

    @Test
    void testResolveSelectedAddRebounderContext() {
        ReboundingEditToolBarViewModel viewModel = new ReboundingEditToolBarViewModel();
        viewModel.updateAvailableDirections(createConfig(NeighborhoodMode.EDGES_AND_VERTICES));
        viewModel.directionChoices().setSelectedChoice(CompassDirection.SW);

        assertEquals(Optional.of(new ReboundingUserActionContext.AddRebounder(CompassDirection.SW)),
                viewModel.resolveSelectedAddRebounderContext());
    }

    @Test
    void testResolveSelectedAddRebounderContextReturnsEmptyWithoutSelection() {
        ReboundingEditToolBarViewModel viewModel = new ReboundingEditToolBarViewModel();

        assertTrue(viewModel.resolveSelectedAddRebounderContext().isEmpty());
    }

}
