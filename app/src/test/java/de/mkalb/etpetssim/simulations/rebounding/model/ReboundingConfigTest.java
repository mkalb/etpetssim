package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.CELL_DISPLAY_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.CELL_EDGE_LENGTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.CELL_SHAPE_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.GRID_EDGE_BEHAVIOR_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.GRID_HEIGHT_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.GRID_WIDTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.NEIGHBORHOOD_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.REBOUNDER_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.REBOUNDER_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.REBOUNDER_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.VERTICAL_WALLS_DEFAULT;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.VERTICAL_WALLS_MAX;
import static de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints.VERTICAL_WALLS_MIN;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReboundingConfigTest {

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
            v.cellDisplayMode = CellDisplayMode.CIRCLE;
            v.neighborhoodMode = NeighborhoodMode.EDGES_ONLY;
        }));
    }

    @Test
    void testIsValidAcceptsBoundaryValues() {
        assertAll(
                () -> assertTrue(isValidWith(v -> v.verticalWalls = VERTICAL_WALLS_MIN)),
                () -> assertTrue(isValidWith(v -> v.verticalWalls = VERTICAL_WALLS_MAX)),
                () -> assertTrue(isValidWith(v -> v.rebounderPercent = REBOUNDER_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> v.rebounderPercent = REBOUNDER_PERCENT_MAX))
        );
    }

    @Test
    void testIsValidRejectsUnsupportedCellShape() {
        assertFalse(isValidWith(v -> v.cellShape = CellShape.TRIANGLE));
    }

    @Test
    void testIsValidRejectsUnsupportedGridEdgeBehavior() {
        assertFalse(isValidWith(v -> v.gridEdgeBehavior = GridEdgeBehavior.WRAP_XY));
    }

    @Test
    void testIsValidRejectsUnsupportedCellDisplayMode() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.SHAPE_BORDERED)),
                () -> assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.EMOJI)),
                () -> assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.SYMBOL))
        );
    }

    @Test
    void testIsValidRejectsVerticalWallsOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.verticalWalls = VERTICAL_WALLS_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.verticalWalls = VERTICAL_WALLS_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsRebounderPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.rebounderPercent = Math.nextDown(REBOUNDER_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> v.rebounderPercent = Math.nextUp(REBOUNDER_PERCENT_MAX)))
        );
    }

    private static final class ConfigValues {

        CellShape cellShape = CELL_SHAPE_DEFAULT;
        GridEdgeBehavior gridEdgeBehavior = GRID_EDGE_BEHAVIOR_DEFAULT;
        CellDisplayMode cellDisplayMode = CELL_DISPLAY_MODE_DEFAULT;
        int verticalWalls = VERTICAL_WALLS_DEFAULT;
        double rebounderPercent = REBOUNDER_PERCENT_DEFAULT;
        NeighborhoodMode neighborhoodMode = NEIGHBORHOOD_MODE_DEFAULT;

        ReboundingConfig toConfig() {
            return new ReboundingConfig(cellShape, gridEdgeBehavior, GRID_WIDTH_DEFAULT, GRID_HEIGHT_DEFAULT,
                    CELL_EDGE_LENGTH_DEFAULT, cellDisplayMode, 1L, verticalWalls, rebounderPercent,
                    neighborhoodMode);
        }

    }

}
