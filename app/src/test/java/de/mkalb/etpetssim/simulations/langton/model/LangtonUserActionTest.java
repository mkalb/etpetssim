package de.mkalb.etpetssim.simulations.langton.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.langton.model.entity.Ant;
import de.mkalb.etpetssim.simulations.langton.model.entity.LangtonEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonUserActionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class LangtonUserActionTest {

    private static LangtonConfig createConfig() {
        return createConfig(LangtonConstraints.CELL_SHAPE_DEFAULT);
    }

    private static LangtonConfig createConfig(CellShape cellShape) {
        return new LangtonConfig(
                cellShape,
                LangtonConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                LangtonConstraints.GRID_WIDTH_DEFAULT,
                LangtonConstraints.GRID_HEIGHT_DEFAULT,
                LangtonConstraints.CELL_EDGE_LENGTH_DEFAULT,
                LangtonConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                LangtonConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                LangtonMovementRules.parse((cellShape == CellShape.TRIANGLE) ? "URR"
                        : LangtonConstraints.MOVEMENT_RULES_DEFAULT)
        );
    }

    private static LangtonCell createSelectedCell(LangtonSimulationManager manager, GridCoordinate coordinate) {
        return LangtonCell.from(manager.currentGridModel(), coordinate);
    }

    @Test
    void testApplyAddAntUsesSelectedDirectionOnUnvisitedCell() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig());
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = manager.currentGridModel()
                .terrainModel()
                .filteredCoordinates(e -> e == TerrainConstant.UNVISITED)
                .stream()
                .filter(c -> manager.currentGridModel().antModel().getEntity(c) instanceof NoAgent)
                .findFirst()
                .orElseThrow();
        int antCellsBefore = manager.statistics().antCells();
        int visitedCellsBefore = manager.statistics().visitedCells();

        userAction.apply(
                manager,
                new LangtonUserActionContext.AddAnt(CompassDirection.W),
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertInstanceOf(Ant.class, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(CompassDirection.W,
                        ((Ant) manager.currentGridModel().antModel().getEntity(coordinate)).direction()),
                () -> assertEquals(TerrainConstant.COLOR_1,
                        manager.currentGridModel().terrainModel().getEntity(coordinate)),
                () -> assertEquals(antCellsBefore + 1,manager.statistics().antCells()),
                () -> assertEquals(visitedCellsBefore + 1, manager.statistics().visitedCells())
        );
    }

    @Test
    void testApplyAddAntKeepsTerrainColorOnVisitedCell() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig());
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().terrainModel().setEntity(coordinate, TerrainConstant.COLOR_0);
        int antCellsBefore = manager.statistics().antCells();
        int visitedCellsBefore = manager.statistics().visitedCells();

        userAction.apply(
                manager,
                new LangtonUserActionContext.AddAnt(CompassDirection.W),
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertEquals(CompassDirection.W,
                        assertInstanceOf(Ant.class, manager.currentGridModel().antModel().getEntity(coordinate))
                                .direction()),
                () -> assertEquals(TerrainConstant.COLOR_0,
                        manager.currentGridModel().terrainModel().getEntity(coordinate)),
                () -> assertEquals(antCellsBefore + 1, manager.statistics().antCells()),
                () -> assertEquals(visitedCellsBefore, manager.statistics().visitedCells())
        );
    }

    @Test
    void testApplyAddAntOnCellWithAntDoesNothing() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig());
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = manager.currentGridModel()
                .antModel()
                .filteredCoordinates(LangtonEntity::isAgent)
                .stream()
                .findFirst()
                .orElseThrow();
        LangtonEntity antBefore = manager.currentGridModel().antModel().getEntity(coordinate);
        TerrainConstant terrainBefore = manager.currentGridModel().terrainModel().getEntity(coordinate);
        int antCellsBefore = manager.statistics().antCells();
        int visitedCellsBefore = manager.statistics().visitedCells();

        userAction.apply(
                manager,
                new LangtonUserActionContext.AddAnt(CompassDirection.W),
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertSame(antBefore, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(terrainBefore, manager.currentGridModel().terrainModel().getEntity(coordinate)),
                () -> assertEquals(antCellsBefore, manager.statistics().antCells()),
                () -> assertEquals(visitedCellsBefore, manager.statistics().visitedCells())
        );
    }

    @Test
    void testApplyAddAntUsesValidDirectionForTriangleCellPointingDown() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig(CellShape.TRIANGLE));
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);

        userAction.apply(
                manager,
                new LangtonUserActionContext.AddAnt(CompassDirection.N),
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertTrue(coordinate.isTriangleCellPointingDown()),
                () -> assertInstanceOf(Ant.class, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(CompassDirection.N,
                        ((Ant) manager.currentGridModel().antModel().getEntity(coordinate)).direction())
        );
    }

    @Test
    void testApplyAddAntIgnoresInvalidDirectionForTriangleCellPointingDown() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig(CellShape.TRIANGLE));
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        int antCellsBefore = manager.statistics().antCells();
        int visitedCellsBefore = manager.statistics().visitedCells();

        userAction.apply(
                manager,
                new LangtonUserActionContext.AddAnt(CompassDirection.S),
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertTrue(coordinate.isTriangleCellPointingDown()),
                () -> assertInstanceOf(NoAgent.class, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(antCellsBefore, manager.statistics().antCells()),
                () -> assertEquals(visitedCellsBefore, manager.statistics().visitedCells())
        );
    }

    @Test
    void testApplyAddAntUsesValidDirectionForTriangleCellPointingUp() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig(CellShape.TRIANGLE));
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = new GridCoordinate(1, 0);

        userAction.apply(
                manager,
                new LangtonUserActionContext.AddAnt(CompassDirection.S),
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertFalse(coordinate.isTriangleCellPointingDown()),
                () -> assertInstanceOf(Ant.class, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(CompassDirection.S,
                        ((Ant) manager.currentGridModel().antModel().getEntity(coordinate)).direction())
        );
    }

    @Test
    void testApplyRemoveAntRemovesSelectedAntCell() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig());
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = manager.currentGridModel()
                .antModel()
                .filteredCoordinates(LangtonEntity::isAgent)
                .stream()
                .findFirst()
                .orElseThrow();
        int antCellsBefore = manager.statistics().antCells();
        int visitedCellsBefore = manager.statistics().visitedCells();

        userAction.apply(
                manager,
                LangtonUserActionContext.FixedAction.REMOVE_ANT,
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertInstanceOf(NoAgent.class, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(antCellsBefore - 1, manager.statistics().antCells()),
                () -> assertEquals(visitedCellsBefore, manager.statistics().visitedCells())
        );
    }

    @Test
    void testApplyRemoveAntOnCellWithoutAntDoesNothing() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createConfig());
        LangtonUserAction userAction = new LangtonUserAction();
        GridCoordinate coordinate = manager.currentGridModel()
                .terrainModel()
                .filteredCoordinates(TerrainConstant::isUnvisited)
                .stream()
                .findFirst()
                .orElseThrow();
        int antCellsBefore = manager.statistics().antCells();
        int visitedCellsBefore = manager.statistics().visitedCells();

        userAction.apply(
                manager,
                LangtonUserActionContext.FixedAction.REMOVE_ANT,
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertInstanceOf(NoAgent.class, manager.currentGridModel().antModel().getEntity(coordinate)),
                () -> assertEquals(antCellsBefore, manager.statistics().antCells()),
                () -> assertEquals(visitedCellsBefore, manager.statistics().visitedCells())
        );
    }

}
