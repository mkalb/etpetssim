package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.model.SimulationConfig;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import de.mkalb.etpetssim.ui.InputDoubleIntRangeProperty;
import de.mkalb.etpetssim.ui.InputDoubleProperty;
import de.mkalb.etpetssim.ui.InputIntegerIntervalProperty;
import de.mkalb.etpetssim.ui.InputIntegerProperty;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.StringBinding;
import javafx.beans.value.ObservableBooleanValue;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Skin;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base class for building simulation configuration views.
 *
 * @param <CON> immutable simulation config type
 * @param <VM>  config view model type
 */
public abstract class AbstractConfigView<CON extends SimulationConfig, VM extends AbstractConfigViewModel<CON>> {

    private static final String BUTTON_TEXT_COLLAPSE = "▲";
    private static final String BUTTON_TEXT_EXPAND = "▼";

    protected final VM viewModel;
    private @Nullable Button toggleButton;

    protected AbstractConfigView(VM viewModel) {
        this.viewModel = viewModel;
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

    /**
     * Creates the button that collapses all collapsible panes when at least one of them is expanded, and otherwise
     * expands them all. Its icon, tooltip, and accessible text describe the action of the next click.
     *
     * @param titledPanes the config panes; panes that are not collapsible are ignored
     * @return the button
     */
    private static Button createToggleButton(TitledPane... titledPanes) {
        List<TitledPane> collapsiblePanes = Arrays.stream(titledPanes)
                .filter(TitledPane::isCollapsible)
                .toList();
        BooleanBinding anyExpanded = Bindings.createBooleanBinding(
                () -> collapsiblePanes.stream().anyMatch(TitledPane::isExpanded),
                collapsiblePanes.stream().map(TitledPane::expandedProperty).toArray(Observable[]::new)
        );
        StringBinding actionText = Bindings.when(anyExpanded)
                .then(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SECTIONS_COLLAPSE_TOOLTIP))
                .otherwise(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SECTIONS_EXPAND_TOOLTIP));

        Tooltip tooltip = new Tooltip();
        tooltip.textProperty().bind(actionText);

