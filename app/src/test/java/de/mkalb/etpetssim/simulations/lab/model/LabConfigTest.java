package de.mkalb.etpetssim.simulations.lab.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.lab.shared.LabBaseLayer;
import de.mkalb.etpetssim.simulations.lab.shared.LabCellText;
import de.mkalb.etpetssim.simulations.lab.shared.LabColorMode;
import de.mkalb.etpetssim.simulations.lab.shared.LabDistribution;
import de.mkalb.etpetssim.simulations.lab.shared.LabGridBackground;
import de.mkalb.etpetssim.simulations.lab.shared.LabGridModelType;
import de.mkalb.etpetssim.simulations.lab.shared.LabPattern;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.BASE_LAYER_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_DISPLAY_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_EDGE_LENGTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_SHAPE_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.CELL_TEXT_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.COLOR_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.DISTRIBUTION_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_BACKGROUND_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_EDGE_BEHAVIOR_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_HEIGHT_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_HEIGHT_MAX;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_HEIGHT_MIN;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_MODEL_TYPE_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_WIDTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_WIDTH_MAX;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.GRID_WIDTH_MIN;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.HIGHLIGHTED_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.HIGHLIGHTED_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.HIGHLIGHTED_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.NEIGHBORHOOD_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.PATTERN_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.TEST_INTERVAL_LOWER_DEFAULT;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.TEST_INTERVAL_MAX;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.TEST_INTERVAL_MIN;
import static de.mkalb.etpetssim.simulations.lab.model.LabConstraints.TEST_INTERVAL_UPPER_DEFAULT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class LabConfigTest {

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
            v.cellShape = CellShape.SQUARE;
            v.gridEdgeBehavior = GridEdgeBehavior.BLOCK_X_WRAP_Y;
            v.gridModelType = LabGridModelType.ARRAY;
            v.cellDisplayMode = CellDisplayMode.CIRCLE;
            v.colorMode = LabColorMode.GRAYSCALE;
            v.baseLayer = LabBaseLayer.PAINTER_TEST;
            v.cellText = LabCellText.HIDDEN;
            v.gridBackground = LabGridBackground.HIDDEN;
            v.distribution = LabDistribution.PATTERN;
            v.pattern = LabPattern.MIRRORS;
            v.neighborhoodMode = NeighborhoodMode.EDGES_ONLY;
        }));
    }

    @Test
    void testIsValidAcceptsBoundaryValues() {
        assertAll(
                () -> assertTrue(isValidWith(v -> v.highlightedPercent = HIGHLIGHTED_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> v.highlightedPercent = HIGHLIGHTED_PERCENT_MAX)),
                () -> assertTrue(isValidWith(v -> {
                    v.gridWidth = GRID_WIDTH_MIN;
                    v.gridHeight = GRID_HEIGHT_MIN;
                })),
                () -> assertTrue(isValidWith(v -> {
                    v.gridWidth = GRID_WIDTH_MAX;
                    v.gridHeight = GRID_HEIGHT_MAX;
                })),
                () -> assertTrue(isValidWith(v -> {
                    v.testIntervalLower = TEST_INTERVAL_MIN;
                    v.testIntervalUpper = TEST_INTERVAL_MAX;
                })),
                () -> assertTrue(isValidWith(v -> {
                    v.testIntervalLower = TEST_INTERVAL_MIN;
                    v.testIntervalUpper = TEST_INTERVAL_MIN;
                })),
                () -> assertTrue(isValidWith(v -> {
                    v.testIntervalLower = TEST_INTERVAL_MAX;
                    v.testIntervalUpper = TEST_INTERVAL_MAX;
                }))
        );
    }

    @Test
    void testIsValidRejectsUnsupportedCellDisplayMode() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.EMOJI)),
                () -> assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.SYMBOL))
        );
    }

    @Test
    void testIsValidRejectsGridSizeOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.gridWidth = GRID_WIDTH_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.gridHeight = GRID_HEIGHT_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.gridWidth = GRID_WIDTH_MAX + 1)),
                () -> assertFalse(isValidWith(v -> v.gridHeight = GRID_HEIGHT_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsHighlightedPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.highlightedPercent = Math.nextDown(HIGHLIGHTED_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> v.highlightedPercent = Math.nextUp(HIGHLIGHTED_PERCENT_MAX)))
        );
    }

    @Test
    void testIsValidRejectsTestIntervalOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.testIntervalLower = TEST_INTERVAL_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.testIntervalUpper = TEST_INTERVAL_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsTestIntervalLowerAboveUpper() {
        assertFalse(isValidWith(v -> {
            v.testIntervalLower = TEST_INTERVAL_UPPER_DEFAULT;
            v.testIntervalUpper = TEST_INTERVAL_UPPER_DEFAULT - 1;
        }));
    }

    private static final class ConfigValues {

        CellShape cellShape = CELL_SHAPE_DEFAULT;
        GridEdgeBehavior gridEdgeBehavior = GRID_EDGE_BEHAVIOR_DEFAULT;
        int gridWidth = GRID_WIDTH_DEFAULT;
        int gridHeight = GRID_HEIGHT_DEFAULT;
        LabGridModelType gridModelType = GRID_MODEL_TYPE_DEFAULT;
        CellDisplayMode cellDisplayMode = CELL_DISPLAY_MODE_DEFAULT;
        LabColorMode colorMode = COLOR_MODE_DEFAULT;
        LabBaseLayer baseLayer = BASE_LAYER_DEFAULT;
        LabCellText cellText = CELL_TEXT_DEFAULT;
        LabGridBackground gridBackground = GRID_BACKGROUND_DEFAULT;
        LabDistribution distribution = DISTRIBUTION_DEFAULT;
        double highlightedPercent = HIGHLIGHTED_PERCENT_DEFAULT;
        LabPattern pattern = PATTERN_DEFAULT;
        int testIntervalLower = TEST_INTERVAL_LOWER_DEFAULT;
        int testIntervalUpper = TEST_INTERVAL_UPPER_DEFAULT;
        NeighborhoodMode neighborhoodMode = NEIGHBORHOOD_MODE_DEFAULT;

        LabConfig toConfig() {
            return new LabConfig(cellShape, gridEdgeBehavior, gridWidth, gridHeight, gridModelType,
                    CELL_EDGE_LENGTH_DEFAULT, cellDisplayMode, colorMode, baseLayer, cellText, gridBackground, 1L,
                    distribution, highlightedPercent, pattern, testIntervalLower, testIntervalUpper,
                    neighborhoodMode);
        }

    }

}
