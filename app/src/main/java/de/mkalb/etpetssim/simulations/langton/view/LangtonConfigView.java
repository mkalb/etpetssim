package de.mkalb.etpetssim.simulations.langton.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.simulations.core.view.AbstractConfigView;
import de.mkalb.etpetssim.simulations.core.view.SimulationLocalizationKeys;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConfig;
import de.mkalb.etpetssim.simulations.langton.viewmodel.LangtonConfigViewModel;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.scene.layout.Region;

/**
 * Config view of Langton's ant.
 */
public final class LangtonConfigView extends AbstractConfigView<LangtonConfig, LangtonConfigViewModel> {

    // Rules
    private static final String LANGTON_CONFIG_PRESET_TRIANGLE = "langton.config.preset.triangle";
    private static final String LANGTON_CONFIG_PRESET_TRIANGLE_TOOLTIP = "langton.config.preset.triangle.tooltip";
    private static final String LANGTON_CONFIG_PRESET_SQUARE = "langton.config.preset.square";
    private static final String LANGTON_CONFIG_PRESET_SQUARE_TOOLTIP = "langton.config.preset.square.tooltip";
    private static final String LANGTON_CONFIG_PRESET_HEXAGON = "langton.config.preset.hexagon";
    private static final String LANGTON_CONFIG_PRESET_HEXAGON_TOOLTIP = "langton.config.preset.hexagon.tooltip";
    private static final String LANGTON_CONFIG_RULE = "langton.config.rule";
    private static final String LANGTON_CONFIG_RULE_PROMPT = "langton.config.rule.prompt";
    private static final String LANGTON_CONFIG_RULE_TOOLTIP = "langton.config.rule.tooltip";
    private static final String LANGTON_CONFIG_RULE_CLEAR_TOOLTIP = "langton.config.rule.clear.tooltip";

    public LangtonConfigView(LangtonConfigViewModel viewModel) {
        super(viewModel);
    }

    @Override
    public Region buildConfigRegion() {
        // Structure
        var structurePane = createStructurePane();
        // Layout
        var layoutPane = createLayoutPane();

        // Rules
        var ruleProperty = viewModel.ruleProperty();
        var presetTriangleControl = createRulePresetControl(CellShape.TRIANGLE, ruleProperty.presetTriangleProperty(),
                LANGTON_CONFIG_PRESET_TRIANGLE, LANGTON_CONFIG_PRESET_TRIANGLE_TOOLTIP, ruleProperty::applyPreset);
        var presetSquareControl = createRulePresetControl(CellShape.SQUARE, ruleProperty.presetSquareProperty(),
                LANGTON_CONFIG_PRESET_SQUARE, LANGTON_CONFIG_PRESET_SQUARE_TOOLTIP, ruleProperty::applyPreset);
        var presetHexagonControl = createRulePresetControl(CellShape.HEXAGON, ruleProperty.presetHexagonProperty(),
                LANGTON_CONFIG_PRESET_HEXAGON, LANGTON_CONFIG_PRESET_HEXAGON_TOOLTIP, ruleProperty::applyPreset);

        var ruleControl = FXComponentFactory.createLabeledStringTextBox(
                ruleProperty.stringProperty(),
                ruleProperty.labelProperty(),
                AppLocalization.getText(LANGTON_CONFIG_RULE),
                AppLocalization.getText(LANGTON_CONFIG_RULE_PROMPT),
                AppLocalization.getText(LANGTON_CONFIG_RULE_TOOLTIP),
                AppLocalization.getText(LANGTON_CONFIG_RULE_CLEAR_TOOLTIP),
                FXStyleClasses.CONFIG_TEXT_HBOX
        );

        var rulesPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_RULES),
                presetTriangleControl, presetSquareControl, presetHexagonControl, ruleControl);

        return createConfigMainBox(structurePane, layoutPane, rulesPane);
    }

}
