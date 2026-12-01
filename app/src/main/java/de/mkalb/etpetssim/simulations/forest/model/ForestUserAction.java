package de.mkalb.etpetssim.simulations.forest.model;

import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.simulations.core.model.SimulationUserAction;
import de.mkalb.etpetssim.simulations.core.shared.NoUserActionContext;
import de.mkalb.etpetssim.simulations.forest.model.entity.ForestEntity;
import org.jspecify.annotations.Nullable;

/**
 * User action of the Forest-fire model that cycles a cell from empty to tree to burning tree and back to empty.
 */
public final class ForestUserAction
        implements SimulationUserAction<
        ForestEntity,
        WritableGridModel<ForestEntity>,
        ForestConfig,
        ForestStatistics,
        ForestSimulationManager,
        NoUserActionContext> {

    @Override
    public void apply(ForestSimulationManager manager,
                      NoUserActionContext context,
                      @Nullable GridCellView<ForestEntity> selectedCell) {
        if (selectedCell == null) {
            return;
        }

        var model = manager.currentGridModel();
        var statistics = manager.statistics();
        var coordinate = selectedCell.coordinate();

        switch (model.getEntity(coordinate)) {
            case EMPTY -> {
                model.setEntity(coordinate, ForestEntity.TREE);
                statistics.adjustTreeCells(1);
            }
            case TREE -> {
                model.setEntity(coordinate, ForestEntity.BURNING);
                statistics.adjustTreeCells(-1);
                statistics.adjustBurningCells(1);
            }
            case BURNING -> {
                model.setEntity(coordinate, ForestEntity.EMPTY);
                statistics.adjustBurningCells(-1);
            }
        }
    }

}
