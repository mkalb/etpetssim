package de.mkalb.etpetssim.simulations.conway.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.support.GridPattern;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayUserActionContext;
import de.mkalb.etpetssim.simulations.core.model.SimulationUserAction;
import org.jspecify.annotations.Nullable;

/**
 * User action of Conway's Game of Life that clears the grid, toggles a cell, or places a pattern.
 */
public final class ConwayUserAction
        implements SimulationUserAction<
        ConwayEntity,
        WritableGridModel<ConwayEntity>,
        ConwayConfig,
        ConwayStatistics,
        ConwaySimulationManager,
        ConwayUserActionContext> {

    @Override
    public void apply(ConwaySimulationManager manager,
                      ConwayUserActionContext context,
                      @Nullable GridCellView<ConwayEntity> selectedCell) {
        var model = manager.currentGridModel();
        var statistics = manager.statistics();

        switch (context) {
            case ConwayUserActionContext.FixedAction fixedAction ->
                    applyFixedAction(model, statistics, selectedCell, fixedAction);
            case ConwayUserActionContext.PlacePattern placePattern -> {
                if (selectedCell == null) {
                    return;
                }
                ConwayConfig config = manager.config();
                if (!placePattern.patternChoice().isAvailableFor(config.cellShape(), config.neighborhoodMode(),
                        config.transitionRules())) {
                    return;
                }
                applyPattern(model, statistics, selectedCell.coordinate(), placePattern.patternChoice().pattern());
            }
        }
    }

    private void applyFixedAction(WritableGridModel<ConwayEntity> model,
                                  ConwayStatistics statistics,
                                  @Nullable GridCellView<ConwayEntity> selectedCell,
                                  ConwayUserActionContext.FixedAction fixedAction) {
        switch (fixedAction) {
            case CLEAR_GRID -> applyClearGrid(model, statistics);
            case TOGGLE_CELL -> {
                if (selectedCell == null) {
                    return;
                }

                var coordinate = selectedCell.coordinate();
                var entity = model.getEntity(coordinate);
                ConwayEntity newEntity = entity.isDead() ? ConwayEntity.ALIVE : ConwayEntity.DEAD;
                model.setEntity(coordinate, newEntity);
                statistics.adjustAliveCells(entity.isDead() ? 1 : -1);
                statistics.adjustChangedCells(1);
            }
        }
    }

    private void applyClearGrid(WritableGridModel<ConwayEntity> model,
                                ConwayStatistics statistics) {
        int clearedAliveCells = Math.toIntExact(model.countEntities(ConwayEntity::isAlive));
        if (clearedAliveCells == 0) {
            return;
        }
        model.clear();
        statistics.adjustAliveCells(-clearedAliveCells);
        statistics.adjustChangedCells(clearedAliveCells);
    }

    private void applyPattern(WritableGridModel<ConwayEntity> model,
                              ConwayStatistics statistics,
                              GridCoordinate anchorCoordinate,
                              GridPattern<ConwayEntity> pattern) {
        var offsetMap = pattern.offsetMap();
        if (!canPlacePatternAt(model, anchorCoordinate, pattern)) {
            return;
        }

        int aliveDelta = 0;
        int changedCellsDelta = 0;
        for (var entry : offsetMap.entrySet()) {
            GridCoordinate targetCoordinate = anchorCoordinate.offset(entry.getKey());
            ConwayEntity oldEntity = model.getEntity(targetCoordinate);
            ConwayEntity newEntity = entry.getValue();
            if (oldEntity != newEntity) {
                aliveDelta += newEntity.isAlive() ? 1 : -1;
                changedCellsDelta++;
            }
        }

        for (var entry : offsetMap.entrySet()) {
            model.setEntity(anchorCoordinate.offset(entry.getKey()), entry.getValue());
        }

        if (changedCellsDelta > 0) {
            statistics.adjustAliveCells(aliveDelta);
            statistics.adjustChangedCells(changedCellsDelta);
        }
    }

    private boolean canPlacePatternAt(WritableGridModel<ConwayEntity> model,
                                      GridCoordinate anchorCoordinate,
                                      GridPattern<ConwayEntity> pattern) {
        for (var offset : pattern.offsetMap().keySet()) {
            if (!model.isCoordinateValid(anchorCoordinate.offset(offset))) {
                return false;
            }
        }
        return true;
    }

}
