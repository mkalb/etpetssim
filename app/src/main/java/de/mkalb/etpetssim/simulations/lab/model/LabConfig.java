package de.mkalb.etpetssim.simulations.lab.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.model.SimulationConfig;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.lab.shared.LabBaseLayer;
import de.mkalb.etpetssim.simulations.lab.shared.LabCellText;
import de.mkalb.etpetssim.simulations.lab.shared.LabColorMode;
import de.mkalb.etpetssim.simulations.lab.shared.LabDistribution;
import de.mkalb.etpetssim.simulations.lab.shared.LabGridBackground;
import de.mkalb.etpetssim.simulations.lab.shared.LabGridModelType;
import de.mkalb.etpetssim.simulations.lab.shared.LabPattern;

import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.BASE_LAYER_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_DISPLAY_MODE_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_SHAPE_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_TEXT_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.COLOR_MODE_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.DISTRIBUTION_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_BACKGROUND_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_EDGE_BEHAVIOR_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_MODEL_TYPE_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.HIGHLIGHTED_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.HIGHLIGHTED_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.PATTERN_VALUES;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.TEST_INTERVAL_MAX;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.TEST_INTERVAL_MIN;

/**
 * Immutable configuration of the Simulation lab.
 *
 * <p>The components are grouped into structure, layout, initialization, and rules. Instances are created
 * from unvalidated input; check them with {@link #isValid()} before passing them to the model.
 *
 * @param cellShape          the configured cell shape
 * @param gridEdgeBehavior   the configured grid edge behavior
 * @param gridWidth          the grid width in cells
 * @param gridHeight         the grid height in cells
 * @param gridModelType      the implementation of the grid model
 * @param cellEdgeLength     the rendered cell edge length in pixels
 * @param cellDisplayMode    the cell display mode used by the UI
 * @param colorMode          the color rendering mode
 * @param baseLayer          the content of the base layer, independent of the model
 * @param cellText           the visibility of the texts of the base layer
 * @param gridBackground     the visibility of the grid background
 * @param seed               the random seed used for initialization
 * @param distribution       the distribution of the highlighted cells at the start
 * @param highlightedPercent the share of highlighted cells as a fraction of all cells, used by the random
 *                           distributions
 * @param pattern            the pattern of highlighted cells, used by {@link LabDistribution#PATTERN}
 * @param testIntervalLower  the lower value of the test interval; it only demonstrates the interval input
 * @param testIntervalUpper  the upper value of the test interval, not less than {@code testIntervalLower}
 * @param neighborhoodMode   the neighborhood mode used for highlighting and inspection
 */
public record LabConfig(
        // Structure
        CellShape cellShape,
        GridEdgeBehavior gridEdgeBehavior,
        int gridWidth,
        int gridHeight,
        LabGridModelType gridModelType,
        // Layout
        double cellEdgeLength,
        CellDisplayMode cellDisplayMode,
        LabColorMode colorMode,
        LabBaseLayer baseLayer,
        LabCellText cellText,
        LabGridBackground gridBackground,
        // Initialization
        long seed,
        LabDistribution distribution,
        double highlightedPercent,
        LabPattern pattern,
        int testIntervalLower,
        int testIntervalUpper,
        // Rules
        NeighborhoodMode neighborhoodMode)
        implements SimulationConfig {

    /**
     * Validates the common simulation settings and the Lab-specific selections and ranges.
     *
     * @return {@code true} if this configuration is valid, otherwise {@code false}
     */
    @Override
    public boolean isValid() {
        return isBaseValid()
                && hasAllowedCoreSelections(CELL_SHAPE_VALUES, GRID_EDGE_BEHAVIOR_VALUES, CELL_DISPLAY_MODE_VALUES)
                && isAllowedSelection(gridModelType, GRID_MODEL_TYPE_VALUES)
                && isAllowedSelection(colorMode, COLOR_MODE_VALUES)
                && isAllowedSelection(baseLayer, BASE_LAYER_VALUES)
                && isAllowedSelection(cellText, CELL_TEXT_VALUES)
                && isAllowedSelection(gridBackground, GRID_BACKGROUND_VALUES)
                && isAllowedSelection(distribution, DISTRIBUTION_VALUES)
                && isAllowedSelection(pattern, PATTERN_VALUES)
                && hasValidRanges();
    }

    private boolean hasValidRanges() {
        return isInRangeDouble(highlightedPercent, HIGHLIGHTED_PERCENT_MIN, HIGHLIGHTED_PERCENT_MAX)
                && isInRangeInt(testIntervalLower, TEST_INTERVAL_MIN, TEST_INTERVAL_MAX)
                && isInRangeInt(testIntervalUpper, TEST_INTERVAL_MIN, TEST_INTERVAL_MAX)
                && (testIntervalLower <= testIntervalUpper);
    }

}
