package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.simulations.core.model.SimulationUserAction;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainEntity;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsResourceChoice;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsTerrainChoice;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsUserActionContext;
import org.jspecify.annotations.Nullable;

/**
 * User action of Extraterrestrial pets that sets the terrain or the resource of a cell, or removes its pet or egg.
 */
public final class EtpetsUserAction
        implements SimulationUserAction<
        EtpetsEntity,
        EtpetsGridModel,
        EtpetsConfig,
        EtpetsStatistics,
        EtpetsSimulationManager,
        EtpetsUserActionContext> {

    @Override
    public void apply(EtpetsSimulationManager manager,
                      EtpetsUserActionContext context,
                      @Nullable GridCellView<EtpetsEntity> selectedCell) {
        if (selectedCell == null) {
            return;
        }

        var model = manager.currentGridModel();
        GridCoordinate coordinate = selectedCell.coordinate();

        switch (context) {
            case EtpetsUserActionContext.FixedAction fixedAction ->
                    applyFixedAction(model, manager.statistics(), coordinate, fixedAction);
            case EtpetsUserActionContext.SetTerrain setTerrain ->
                    applySetTerrain(model, coordinate, setTerrain.terrainChoice());
            case EtpetsUserActionContext.SetResource setResource ->
                    applySetResource(model, coordinate, setResource.resourceChoice());
        }
    }

    private void applyFixedAction(EtpetsGridModel model,
                                  EtpetsStatistics statistics,
                                  GridCoordinate coordinate,
                                  EtpetsUserActionContext.FixedAction fixedAction) {
        switch (fixedAction) {
            case REMOVE_AGENT -> applyRemoveAgent(model, statistics, coordinate);
        }
    }

    private void applyRemoveAgent(EtpetsGridModel model,
                                  EtpetsStatistics statistics,
                                  GridCoordinate coordinate) {
        // A removed agent is not counted as a death; a dead pet is no longer counted as an active pet.
        switch (model.agentModel().getEntity(coordinate)) {
            case Pet pet -> {
                if (!pet.isDead()) {
                    statistics.adjustActivePetCells(-1);
                }
            }
            case PetEgg _ -> statistics.adjustEggCells(-1);
            case NoAgent _ -> {
                return;
            }
        }
        model.agentModel().setEntityToDefault(coordinate);
    }

    private void applySetTerrain(EtpetsGridModel model,
                                 GridCoordinate coordinate,
                                 EtpetsTerrainChoice terrainChoice) {
        if (model.resourceModel().getEntity(coordinate).isNotEmpty()
                || model.agentModel().getEntity(coordinate).isNotEmpty()) {
            return;
        }
        model.terrainModel().setEntity(coordinate, toTerrainEntity(terrainChoice));
    }

    private void applySetResource(EtpetsGridModel model,
                                  GridCoordinate coordinate,
                                  EtpetsResourceChoice resourceChoice) {
        if ((model.terrainModel().getEntity(coordinate) != TerrainConstant.GROUND)
                || model.agentModel().getEntity(coordinate).isNotEmpty()) {
            return;
        }
        model.resourceModel().setEntity(coordinate, toResourceEntity(resourceChoice));
    }

    private TerrainEntity toTerrainEntity(EtpetsTerrainChoice terrainChoice) {
        return switch (terrainChoice) {
            case GROUND -> TerrainConstant.GROUND;
            case ROCK -> TerrainConstant.ROCK;
            case WATER -> TerrainConstant.WATER;
        };
    }

    private ResourceEntity toResourceEntity(EtpetsResourceChoice resourceChoice) {
        return switch (resourceChoice) {
            case NONE -> NoResource.NO_RESOURCE;
            case PLANT -> new Plant(
                    EtpetsBalance.PLANT_MAX_AMOUNT_MAX,
                    EtpetsBalance.PLANT_MAX_AMOUNT_MAX,
                    EtpetsBalance.PLANT_REGENERATION_PER_STEP_BASE);
            case INSECT -> new Insect(
                    EtpetsBalance.INSECT_MAX_AMOUNT_MAX,
                    EtpetsBalance.INSECT_MAX_AMOUNT_MAX,
                    EtpetsBalance.INSECT_REGENERATION_PER_STEP_BASE);
        };
    }

}
