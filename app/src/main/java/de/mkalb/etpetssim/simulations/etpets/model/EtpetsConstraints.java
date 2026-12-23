package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;

import java.util.List;

/**
 * Defaults, limits, and allowed values of the Extraterrestrial pets configuration.
 */
public final class EtpetsConstraints {

    // Structure
    public static final CellShape CELL_SHAPE_DEFAULT = CellShape.HEXAGON;
    public static final List<CellShape> CELL_SHAPE_VALUES = List.of(
            CELL_SHAPE_DEFAULT);
    public static final GridEdgeBehavior GRID_EDGE_BEHAVIOR_DEFAULT = GridEdgeBehavior.BLOCK_XY;
    public static final List<GridEdgeBehavior> GRID_EDGE_BEHAVIOR_VALUES = List.of(
            GRID_EDGE_BEHAVIOR_DEFAULT);
    public static final int GRID_WIDTH_DEFAULT = 50;
    public static final int GRID_WIDTH_MIN = 20;
    public static final int GRID_WIDTH_MAX = 200;
    public static final int GRID_WIDTH_STEP = GridTopology.HEXAGON_MAX_REQUIRED_WIDTH_MULTIPLE;
    public static final int GRID_HEIGHT_DEFAULT = 20;
    public static final int GRID_HEIGHT_MIN = 20;
    public static final int GRID_HEIGHT_MAX = 200;
    public static final int GRID_HEIGHT_STEP = GridTopology.HEXAGON_MAX_REQUIRED_HEIGHT_MULTIPLE;

    // Layout
    public static final int CELL_EDGE_LENGTH_DEFAULT = 12;
    public static final int CELL_EDGE_LENGTH_MIN = 10;
    public static final int CELL_EDGE_LENGTH_MAX = 50;
    public static final CellDisplayMode CELL_DISPLAY_MODE_DEFAULT = CellDisplayMode.CIRCLE_BORDERED;
    public static final List<CellDisplayMode> CELL_DISPLAY_MODE_VALUES = List.of(
            CELL_DISPLAY_MODE_DEFAULT);

    // Initialization
    public static final String SEED_DEFAULT = "";
    public static final double ROCK_PERCENT_DEFAULT = 0.01d;
    public static final double ROCK_PERCENT_MIN = 0.0d;
    public static final double ROCK_PERCENT_MAX = 0.5d;
    public static final double WATER_PERCENT_DEFAULT = 0.02d;
    public static final double WATER_PERCENT_MIN = 0.0d;
    public static final double WATER_PERCENT_MAX = 0.5d;
    public static final double PLANT_PERCENT_DEFAULT = 0.05d;
    public static final double PLANT_PERCENT_MIN = 0.0d;
    public static final double PLANT_PERCENT_MAX = 0.5d;
    public static final double INSECT_PERCENT_DEFAULT = 0.01d;
    public static final double INSECT_PERCENT_MIN = 0.0d;
    public static final double INSECT_PERCENT_MAX = 0.5d;
    public static final double COMBINED_PERCENT_MAX = 0.5d;
    public static final int PET_COUNT_DEFAULT = 10;
    public static final int PET_COUNT_MIN = 0;
    public static final int PET_COUNT_MAX = 100;
    public static final int PET_COUNT_STEP = 1;

    // Rules
    public static final NeighborhoodMode NEIGHBORHOOD_MODE_DEFAULT = NeighborhoodMode.EDGES_ONLY;
    public static final double MUTATION_CHANCE_PER_TRAIT_DEFAULT = 0.08d;
    public static final double MUTATION_CHANCE_PER_TRAIT_MIN = 0.0d;
    public static final double MUTATION_CHANCE_PER_TRAIT_MAX = 0.5d;
    public static final int FERTILITY_AGE_DEFAULT = 400;
    public static final int FERTILITY_AGE_MIN = 50;
    public static final int FERTILITY_AGE_MAX = 2_000;
    public static final int FERTILITY_AGE_STEP = 50;
    public static final int AGING_EFFECTS_AGE_DEFAULT = 4_000;
    public static final int AGING_EFFECTS_AGE_MIN = 500;
    public static final int AGING_EFFECTS_AGE_MAX = 20_000;
    public static final int AGING_EFFECTS_AGE_STEP = 500;

    private EtpetsConstraints() {
    }

}
