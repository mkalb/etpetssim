package de.mkalb.etpetssim.simulations.sugar.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.simulations.core.view.AbstractConfigView;
import de.mkalb.etpetssim.simulations.core.view.SimulationLocalizationKeys;
import de.mkalb.etpetssim.simulations.sugar.model.SugarConfig;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;
import de.mkalb.etpetssim.simulations.sugar.viewmodel.SugarConfigViewModel;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.scene.layout.Region;

/**
 * Config view of Sugarscape.
 */
public final class SugarConfigView extends AbstractConfigView<SugarConfig, SugarConfigViewModel> {

    // Initialization
    private static final String SUGAR_CONFIG_AGENT_PERCENT = "sugar.config.agentpercent";
    private static final String SUGAR_CONFIG_AGENT_PERCENT_TOOLTIP = "sugar.config.agentpercent.tooltip";
    private static final String SUGAR_CONFIG_SUGAR_PEAKS = "sugar.config.sugarpeaks";
    private static final String SUGAR_CONFIG_SUGAR_PEAKS_TOOLTIP = "sugar.config.sugarpeaks.tooltip";
    private static final String SUGAR_CONFIG_SUGAR_BAND_WIDTH = "sugar.config.sugarbandwidth";
    private static final String SUGAR_CONFIG_SUGAR_BAND_WIDTH_TOOLTIP = "sugar.config.sugarbandwidth.tooltip";
    private static final String SUGAR_CONFIG_MAX_SUGAR_AMOUNT = "sugar.config.maxsugaramount";
    private static final String SUGAR_CONFIG_MAX_SUGAR_AMOUNT_TOOLTIP = "sugar.config.maxsugaramount.tooltip";
    private static final String SUGAR_CONFIG_AGENT_INITIAL_ENERGY = "sugar.config.agentinitialenergy";
    private static final String SUGAR_CONFIG_AGENT_INITIAL_ENERGY_TOOLTIP = "sugar.config.agentinitialenergy.tooltip";

    // Rules
    private static final String SUGAR_CONFIG_DEATH_MODE_TOOLTIP = "sugar.config.deathmode.tooltip";
    private static final String SUGAR_CONFIG_SUGAR_REGENERATION_RATE = "sugar.config.sugarregenerationrate";
    private static final String SUGAR_CONFIG_SUGAR_REGENERATION_RATE_TOOLTIP =
            "sugar.config.sugarregenerationrate.tooltip";
    private static final String SUGAR_CONFIG_AGENT_METABOLISM_RATE = "sugar.config.agentmetabolismrate";
    private static final String SUGAR_CONFIG_AGENT_METABOLISM_RATE_TOOLTIP = "sugar.config.agentmetabolismrate.tooltip";
    private static final String SUGAR_CONFIG_AGENT_VISION_RANGE = "sugar.config.agentvisionrange";
    private static final String SUGAR_CONFIG_AGENT_VISION_RANGE_TOOLTIP = "sugar.config.agentvisionrange.tooltip";
    private static final String SUGAR_CONFIG_AGENT_MAX_AGE = "sugar.config.agentmaxage";
    private static final String SUGAR_CONFIG_AGENT_MAX_AGE_TOOLTIP = "sugar.config.agentmaxage.tooltip";

