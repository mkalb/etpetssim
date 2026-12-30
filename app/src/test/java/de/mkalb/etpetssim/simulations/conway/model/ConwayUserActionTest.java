package de.mkalb.etpetssim.simulations.conway.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayPatternChoice;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayUserActionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ConwayUserActionTest {

    private static ConwayConfig createConfig(double alivePercent) {
        return createConfig(alivePercent, ConwayConstraints.NEIGHBORHOOD_MODE_DEFAULT);
    }

    private static ConwayConfig createConfig(double alivePercent, NeighborhoodMode neighborhoodMode) {
        return new ConwayConfig(
                ConwayConstraints.CELL_SHAPE_DEFAULT,
                ConwayConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                ConwayConstraints.GRID_WIDTH_DEFAULT,
                ConwayConstraints.GRID_HEIGHT_DEFAULT,
                ConwayConstraints.CELL_EDGE_LENGTH_DEFAULT,
                ConwayConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                alivePercent,
                neighborhoodMode,
                ConwayConstraints.TRANSITION_RULES_DEFAULT
        );
    }

    private static GridCell<ConwayEntity> createSelectedCell(ConwaySimulationManager manager, int x, int y) {
        GridCoordinate coordinate = new GridCoordinate(x, y);
        return new GridCell<>(coordinate, manager.currentGridModel().getEntity(coordinate));
    }

    @Test
    void testApplyIgnoresToggleCellWithoutSelection() {
        ConwaySimulationManager manager = new ConwaySimulationManager(createConfig(0.0d));
        ConwayUserAction userAction = new ConwayUserAction();

        userAction.apply(manager, ConwayUserActionContext.FixedAction.TOGGLE_CELL, null);

        assertAll(
                () -> assertEquals(0, manager.statistics().aliveCells()),
                () -> assertEquals(0, manager.statistics().changedCells()),
                () -> assertTrue(manager.currentGridModel().nonDefaultCoordinates().isEmpty())
        );
    }

    @Test
    void testApplyClearGridAsGlobalAction() {
        ConwaySimulationManager manager = new ConwaySimulationManager(createConfig(0.0d));
        ConwayUserAction userAction = new ConwayUserAction();

        userAction.apply(manager, ConwayUserActionContext.FixedAction.TOGGLE_CELL, createSelectedCell(manager, 0, 0));
        userAction.apply(manager, ConwayUserActionContext.FixedAction.TOGGLE_CELL, createSelectedCell(manager, 1, 0));

        assertAll(
                () -> assertEquals(2, manager.statistics().aliveCells()),
                () -> assertEquals(2, manager.statistics().changedCells())
        );

        userAction.apply(manager, ConwayUserActionContext.FixedAction.CLEAR_GRID, null);

        assertAll(
                () -> assertEquals(0, manager.statistics().aliveCells()),
                () -> assertEquals(manager.statistics().totalCells(), manager.statistics().deadCells()),
                () -> assertEquals(4, manager.statistics().changedCells()),
                () -> assertTrue(manager.currentGridModel().nonDefaultCoordinates().isEmpty())
        );
    }

    @Test
    void testApplyPlacesAvailablePatternAtSelectedCell() {
        ConwaySimulationManager manager = new ConwaySimulationManager(createConfig(0.0d));
        ConwayUserAction userAction = new ConwayUserAction();
        ConwayPatternChoice patternChoice = ConwayPatterns.availableChoices(manager.config())
                .getFirst();
        GridCoordinate anchorCoordinate = new GridCoordinate(1, 1);
        int expectedAliveCells = Math.toIntExact(patternChoice.pattern().offsetMap()
                .values()
                .stream()
                .filter(ConwayEntity::isAlive)
                .count());

        userAction.apply(
                manager,
                new ConwayUserActionContext.PlacePattern(patternChoice),
                createSelectedCell(manager, anchorCoordinate.x(), anchorCoordinate.y()));

        assertAll(
                () -> assertEquals(expectedAliveCells, manager.statistics().aliveCells()),
                () -> assertEquals(expectedAliveCells, manager.statistics().changedCells())
        );
    }

    @Test
    void testApplyIgnoresPatternForEdgesOnly() {
        ConwaySimulationManager manager = new ConwaySimulationManager(createConfig(0.0d, NeighborhoodMode.EDGES_ONLY));
        ConwayPatternChoice patternChoice = ConwayPatterns.choices().getFirst();

        new ConwayUserAction().apply(
                manager,
                new ConwayUserActionContext.PlacePattern(patternChoice),
                createSelectedCell(manager, 1, 1));

        assertTrue(manager.currentGridModel().nonDefaultCoordinates().isEmpty());
    }

}