        Button button = new Button();
        button.getStyleClass().add(FXStyleClasses.CONFIG_TOGGLE_BUTTON);
        button.textProperty().bind(Bindings.when(anyExpanded)
                .then(BUTTON_TEXT_COLLAPSE)
                .otherwise(BUTTON_TEXT_EXPAND));
        button.accessibleTextProperty().bind(actionText);
        button.setTooltip(tooltip);
        button.setOnAction(_ -> toggleExpanded(collapsiblePanes));
        return button;
    }

    private static void toggleExpanded(List<TitledPane> collapsiblePanes) {
        boolean expand = collapsiblePanes.stream().noneMatch(TitledPane::isExpanded);
        collapsiblePanes.forEach(pane -> pane.setExpanded(expand));
    }

    /**
     * Builds the configuration UI region.
     *
     * @return root region for simulation configuration
     */
    public abstract Region buildConfigRegion();

    protected final Region createConfigMainBox(TitledPane... titledPanes) {
        Button newToggleButton = createToggleButton(titledPanes);
        toggleButton = newToggleButton;
        HBox configHBox = new HBox(newToggleButton);
        configHBox.getChildren().addAll(titledPanes);
        configHBox.getStyleClass().add(FXStyleClasses.CONFIG_HBOX);

        Label configValidationLabel = FXComponentFactory.createLabel("", FXStyleClasses.CONFIG_VALIDATION_LABEL);
        configValidationLabel.textProperty().bind(viewModel.configValidationMessageProperty());
        configValidationLabel.visibleProperty().bind(viewModel.hasConfigValidationIssuesProperty());
        configValidationLabel.managedProperty().bind(configValidationLabel.visibleProperty());
        configValidationLabel.setWrapText(true);

        VBox configContentVBox = new VBox(configHBox, configValidationLabel);

        ScrollPane configScrollPane = new HorizontalScrollPane(configContentVBox);
        configScrollPane.getStyleClass().add(FXStyleClasses.CONFIG_SCROLLPANE);
        configScrollPane.setFitToHeight(false);
        configScrollPane.setFitToWidth(false);
        configScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        return configScrollPane;
    }

    /**
     * Creates a titled config pane that stacks the labels and control regions of the given controls.
     *
     * <p>The control regions are disabled while the simulation state is not startable. A control region whose
     * disable property is already bound, e.g., by {@link #bindDisabledWhileUnused(FXComponentFactory.LabeledControl,
     * ObservableBooleanValue)}, keeps its binding. A pane without controls is disabled and not collapsible.
     *
     * @param title   the pane title
     * @param content the labeled controls in display order
     * @return the titled pane
     */
    @SafeVarargs
    protected final TitledPane createConfigTitledPane(String title,
                                                      FXComponentFactory.LabeledControl<? extends Region>... content) {
        return createConfigTitledPane(title, List.of(content));
    }

    private TitledPane createConfigTitledPane(String title,
                                              List<FXComponentFactory.LabeledControl<? extends Region>> content) {
        VBox box = new VBox();
        for (FXComponentFactory.LabeledControl<? extends Region> labeledControl : content) {
            box.getChildren().addAll(labeledControl.label(), labeledControl.controlRegion());
            if (!labeledControl.controlRegion().disableProperty().isBound()) {
                labeledControl.controlRegion().disableProperty().bind(Bindings.createBooleanBinding(
                        () -> !viewModel.getSimulationState().isStartable(),
                        viewModel.simulationStateProperty()
                ));
            }
        }
        box.getStyleClass().add(FXStyleClasses.CONFIG_VBOX);

        TitledPane pane = FXComponentFactory.createSectionPane(title, box, FXStyleClasses.CONFIG_TITLEDPANE);
        pane.setCollapsible(!content.isEmpty());
        pane.setExpanded(!content.isEmpty());
        pane.setDisable(content.isEmpty());
        return pane;
    }

    /**
     * Creates the rule preset selection of one cell shape, which is visible only while this cell shape is selected.
     *
     * @param cellShape      the cell shape for which the selection is visible
     * @param presetProperty the preset property of the cell shape
     * @param labelKey       the localization key of the label
     * @param tooltipKey     the localization key of the tooltip
     * @param reapplyPreset  applies the confirmed preset again
     * @param <P>            the preset type of the cell shape
     * @return the labeled preset combo box
     * @see #createRulePresetControl(ObservableBooleanValue, InputChoiceProperty, String, String, Consumer)
     */
    protected final <P> FXComponentFactory.LabeledControl<ComboBox<P>> createRulePresetControl(
            CellShape cellShape,
            InputChoiceProperty<P> presetProperty,
            String labelKey,
            String tooltipKey,
            Consumer<? super P> reapplyPreset) {
        return createRulePresetControl(viewModel.cellShapeProperty().property().isEqualTo(cellShape),
                presetProperty, labelKey, tooltipKey, reapplyPreset);
    }

    /**
     * Creates a rule preset selection that is visible only while the given condition is {@code true}.
     *
     * <p>Confirming the selected preset again in the popup list (click or Enter) passes it to {@code reapplyPreset}. A
     * {@link ComboBox} reports only a changed selection, so selecting the preset that is already selected would not
     * restore its rule after the user changed the rule. Applying a newly selected preset a second time must have no
     * effect.
     *
     * @param visible        the condition under which the selection is visible
     * @param presetProperty the preset property
     * @param labelKey       the localization key of the label
     * @param tooltipKey     the localization key of the tooltip
     * @param reapplyPreset  applies the confirmed preset again
     * @param <P>            the preset type
     * @return the labeled preset combo box
     */
    protected final <P> FXComponentFactory.LabeledControl<ComboBox<P>> createRulePresetControl(
            ObservableBooleanValue visible,
            InputChoiceProperty<P> presetProperty,
            String labelKey,
            String tooltipKey,
            Consumer<? super P> reapplyPreset) {
        var presetControl = FXComponentFactory.createLabeledChoiceComboBox(
                presetProperty,
                AppLocalization.getText(labelKey),
                AppLocalization.getText(tooltipKey),
                FXStyleClasses.CONFIG_COMBOBOX
        );
        Label label = presetControl.label();
        ComboBox<P> comboBox = presetControl.controlRegion();
        label.visibleProperty().bind(visible);
        label.managedProperty().bind(label.visibleProperty());
        comboBox.visibleProperty().bind(visible);
        comboBox.managedProperty().bind(comboBox.visibleProperty());
        Runnable reapplySelectedPreset = () -> reapplyPreset.accept(comboBox.getValue());
        comboBox.skinProperty().addListener(
                (_, _, skin) -> registerPresetConfirmationHandlers(skin, reapplySelectedPreset));
        return presetControl;
    }

    /**
     * Disables the label and the control region of a labeled control while the given condition is {@code true},
     * e.g., while the selection of another control does not use it.
     *
     * <p>The control region also stays disabled while the simulation state is not startable. This method may be
     * called before or after the control is added to its pane with
     * {@link #createConfigTitledPane(String, FXComponentFactory.LabeledControl[])}; its binding takes precedence.
     *
     * @param labeledControl the labeled control to disable
     * @param unused         the condition under which the control is not used
     */
    protected final void bindDisabledWhileUnused(FXComponentFactory.LabeledControl<? extends Region> labeledControl,
                                                 ObservableBooleanValue unused) {
        labeledControl.label().disableProperty().bind(unused);
        labeledControl.controlRegion().disableProperty().bind(Bindings.createBooleanBinding(
                () -> !viewModel.getSimulationState().isStartable() || unused.get(),
                viewModel.simulationStateProperty(),
                unused
        ));
    }

    @SafeVarargs
    protected final TitledPane createStructurePane(
            FXComponentFactory.LabeledControl<? extends Region>... additionalContent) {
        List<FXComponentFactory.LabeledControl<? extends Region>> content =
                new ArrayList<>(4 + additionalContent.length);

        if (viewModel.cellShapeProperty().hasMultipleValidValues()) {
            content.add(FXComponentFactory.createLabeledChoiceComboBox(
                    viewModel.cellShapeProperty(),
                    AppLocalization.getText(CellShape.labelResourceKey()),
                    AppLocalization.getText(SimulationLocalizationKeys.CONFIG_CELL_SHAPE_TOOLTIP),
                    FXStyleClasses.CONFIG_COMBOBOX
            ));
        }

        if (viewModel.gridEdgeBehaviorProperty().hasMultipleValidValues()) {
            content.add(FXComponentFactory.createLabeledChoiceComboBox(
                    viewModel.gridEdgeBehaviorProperty(),
                    AppLocalization.getText(GridEdgeBehavior.labelResourceKey()),
                    AppLocalization.getText(SimulationLocalizationKeys.CONFIG_GRID_EDGE_BEHAVIOR_TOOLTIP),
                    FXStyleClasses.CONFIG_COMBOBOX
            ));
        }

        content.add(FXComponentFactory.createLabeledIntSpinner(
                viewModel.gridWidthProperty(),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_GRID_WIDTH),
                formatIntRangeTooltip(SimulationLocalizationKeys.CONFIG_GRID_WIDTH_TOOLTIP,
                        viewModel.gridWidthProperty()),
                FXStyleClasses.CONFIG_SPINNER
        ));

        content.add(FXComponentFactory.createLabeledIntSpinner(
                viewModel.gridHeightProperty(),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_GRID_HEIGHT),
                formatIntRangeTooltip(SimulationLocalizationKeys.CONFIG_GRID_HEIGHT_TOOLTIP,
                        viewModel.gridHeightProperty()),
                FXStyleClasses.CONFIG_SPINNER
        ));

        Collections.addAll(content, additionalContent);

        return createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_STRUCTURE),
                content
        );
    }

    @SafeVarargs
    protected final TitledPane createLayoutPane(
            FXComponentFactory.LabeledControl<? extends Region>... additionalContent) {
        List<FXComponentFactory.LabeledControl<? extends Region>> content =
                new ArrayList<>(2 + additionalContent.length);

        content.add(FXComponentFactory.createLabeledIntSlider(
                viewModel.cellEdgeLengthProperty(),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_CELL_EDGE_LENGTH),
                formatIntRangeTooltip(SimulationLocalizationKeys.CONFIG_CELL_EDGE_LENGTH_TOOLTIP,
                        viewModel.cellEdgeLengthProperty()),
                FXStyleClasses.CONFIG_SLIDER
        ));

        if (viewModel.cellDisplayModeProperty().hasMultipleValidValues()) {
            content.add(FXComponentFactory.createLabeledChoiceComboBox(
                    viewModel.cellDisplayModeProperty(),
                    AppLocalization.getText(CellDisplayMode.labelResourceKey()),
                    AppLocalization.getText(SimulationLocalizationKeys.CONFIG_CELL_DISPLAY_MODE_TOOLTIP),
                    FXStyleClasses.CONFIG_COMBOBOX
            ));
        }

        Collections.addAll(content, additionalContent);

        return createConfigTitledPane(
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_LAYOUT),
                content
        );
    }

    protected final FXComponentFactory.LabeledControl<? extends Region> createSeedControl() {
        return FXComponentFactory.createLabeledStringTextBoxWithAdopt(
                viewModel.seedProperty().stringProperty(),
                viewModel.seedProperty().labelProperty(),
                viewModel.seedProperty().labelProperty(),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_PROMPT),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_TOOLTIP),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_ADOPT_TOOLTIP),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_CLEAR_TOOLTIP),
                FXStyleClasses.CONFIG_TEXT_HBOX
        );
    }

    /**
     * Creates the neighborhood mode selection, which is disabled while hexagon cells are selected, because hexagon
     * cells have the same neighbors in all neighborhood modes. The selected value stays unchanged.
     *
     * @param neighborhoodModeProperty the neighborhood mode property of the config ViewModel
     * @return the labeled neighborhood mode control
     */
    protected final FXComponentFactory.LabeledControl<? extends Region> createNeighborhoodModeControl(
            InputChoiceProperty<NeighborhoodMode> neighborhoodModeProperty) {
        var neighborhoodModeControl = FXComponentFactory.createLabeledChoiceComboBox(
                neighborhoodModeProperty,
                AppLocalization.getText(NeighborhoodMode.labelResourceKey()),
                AppLocalization.getText(SimulationLocalizationKeys.CONFIG_NEIGHBORHOOD_MODE_TOOLTIP),
                FXStyleClasses.CONFIG_COMBOBOX
        );
        bindDisabledWhileUnused(neighborhoodModeControl,
                viewModel.cellShapeProperty().property().isEqualTo(CellShape.HEXAGON));
        return neighborhoodModeControl;
    }

    /**
     * Formats a range tooltip with the bounds of the property as whole percentages of the active locale.
     *
     * @param key      the resource key of the tooltip, which receives the bounds as {@code %1$s} and {@code %2$s}
     * @param property the property whose bounds are formatted
     * @return the formatted tooltip
     */
    protected final String formatPercentRangeTooltip(String key, InputDoubleProperty property) {
        return formatPercentRangeTooltip(key, property, 0);
    }

    /**
     * Formats a range tooltip with the bounds of the property as percentages of the active locale with at most
     * {@code decimalPlaces} decimal places (e.g., {@code 0.25%} with two decimal places, but {@code 2%} instead of
     * {@code 2.00%}).
     *
     * @param key           the resource key of the tooltip, which receives the bounds as {@code %1$s} and
     *                      {@code %2$s}
     * @param property      the property whose bounds are formatted
     * @param decimalPlaces the maximum number of decimal places of the percentages
     * @return the formatted tooltip
     */
    protected final String formatPercentRangeTooltip(String key, InputDoubleProperty property, int decimalPlaces) {
        return AppLocalization.getFormattedText(key,
                AppLocalization.formatPercent(property.min(), 0, decimalPlaces),
                AppLocalization.formatPercent(property.max(), 0, decimalPlaces)
        );
    }

    protected final String formatDoubleRangeTooltip(String key, InputDoubleProperty property) {
        return AppLocalization.getFormattedText(key,
                property.min(), property.max());
    }

    protected final String formatIntRangeTooltip(String key, InputIntegerProperty property) {
        return AppLocalization.getFormattedText(key,
                property.min(), property.max());
    }

    protected final String formatIntRangeTooltip(String key, InputIntegerIntervalProperty property) {
        return AppLocalization.getFormattedText(key,
                property.min(), property.max());
    }

    @SuppressWarnings("SameParameterValue")
    protected final String formatIntRangeTooltip(String key, InputDoubleIntRangeProperty property) {
        return AppLocalization.getFormattedText(key,
                property.min(), property.max());
    }

    /**
     * Returns the button that collapses and expands all config panes.
     *
     * @return the button, or {@code null} before the config region is built
     */
    final @Nullable Button toggleButton() {
        return toggleButton;
    }

}
