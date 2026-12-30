package de.mkalb.etpetssim.simulations.conway.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePreset;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayTransitionRules;
import de.mkalb.etpetssim.simulations.conway.viewmodel.ConwayConfigViewModel;
import de.mkalb.etpetssim.simulations.core.view.AbstractConfigView;
import de.mkalb.etpetssim.simulations.core.view.SimulationLocalizationKeys;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.geometry.HPos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

import java.util.List;

/**
 * Config view of Conway's Game of Life.
 */
public final class ConwayConfigView extends AbstractConfigView<ConwayConfig, ConwayConfigViewModel> {

    // Initialization
    private static final String CONWAY_CONFIG_ALIVE_PERCENT = "conway.config.alivepercent";
    private static final String CONWAY_CONFIG_ALIVE_PERCENT_HINT = "conway.config.alivepercent.hint";
    private static final String CONWAY_CONFIG_ALIVE_PERCENT_HINT_SINGLE_CELL =
            "conway.config.alivepercent.hint.singlecell";
    private static final String CONWAY_CONFIG_ALIVE_PERCENT_TOOLTIP = "conway.config.alivepercent.tooltip";

    // Rules
    private static final String CONWAY_CONFIG_PRESET_HEXAGON = "conway.config.preset.hexagon";
    private static final String CONWAY_CONFIG_PRESET_HEXAGON_TOOLTIP = "conway.config.preset.hexagon.tooltip";
    private static final String CONWAY_CONFIG_PRESET_SQUARE = "conway.config.preset.square";
    private static final String CONWAY_CONFIG_PRESET_SQUARE_TOOLTIP = "conway.config.preset.square.tooltip";
    private static final String CONWAY_CONFIG_PRESET_TRIANGLE = "conway.config.preset.triangle";
    private static final String CONWAY_CONFIG_PRESET_TRIANGLE_TOOLTIP = "conway.config.preset.triangle.tooltip";
    private static final String CONWAY_CONFIG_RULES = "conway.config.rules";
    private static final String CONWAY_CONFIG_RULES_INPUT = "conway.config.rules.input";
    private static final String CONWAY_CONFIG_RULES_INPUT_CLEAR_TOOLTIP = "conway.config.rules.input.clear.tooltip";
    private static final String CONWAY_CONFIG_RULES_INPUT_PROMPT = "conway.config.rules.input.prompt";
    private static final String CONWAY_CONFIG_RULES_INPUT_TOOLTIP = "conway.config.rules.input.tooltip";
    private static final String CONWAY_CONFIG_RULES_TOOLTIP = "conway.config.rules.tooltip";
    private static final String CONWAY_CONFIG_RULES_SURVIVE = "conway.config.rules.survive";
    private static final String CONWAY_CONFIG_RULES_BIRTH = "conway.config.rules.birth";

