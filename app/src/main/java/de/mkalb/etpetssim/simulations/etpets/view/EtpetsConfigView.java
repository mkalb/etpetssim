package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.simulations.core.view.AbstractConfigView;
import de.mkalb.etpetssim.simulations.core.view.SimulationLocalizationKeys;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConfig;
import de.mkalb.etpetssim.simulations.etpets.viewmodel.EtpetsConfigViewModel;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.scene.layout.Region;

/**
 * Config view of Extraterrestrial pets.
 */
public final class EtpetsConfigView extends AbstractConfigView<EtpetsConfig, EtpetsConfigViewModel> {

    // Initialization
    private static final String ETPETS_CONFIG_ROCK_PERCENT = "etpets.config.rockpercent";
    private static final String ETPETS_CONFIG_ROCK_PERCENT_TOOLTIP = "etpets.config.rockpercent.tooltip";
    private static final String ETPETS_CONFIG_WATER_PERCENT = "etpets.config.waterpercent";
    private static final String ETPETS_CONFIG_WATER_PERCENT_TOOLTIP = "etpets.config.waterpercent.tooltip";
    private static final String ETPETS_CONFIG_PLANT_PERCENT = "etpets.config.plantpercent";
    private static final String ETPETS_CONFIG_PLANT_PERCENT_TOOLTIP = "etpets.config.plantpercent.tooltip";
    private static final String ETPETS_CONFIG_INSECT_PERCENT = "etpets.config.insectpercent";
    private static final String ETPETS_CONFIG_INSECT_PERCENT_TOOLTIP = "etpets.config.insectpercent.tooltip";
    private static final String ETPETS_CONFIG_PET_COUNT = "etpets.config.petcount";
    private static final String ETPETS_CONFIG_PET_COUNT_TOOLTIP = "etpets.config.petcount.tooltip";

    // Rules
    private static final String ETPETS_CONFIG_MUTATION_CHANCE_PER_TRAIT = "etpets.config.mutationchancepertrait";
    private static final String ETPETS_CONFIG_MUTATION_CHANCE_PER_TRAIT_TOOLTIP =
            "etpets.config.mutationchancepertrait.tooltip";
    private static final String ETPETS_CONFIG_FERTILITY_AGE = "etpets.config.fertilityage";
    private static final String ETPETS_CONFIG_FERTILITY_AGE_TOOLTIP = "etpets.config.fertilityage.tooltip";
    private static final String ETPETS_CONFIG_AGING_EFFECTS_AGE = "etpets.config.agingeffectsage";
    private static final String ETPETS_CONFIG_AGING_EFFECTS_AGE_TOOLTIP = "etpets.config.agingeffectsage.tooltip";

    public EtpetsConfigView(EtpetsConfigViewModel viewModel) {
        super(viewModel);
    }

    @Override
    public Region buildConfigRegion() {
        // Structure
        var structurePane = createStructurePane();
        // Layout
        var layoutPane = createLayoutPane();

        // Initialization
        var seedControl = createSeedControl();
        var rockPercentControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.rockPercentProperty(),
                AppLocalization.getText(ETPETS_CONFIG_ROCK_PERCENT),
                formatPercentRangeTooltip(ETPETS_CONFIG_ROCK_PERCENT_TOOLTIP, viewModel.rockPercentProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );
        var waterPercentControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.waterPercentProperty(),
                AppLocalization.getText(ETPETS_CONFIG_WATER_PERCENT),
                formatPercentRangeTooltip(ETPETS_CONFIG_WATER_PERCENT_TOOLTIP, viewModel.waterPercentProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );
        var plantPercentControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.plantPercentProperty(),
                AppLocalization.getText(ETPETS_CONFIG_PLANT_PERCENT),
                formatPercentRangeTooltip(ETPETS_CONFIG_PLANT_PERCENT_TOOLTIP, viewModel.plantPercentProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );
        var insectPercentControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.insectPercentProperty(),
                AppLocalization.getText(ETPETS_CONFIG_INSECT_PERCENT),
                formatPercentRangeTooltip(ETPETS_CONFIG_INSECT_PERCENT_TOOLTIP, viewModel.insectPercentProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );
        var petCountControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.petCountProperty(),
                AppLocalization.getText(ETPETS_CONFIG_PET_COUNT),
                formatIntRangeTooltip(ETPETS_CONFIG_PET_COUNT_TOOLTIP, viewModel.petCountProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );

        var initializationPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_INITIALIZATION),
                seedControl, rockPercentControl, waterPercentControl, plantPercentControl, insectPercentControl,
                petCountControl);

        // Rules
        var mutationChancePerTraitControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.mutationChancePerTraitProperty(),
                AppLocalization.getText(ETPETS_CONFIG_MUTATION_CHANCE_PER_TRAIT),
                formatPercentRangeTooltip(ETPETS_CONFIG_MUTATION_CHANCE_PER_TRAIT_TOOLTIP,
                        viewModel.mutationChancePerTraitProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );
        var fertilityAgeControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.fertilityAgeProperty(),
                AppLocalization.getText(ETPETS_CONFIG_FERTILITY_AGE),
                formatIntRangeTooltip(ETPETS_CONFIG_FERTILITY_AGE_TOOLTIP, viewModel.fertilityAgeProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var agingEffectsAgeControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.agingEffectsAgeProperty(),
                AppLocalization.getText(ETPETS_CONFIG_AGING_EFFECTS_AGE),
                formatIntRangeTooltip(ETPETS_CONFIG_AGING_EFFECTS_AGE_TOOLTIP, viewModel.agingEffectsAgeProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );

        var rulesPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_RULES),
                mutationChancePerTraitControl, fertilityAgeControl, agingEffectsAgeControl);

        return createConfigMainBox(structurePane, layoutPane, initializationPane, rulesPane);
    }

}
