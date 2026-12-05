package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_INITIAL_ENERGY_LOWER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_INITIAL_ENERGY_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_INITIAL_ENERGY_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_INITIAL_ENERGY_UPPER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_MAX_AGE_LOWER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_MAX_AGE_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_MAX_AGE_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_MAX_AGE_UPPER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_METABOLISM_RATE_LOWER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_METABOLISM_RATE_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_METABOLISM_RATE_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_METABOLISM_RATE_UPPER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_VISION_RANGE_LOWER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_VISION_RANGE_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_VISION_RANGE_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.AGENT_VISION_RANGE_UPPER_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.CELL_DISPLAY_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.CELL_EDGE_LENGTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.CELL_SHAPE_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.DEATH_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.GRID_EDGE_BEHAVIOR_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.GRID_HEIGHT_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.GRID_WIDTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.MAX_SUGAR_AMOUNT_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.MAX_SUGAR_AMOUNT_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.MAX_SUGAR_AMOUNT_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.MIN_SUGAR_AMOUNT_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.NEIGHBORHOOD_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_PEAKS_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_PEAKS_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_PEAKS_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_RADIUS_LIMIT_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_RADIUS_LIMIT_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_RADIUS_LIMIT_MIN;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_REGENERATION_RATE_MAX;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints.SUGAR_REGENERATION_RATE_MIN;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SugarConfigTest {

    private static boolean isValidWith(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return values.toConfig().isValid();
    }

    @Test
    void testIsValidAcceptsDefaultConstraints() {
        assertTrue(isValidWith(_ -> {}));
    }

    @Test
    void testIsValidAcceptsSupportedAlternativeSelections() {
        assertTrue(isValidWith(v -> {
            v.cellShape = CellShape.HEXAGON;
            v.gridEdgeBehavior = GridEdgeBehavior.BLOCK_X_WRAP_Y;
            v.deathMode = SugarDeathMode.PERMADEATH;
        }));
    }

    @Test
    void testIsValidAcceptsBoundaryValues() {
        assertAll(
                () -> assertTrue(isValidWith(v -> v.agentPercent = AGENT_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> v.agentPercent = AGENT_PERCENT_MAX)),
                () -> assertTrue(isValidWith(v -> v.sugarPeaks = SUGAR_PEAKS_MIN)),
                () -> assertTrue(isValidWith(v -> v.sugarPeaks = SUGAR_PEAKS_MAX)),
                () -> assertTrue(isValidWith(v -> v.sugarRadiusLimit = SUGAR_RADIUS_LIMIT_MIN)),
                () -> assertTrue(isValidWith(v -> v.sugarRadiusLimit = SUGAR_RADIUS_LIMIT_MAX)),
                () -> assertTrue(isValidWith(v -> v.maxSugarAmount = MAX_SUGAR_AMOUNT_MIN)),
                () -> assertTrue(isValidWith(v -> v.maxSugarAmount = MAX_SUGAR_AMOUNT_MAX)),
                () -> assertTrue(isValidWith(v -> v.agentInitialEnergyLower = AGENT_INITIAL_ENERGY_MIN)),
                () -> assertTrue(isValidWith(v -> v.agentInitialEnergyUpper = AGENT_INITIAL_ENERGY_MAX)),
                () -> assertTrue(isValidWith(v -> v.sugarRegenerationRate = SUGAR_REGENERATION_RATE_MIN)),
                () -> assertTrue(isValidWith(v -> v.sugarRegenerationRate = SUGAR_REGENERATION_RATE_MAX)),
                () -> assertTrue(isValidWith(v -> v.agentMetabolismRateLower = AGENT_METABOLISM_RATE_MIN)),
                () -> assertTrue(isValidWith(v -> v.agentMetabolismRateUpper = AGENT_METABOLISM_RATE_MAX)),
                () -> assertTrue(isValidWith(v -> v.agentVisionRangeLower = AGENT_VISION_RANGE_MIN)),
                () -> assertTrue(isValidWith(v -> v.agentVisionRangeUpper = AGENT_VISION_RANGE_MAX)),
                () -> assertTrue(isValidWith(v -> v.agentMaxAgeLower = AGENT_MAX_AGE_MIN)),
                () -> assertTrue(isValidWith(v -> v.agentMaxAgeUpper = AGENT_MAX_AGE_MAX))
        );
    }

    @Test
    void testIsValidAcceptsEqualLowerAndUpperValues() {
        assertAll(
                () -> assertTrue(isValidWith(v -> v.agentInitialEnergyUpper = v.agentInitialEnergyLower)),
                () -> assertTrue(isValidWith(v -> v.agentMetabolismRateUpper = v.agentMetabolismRateLower)),
                () -> assertTrue(isValidWith(v -> v.agentVisionRangeUpper = v.agentVisionRangeLower)),
                () -> assertTrue(isValidWith(v -> v.agentMaxAgeUpper = v.agentMaxAgeLower))
        );
    }

    @Test
    void testIsValidRejectsUnsupportedCellShape() {
        assertFalse(isValidWith(v -> v.cellShape = CellShape.TRIANGLE));
    }

    @Test
    void testIsValidRejectsUnsupportedGridEdgeBehavior() {
        assertFalse(isValidWith(v -> v.gridEdgeBehavior = GridEdgeBehavior.ABSORB_XY));
    }

    @Test
    void testIsValidRejectsUnsupportedCellDisplayMode() {
        assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.SHAPE_BORDERED));
    }

    @Test
    void testIsValidRejectsUnexpectedNeighborhoodMode() {
        assertFalse(isValidWith(v -> v.neighborhoodMode = NeighborhoodMode.EDGES_AND_VERTICES));
    }

    @Test
    void testIsValidRejectsUnexpectedMinSugarAmount() {
        assertFalse(isValidWith(v -> v.minSugarAmount = MIN_SUGAR_AMOUNT_DEFAULT + 1));
    }

    @Test
    void testIsValidRejectsAgentPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agentPercent = Math.nextDown(AGENT_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> v.agentPercent = Math.nextUp(AGENT_PERCENT_MAX)))
        );
    }

    @Test
    void testIsValidRejectsSugarPeaksOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.sugarPeaks = SUGAR_PEAKS_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.sugarPeaks = SUGAR_PEAKS_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsSugarRadiusLimitOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.sugarRadiusLimit = SUGAR_RADIUS_LIMIT_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.sugarRadiusLimit = SUGAR_RADIUS_LIMIT_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsMaxSugarAmountOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.maxSugarAmount = MAX_SUGAR_AMOUNT_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.maxSugarAmount = MAX_SUGAR_AMOUNT_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsAgentInitialEnergyOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agentInitialEnergyLower = AGENT_INITIAL_ENERGY_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.agentInitialEnergyUpper = AGENT_INITIAL_ENERGY_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsSugarRegenerationRateOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.sugarRegenerationRate = SUGAR_REGENERATION_RATE_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.sugarRegenerationRate = SUGAR_REGENERATION_RATE_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsAgentMetabolismRateOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agentMetabolismRateLower = AGENT_METABOLISM_RATE_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.agentMetabolismRateUpper = AGENT_METABOLISM_RATE_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsAgentVisionRangeOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agentVisionRangeLower = AGENT_VISION_RANGE_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.agentVisionRangeUpper = AGENT_VISION_RANGE_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsAgentMaxAgeOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agentMaxAgeLower = AGENT_MAX_AGE_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.agentMaxAgeUpper = AGENT_MAX_AGE_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsLowerValueAboveUpperValue() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agentInitialEnergyLower = v.agentInitialEnergyUpper + 1)),
                () -> assertFalse(isValidWith(v -> v.agentMetabolismRateLower = v.agentMetabolismRateUpper + 1)),
                () -> assertFalse(isValidWith(v -> v.agentVisionRangeLower = v.agentVisionRangeUpper + 1)),
                () -> assertFalse(isValidWith(v -> v.agentMaxAgeLower = v.agentMaxAgeUpper + 1))
        );
    }

    private static final class ConfigValues {

        CellShape cellShape = CELL_SHAPE_DEFAULT;
        GridEdgeBehavior gridEdgeBehavior = GRID_EDGE_BEHAVIOR_DEFAULT;
        CellDisplayMode cellDisplayMode = CELL_DISPLAY_MODE_DEFAULT;
        double agentPercent = AGENT_PERCENT_DEFAULT;
        int sugarPeaks = SUGAR_PEAKS_DEFAULT;
        int sugarRadiusLimit = SUGAR_RADIUS_LIMIT_DEFAULT;
        int minSugarAmount = MIN_SUGAR_AMOUNT_DEFAULT;
        int maxSugarAmount = MAX_SUGAR_AMOUNT_DEFAULT;
        int agentInitialEnergyLower = AGENT_INITIAL_ENERGY_LOWER_DEFAULT;
        int agentInitialEnergyUpper = AGENT_INITIAL_ENERGY_UPPER_DEFAULT;
        NeighborhoodMode neighborhoodMode = NEIGHBORHOOD_MODE_DEFAULT;
        SugarDeathMode deathMode = DEATH_MODE_DEFAULT;
        int sugarRegenerationRate = SUGAR_REGENERATION_RATE_DEFAULT;
        int agentMetabolismRateLower = AGENT_METABOLISM_RATE_LOWER_DEFAULT;
        int agentMetabolismRateUpper = AGENT_METABOLISM_RATE_UPPER_DEFAULT;
        int agentVisionRangeLower = AGENT_VISION_RANGE_LOWER_DEFAULT;
        int agentVisionRangeUpper = AGENT_VISION_RANGE_UPPER_DEFAULT;
        int agentMaxAgeLower = AGENT_MAX_AGE_LOWER_DEFAULT;
        int agentMaxAgeUpper = AGENT_MAX_AGE_UPPER_DEFAULT;

        SugarConfig toConfig() {
            return new SugarConfig(cellShape, gridEdgeBehavior, GRID_WIDTH_DEFAULT, GRID_HEIGHT_DEFAULT,
                    CELL_EDGE_LENGTH_DEFAULT, cellDisplayMode, 1L, agentPercent, sugarPeaks, sugarRadiusLimit,
                    minSugarAmount, maxSugarAmount, agentInitialEnergyLower, agentInitialEnergyUpper,
                    neighborhoodMode, deathMode, sugarRegenerationRate, agentMetabolismRateLower, agentMetabolismRateUpper,
                    agentVisionRangeLower, agentVisionRangeUpper, agentMaxAgeLower, agentMaxAgeUpper);
        }

    }

}
