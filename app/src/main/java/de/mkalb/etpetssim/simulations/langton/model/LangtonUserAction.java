package de.mkalb.etpetssim.simulations.langton.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.model.SimulationUserAction;
import de.mkalb.etpetssim.simulations.langton.model.entity.Ant;
import de.mkalb.etpetssim.simulations.langton.model.entity.LangtonEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonDirectionOptions;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonUserActionContext;
import org.jspecify.annotations.Nullable;

/**
 * User action of Langton's Ant that adds or removes ants.
 */
public final class LangtonUserAction
        implements SimulationUserAction<
        LangtonEntity,
        LangtonGridModel,
        LangtonConfig,
        LangtonStatistics,
        LangtonSimulationManager,
        LangtonUserActionContext> {

    @Override
    public void apply(LangtonSimulationManager manager,
                      LangtonUserActionContext context,
                      @Nullable GridCellView<LangtonEntity> selectedCell) {
        if (selectedCell == null) {
            return;
        }

        var model = manager.currentGridModel();
        var statistics = manager.statistics();
        var coordinate = selectedCell.coordinate();
        var antEntity = model.antModel().getEntity(coordinate);
        switch (context) {
            case LangtonUserActionContext.FixedAction.REMOVE_ANT -> {
                if (antEntity.isAgent()) {
                    model.antModel().setEntityToDefault(coordinate);
                    statistics.adjustAntCells(-1);
                }
            }
            case LangtonUserActionContext.AddAnt addAnt -> {
                var terrainEntity = model.terrainModel().getEntity(coordinate);
                if (!terrainEntity.isUnvisited() || antEntity.isAgent()) {
                    return;
                }
                var direction = addAnt.direction();
                if (!isValidInitialDirection(manager.config(), coordinate, direction)) {
                    return;
                }
                Ant ant = new Ant(direction);
                model.antModel().setEntity(coordinate, ant);
                model.terrainModel().setEntity(coordinate, TerrainConstant.COLOR_1);
                statistics.adjustAntCells(1);
                statistics.adjustVisitedCells(1);
            }
        }
    }

    private boolean isValidInitialDirection(LangtonConfig config,
                                            GridCoordinate coordinate,
                                            CompassDirection direction) {
        return LangtonDirectionOptions.validInitialDirections(config.cellShape(), coordinate).contains(direction);
    }

}
