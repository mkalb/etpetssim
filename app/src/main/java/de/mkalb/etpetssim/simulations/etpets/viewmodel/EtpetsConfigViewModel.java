package de.mkalb.etpetssim.simulations.etpets.viewmodel;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConfig;
import de.mkalb.etpetssim.ui.InputDoubleProperty;
import de.mkalb.etpetssim.ui.InputIntegerProperty;
import javafx.beans.property.ReadOnlyObjectProperty;

import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.AGING_EFFECTS_AGE_STEP;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_DISPLAY_MODE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_DISPLAY_MODE_VALUES;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_EDGE_LENGTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_EDGE_LENGTH_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_EDGE_LENGTH_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_SHAPE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.CELL_SHAPE_VALUES;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.COMBINED_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.FERTILITY_AGE_STEP;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_EDGE_BEHAVIOR_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_EDGE_BEHAVIOR_VALUES;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_HEIGHT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_HEIGHT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_HEIGHT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_HEIGHT_STEP;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_WIDTH_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_WIDTH_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_WIDTH_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.GRID_WIDTH_STEP;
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
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PET_COUNT_STEP;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PLANT_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PLANT_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.PLANT_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.ROCK_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.ROCK_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.ROCK_PERCENT_MIN;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.SEED_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.WATER_PERCENT_DEFAULT;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.WATER_PERCENT_MAX;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints.WATER_PERCENT_MIN;

/**
 * Config ViewModel of Extraterrestrial pets.
 */
public final class EtpetsConfigViewModel extends AbstractConfigViewModel<EtpetsConfig> {

    private static final String ETPETS_CONFIG_VALIDATION_COMBINED_PERCENTS =
            "etpets.config.validation.combinedpercents";

    private static final CommonConfigConstraints COMMON_CONSTRAINTS = new CommonConfigConstraints(
            CELL_SHAPE_DEFAULT,
            CELL_SHAPE_VALUES,
            GRID_EDGE_BEHAVIOR_DEFAULT,
            GRID_EDGE_BEHAVIOR_VALUES,
            GRID_WIDTH_DEFAULT,
            GRID_WIDTH_MIN,
            GRID_WIDTH_MAX,
            GRID_WIDTH_STEP,
            GRID_HEIGHT_DEFAULT,
            GRID_HEIGHT_MIN,
            GRID_HEIGHT_MAX,
            GRID_HEIGHT_STEP,
            CELL_EDGE_LENGTH_DEFAULT,
            CELL_EDGE_LENGTH_MIN,
            CELL_EDGE_LENGTH_MAX,
            CELL_DISPLAY_MODE_DEFAULT,
            CELL_DISPLAY_MODE_VALUES,
            SEED_DEFAULT
    );

    // Initialization
    private final InputDoubleProperty rockPercent = InputDoubleProperty.of(
            ROCK_PERCENT_DEFAULT,
            ROCK_PERCENT_MIN,
            ROCK_PERCENT_MAX);
    private final InputDoubleProperty waterPercent = InputDoubleProperty.of(
            WATER_PERCENT_DEFAULT,
            WATER_PERCENT_MIN,
            WATER_PERCENT_MAX);
    private final InputDoubleProperty plantPercent = InputDoubleProperty.of(
            PLANT_PERCENT_DEFAULT,
            PLANT_PERCENT_MIN,
            PLANT_PERCENT_MAX);
    private final InputDoubleProperty insectPercent = InputDoubleProperty.of(
            INSECT_PERCENT_DEFAULT,
            INSECT_PERCENT_MIN,
            INSECT_PERCENT_MAX);
    private final InputIntegerProperty petCount = InputIntegerProperty.of(
            PET_COUNT_DEFAULT,
            PET_COUNT_MIN,
            PET_COUNT_MAX,
            PET_COUNT_STEP);

    // Rules
    private final InputDoubleProperty mutationChancePerTrait = InputDoubleProperty.of(
            MUTATION_CHANCE_PER_TRAIT_DEFAULT,
            MUTATION_CHANCE_PER_TRAIT_MIN,
            MUTATION_CHANCE_PER_TRAIT_MAX);
    private final InputIntegerProperty fertilityAge = InputIntegerProperty.of(
            FERTILITY_AGE_DEFAULT,
            FERTILITY_AGE_MIN,
            FERTILITY_AGE_MAX,
            FERTILITY_AGE_STEP);
    private final InputIntegerProperty agingEffectsAge = InputIntegerProperty.of(
            AGING_EFFECTS_AGE_DEFAULT,
            AGING_EFFECTS_AGE_MIN,
            AGING_EFFECTS_AGE_MAX,
            AGING_EFFECTS_AGE_STEP);

    public EtpetsConfigViewModel(ReadOnlyObjectProperty<SimulationState> simulationState) {
        super(simulationState, COMMON_CONSTRAINTS);
        registerConfigValidationRule(
                rockPercent.property()
                        .add(waterPercent.property())
                        .add(plantPercent.property())
                        .add(insectPercent.property())
                        .greaterThan(COMBINED_PERCENT_MAX),
                () -> AppLocalization.getFormattedText(ETPETS_CONFIG_VALIDATION_COMBINED_PERCENTS,
                        AppLocalization.formatPercent(COMBINED_PERCENT_MAX))
        );
    }

    @Override
    public EtpetsConfig createConfig() {
        return new EtpetsConfig(
                cellShapeProperty().property().getValue(),
                gridEdgeBehaviorProperty().property().getValue(),
                gridWidthProperty().property().getValue(),
                gridHeightProperty().property().getValue(),
                cellEdgeLengthProperty().property().getValue(),
                cellDisplayModeProperty().property().getValue(),
                seedProperty().computeSeedAndUpdateLabel(),
                rockPercent.getValue(),
                waterPercent.getValue(),
                plantPercent.getValue(),
                insectPercent.getValue(),
                petCount.getValue(),
                NEIGHBORHOOD_MODE_DEFAULT,
                mutationChancePerTrait.getValue(),
                fertilityAge.getValue(),
                agingEffectsAge.getValue()
        );
    }

    public InputDoubleProperty rockPercentProperty() {
        return rockPercent;
    }

    public InputDoubleProperty waterPercentProperty() {
        return waterPercent;
    }

    public InputDoubleProperty plantPercentProperty() {
        return plantPercent;
    }

    public InputDoubleProperty insectPercentProperty() {
        return insectPercent;
    }

    public InputIntegerProperty petCountProperty() {
        return petCount;
    }

    public InputDoubleProperty mutationChancePerTraitProperty() {
        return mutationChancePerTrait;
    }

    public InputIntegerProperty fertilityAgeProperty() {
        return fertilityAge;
    }

    public InputIntegerProperty agingEffectsAgeProperty() {
        return agingEffectsAge;
    }

}
