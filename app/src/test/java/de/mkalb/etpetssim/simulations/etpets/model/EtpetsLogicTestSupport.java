package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;

final class EtpetsLogicTestSupport {

    static final double MOVEMENT_COST_MODIFIER = 1.0d;
    static final int REPRODUCTION_MIN_ENERGY = 60;
    static final int REPRODUCTION_COOLDOWN = 200;

    private EtpetsLogicTestSupport() {
    }

    static EtpetsGridModel createGridModel() {
        return createGridModel(CellShape.SQUARE);
    }

    static EtpetsGridModel createHexagonGridModel() {
        return createGridModel(CellShape.HEXAGON);
    }

    private static EtpetsGridModel createGridModel(CellShape cellShape) {
        GridStructure structure = new GridStructure(new GridTopology(cellShape, GridEdgeBehavior.BLOCK_XY),
                new GridSize(8, 8));
        return new EtpetsGridModel(structure,
                new SparseGridModel<>(structure, TerrainConstant.GROUND),
                new SparseGridModel<>(structure, NoResource.NO_RESOURCE),
                new SparseGridModel<>(structure, NoAgent.NO_AGENT));
    }

    static EtpetsConfig createConfig() {
        return createConfig(EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT,
                EtpetsConstraints.FERTILITY_AGE_DEFAULT,
                EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT);
    }

    static EtpetsConfig createConfig(double mutationChancePerTrait, int fertilityAge, int agingEffectsAge) {
        return new EtpetsConfig(
                EtpetsConstraints.CELL_SHAPE_DEFAULT,
                EtpetsConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                EtpetsConstraints.GRID_WIDTH_DEFAULT,
                EtpetsConstraints.GRID_HEIGHT_DEFAULT,
                EtpetsConstraints.CELL_EDGE_LENGTH_DEFAULT,
                EtpetsConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                EtpetsConstraints.ROCK_PERCENT_DEFAULT,
                EtpetsConstraints.WATER_PERCENT_DEFAULT,
                EtpetsConstraints.PLANT_PERCENT_DEFAULT,
                EtpetsConstraints.INSECT_PERCENT_DEFAULT,
                EtpetsConstraints.PET_COUNT_DEFAULT,
                EtpetsConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                mutationChancePerTrait,
                fertilityAge,
                agingEffectsAge);
    }

    static PetTraits createTraits() {
        return new PetTraits(
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                MOVEMENT_COST_MODIFIER,
                REPRODUCTION_MIN_ENERGY,
                REPRODUCTION_COOLDOWN);
    }

    static Pet createPet(int stepIndexOfBirth, int currentEnergy) {
        return createPet(1, stepIndexOfBirth, currentEnergy);
    }

    static Pet createPet(int id, int stepIndexOfBirth, int currentEnergy) {
        return new Pet(
                id,
                null,
                null,
                stepIndexOfBirth,
                currentEnergy,
                EtpetsBalance.PET_REPRODUCTION_COOLDOWN_REMAINING_MIN,
                createTraits());
    }

}