    public ConwayConfigView(ConwayConfigViewModel viewModel) {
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
        var alivePercentControl = FXComponentFactory.createLabeledPercentSlider(
                viewModel.alivePercentProperty(),
                AppLocalization.getText(CONWAY_CONFIG_ALIVE_PERCENT),
                formatPercentRangeTooltip(CONWAY_CONFIG_ALIVE_PERCENT_TOOLTIP, viewModel.alivePercentProperty()),
                FXStyleClasses.CONFIG_SLIDER
        );

        var hintBinding = Bindings.createStringBinding(this::formatPresetHint,
                viewModel.visiblePresetProperty(),
                viewModel.ruleProperty().presetTriangleProperty().property(),
                viewModel.ruleProperty().presetTriangleEdgesProperty().property(),
                viewModel.ruleProperty().presetSquareProperty().property(),
                viewModel.ruleProperty().presetSquareEdgesProperty().property(),
                viewModel.ruleProperty().presetHexagonProperty().property()
        );
        Label densityHintLabel = FXComponentFactory.createLabel("", ConwayStyleClasses.CONWAY_DENSITY_HINT_LABEL);
        densityHintLabel.textProperty().bind(hintBinding);
        densityHintLabel.visibleProperty().bind(hintBinding.isNotEmpty());
        densityHintLabel.managedProperty().bind(densityHintLabel.visibleProperty());
        Label densityHintEmptyLabel = new Label();
        densityHintEmptyLabel.setManaged(false);
        densityHintEmptyLabel.setVisible(false);
        var densityHintControl = new FXComponentFactory.LabeledControl<>(densityHintEmptyLabel, densityHintLabel);

        var initializationPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_INITIALIZATION),
                seedControl, alivePercentControl, densityHintControl);

        // Rules
        var neighborhoodModeControl = createNeighborhoodModeControl(viewModel.neighborhoodModeProperty());

        var presetTriangleControl = createPresetControl(viewModel.ruleProperty().presetTriangleProperty(),
                CONWAY_CONFIG_PRESET_TRIANGLE, CONWAY_CONFIG_PRESET_TRIANGLE_TOOLTIP);
        var presetTriangleEdgesControl = createPresetControl(viewModel.ruleProperty().presetTriangleEdgesProperty(),
                CONWAY_CONFIG_PRESET_TRIANGLE, CONWAY_CONFIG_PRESET_TRIANGLE_TOOLTIP);
        var presetSquareControl = createPresetControl(viewModel.ruleProperty().presetSquareProperty(),
                CONWAY_CONFIG_PRESET_SQUARE, CONWAY_CONFIG_PRESET_SQUARE_TOOLTIP);
        var presetSquareEdgesControl = createPresetControl(viewModel.ruleProperty().presetSquareEdgesProperty(),
                CONWAY_CONFIG_PRESET_SQUARE, CONWAY_CONFIG_PRESET_SQUARE_TOOLTIP);
        var presetHexagonControl = createPresetControl(viewModel.ruleProperty().presetHexagonProperty(),
                CONWAY_CONFIG_PRESET_HEXAGON, CONWAY_CONFIG_PRESET_HEXAGON_TOOLTIP);

        var inputControl = FXComponentFactory.createLabeledStringTextBox(
                viewModel.ruleProperty().stringProperty(),
                viewModel.ruleProperty().labelProperty(),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT_PROMPT),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT_TOOLTIP),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT_CLEAR_TOOLTIP),
                FXStyleClasses.CONFIG_TEXT_HBOX
        );

        var rulesControl = createTransitionRulesControl(viewModel.getSurviveProperties(),
                viewModel.getBirthProperties(),
                viewModel.transitionRulesProperty(),
                viewModel.maxNeighborCountProperty());

        var rulesPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_RULES),
                neighborhoodModeControl, presetTriangleControl, presetTriangleEdgesControl, presetSquareControl,
                presetSquareEdgesControl, presetHexagonControl, inputControl, rulesControl);

        return createConfigMainBox(structurePane, layoutPane, initializationPane, rulesPane);
    }

    private String formatPresetHint() {
        ConwayRulePreset preset = viewModel.visiblePresetProperty().getValue().getValue();
        if (preset.startsFromSingleCell()) {
            return AppLocalization.getText(CONWAY_CONFIG_ALIVE_PERCENT_HINT_SINGLE_CELL);
        }
        if (preset.recommendedDensityPercent() < 0) {
            return "";
        }
        return AppLocalization.getFormattedText(CONWAY_CONFIG_ALIVE_PERCENT_HINT,
                AppLocalization.formatPercent(preset.recommendedDensityPercent() / 100.0d),
                preset.displayName());
    }

    private <P extends ConwayRulePreset> FXComponentFactory.LabeledControl<ComboBox<P>> createPresetControl(
            InputChoiceProperty<P> presetProperty,
            String labelKey,
            String tooltipKey) {
        var visible = Bindings.createBooleanBinding(
                () -> viewModel.visiblePresetProperty().getValue() == presetProperty,
                viewModel.visiblePresetProperty());
        return createRulePresetControl(visible, presetProperty, labelKey, tooltipKey, this::reapplyPreset);
    }

    private void reapplyPreset(ConwayRulePreset preset) {
        viewModel.ruleProperty().applyRuleText(preset.ruleString());
    }

    private Label createRulesLabel(String text, Tooltip tooltip, HPos horizontalAlignment, String styleClass) {
        Label label = FXComponentFactory.createLabel(text, styleClass);
        label.setTooltip(tooltip);
        GridPane.setHalignment(label, horizontalAlignment);

        return label;
    }

    private FXComponentFactory.LabeledControl<GridPane> createTransitionRulesControl(
            List<BooleanProperty> surviveProperties,
            List<BooleanProperty> birthProperties,
            ObjectProperty<ConwayTransitionRules> transitionRulesProperty,
            IntegerProperty maxNeighborCountProperty) {
        Label label = new Label();
        label.textProperty().bind(Bindings.createStringBinding(
                () -> AppLocalization.getFormattedText(CONWAY_CONFIG_RULES,
                        transitionRulesProperty.get().toDisplayString()),
                transitionRulesProperty
        ));
        Tooltip tooltip = new Tooltip();
        tooltip.textProperty().bind(
                Bindings.createStringBinding(
                        () -> AppLocalization.getFormattedText(CONWAY_CONFIG_RULES_TOOLTIP,
                                maxNeighborCountProperty.get()),
                        maxNeighborCountProperty
                )
        );
        label.setTooltip(tooltip);

        GridPane gridPane = new GridPane();
        gridPane.getStyleClass().add(ConwayStyleClasses.CONWAY_TRANSITIONRULES_GRIDPANE);

        gridPane.add(createRulesLabel("", tooltip, HPos.LEFT, ConwayStyleClasses.CONWAY_TRANSITIONRULES_LABEL), 0, 0);
        String surviveText = AppLocalization.getText(CONWAY_CONFIG_RULES_SURVIVE);
        String birthText = AppLocalization.getText(CONWAY_CONFIG_RULES_BIRTH);
        gridPane.add(createRulesLabel(surviveText, tooltip, HPos.LEFT,
                ConwayStyleClasses.CONWAY_TRANSITIONRULES_LABEL), 0, 1);
        gridPane.add(createRulesLabel(birthText, tooltip, HPos.LEFT,
                ConwayStyleClasses.CONWAY_TRANSITIONRULES_LABEL), 0, 2);

        // Add digit labels (row 0)
        for (int i = ConwayTransitionRules.MIN_NEIGHBOR_COUNT; i <= ConwayTransitionRules.MAX_NEIGHBOR_COUNT; i++) {
            int index = i - ConwayTransitionRules.MIN_NEIGHBOR_COUNT;
            Label digitLabel = createRulesLabel(String.valueOf(i), tooltip, HPos.CENTER,
                    ConwayStyleClasses.CONWAY_TRANSITIONRULES_DIGIT_LABEL);
            gridPane.add(digitLabel, 1 + index, 0);
            GridPane.setHalignment(digitLabel, HPos.CENTER);
        }

        // Add Survive checkboxes (row 1)
        for (int i = ConwayTransitionRules.MIN_NEIGHBOR_COUNT; i <= ConwayTransitionRules.MAX_NEIGHBOR_COUNT; i++) {
            int index = i - ConwayTransitionRules.MIN_NEIGHBOR_COUNT;
            var surviveCheckBox = new CheckBox();
            surviveCheckBox.selectedProperty().bindBidirectional(surviveProperties.get(index));
            surviveCheckBox.disableProperty().bind(
                    viewModel.maxNeighborCountProperty().lessThan(i)
            );
            surviveCheckBox.setTooltip(tooltip);
            surviveCheckBox.setAccessibleText(surviveText + " " + i);
            surviveCheckBox.getStyleClass().add(FXStyleClasses.CONFIG_CHECKBOX);
            gridPane.add(surviveCheckBox, 1 + index, 1);
            GridPane.setHalignment(surviveCheckBox, HPos.CENTER);
        }

        // Add Birth checkboxes (row 2)
        for (int i = ConwayTransitionRules.MIN_NEIGHBOR_COUNT; i <= ConwayTransitionRules.MAX_NEIGHBOR_COUNT; i++) {
            int index = i - ConwayTransitionRules.MIN_NEIGHBOR_COUNT;
            var birthCheckBox = new CheckBox();
            birthCheckBox.selectedProperty().bindBidirectional(birthProperties.get(index));
            // It is not possible to be born without a neighbor.
            if (index == 0) {
                birthCheckBox.setDisable(true);
            } else {
                birthCheckBox.disableProperty().bind(
                        viewModel.maxNeighborCountProperty().lessThan(i)
                );
            }
            birthCheckBox.setTooltip(tooltip);
            birthCheckBox.setAccessibleText(birthText + " " + i);
            birthCheckBox.getStyleClass().add(FXStyleClasses.CONFIG_CHECKBOX);
            gridPane.add(birthCheckBox, 1 + index, 2);
            GridPane.setHalignment(birthCheckBox, HPos.CENTER);
        }

        return new FXComponentFactory.LabeledControl<>(label, gridPane);
    }

}
