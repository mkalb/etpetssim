package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_DISPLAY_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_EDGE_LENGTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_SHAPE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_EDGE_BEHAVIOR_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_HEIGHT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_WIDTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.INSECT_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.INSECT_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.INSECT_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.NEIGHBORHOOD_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PET_COUNT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PET_COUNT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PET_COUNT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PLANT_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PLANT_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PLANT_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.ROCK_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.ROCK_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.ROCK_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.WATER_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.WATER_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.WATER_PERCENT_MIN;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EtpetsConfigTest {

    private static boolean isValidWith(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return values.toConfig().isValid();
    }

    private static void clearPercents(ConfigValues values) {
        values.rockPercent = ROCK_PERCENT_MIN;
        values.waterPercent = WATER_PERCENT_MIN;
        values.plantPercent = PLANT_PERCENT_MIN;
        values.insectPercent = INSECT_PERCENT_MIN;
    }

    @Test
    void testIsValidAcceptsDefaultConstraints() {
        assertTrue(isValidWith(_ -> {}));
    }

    @Test
    void testIsValidAcceptsBoundaryValues() {
        assertAll(
                () -> assertTrue(isValidWith(v -> v.rockPercent = ROCK_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> {
                    clearPercents(v);
                    v.rockPercent = ROCK_PERCENT_MAX;
                })),
                () -> assertTrue(isValidWith(v -> v.waterPercent = WATER_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> {
                    clearPercents(v);
                    v.waterPercent = WATER_PERCENT_MAX;
                })),
                () -> assertTrue(isValidWith(v -> v.plantPercent = PLANT_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> {
                    clearPercents(v);
                    v.plantPercent = PLANT_PERCENT_MAX;
                })),
                () -> assertTrue(isValidWith(v -> v.insectPercent = INSECT_PERCENT_MIN)),
                () -> assertTrue(isValidWith(v -> {
                    clearPercents(v);
                    v.insectPercent = INSECT_PERCENT_MAX;
                })),
                () -> assertTrue(isValidWith(v -> v.petCount = PET_COUNT_MIN)),
                () -> assertTrue(isValidWith(v -> v.petCount = PET_COUNT_MAX)),
                () -> assertTrue(isValidWith(v -> v.mutationChancePerTrait = MUTATION_CHANCE_PER_TRAIT_MIN)),
                () -> assertTrue(isValidWith(v -> v.mutationChancePerTrait = MUTATION_CHANCE_PER_TRAIT_MAX)),
                () -> assertTrue(isValidWith(v -> v.fertilityAge = FERTILITY_AGE_MIN)),
                () -> assertTrue(isValidWith(v -> v.fertilityAge = FERTILITY_AGE_MAX)),
                () -> assertTrue(isValidWith(v -> v.agingEffectsAge = AGING_EFFECTS_AGE_MIN)),
                () -> assertTrue(isValidWith(v -> v.agingEffectsAge = AGING_EFFECTS_AGE_MAX))
        );
    }

    @Test
    void testIsValidRejectsUnsupportedCellShape() {
        assertFalse(isValidWith(v -> v.cellShape = CellShape.SQUARE));
    }

    @Test
    void testIsValidRejectsUnsupportedGridEdgeBehavior() {
        assertFalse(isValidWith(v -> v.gridEdgeBehavior = GridEdgeBehavior.WRAP_XY));
    }

    @Test
    void testIsValidRejectsUnsupportedCellDisplayMode() {
        assertFalse(isValidWith(v -> v.cellDisplayMode = CellDisplayMode.CIRCLE));
    }

    @Test
    void testIsValidRejectsUnexpectedNeighborhoodMode() {
        assertFalse(isValidWith(v -> v.neighborhoodMode = NeighborhoodMode.EDGES_AND_VERTICES));
    }

    @Test
    void testIsValidRejectsRockPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.rockPercent = Math.nextDown(ROCK_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> {
                    clearPercents(v);
                    v.rockPercent = Math.nextUp(ROCK_PERCENT_MAX);
                }))
        );
    }

    @Test
    void testIsValidRejectsWaterPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.waterPercent = Math.nextDown(WATER_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> {
                    clearPercents(v);
                    v.waterPercent = Math.nextUp(WATER_PERCENT_MAX);
                }))
        );
    }

    @Test
    void testIsValidRejectsPlantPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.plantPercent = Math.nextDown(PLANT_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> {
                    clearPercents(v);
                    v.plantPercent = Math.nextUp(PLANT_PERCENT_MAX);
                }))
        );
    }

    @Test
    void testIsValidRejectsInsectPercentOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.insectPercent = Math.nextDown(INSECT_PERCENT_MIN))),
                () -> assertFalse(isValidWith(v -> {
                    clearPercents(v);
                    v.insectPercent = Math.nextUp(INSECT_PERCENT_MAX);
                }))
        );
    }

    @Test
    void testIsValidRejectsPetCountOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.petCount = PET_COUNT_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.petCount = PET_COUNT_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsMutationChancePerTraitOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.mutationChancePerTrait =
                        Math.nextDown(MUTATION_CHANCE_PER_TRAIT_MIN))),
                () -> assertFalse(isValidWith(v -> v.mutationChancePerTrait =
                        Math.nextUp(MUTATION_CHANCE_PER_TRAIT_MAX)))
        );
    }

    @Test
    void testIsValidRejectsFertilityAgeOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.fertilityAge = FERTILITY_AGE_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.fertilityAge = FERTILITY_AGE_MAX + 1))
        );
    }

    @Test
    void testIsValidRejectsAgingEffectsAgeOutsideRange() {
        assertAll(
                () -> assertFalse(isValidWith(v -> v.agingEffectsAge = AGING_EFFECTS_AGE_MIN - 1)),
                () -> assertFalse(isValidWith(v -> v.agingEffectsAge = AGING_EFFECTS_AGE_MAX + 1))
        );
    }

    @Test
    void testIsValidAcceptsFertilityAgeAboveAgingEffectsAge() {
        assertTrue(isValidWith(v -> {
            v.fertilityAge = FERTILITY_AGE_MAX;
            v.agingEffectsAge = AGING_EFFECTS_AGE_MIN;
        }));
    }

    @Test
    void testIsValidAcceptsTotalPercentAtLimit() {
        assertTrue(isValidWith(v -> {
            v.rockPercent = 0.20d;
            v.waterPercent = 0.20d;
            v.plantPercent = 0.05d;
            v.insectPercent = 0.05d;
        }));
    }

    @Test
    void testIsValidRejectsTotalPercentAboveLimit() {
        assertFalse(isValidWith(v -> {
            v.rockPercent = 0.20d;
            v.waterPercent = 0.20d;
            v.plantPercent = 0.10d;
            v.insectPercent = 0.01d;
        }));
    }

    private static final class ConfigValues {

        CellShape cellShape = CELL_SHAPE_DEFAULT;
        GridEdgeBehavior gridEdgeBehavior = GRID_EDGE_BEHAVIOR_DEFAULT;
        CellDisplayMode cellDisplayMode = CELL_DISPLAY_MODE_DEFAULT;
        double rockPercent = ROCK_PERCENT_DEFAULT;
        double waterPercent = WATER_PERCENT_DEFAULT;
        double plantPercent = PLANT_PERCENT_DEFAULT;
        double insectPercent = INSECT_PERCENT_DEFAULT;
        int petCount = PET_COUNT_DEFAULT;
        NeighborhoodMode neighborhoodMode = NEIGHBORHOOD_MODE_DEFAULT;
        double mutationChancePerTrait = MUTATION_CHANCE_PER_TRAIT_DEFAULT;
        int fertilityAge = FERTILITY_AGE_DEFAULT;
        int agingEffectsAge = AGING_EFFECTS_AGE_DEFAULT;

        EtpetsConfig toConfig() {
            return new EtpetsConfig(cellShape, gridEdgeBehavior, GRID_WIDTH_DEFAULT, GRID_HEIGHT_DEFAULT,
                    CELL_EDGE_LENGTH_DEFAULT, cellDisplayMode, 1L, rockPercent, waterPercent, plantPercent,
                    insectPercent, petCount, neighborhoodMode, mutationChancePerTrait, fertilityAge,
                    agingEffectsAge);
        }

    }

}
