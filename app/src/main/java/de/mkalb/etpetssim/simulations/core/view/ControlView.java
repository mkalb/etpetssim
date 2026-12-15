package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationExecutionMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStartMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationTerminationCheckMode;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableBooleanValue;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * View of the simulation controls: the action, cancel, and image export buttons, the execution settings, and the step
 * number.
 */
public final class ControlView {

    private final ControlViewModel viewModel;
    private final Label stepNumberLabel = new Label();
    private final Button exportImageButton;

    public ControlView(ControlViewModel viewModel) {
        this.viewModel = viewModel;
        exportImageButton = createControlButton(
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE));
        exportImageButton.setTooltip(
                new Tooltip(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE_TOOLTIP)));
        exportImageButton.setDisable(true);
    }

    private static Button createControlButton(String text) {
        Button controlButton = new Button(text);
        controlButton.getStyleClass().add(FXStyleClasses.CONTROL_BUTTON);
        return controlButton;
    }

    public Region buildControlRegion() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox controlHBox = new HBox(createControlButtonPane(), createControlConfigPane(), spacer,
                createControlObservationPane());
        controlHBox.getStyleClass().add(FXStyleClasses.CONTROL_HBOX);
        // Scroll instead of cutting off the labels
        controlHBox.setMinWidth(Region.USE_PREF_SIZE);

        ScrollPane controlScrollPane = new HorizontalScrollPane(controlHBox);
        controlScrollPane.getStyleClass().add(FXStyleClasses.CONTROL_SCROLLPANE);
        controlScrollPane.setFitToHeight(false);
        controlScrollPane.setFitToWidth(true);
        controlScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        return controlScrollPane;
    }

    /**
     * Sets the displayed simulation step count.
     *
     * <p><strong>Threading:</strong> Must be called on the JavaFX Application Thread.
     * Callers originating from a background thread must marshal the call via
     * {@code Platform.runLater(...)}.
     *
     * @param stepCount current step count
     */
    public void setStepCount(int stepCount) {
        stepNumberLabel.setText(
                AppLocalization.getFormattedText(SimulationLocalizationKeys.CONTROL_STEP_NUMBER, stepCount));
    }

    /**
     * Registers the handler of the image export button.
     *
     * <p>The button is disabled until a handler is registered and afterward enabled only while
     * {@code exportAvailable} is {@code true}. A later registration replaces the previous one.
     *
     * <p><strong>Threading:</strong> Must be called on the JavaFX Application Thread.
     *
     * @param exportHandler   called on the JavaFX Application Thread when the user clicks the button
     * @param exportAvailable whether there is an image to export
     */
    public void registerExportImageHandler(Runnable exportHandler, ObservableBooleanValue exportAvailable) {
        exportImageButton.setOnAction(_ -> exportHandler.run());
        exportImageButton.disableProperty().bind(Bindings.not(exportAvailable));
    }

    private Pane createControlButtonPane() {
        String textStart = AppLocalization.getText(SimulationLocalizationKeys.CONTROL_START);
        String textPause = AppLocalization.getText(SimulationLocalizationKeys.CONTROL_PAUSE);
        String textResume = AppLocalization.getText(SimulationLocalizationKeys.CONTROL_RESUME);
        String textCancel = AppLocalization.getText(SimulationLocalizationKeys.CONTROL_CANCEL);

        Button actionButton = createControlButton(textStart);
        Button cancelButton = createControlButton(textCancel);

        actionButton.textProperty().bind(
                Bindings.createStringBinding(() -> {
                    if (viewModel.getSimulationState().isStartable()) {
                        return textStart;
                    } else if (viewModel.getSimulationState().isRunning()) {
                        return textPause;
                    } else if (viewModel.getSimulationState().isPaused()) {
                        return textResume;
                    } else {
                        return "...";
                    }
                }, viewModel.simulationStateProperty())
        );
        bindActionButtonDisabled(actionButton);
        bindCancelButtonDisabled(cancelButton);

        actionButton.setOnAction(_ -> viewModel.requestActionButton());
        cancelButton.setOnAction(_ -> viewModel.requestCancelButton());

        HBox buttonBox = new HBox(actionButton, cancelButton, exportImageButton);
        buttonBox.getStyleClass().add(FXStyleClasses.CONTROL_BUTTON_HBOX);
        return buttonBox;
    }

    private Pane createControlConfigPane() {
        var simulationExecutionModeControl = FXComponentFactory
                .createLabeledChoiceRadioButtons(viewModel.simulationExecutionModeProperty(),
                        FXComponentFactory.createVBox(FXStyleClasses.CONFIG_RADIOBUTTON_BOX),
                        AppLocalization.getText(SimulationExecutionMode.labelResourceKey()),
                        AppLocalization.getText(SimulationLocalizationKeys.CONTROL_SIMULATION_EXECUTION_MODE_TOOLTIP),
                        FXStyleClasses.CONFIG_RADIOBUTTON
                );

        bindControlConfigDisabled(simulationExecutionModeControl.controlRegion());

        var stepDurationControl = FXComponentFactory.createLabeledIntSlider(
                viewModel.stepDurationProperty(),
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_STEP_DURATION),
                AppLocalization.getFormattedText(SimulationLocalizationKeys.CONTROL_STEP_DURATION_TOOLTIP,
                        viewModel.stepDurationProperty().min(),
                        viewModel.stepDurationProperty().max()),
                FXStyleClasses.CONFIG_SLIDER
        );

        bindControlConfigDisabled(stepDurationControl.controlRegion());

        var stepCountControl = FXComponentFactory.createLabeledIntSpinner(viewModel.stepCountProperty(),
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_STEP_COUNT),
                AppLocalization.getFormattedText(SimulationLocalizationKeys.CONTROL_STEP_COUNT_TOOLTIP,
                        viewModel.stepCountProperty().min(),
                        viewModel.stepCountProperty().max()),
                FXStyleClasses.CONFIG_SPINNER);

        bindControlConfigDisabled(stepCountControl.controlRegion());

        var startModeControl = FXComponentFactory.createLabeledChoiceCheckBox(viewModel.startModeProperty(),
                SimulationStartMode.START_PAUSED,
                SimulationStartMode.START_IMMEDIATELY,
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_START_PAUSED),
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_START_PAUSED_TOOLTIP),
                FXStyleClasses.CONFIG_CHECKBOX
        );

        bindNotStartableDisabled(startModeControl.controlRegion());

        var terminationCheckControl = FXComponentFactory
                .createLabeledChoiceCheckBox(viewModel.terminationCheckModeProperty(),
                        SimulationTerminationCheckMode.CHECKED,
                        SimulationTerminationCheckMode.UNCHECKED,
                        AppLocalization.getText(SimulationLocalizationKeys.CONTROL_TERMINATION_CHECK),
                        AppLocalization.getText(SimulationLocalizationKeys.CONTROL_TERMINATION_CHECK_TOOLTIP),
                        FXStyleClasses.CONFIG_CHECKBOX
                );

        bindControlConfigDisabled(terminationCheckControl.controlRegion());

        VBox simulationExecutionModeBox = new VBox(simulationExecutionModeControl.label(),
                simulationExecutionModeControl.controlRegion());
        simulationExecutionModeBox.getStyleClass().add(FXStyleClasses.CONTROL_CONFIG_VBOX);

        VBox stepDurationBox = new VBox(stepDurationControl.label(), stepDurationControl.controlRegion());
        stepDurationBox.getStyleClass().add(FXStyleClasses.CONTROL_CONFIG_VBOX);

        VBox stepCountBox = new VBox(stepCountControl.label(), stepCountControl.controlRegion());
        stepCountBox.getStyleClass().add(FXStyleClasses.CONTROL_CONFIG_VBOX);

        VBox pauseBox = new VBox(startModeControl.label(), startModeControl.controlRegion(),
                terminationCheckControl.label(), terminationCheckControl.controlRegion());
        pauseBox.getStyleClass().add(FXStyleClasses.CONTROL_CONFIG_VBOX);

        // Show stepDurationBox only in TIMED mode
        stepDurationBox.visibleProperty()
                .bind(viewModel.simulationExecutionModeProperty().property().isEqualTo(SimulationExecutionMode.TIMED));
        stepDurationBox.managedProperty().bind(stepDurationBox.visibleProperty());

        // Show stepCountBox only in BATCH mode (not TIMED mode)
        stepCountBox.visibleProperty()
                .bind(viewModel.simulationExecutionModeProperty().property()
                        .isNotEqualTo(SimulationExecutionMode.TIMED));
        stepCountBox.managedProperty().bind(stepCountBox.visibleProperty());

        StackPane stepConfigPane = new StackPane(stepDurationBox, stepCountBox);

        HBox configBox = new HBox(simulationExecutionModeBox, stepConfigPane, pauseBox);
        configBox.getStyleClass().add(FXStyleClasses.CONTROL_CONFIG_HBOX);
        return configBox;
    }

    private Pane createControlObservationPane() {
        Label stepTitleLabel = new Label(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_STEP_TITLE));

        VBox observationBox = new VBox(stepTitleLabel, stepNumberLabel);
        observationBox.getStyleClass().add(FXStyleClasses.CONTROL_OBSERVATION_VBOX);
        return observationBox;
    }

    private void bindActionButtonDisabled(Button actionButton) {
        actionButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !viewModel.getSimulationState().isStartable()
                        && !viewModel.getSimulationState().isRunning()
                        && !viewModel.getSimulationState().isPaused(),
                viewModel.simulationStateProperty()
        ));
    }

    private void bindCancelButtonDisabled(Button cancelButton) {
        cancelButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !viewModel.getSimulationState().isRunning()
                        && !viewModel.getSimulationState().isPaused()
                        && (viewModel.getSimulationState() != SimulationState.INITIALIZING),
                viewModel.simulationStateProperty()
        ));
    }

    private void bindControlConfigDisabled(Region region) {
        region.disableProperty().bind(Bindings.createBooleanBinding(
                viewModel::isControlConfigDisabled,
                viewModel.simulationStateProperty()
        ));
    }

    private void bindNotStartableDisabled(Region region) {
        region.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !viewModel.getSimulationState().isStartable(),
                viewModel.simulationStateProperty()
        ));
    }

}
