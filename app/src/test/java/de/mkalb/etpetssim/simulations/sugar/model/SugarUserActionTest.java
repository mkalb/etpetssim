package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.sugar.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarAddSugarLevel;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarUserActionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

final class SugarUserActionTest {

    private static SugarConfig createConfig() {
        return new SugarConfig(
                SugarConstraints.CELL_SHAPE_DEFAULT,
                SugarConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                SugarConstraints.GRID_WIDTH_DEFAULT,
                SugarConstraints.GRID_HEIGHT_DEFAULT,
                SugarConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SugarConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0.0d,
                1,
                SugarConstraints.SUGAR_BAND_WIDTH_DEFAULT,
                SugarConstraints.MAX_SUGAR_AMOUNT_DEFAULT,
                SugarConstraints.AGENT_INITIAL_ENERGY_LOWER_DEFAULT,
                SugarConstraints.AGENT_INITIAL_ENERGY_UPPER_DEFAULT,
                SugarConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                SugarConstraints.DEATH_MODE_DEFAULT,
                SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT,
                SugarConstraints.AGENT_METABOLISM_RATE_LOWER_DEFAULT,
                SugarConstraints.AGENT_METABOLISM_RATE_UPPER_DEFAULT,
                SugarConstraints.AGENT_VISION_RANGE_LOWER_DEFAULT,
                SugarConstraints.AGENT_VISION_RANGE_UPPER_DEFAULT,
                SugarConstraints.AGENT_MAX_AGE_LOWER_DEFAULT,
                SugarConstraints.AGENT_MAX_AGE_UPPER_DEFAULT
        );
    }

    @Test
    void testApplyAddSugarAddsResourceWithSelectedLevel() {
        SugarSimulationManager manager = new SugarSimulationManager(createConfig());
        SugarUserAction userAction = new SugarUserAction();
        GridCoordinate coordinate = manager.currentGridModel()
                .resourceModel()
                .filteredCoordinates(ResourceEntity::isEmpty)
                .stream()
                .findFirst()
                .orElseThrow();
        int resourceCellsBefore = manager.statistics().resourceCells();

        userAction.apply(
                manager,
                new SugarUserActionContext.AddSugar(SugarAddSugarLevel.LOW),
                SugarCell.from(manager.currentGridModel(), coordinate));

        ResourceEntity resourceEntity = manager.currentGridModel().resourceModel().getEntity(coordinate);
        Sugar sugar = assertInstanceOf(Sugar.class, resourceEntity);
        int expectedAmount = SugarAddSugarLevel.LOW.computeSugarAmount(manager.config().maxSugarAmount());
        assertAll(
                () -> assertEquals(expectedAmount, sugar.maxAmount()),
                () -> assertEquals(expectedAmount, sugar.currentAmount()),
                () -> assertEquals(resourceCellsBefore + 1, manager.statistics().resourceCells()),
                () -> assertEquals(SugarCensus.from(manager.currentGridModel()).totalSugar(),
                        manager.statistics().totalSugar())
        );
    }

    @Test
    void testApplyAddSugarReplacesExistingSugar() {
        SugarSimulationManager manager = new SugarSimulationManager(createConfig());
        SugarUserAction userAction = new SugarUserAction();
        int expectedAmount = SugarAddSugarLevel.LOW.computeSugarAmount(manager.config().maxSugarAmount());
        GridCoordinate coordinate = manager.currentGridModel()
                .resourceModel()
                .filteredCoordinates(entity -> (entity instanceof Sugar sugar)
                        && (sugar.currentAmount() > expectedAmount))
                .stream()
                .findFirst()
                .orElseThrow();
        Sugar oldSugar = (Sugar) manager.currentGridModel().resourceModel().getEntity(coordinate);
        int oldAmount = oldSugar.currentAmount();
        int resourceCellsBefore = manager.statistics().resourceCells();
        int totalSugarBefore = manager.statistics().totalSugar();

        userAction.apply(
                manager,
                new SugarUserActionContext.AddSugar(SugarAddSugarLevel.LOW),
                SugarCell.from(manager.currentGridModel(), coordinate));

        Sugar sugar = assertInstanceOf(Sugar.class,
                manager.currentGridModel().resourceModel().getEntity(coordinate));
        assertAll(
                () -> assertEquals(expectedAmount, sugar.maxAmount()),
                () -> assertEquals(expectedAmount, sugar.currentAmount()),
                () -> assertEquals(resourceCellsBefore, manager.statistics().resourceCells()),
                () -> assertEquals((totalSugarBefore - oldAmount) + expectedAmount, manager.statistics().totalSugar()),
                () -> assertEquals(SugarCensus.from(manager.currentGridModel()).totalSugar(),
                        manager.statistics().totalSugar())
        );
    }

    @Test
    void testApplyRemoveSugarRemovesSelectedResourceCell() {
        SugarSimulationManager manager = new SugarSimulationManager(createConfig());
        SugarUserAction userAction = new SugarUserAction();
        GridCoordinate coordinate = manager.currentGridModel()
                .resourceModel()
                .filteredCoordinates(ResourceEntity::isNotEmpty)
                .stream()
                .findFirst()
                .orElseThrow();
        int resourceCellsBefore = manager.statistics().resourceCells();

        userAction.apply(
                manager,
                SugarUserActionContext.FixedAction.REMOVE_SUGAR,
                SugarCell.from(manager.currentGridModel(), coordinate));

        assertAll(
                () -> assertSame(NoResource.NO_RESOURCE,
                        manager.currentGridModel().resourceModel().getEntity(coordinate)),
                () -> assertEquals(resourceCellsBefore - 1, manager.statistics().resourceCells()),
                () -> assertEquals(SugarCensus.from(manager.currentGridModel()).totalSugar(),
                        manager.statistics().totalSugar())
        );
    }

}
