package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.simulations.core.model.SimulationUserAction;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.sugar.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarAddSugarLevel;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarUserActionContext;
import org.jspecify.annotations.Nullable;

/**
 * User action of Sugarscape that adds or removes sugar.
 */
public final class SugarUserAction
        implements SimulationUserAction<
        SugarEntity,
        SugarGridModel,
        SugarConfig,
        SugarStatistics,
        SugarSimulationManager,
        SugarUserActionContext> {

    @Override
    public void apply(SugarSimulationManager manager,
                      SugarUserActionContext context,
                      @Nullable GridCellView<SugarEntity> selectedCell) {
        if (selectedCell == null) {
            return;
        }

        var model = manager.currentGridModel();
        var statistics = manager.statistics();
        var coordinate = selectedCell.coordinate();

        switch (context) {
            case SugarUserActionContext.FixedAction fixedAction ->
                    applyFixedAction(model, statistics, coordinate, fixedAction);
            case SugarUserActionContext.AddSugar addSugar ->
                    applyAddSugar(manager, model, statistics, coordinate, addSugar.level());
        }
    }

    private void applyFixedAction(SugarGridModel model,
                                  SugarStatistics statistics,
                                  GridCoordinate coordinate,
                                  SugarUserActionContext.FixedAction fixedAction) {
        switch (fixedAction) {
            case REMOVE_SUGAR -> {
                ResourceEntity resourceEntity = model.resourceModel().getEntity(coordinate);
                if (resourceEntity.isNotEmpty()) {
                    model.resourceModel().setEntity(coordinate, NoResource.NO_RESOURCE);
                    statistics.adjustResourceCells(-1);
                    statistics.adjustTotalSugar(-sugarAmountOf(resourceEntity));
                }
            }
        }
    }

    private void applyAddSugar(SugarSimulationManager manager,
                               SugarGridModel model,
                               SugarStatistics statistics,
                               GridCoordinate coordinate,
                               SugarAddSugarLevel addSugarLevel) {
        // The level sets the capacity of the cell, which starts full like the cells of the initial landscape.
        int sugarCapacity = addSugarLevel.computeSugarAmount(manager.config().maxSugarAmount());
        ResourceEntity currentResourceEntity = model.resourceModel().getEntity(coordinate);
        model.resourceModel().setEntity(coordinate, new Sugar(sugarCapacity, sugarCapacity));
        if (currentResourceEntity.isEmpty()) {
            statistics.adjustResourceCells(1);
        }
        statistics.adjustTotalSugar(sugarCapacity - sugarAmountOf(currentResourceEntity));
    }

    private int sugarAmountOf(ResourceEntity resourceEntity) {
        return (resourceEntity instanceof Sugar sugar) ? sugar.currentAmount() : 0;
    }

}
