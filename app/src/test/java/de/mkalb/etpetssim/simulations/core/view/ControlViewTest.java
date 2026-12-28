package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.engine.executor.StepTimingStatistics;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationExecutionMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class ControlViewTest {

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static Fixture createFixture() {
        ObjectProperty<SimulationState> simulationState = new SimpleObjectProperty<>(SimulationState.READY);
        var viewModel = new ControlViewModel(simulationState);
        var view = new ControlView(viewModel);
        Region controlRegion = view.buildControlRegion();
        HBox controlHBox = assertInstanceOf(HBox.class,
                assertInstanceOf(ScrollPane.class, controlRegion).getContent());
        return new Fixture(simulationState, viewModel, view, controlRegion, controlHBox);
    }

    private static String formatMillis(double millis) {
        return AppLocalization.getFormattedText(SimulationLocalizationKeys.CONTROL_CALCULATION_TIME_VALUE, millis);
    }

    private static String formatTooltip(String minimum, String maximum) {
        return AppLocalization.getFormattedText(
                SimulationLocalizationKeys.CONTROL_CALCULATION_TIME_TOOLTIP, minimum, maximum);
    }

    private static Node child(Node parent, int index) {
        return assertInstanceOf(Parent.class, parent).getChildrenUnmodifiable().get(index);
    }

    @Test
    void testBuildControlRegion() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            HBox controlHBox = fixture.controlHBox();
            Label stepTitleLabel = assertInstanceOf(Label.class, child(fixture.observationBox(), 0));

            assertAll(
                    () -> assertEquals(4, controlHBox.getChildren().size()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_START),
                            fixture.actionButton().getText()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_CANCEL),
                            fixture.cancelButton().getText()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_CANCEL_TOOLTIP),
                            fixture.cancelButton().getTooltip().getText()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE),
                            fixture.exportImageButton().getText()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE_TOOLTIP),
                            fixture.exportImageButton().getTooltip().getText()),
                    () -> assertTrue(fixture.exportImageButton().isDisabled()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_STEP_TITLE),
                            stepTitleLabel.getText()),
                    () -> assertEquals(AppLocalization.getFormattedText(
                                    SimulationLocalizationKeys.CONTROL_STEP_DURATION_TOOLTIP,
                                    fixture.viewModel().stepDurationProperty().min(),
                                    fixture.viewModel().stepDurationProperty().max()),
                            fixture.stepDurationLabel().getTooltip().getText()),
                    () -> assertEquals(AppLocalization.getFormattedText(
                                    SimulationLocalizationKeys.CONTROL_STEP_COUNT_TOOLTIP,
                                    fixture.viewModel().stepCountProperty().min(),
                                    fixture.viewModel().stepCountProperty().max()),
                            fixture.stepCountLabel().getTooltip().getText())
            );
        });
    }

    @Test
    void testBuildControlRegionShowsStepDurationOnlyInTimedMode() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            Node stepDurationBox = child(fixture.stepConfigPane(), 0);
            Node stepCountBox = child(fixture.stepConfigPane(), 1);

            fixture.viewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.TIMED);
            boolean durationVisibleWhenTimed = stepDurationBox.isVisible() && stepDurationBox.isManaged();
            boolean countVisibleWhenTimed = stepCountBox.isVisible() || stepCountBox.isManaged();
            fixture.viewModel().simulationExecutionModeProperty().setValue(SimulationExecutionMode.BATCH_SINGLE);

            assertAll(
                    () -> assertTrue(durationVisibleWhenTimed),
                    () -> assertFalse(countVisibleWhenTimed),
                    () -> assertFalse(stepDurationBox.isVisible()),
                    () -> assertFalse(stepDurationBox.isManaged()),
                    () -> assertTrue(stepCountBox.isVisible()),
                    () -> assertTrue(stepCountBox.isManaged())
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "READY, control.start, control.start.tooltip",
            "CANCELED, control.start, control.start.tooltip",
            "RUNNING_TIMED, control.pause, control.pause.tooltip",
            "RUNNING_BATCH, control.pause, control.pause.tooltip",
            "PAUSED, control.resume, control.resume.tooltip"
    })
    void testBuildControlRegionBindsActionButtonTexts(SimulationState state, String expectedKey,
                                                      String expectedTooltipKey) {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();

            fixture.simulationState().set(state);

            assertAll(
                    () -> assertEquals(AppLocalization.getText(expectedKey), fixture.actionButton().getText()),
                    () -> assertEquals(AppLocalization.getText(expectedTooltipKey),
                            fixture.actionButton().getTooltip().getText())
            );
        });
    }

    @Test
    void testBuildControlRegionShowsPlaceholderTextWhileTransitioning() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();

            fixture.simulationState().set(SimulationState.INITIALIZING);

            assertEquals("...", fixture.actionButton().getText());
        });
    }

    @ParameterizedTest
    @CsvSource({
            "READY,            false, true,  false, false",
            "INITIALIZING,     true,  false, true,  true",
            "RUNNING_TIMED,    false, false, true,  true",
            "RUNNING_BATCH,    false, false, true,  true",
            "PAUSING_BATCH,    true,  true,  true,  true",
            "PAUSED,           false, false, false, true",
            "CANCELLING_BATCH, true,  true,  true,  true",
            "CANCELED,         false, true,  false, false",
            "FINISHED,         false, true,  false, false",
            "ERROR,            false, true,  false, false",
            "SHUTTING_DOWN,    true,  true,  true,  true"
    })
    void testBuildControlRegionBindsDisabledStates(SimulationState state,
                                                   boolean actionDisabled,
                                                   boolean cancelDisabled,
                                                   boolean configDisabled,
                                                   boolean startModeDisabled) {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();

            fixture.simulationState().set(state);

            Node pauseBox = fixture.pauseBox();
            assertAll(
                    () -> assertEquals(actionDisabled, fixture.actionButton().isDisabled()),
                    () -> assertEquals(cancelDisabled, fixture.cancelButton().isDisabled()),
                    () -> assertEquals(configDisabled, child(fixture.executionModeBox(), 1).isDisabled()),
                    () -> assertEquals(configDisabled, child(child(fixture.stepConfigPane(), 0), 1).isDisabled()),
                    () -> assertEquals(configDisabled, child(child(fixture.stepConfigPane(), 1), 1).isDisabled()),
                    () -> assertEquals(configDisabled, child(pauseBox, 3).isDisabled()),
                    () -> assertEquals(startModeDisabled, child(pauseBox, 1).isDisabled())
            );
        });
    }

    @Test
    void testBuildControlRegionForwardsButtonActions() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            fixture.simulationState().set(SimulationState.PAUSED);

            fixture.actionButton().fire();
            fixture.cancelButton().fire();

            assertAll(
                    () -> assertTrue(fixture.viewModel().actionButtonRequestedProperty().get()),
                    () -> assertTrue(fixture.viewModel().cancelButtonRequestedProperty().get())
            );
        });
    }

    @Test
    void testBuildControlRegionScrollsInsteadOfShrinkingContent() {
        FXTestSupport.runAndWait(() -> {
            var viewModel = new ControlViewModel(new SimpleObjectProperty<>(SimulationState.READY));
            ScrollPane controlRegion = assertInstanceOf(ScrollPane.class,
                    new ControlView(viewModel).buildControlRegion());
            Region content = assertInstanceOf(Region.class, controlRegion.getContent());
            new Scene(controlRegion);
            controlRegion.applyCss();
            double contentWidth = content.prefWidth(-1);
            double narrowWidth = contentWidth - 20.0d;

            controlRegion.resize(narrowWidth, controlRegion.prefHeight(narrowWidth));
            controlRegion.layout();

            assertAll(
                    () -> assertTrue(content.getWidth() >= contentWidth),
                    () -> assertTrue(controlRegion.getViewportBounds().getHeight() >= content.getHeight())
            );
        });
    }

    @Test
    void testBuildControlRegionKeepsSizeWhenCalculationTimeChanges() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            HBox controlHBox = fixture.controlHBox();
            VBox observationBox = fixture.observationBox();
            Scene scene = new Scene(fixture.controlRegion());
            scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
            scene.getRoot().applyCss();
            double widthWithPlaceholder = observationBox.prefWidth(-1);

            fixture.view().setStepTimingStatistics(
                    new StepTimingStatistics(999_999_999L, 1L, 999_999_999L, 1_999_999_998L, 999_999_999L));
            scene.getRoot().applyCss();

            assertAll(
                    () -> assertEquals(widthWithPlaceholder, observationBox.prefWidth(-1), 0.01d),
                    () -> assertTrue(observationBox.prefHeight(-1)
                            <= assertInstanceOf(Region.class, controlHBox.getChildren().get(1)).prefHeight(-1))
            );
        });
    }

    @Test
    void testSetStepCount() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            Label stepNumberLabel = assertInstanceOf(Label.class, child(fixture.observationBox(), 1));

            String initialText = stepNumberLabel.getText();
            fixture.view().setStepCount(1_234);

            assertAll(
                    () -> assertEquals(AppLocalization.getFormattedText(
                            SimulationLocalizationKeys.CONTROL_STEP_NUMBER, 0), initialText),
                    () -> assertEquals(AppLocalization.getFormattedText(
                            SimulationLocalizationKeys.CONTROL_STEP_NUMBER, 1_234), stepNumberLabel.getText())
            );
        });
    }

    @Test
    void testSetStepTimingStatistics() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            Label titleLabel = assertInstanceOf(Label.class, child(fixture.observationBox(), 2));
            Label valueLabel = assertInstanceOf(Label.class, child(fixture.observationBox(), 3));

            fixture.view().setStepTimingStatistics(
                    new StepTimingStatistics(2_000_000L, 42_000L, 1_234_567_000L, 1_236_609_000L, 412_203_000L));

            assertAll(
                    () -> assertEquals(AppLocalization.getText(
                            SimulationLocalizationKeys.CONTROL_CALCULATION_TIME_TITLE), titleLabel.getText()),
                    () -> assertEquals(formatMillis(412.203d), valueLabel.getText()),
                    () -> assertEquals(formatTooltip(formatMillis(0.042d), formatMillis(1_234.567d)),
                            valueLabel.getTooltip().getText()),
                    () -> assertSame(valueLabel.getTooltip(), titleLabel.getTooltip())
            );
        });
    }

    @Test
    void testSetStepTimingStatisticsUpdatesTooltipOnlyForNewMinimumOrMaximum() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            Label valueLabel = assertInstanceOf(Label.class, child(fixture.observationBox(), 3));

            fixture.view().setStepTimingStatistics(
                    new StepTimingStatistics(3_000_000L, 2_000_000L, 3_000_000L, 5_000_000L, 2_500_000L));
            String firstTooltip = valueLabel.getTooltip().getText();
            fixture.view().setStepTimingStatistics(
                    new StepTimingStatistics(2_200_000L, 2_000_000L, 3_000_000L, 7_200_000L, 2_400_000L));
            String unchangedTooltip = valueLabel.getTooltip().getText();
            String averageText = valueLabel.getText();
            fixture.view().setStepTimingStatistics(
                    new StepTimingStatistics(1_000_000L, 1_000_000L, 3_000_000L, 8_200_000L, 2_050_000L));
            String newMinimumTooltip = valueLabel.getTooltip().getText();
            fixture.view().setStepTimingStatistics(
                    new StepTimingStatistics(4_000_000L, 1_000_000L, 4_000_000L, 12_200_000L, 2_440_000L));

            assertAll(
                    () -> assertEquals(formatTooltip(formatMillis(2.0d), formatMillis(3.0d)), firstTooltip),
                    () -> assertSame(firstTooltip, unchangedTooltip),
                    () -> assertEquals(formatMillis(2.4d), averageText),
                    () -> assertEquals(formatTooltip(formatMillis(1.0d), formatMillis(3.0d)), newMinimumTooltip),
                    () -> assertEquals(formatTooltip(formatMillis(1.0d), formatMillis(4.0d)),
                            valueLabel.getTooltip().getText())
            );
        });
    }

    @Test
    void testSetStepTimingStatisticsShowsPlaceholderWithoutSteps() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            Label valueLabel = assertInstanceOf(Label.class, child(fixture.observationBox(), 3));
            String unknownText = AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_VALUE_UNKNOWN);
            String initialText = valueLabel.getText();
            String initialTooltip = valueLabel.getTooltip().getText();

            fixture.view().setStepTimingStatistics(new StepTimingStatistics(1L, 1L, 1L, 1L, 1L));
            fixture.view().setStepTimingStatistics(StepTimingStatistics.empty());

            assertAll(
                    () -> assertEquals(unknownText, initialText),
                    () -> assertEquals(unknownText, valueLabel.getText()),
                    () -> assertEquals(formatTooltip(unknownText, unknownText), initialTooltip),
                    () -> assertEquals(formatTooltip(unknownText, unknownText), valueLabel.getTooltip().getText())
            );
        });
    }

    @Test
    void testRegisterExportImageHandler() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            Button exportImageButton = fixture.exportImageButton();
            BooleanProperty exportAvailable = new SimpleBooleanProperty(false);
            AtomicInteger exportCount = new AtomicInteger();

            fixture.view().registerExportImageHandler(exportCount::incrementAndGet, exportAvailable);
            boolean disabledWhileUnavailable = exportImageButton.isDisabled();
            exportAvailable.set(true);
            boolean disabledWhileAvailable = exportImageButton.isDisabled();
            exportImageButton.fire();

            assertAll(
                    () -> assertTrue(disabledWhileUnavailable),
                    () -> assertFalse(disabledWhileAvailable),
                    () -> assertEquals(1, exportCount.get())
            );
        });
    }

    private record Fixture(
            ObjectProperty<SimulationState> simulationState,
            ControlViewModel viewModel,
            ControlView view,
            Region controlRegion,
            HBox controlHBox) {

        Button actionButton() {
            return assertInstanceOf(Button.class, child(controlHBox.getChildren().getFirst(), 0));
        }

        Button cancelButton() {
            return assertInstanceOf(Button.class, child(controlHBox.getChildren().getFirst(), 1));
        }

        Button exportImageButton() {
            return assertInstanceOf(Button.class, child(controlHBox.getChildren().getFirst(), 2));
        }

        VBox executionModeBox() {
            return assertInstanceOf(VBox.class, child(controlHBox.getChildren().get(1), 0));
        }

        StackPane stepConfigPane() {
            return assertInstanceOf(StackPane.class, child(controlHBox.getChildren().get(1), 1));
        }

        VBox pauseBox() {
            return assertInstanceOf(VBox.class, child(controlHBox.getChildren().get(1), 2));
        }

        Label stepDurationLabel() {
            return assertInstanceOf(Label.class, child(child(stepConfigPane(), 0), 0));
        }

        Label stepCountLabel() {
            return assertInstanceOf(Label.class, child(child(stepConfigPane(), 1), 0));
        }

        VBox observationBox() {
            return assertInstanceOf(VBox.class, controlHBox.getChildren().get(3));
        }

    }

}