    public SugarConfigView(SugarConfigViewModel viewModel) {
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
        var agentPercentControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.agentPercentProperty(),
                AppLocalization.getText(SUGAR_CONFIG_AGENT_PERCENT),
                formatPercentRangeTooltip(SUGAR_CONFIG_AGENT_PERCENT_TOOLTIP, viewModel.agentPercentProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );
        var sugarPeaksControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.sugarPeaksProperty(),
                AppLocalization.getText(SUGAR_CONFIG_SUGAR_PEAKS),
                formatIntRangeTooltip(SUGAR_CONFIG_SUGAR_PEAKS_TOOLTIP, viewModel.sugarPeaksProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var sugarBandWidthControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.sugarBandWidthProperty(),
                AppLocalization.getText(SUGAR_CONFIG_SUGAR_BAND_WIDTH),
                formatIntRangeTooltip(SUGAR_CONFIG_SUGAR_BAND_WIDTH_TOOLTIP, viewModel.sugarBandWidthProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var maxSugarAmountControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.maxSugarAmountProperty(),
                AppLocalization.getText(SUGAR_CONFIG_MAX_SUGAR_AMOUNT),
                formatIntRangeTooltip(SUGAR_CONFIG_MAX_SUGAR_AMOUNT_TOOLTIP, viewModel.maxSugarAmountProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var agentInitialEnergyControl = FXComponentFactory.createLabeledIntIntervalSpinners(
                viewModel.agentInitialEnergyProperty(),
                AppLocalization.getText(SUGAR_CONFIG_AGENT_INITIAL_ENERGY),
                formatIntRangeTooltip(SUGAR_CONFIG_AGENT_INITIAL_ENERGY_TOOLTIP,
                        viewModel.agentInitialEnergyProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );

        var initializationPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_INITIALIZATION),
                seedControl, agentPercentControl, sugarPeaksControl, sugarBandWidthControl, maxSugarAmountControl,
                agentInitialEnergyControl);

        // Rules
        var deathModeControl = FXComponentFactory.createLabeledChoiceComboBox(
                viewModel.deathModeProperty(),
                AppLocalization.getText(SugarDeathMode.labelResourceKey()),
                AppLocalization.getText(SUGAR_CONFIG_DEATH_MODE_TOOLTIP),
                FXStyleClasses.CONFIG_COMBOBOX
        );
        var sugarRegenerationRateControl = FXComponentFactory.createLabeledIntSpinner(
                viewModel.sugarRegenerationRateProperty(),
                AppLocalization.getText(SUGAR_CONFIG_SUGAR_REGENERATION_RATE),
                formatIntRangeTooltip(SUGAR_CONFIG_SUGAR_REGENERATION_RATE_TOOLTIP,
                        viewModel.sugarRegenerationRateProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var agentMetabolismRateControl = FXComponentFactory.createLabeledIntIntervalSpinners(
                viewModel.agentMetabolismRateProperty(),
                AppLocalization.getText(SUGAR_CONFIG_AGENT_METABOLISM_RATE),
                formatIntRangeTooltip(SUGAR_CONFIG_AGENT_METABOLISM_RATE_TOOLTIP,
                        viewModel.agentMetabolismRateProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var agentVisionRangeControl = FXComponentFactory.createLabeledIntIntervalSpinners(
                viewModel.agentVisionRangeProperty(),
                AppLocalization.getText(SUGAR_CONFIG_AGENT_VISION_RANGE),
                formatIntRangeTooltip(SUGAR_CONFIG_AGENT_VISION_RANGE_TOOLTIP, viewModel.agentVisionRangeProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );
        var agentMaxAgeControl = FXComponentFactory.createLabeledIntIntervalSpinners(
                viewModel.agentMaxAgeProperty(),
                AppLocalization.getText(SUGAR_CONFIG_AGENT_MAX_AGE),
                formatIntRangeTooltip(SUGAR_CONFIG_AGENT_MAX_AGE_TOOLTIP, viewModel.agentMaxAgeProperty()),
                FXStyleClasses.CONFIG_SPINNER
        );

        var rulesPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_RULES),
                deathModeControl, sugarRegenerationRateControl, agentMetabolismRateControl, agentVisionRangeControl,
                agentMaxAgeControl);
        bindDisabledWhileUnused(agentMaxAgeControl,
                viewModel.deathModeProperty().property().isEqualTo(SugarDeathMode.PERMADEATH));

        return createConfigMainBox(structurePane, layoutPane, initializationPane, rulesPane);
    }

}
