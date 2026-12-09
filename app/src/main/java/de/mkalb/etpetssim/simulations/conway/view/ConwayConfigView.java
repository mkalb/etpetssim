package de.mkalb.etpetssim.simulations.conway.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePreset;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayTransitionRules;
import de.mkalb.etpetssim.simulations.conway.viewmodel.ConwayConfigViewModel;
import de.mkalb.etpetssim.simulations.core.view.AbstractConfigView;
import de.mkalb.etpetssim.simulations.core.view.SimulationLocalizationKeys;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Skin;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Config view of Conway's Game of Life.
 */
public final class ConwayConfigView extends AbstractConfigView<ConwayConfig, ConwayConfigViewModel> {

    // Initialization
    private static final String CONWAY_CONFIG_ALIVE_PERCENT = "conway.config.alivepercent";
    private static final String CONWAY_CONFIG_ALIVE_PERCENT_HINT = "conway.config.alivepercent.hint";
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

    static void registerPresetConfirmationHandlers(@Nullable Skin<?> skin, Runnable reapplyPreset) {
        if (skin instanceof ComboBoxListViewSkin<?> listViewSkin) {
            Node popupContent = listViewSkin.getPopupContent();
            // The target of a release is the pressed node, so dragging the scrollbar does not count as a confirmation.
            popupContent.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
                if ((event.getTarget() instanceof Node target) && isInFilledListCell(target)) {
                    reapplyPreset.run();
                }
            });
            popupContent.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    reapplyPreset.run();
                }
            });
        }
    }

    private static boolean isInFilledListCell(Node node) {
        for (Node current = node; current != null; current = current.getParent()) {
            if (current instanceof ListCell<?> cell) {
                return !cell.isEmpty();
            }
        }
        return false;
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

        var squarePresetProperty = viewModel.ruleProperty().presetSquareProperty().property();
        var trianglePresetProperty = viewModel.ruleProperty().presetTriangleProperty().property();
        var hexagonPresetProperty = viewModel.ruleProperty().presetHexagonProperty().property();
        var hintBinding = Bindings.createStringBinding(
                () -> {
                    var shape = viewModel.cellShapeProperty().property().getValue();
                    ConwayRulePreset preset = (switch (shape) {
                        case SQUARE -> squarePresetProperty;
                        case TRIANGLE -> trianglePresetProperty;
                        case HEXAGON -> hexagonPresetProperty;
                    }).getValue();
                    if ((preset == null) || (preset.recommendedDensityPercent() < 0)) {
                        return "";
                    }
                    return AppLocalization.getFormattedText(CONWAY_CONFIG_ALIVE_PERCENT_HINT,
                            AppLocalization.formatPercent(preset.recommendedDensityPercent() / 100.0d),
                            preset.displayName());
                },
                squarePresetProperty, trianglePresetProperty, hexagonPresetProperty,
                viewModel.cellShapeProperty().property()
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
        var presetTriangleControl = FXComponentFactory.createLabeledChoiceComboBox(
                viewModel.ruleProperty().presetTriangleProperty(),
                AppLocalization.getText(CONWAY_CONFIG_PRESET_TRIANGLE),
                AppLocalization.getText(CONWAY_CONFIG_PRESET_TRIANGLE_TOOLTIP),
                FXStyleClasses.CONFIG_COMBOBOX
        );
        var presetSquareControl = FXComponentFactory.createLabeledChoiceComboBox(
                viewModel.ruleProperty().presetSquareProperty(),
                AppLocalization.getText(CONWAY_CONFIG_PRESET_SQUARE),
                AppLocalization.getText(CONWAY_CONFIG_PRESET_SQUARE_TOOLTIP),
                FXStyleClasses.CONFIG_COMBOBOX
        );
        var presetHexagonControl = FXComponentFactory.createLabeledChoiceComboBox(
                viewModel.ruleProperty().presetHexagonProperty(),
                AppLocalization.getText(CONWAY_CONFIG_PRESET_HEXAGON),
                AppLocalization.getText(CONWAY_CONFIG_PRESET_HEXAGON_TOOLTIP),
                FXStyleClasses.CONFIG_COMBOBOX
        );

        bindVisibilityToCellShape(presetTriangleControl.label(), presetTriangleControl.controlRegion(),
                CellShape.TRIANGLE);
        bindVisibilityToCellShape(presetSquareControl.label(), presetSquareControl.controlRegion(), CellShape.SQUARE);
        bindVisibilityToCellShape(presetHexagonControl.label(), presetHexagonControl.controlRegion(),
                CellShape.HEXAGON);

        registerPresetReapplication(presetTriangleControl.controlRegion());
        registerPresetReapplication(presetSquareControl.controlRegion());
        registerPresetReapplication(presetHexagonControl.controlRegion());

        var inputControl = FXComponentFactory.createLabeledStringTextBox(
                viewModel.ruleProperty().stringProperty(),
                viewModel.ruleProperty().labelProperty(),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT_PROMPT),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT_TOOLTIP),
                AppLocalization.getText(CONWAY_CONFIG_RULES_INPUT_CLEAR_TOOLTIP),
                FXStyleClasses.CONFIG_TEXTBOX
        );

        var rulesControl = createTransitionRulesControl(viewModel.getSurviveProperties(),
                viewModel.getBirthProperties(),
                viewModel.transitionRulesProperty(),
                viewModel.maxNeighborCountProperty());

        var rulesPane = createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_RULES),
                presetTriangleControl, presetSquareControl, presetHexagonControl, inputControl, rulesControl);

        return createConfigMainBox(structurePane, layoutPane, initializationPane, rulesPane);
    }

    /**
     * Registers handlers that apply the selected preset again when the user confirms it in the popup list.
     *
     * <p>A {@link ComboBox} reports only a changed selection, so selecting the preset that is already selected would
     * not restore its rule after the user changed the checkboxes. Applying a newly selected preset a second time has
     * no effect.
     *
     * @param comboBox the combo box of the presets of one cell shape
     */
    private void registerPresetReapplication(ComboBox<? extends ConwayRulePreset> comboBox) {
        Runnable reapplyPreset = () -> reapplyPreset(comboBox.getValue());
        comboBox.skinProperty().addListener((_, _, skin) -> registerPresetConfirmationHandlers(skin, reapplyPreset));
    }

    private void reapplyPreset(@Nullable ConwayRulePreset preset) {
        if (preset != null) {
            viewModel.ruleProperty().applyRuleText(preset.ruleString());
        }
    }

    private Label createRulesLabel(String text, Tooltip tooltip, HPos horizontalAlignment, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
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
        gridPane.add(createRulesLabel(AppLocalization.getText(CONWAY_CONFIG_RULES_SURVIVE), tooltip, HPos.LEFT,
                ConwayStyleClasses.CONWAY_TRANSITIONRULES_LABEL), 0, 1);
        gridPane.add(createRulesLabel(AppLocalization.getText(CONWAY_CONFIG_RULES_BIRTH), tooltip, HPos.LEFT,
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
            birthCheckBox.getStyleClass().add(FXStyleClasses.CONFIG_CHECKBOX);
            gridPane.add(birthCheckBox, 1 + index, 2);
            GridPane.setHalignment(birthCheckBox, HPos.CENTER);
        }

        return new FXComponentFactory.LabeledControl<>(label, gridPane);
    }

}
