package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Border;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class FXComponentFactoryTest {

    private static final String PERCENT_LABEL_FORMAT = "Value: %1$s";
    private static final String STYLE_CLASS = "test-style";
    private static final String TOOLTIP = "tooltip";

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static InputIntegerIntervalProperty createIntervalProperty() {
        return InputIntegerIntervalProperty.of(5, 15, 0, 20, 5);
    }

    private static FXComponentFactory.LabeledControl<HBox> createIntervalControl(
            InputIntegerIntervalProperty property) {
        return FXComponentFactory.createLabeledIntIntervalSpinners(property, "Age", TOOLTIP, STYLE_CLASS);
    }

    private static Spinner<?> intervalSpinner(FXComponentFactory.LabeledControl<HBox> control, IntervalSide side) {
        int index = switch (side) {
            case LOWER -> 0;
            case UPPER -> 1;
        };
        return (Spinner<?>) control.controlRegion().getChildren().get(index);
    }

    private static HBox createTextBox(StringProperty inputProperty) {
        return FXComponentFactory.createLabeledStringTextBox(inputProperty, new SimpleStringProperty("label"),
                "Label: %s", "prompt", TOOLTIP, "clear", FXStyleClasses.CONFIG_TEXT_HBOX).controlRegion();
    }

    private static HBox createTextBoxWithAdopt(StringProperty inputProperty, StringProperty adoptValueProperty) {
        return FXComponentFactory.createLabeledStringTextBoxWithAdopt(inputProperty, new SimpleStringProperty("label"),
                adoptValueProperty, "Label: %s", "prompt", TOOLTIP, "adopt", "clear",
                FXStyleClasses.CONFIG_TEXT_HBOX).controlRegion();
    }

    private static void runWithFocusedStage(HBox textBox, Consumer<Scene> test) {
        Stage stage = new Stage();
        Scene scene = new Scene(new VBox(textBox, new Button("next")), 400.0d, 200.0d);
        scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
        stage.setScene(scene);
        try {
            stage.show();
            stage.requestFocus();
            test.accept(scene);
        } finally {
            stage.close();
        }
    }

    private static void pressAndRelease(Button button, KeyCode keyCode) {
        button.requestFocus();
        for (EventType<KeyEvent> eventType : List.of(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) {
            Event.fireEvent(button, new KeyEvent(eventType, "", "", keyCode, false, false, false, false));
        }
    }

    private static void pressTab(Scene scene, boolean shiftDown) {
        Event.fireEvent(scene.getFocusOwner(),
                new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, shiftDown, false, false, false));
    }

    private static void assertFocusTraversal(Scene scene, List<Control> controls) {
        controls.getFirst().requestFocus();
        for (Control control : controls.subList(1, controls.size())) {
            pressTab(scene, false);
            assertSame(control, scene.getFocusOwner());
        }
        for (Control control : controls.reversed().subList(1, controls.size())) {
            pressTab(scene, true);
            assertSame(control, scene.getFocusOwner());
        }
    }

    private static void assertFocusedAtEnd(TextField textField, String expectedText) {
        assertAll(
                () -> assertEquals(expectedText, textField.getText()),
                () -> assertTrue(textField.isFocused()),
                () -> assertEquals(expectedText.length(), textField.getCaretPosition()),
                () -> assertEquals("", textField.getSelectedText())
        );
    }

    private static void assertFocusBorderKeepsLayout(Scene scene, HBox textBox, Button button) {
        textBox.getChildren().getFirst().requestFocus();
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        List<Bounds> boundsBefore = layoutBoundsInParent(textBox);

        button.requestFocus();
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        Border border = button.getBorder();

        assertAll(
                () -> assertNotNull(border),
                () -> assertEquals(new Insets(-2.0d), border.getStrokes().getFirst().getInsets()),
                () -> assertEquals(-1.0d, button.getViewOrder(), 0.0d),
                () -> assertEquals(boundsBefore, layoutBoundsInParent(textBox))
        );
    }

    private static List<Bounds> layoutBoundsInParent(HBox textBox) {
        return textBox.getChildren().stream()
                .map(node -> node.localToParent(node.getLayoutBounds()))
                .toList();
    }

    @Test
    void testCreateLabel() {
        FXTestSupport.runAndWait(() -> {
            Label label = FXComponentFactory.createLabel("Label", STYLE_CLASS);

            assertAll(
                    () -> assertEquals("Label", label.getText()),
                    () -> assertTrue(label.getStyleClass().contains(STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateHBox() {
        FXTestSupport.runAndWait(() -> {
            HBox hBox = FXComponentFactory.createHBox(STYLE_CLASS);

            assertTrue(hBox.getStyleClass().contains(STYLE_CLASS));
        });
    }

    @Test
    void testCreateVBox() {
        FXTestSupport.runAndWait(() -> {
            VBox vBox = FXComponentFactory.createVBox(STYLE_CLASS);

            assertTrue(vBox.getStyleClass().contains(STYLE_CLASS));
        });
    }

    @Test
    void testCreateSectionPane() {
        FXTestSupport.runAndWait(() -> {
            Label content = new Label();

            TitledPane sectionPane = FXComponentFactory.createSectionPane("title", content, STYLE_CLASS);

            assertAll(
                    () -> assertEquals("title", sectionPane.getText()),
                    () -> assertSame(content, sectionPane.getContent()),
                    () -> assertTrue(sectionPane.isExpanded()),
                    () -> assertEquals(AppLocalization.getText(AppLocalizationKeys.SIMULATION_SECTION_ROLE),
                            sectionPane.getAccessibleRoleDescription()),
                    () -> assertTrue(sectionPane.getStyleClass().contains(STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateLogoView() {
        FXTestSupport.runAndWait(() -> {
            Image smallIcon = new WritableImage(16, 16);
            Image largeIcon = new WritableImage(128, 128);
            Image mediumIcon = new WritableImage(64, 64);

            ImageView logoView = FXComponentFactory.createLogoView(List.of(smallIcon, largeIcon, mediumIcon))
                    .orElseThrow();

            assertAll(
                    () -> assertSame(largeIcon, logoView.getImage()),
                    () -> assertEquals(64.0d, logoView.getLayoutBounds().getWidth(), 0.0d),
                    () -> assertEquals(64.0d, logoView.getLayoutBounds().getHeight(), 0.0d)
            );
        });
    }

    @Test
    void testCreateLogoViewReturnsEmptyWithoutIcons() {
        assertTrue(FXComponentFactory.createLogoView(List.of()).isEmpty());
    }

    @Test
    void testCreateLabeledChoiceRadioButtons() {
        FXTestSupport.runAndWait(() -> {
            InputChoiceProperty<TestMode> property = InputChoiceProperty.ofEnum(
                    TestMode.ALPHA,
                    TestMode.class,
                    TestMode::name);
            VBox container = new VBox();

            FXComponentFactory.LabeledControl<VBox> control = FXComponentFactory.createLabeledChoiceRadioButtons(
                    property,
                    container,
                    "Mode: %s",
                    TOOLTIP,
                    STYLE_CLASS);

            RadioButton alphaButton = (RadioButton) container.getChildren().getFirst();
            RadioButton betaButton = (RadioButton) container.getChildren().get(1);
            RadioButton gammaButton = (RadioButton) container.getChildren().get(2);
            boolean alphaSelectedInitially = alphaButton.isSelected();
            betaButton.setSelected(true);
            TestMode valueAfterButtonSelection = property.getValue();
            property.setValue(TestMode.GAMMA);

            assertAll(
                    () -> assertSame(container, control.controlRegion()),
                    () -> assertEquals("Mode: GAMMA", control.label().getText()),
                    () -> assertSame(container, control.label().getLabelFor()),
                    () -> assertEquals(3, container.getChildren().size()),
                    () -> assertEquals("ALPHA", alphaButton.getText()),
                    () -> assertTrue(alphaButton.getStyleClass().contains(STYLE_CLASS)),
                    () -> assertSame(control.label().getTooltip(), alphaButton.getTooltip()),
                    () -> assertTrue(alphaSelectedInitially),
                    () -> assertEquals(TestMode.BETA, betaButton.getUserData()),
                    () -> assertEquals(TestMode.BETA, valueAfterButtonSelection),
                    () -> assertEquals(TestMode.GAMMA, property.getValue()),
                    () -> assertTrue(gammaButton.isSelected()),
                    () -> assertFalse(betaButton.isSelected())
            );
        });
    }

    @Test
    void testCreateLabeledChoiceCheckBox() {
        FXTestSupport.runAndWait(() -> {
            InputChoiceProperty<TestToggle> property = InputChoiceProperty.ofEnum(
                    TestToggle.OFF,
                    TestToggle.class,
                    TestToggle::name);

            FXComponentFactory.LabeledControl<CheckBox> control = FXComponentFactory.createLabeledChoiceCheckBox(
                    property,
                    TestToggle.ON,
                    TestToggle.OFF,
                    "Toggle: %s",
                    TOOLTIP,
                    STYLE_CLASS);
            CheckBox checkBox = control.controlRegion();

            checkBox.setSelected(true);
            TestToggle afterSelection = property.getValue();
            property.setValue(TestToggle.OFF);

            assertAll(
                    () -> assertEquals(TestToggle.ON, afterSelection),
                    () -> assertEquals(TestToggle.OFF, property.getValue()),
                    () -> assertFalse(checkBox.isSelected()),
                    () -> assertEquals("Toggle: OFF", control.label().getText()),
                    () -> assertSame(checkBox, control.label().getLabelFor()),
                    () -> assertSame(control.label().getTooltip(), checkBox.getTooltip()),
                    () -> assertTrue(checkBox.getStyleClass().contains(STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateLabeledChoiceCheckBoxRejectsInvalidMappings() {
        FXTestSupport.runAndWait(() -> {
            InputChoiceProperty<TestMode> threeValueProperty = InputChoiceProperty.ofEnum(
                    TestMode.ALPHA,
                    TestMode.class,
                    TestMode::name);
            InputChoiceProperty<TestToggle> twoValueProperty = InputChoiceProperty.ofEnum(
                    TestToggle.OFF,
                    TestToggle.class,
                    TestToggle::name);

            InputChoiceProperty<TestMode> twoModeProperty = InputChoiceProperty.ofList(
                    TestMode.ALPHA,
                    List.of(TestMode.ALPHA, TestMode.BETA),
                    TestMode::name);

            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> FXComponentFactory.createLabeledChoiceCheckBox(
                                    threeValueProperty, TestMode.ALPHA, TestMode.BETA, "%s", TOOLTIP, STYLE_CLASS)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> FXComponentFactory.createLabeledChoiceCheckBox(
                                    twoModeProperty, TestMode.GAMMA, TestMode.ALPHA, "%s", TOOLTIP, STYLE_CLASS)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> FXComponentFactory.createLabeledChoiceCheckBox(
                                    twoModeProperty, TestMode.ALPHA, TestMode.GAMMA, "%s", TOOLTIP, STYLE_CLASS)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> FXComponentFactory.createLabeledChoiceCheckBox(
                                    twoValueProperty, TestToggle.ON, TestToggle.ON, "%s", TOOLTIP, STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateLabeledChoiceComboBox() {
        FXTestSupport.runAndWait(() -> {
            InputChoiceProperty<String> property = InputChoiceProperty.ofList(
                    "alpha",
                    List.of("alpha", "beta", "gamma"),
                    String::toUpperCase);

            FXComponentFactory.LabeledControl<ComboBox<String>> control =
                    FXComponentFactory.createLabeledChoiceComboBox(property, "Choice: %s", TOOLTIP, STYLE_CLASS);
            ComboBox<String> comboBox = control.controlRegion();

            comboBox.setValue("beta");
            String valueAfterComboChange = property.getValue();
            property.setValue("gamma");

            assertAll(
                    () -> assertEquals(List.of("alpha", "beta", "gamma"), comboBox.getItems()),
                    () -> assertEquals("beta", valueAfterComboChange),
                    () -> assertEquals("gamma", comboBox.getValue()),
                    () -> assertEquals("Choice: GAMMA", control.label().getText()),
                    () -> assertSame(comboBox, control.label().getLabelFor()),
                    () -> assertSame(control.label().getTooltip(), comboBox.getTooltip()),
                    () -> assertTrue(comboBox.getStyleClass().contains(STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateLabeledChoiceComboBoxWithCleanupRegistrar() {
        FXTestSupport.runAndWait(() -> {
            InputChoiceProperty<String> property = InputChoiceProperty.ofList(
                    "alpha",
                    List.of("alpha", "beta", "gamma"),
                    String::toUpperCase);
            AtomicReference<Runnable> cleanup = new AtomicReference<>();

            FXComponentFactory.LabeledControl<ComboBox<String>> control =
                    FXComponentFactory.createLabeledChoiceComboBox(
                            property,
                            "Choice: %s",
                            TOOLTIP,
                            STYLE_CLASS,
                            cleanup::set);
            ComboBox<String> comboBox = control.controlRegion();

            comboBox.setValue("beta");
            String valueAfterComboChange = property.getValue();
            property.setValue("gamma");
            String comboValueAfterPropertyChange = comboBox.getValue();
            Runnable cleanupRunnable = cleanup.get();
            assertNotNull(cleanupRunnable);
            cleanupRunnable.run();
            property.setValue("alpha");

            assertAll(
                    // Cleanup unbinds the label, so it stays at the last synchronized value ("gamma").
                    () -> assertEquals("Choice: GAMMA", control.label().getText()),
                    () -> assertEquals("beta", valueAfterComboChange),
                    () -> assertEquals("gamma", comboValueAfterPropertyChange),
                    () -> assertEquals("gamma", comboBox.getValue())
            );
        });
    }

    @Test
    void testCreateLabeledIntSlider() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleIntRangeProperty property = InputDoubleIntRangeProperty.of(3, 0, 10);

            FXComponentFactory.LabeledControl<Slider> control = FXComponentFactory.createLabeledIntSlider(
                    property,
                    "%.0f px",
                    TOOLTIP,
                    STYLE_CLASS);
            Slider slider = control.controlRegion();

            slider.setValue(7.0d);
            double propertyValueAfterSliderChange = property.getValue();
            property.setValue(2.0d);

            assertAll(
                    () -> assertEquals(0.0d, slider.getMin()),
                    () -> assertEquals(10.0d, slider.getMax()),
                    () -> assertEquals(10.0d, slider.getMajorTickUnit()),
                    () -> assertEquals(9, slider.getMinorTickCount()),
                    () -> assertTrue(slider.isSnapToTicks()),
                    () -> assertTrue(slider.isShowTickLabels()),
                    () -> assertTrue(slider.isShowTickMarks()),
                    () -> assertEquals(7.0d, propertyValueAfterSliderChange),
                    () -> assertEquals(2.0d, slider.getValue()),
                    () -> assertEquals("2 px", control.label().getText()),
                    () -> assertSame(slider, control.label().getLabelFor())
            );
        });
    }

    @Test
    void testCreateLabeledIntSpinner() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerProperty property = InputIntegerProperty.of(10, 0, 20, 5);

            FXComponentFactory.LabeledControl<Spinner<Integer>> control = FXComponentFactory.createLabeledIntSpinner(
                    property,
                    "%d items",
                    TOOLTIP,
                    STYLE_CLASS);
            Spinner<Integer> spinner = control.controlRegion();

            spinner.getEditor().setText("14");
            spinner.getEditor().getOnAction().handle(null);
            int normalizedPropertyValue = property.getValue();
            String normalizedEditorText = spinner.getEditor().getText();
            spinner.getEditor().setText("invalid");
            spinner.getEditor().getOnAction().handle(null);

            assertAll(
                    () -> assertTrue(spinner.isEditable()),
                    () -> assertEquals(AppLocalization.getText(AppLocalizationKeys.CONFIG_SPINNER_ROLE),
                            spinner.getAccessibleRoleDescription()),
                    () -> assertEquals(15, normalizedPropertyValue),
                    () -> assertEquals("15", normalizedEditorText),
                    () -> assertEquals("15", spinner.getEditor().getText()),
                    () -> assertEquals(Integer.valueOf(15), spinner.getValueFactory().getValue()),
                    () -> assertEquals("15 items", control.label().getText()),
                    () -> assertSame(spinner, control.label().getLabelFor())
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "99999999999, 20",
            "-99999999999, 0",
            "2147483648, 20",
            "-2147483649, 0",
            "'', 10",
            "-, 10"
    })
    void testCreateLabeledIntSpinnerNormalizesEditorText(String text, int expectedValue) {
        FXTestSupport.runAndWait(() -> {
            InputIntegerProperty property = InputIntegerProperty.of(10, 0, 20, 5);
            Spinner<Integer> spinner = FXComponentFactory.createLabeledIntSpinner(
                    property,
                    "%d items",
                    TOOLTIP,
                    STYLE_CLASS).controlRegion();

            spinner.getEditor().setText(text);
            spinner.getEditor().getOnAction().handle(null);

            assertAll(
                    () -> assertEquals(expectedValue, property.getValue()),
                    () -> assertEquals(Integer.valueOf(expectedValue), spinner.getValueFactory().getValue()),
                    () -> assertEquals(String.valueOf(expectedValue), spinner.getEditor().getText())
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "99999999999, 20",
            "-99999999999, 0",
            "14, 15",
            "'', 10",
            "-, 10"
    })
    void testCreateLabeledIntSpinnerNormalizesCommittedValue(String text, int expectedValue) {
        FXTestSupport.runAndWait(() -> {
            InputIntegerProperty property = InputIntegerProperty.of(10, 0, 20, 5);
            Spinner<Integer> spinner = FXComponentFactory.createLabeledIntSpinner(
                    property,
                    "%d items",
                    TOOLTIP,
                    STYLE_CLASS).controlRegion();

            spinner.getEditor().setText(text);
            spinner.commitValue();

            assertAll(
                    () -> assertEquals(expectedValue, property.getValue()),
                    () -> assertEquals(Integer.valueOf(expectedValue), spinner.getValueFactory().getValue())
            );
        });
    }

    @Test
    void testCreateLabeledIntSpinnerUpdatesSpinnerWhenPropertyChanges() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerProperty property = InputIntegerProperty.of(10, 0, 20, 5);
            Spinner<Integer> spinner = FXComponentFactory.createLabeledIntSpinner(
                    property,
                    "%d items",
                    TOOLTIP,
                    STYLE_CLASS).controlRegion();

            property.setValue(5);

            assertEquals(Integer.valueOf(5), spinner.getValueFactory().getValue());
        });
    }

    @Test
    void testCreateLabeledIntSpinnerUpdatesPropertyOnStep() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerProperty property = InputIntegerProperty.of(10, 0, 20, 5);
            Spinner<Integer> spinner = FXComponentFactory.createLabeledIntSpinner(
                    property,
                    "%d items",
                    TOOLTIP,
                    STYLE_CLASS).controlRegion();

            spinner.increment();
            int valueAfterIncrement = property.getValue();
            spinner.decrement(2);

            assertAll(
                    () -> assertEquals(15, valueAfterIncrement),
                    () -> assertEquals(5, property.getValue()),
                    () -> assertEquals(Integer.valueOf(5), spinner.getValueFactory().getValue()),
                    () -> assertEquals("5", spinner.getEditor().getText())
            );
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinners() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();

            FXComponentFactory.LabeledControl<HBox> control = createIntervalControl(property);
            HBox hBox = control.controlRegion();
            Spinner<?> lowerSpinner = intervalSpinner(control, IntervalSide.LOWER);
            Spinner<?> upperSpinner = intervalSpinner(control, IntervalSide.UPPER);

            assertAll(
                    () -> assertEquals(2, hBox.getChildren().size()),
                    () -> assertTrue(hBox.getStyleClass().contains(FXStyleClasses.CONFIG_SPINNER_HBOX)),
                    () -> assertTrue(lowerSpinner.isEditable()),
                    () -> assertTrue(upperSpinner.isEditable()),
                    () -> assertTrue(lowerSpinner.getStyleClass().contains(STYLE_CLASS)),
                    () -> assertTrue(upperSpinner.getStyleClass().contains(STYLE_CLASS)),
                    () -> assertEquals(5, lowerSpinner.getValue()),
                    () -> assertEquals(15, upperSpinner.getValue()),
                    () -> assertEquals("Age", control.label().getText()),
                    () -> assertSame(lowerSpinner, control.label().getLabelFor()),
                    () -> assertEquals(TOOLTIP, control.label().getTooltip().getText()),
                    () -> assertSame(control.label().getTooltip(), lowerSpinner.getTooltip()),
                    () -> assertSame(control.label().getTooltip(), upperSpinner.getTooltip())
            );
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinnersFormatsLabel() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            FXComponentFactory.LabeledControl<HBox> control = FXComponentFactory.createLabeledIntIntervalSpinners(
                    property,
                    "Age: %1$d - %2$d",
                    TOOLTIP,
                    STYLE_CLASS);

            Spinner<?> upperSpinner = intervalSpinner(control, IntervalSide.UPPER);
            upperSpinner.getEditor().setText("20");
            upperSpinner.getEditor().getOnAction().handle(null);

            assertEquals("Age: 5 - 20", control.label().getText());
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinnersSetsAccessibleTexts() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            FXComponentFactory.LabeledControl<HBox> control = FXComponentFactory.createLabeledIntIntervalSpinners(
                    property,
                    "Age: %1$d - %2$d",
                    TOOLTIP,
                    STYLE_CLASS);

            property.setUpper(20);

            assertAll(
                    () -> assertEquals("Age: 5 - 20, "
                                    + AppLocalization.getText(AppLocalizationKeys.CONFIG_INTERVAL_MIN),
                            intervalSpinner(control, IntervalSide.LOWER).getAccessibleText()),
                    () -> assertEquals("Age: 5 - 20, "
                                    + AppLocalization.getText(AppLocalizationKeys.CONFIG_INTERVAL_MAX),
                            intervalSpinner(control, IntervalSide.UPPER).getAccessibleText())
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "LOWER, 14, 15, 15",
            "LOWER, 20, 15, 15",
            "LOWER, -3, 0, 15",
            "LOWER, 99999999999, 15, 15",
            "LOWER, '', 5, 15",
            "LOWER, -, 5, 15",
            "UPPER, 6, 5, 5",
            "UPPER, 0, 5, 5",
            "UPPER, 99999999999, 5, 20",
            "UPPER, -99999999999, 5, 5",
            "UPPER, '', 5, 15",
            "UPPER, -, 5, 15"
    })
    void testCreateLabeledIntIntervalSpinnersNormalizesEditorText(IntervalSide side, String text,
                                                                  int expectedLower, int expectedUpper) {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            var control = createIntervalControl(property);
            Spinner<?> spinner = intervalSpinner(control, side);
            int expectedValue = (side == IntervalSide.LOWER) ? expectedLower : expectedUpper;

            spinner.getEditor().setText(text);
            spinner.getEditor().getOnAction().handle(null);

            assertAll(
                    () -> assertEquals(expectedLower, property.getLower()),
                    () -> assertEquals(expectedUpper, property.getUpper()),
                    () -> assertEquals(expectedValue, spinner.getValue()),
                    () -> assertEquals(String.valueOf(expectedValue), spinner.getEditor().getText())
            );
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinnersLimitsCommittedValue() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            var control = createIntervalControl(property);
            Spinner<?> lowerSpinner = intervalSpinner(control, IntervalSide.LOWER);
            Spinner<?> upperSpinner = intervalSpinner(control, IntervalSide.UPPER);

            lowerSpinner.getEditor().setText("20");
            lowerSpinner.commitValue();
            int lowerAfterCommit = property.getLower();
            upperSpinner.getEditor().setText("0");
            upperSpinner.commitValue();

            assertAll(
                    () -> assertEquals(15, lowerAfterCommit),
                    () -> assertEquals(15, property.getUpper()),
                    () -> assertEquals(15, upperSpinner.getValue())
            );
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinnersLimitsSteps() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            var control = createIntervalControl(property);
            Spinner<?> lowerSpinner = intervalSpinner(control, IntervalSide.LOWER);
            Spinner<?> upperSpinner = intervalSpinner(control, IntervalSide.UPPER);

            lowerSpinner.increment(5);
            int lowerAfterIncrement = property.getLower();
            upperSpinner.decrement(5);
            int upperAfterDecrement = property.getUpper();
            upperSpinner.increment();
            lowerSpinner.decrement(5);

            assertAll(
                    () -> assertEquals(15, lowerAfterIncrement),
                    () -> assertEquals(15, upperAfterDecrement),
                    () -> assertEquals(0, property.getLower()),
                    () -> assertEquals(20, property.getUpper()),
                    () -> assertEquals(0, lowerSpinner.getValue()),
                    () -> assertEquals(20, upperSpinner.getValue()),
                    () -> assertEquals("0", lowerSpinner.getEditor().getText()),
                    () -> assertEquals("20", upperSpinner.getEditor().getText())
            );
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinnersUpdatesSpinnersOnPropertyChange() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            var control = createIntervalControl(property);
            Spinner<?> lowerSpinner = intervalSpinner(control, IntervalSide.LOWER);
            Spinner<?> upperSpinner = intervalSpinner(control, IntervalSide.UPPER);

            property.setUpper(20);
            property.setLower(20);
            lowerSpinner.decrement();

            assertAll(
                    () -> assertEquals(15, property.getLower()),
                    () -> assertEquals(20, property.getUpper()),
                    () -> assertEquals(15, lowerSpinner.getValue()),
                    () -> assertEquals(20, upperSpinner.getValue())
            );
        });
    }

    @Test
    void testCreateLabeledIntIntervalSpinnersKeepsPropertyBeyondOtherValue() {
        FXTestSupport.runAndWait(() -> {
            InputIntegerIntervalProperty property = createIntervalProperty();
            createIntervalControl(property);

            property.setLower(20);
            int lowerAfterSet = property.getLower();
            property.setUpper(20);

            assertAll(
                    () -> assertEquals(20, lowerAfterSet),
                    () -> assertEquals(20, property.getLower()),
                    () -> assertEquals(20, property.getUpper())
            );
        });
    }

    @Test
    void testCreateLabeledPercentSlider() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.255d, 0.0d, 1.0d);

            FXComponentFactory.LabeledControl<Slider> control = FXComponentFactory.createLabeledPercentSlider(
                    property,
                    PERCENT_LABEL_FORMAT,
                    TOOLTIP,
                    STYLE_CLASS);
            Slider slider = control.controlRegion();

            double initialRoundedValue = property.getValue();
            slider.setValue(0.333d);

            assertAll(
                    () -> assertEquals(0.26d, initialRoundedValue, 0.000_001d),
                    () -> assertEquals(0.33d, slider.getValue(), 0.000_001d),
                    () -> assertEquals(0.33d, property.getValue(), 0.000_001d),
                    () -> assertEquals("Value: 33%", control.label().getText()),
                    () -> assertEquals(9, slider.getMinorTickCount()),
                    () -> assertEquals(0.01d, slider.getBlockIncrement(), 0.000_001d),
                    () -> assertSame(slider, control.label().getLabelFor())
            );
        });
    }

    @Test
    void testCreateLabeledPercentSliderRoundsExternalPropertyChange() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.5d, 0.0d, 1.0d);
            FXComponentFactory.LabeledControl<Slider> control = FXComponentFactory.createLabeledPercentSlider(
                    property, PERCENT_LABEL_FORMAT, TOOLTIP, STYLE_CLASS);

            property.setValue(0.333d);

            assertAll(
                    () -> assertEquals(0.33d, property.getValue(), 0.000_001d),
                    () -> assertEquals(0.33d, control.controlRegion().getValue(), 0.000_001d),
                    () -> assertEquals("Value: 33%", control.label().getText())
            );
        });
    }

    @Test
    void testCreateLabeledPercentSliderRoundsRangeInward() {
        FXTestSupport.runAndWait(() -> {
            Slider offGridSlider = FXComponentFactory.createLabeledPercentSlider(
                            InputDoubleProperty.of(0.5d, 0.004d, 0.996d), PERCENT_LABEL_FORMAT, TOOLTIP, STYLE_CLASS)
                    .controlRegion();
            Slider onGridSlider = FXComponentFactory.createLabeledPercentSlider(
                            InputDoubleProperty.of(0.5d, 0.07d, 0.57d), PERCENT_LABEL_FORMAT, TOOLTIP, STYLE_CLASS)
                    .controlRegion();

            assertAll(
                    () -> assertEquals(0.01d, offGridSlider.getMin(), 0.000_001d),
                    () -> assertEquals(0.99d, offGridSlider.getMax(), 0.000_001d),
                    () -> assertEquals(0.07d, onGridSlider.getMin(), 0.000_001d),
                    () -> assertEquals(0.57d, onGridSlider.getMax(), 0.000_001d)
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "0.075, 0.071, 0.079",
            "0.075, 0.07, 0.0799",
            "1.5, 1.0, 2.0",
            "-0.75, -1.0, -0.5",
            "1.5e20, 1.0e20, 2.0e20",
            "-1.5e20, -2.0e20, -1.0e20"
    })
    void testCreateLabeledPercentSliderRejectsRangeWithoutTwoWholePercents(double value, double min, double max) {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(value, min, max);

            assertThrows(IllegalArgumentException.class, () -> FXComponentFactory.createLabeledPercentSlider(
                    property, PERCENT_LABEL_FORMAT, TOOLTIP, STYLE_CLASS));
        });
    }

    @Test
    void testCreateLabeledPercentSliderWithDecimalPlaces() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.001_04d, 0.0d, 0.02d);

            FXComponentFactory.LabeledControl<Slider> control = FXComponentFactory.createLabeledPercentSlider(
                    property,
                    2,
                    PERCENT_LABEL_FORMAT,
                    TOOLTIP,
                    STYLE_CLASS);
            Slider slider = control.controlRegion();

            double initialRoundedValue = property.getValue();
            String initialLabelText = control.label().getText();
            slider.setValue(0.012_345d);

            assertAll(
                    () -> assertEquals(0.001d, initialRoundedValue, 0.000_000_001d),
                    () -> assertEquals("Value: 0.10%", initialLabelText),
                    () -> assertEquals(0.012_3d, slider.getValue(), 0.000_000_001d),
                    () -> assertEquals(0.012_3d, property.getValue(), 0.000_000_001d),
                    () -> assertEquals("Value: 1.23%", control.label().getText()),
                    () -> assertEquals(0.0d, slider.getMin(), 0.000_000_001d),
                    () -> assertEquals(0.02d, slider.getMax(), 0.000_000_001d),
                    () -> assertEquals(1, slider.getMinorTickCount()),
                    () -> assertEquals(0.000_1d, slider.getBlockIncrement(), 0.000_000_001d)
            );
        });
    }

    @Test
    void testCreateLabeledPercentSliderWithDecimalPlacesRoundsRangeInward() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.1d, 0.000_45d, 0.199_96d);
            Slider slider = FXComponentFactory.createLabeledPercentSlider(
                    property, 1, PERCENT_LABEL_FORMAT, TOOLTIP, STYLE_CLASS).controlRegion();

            assertAll(
                    () -> assertEquals(0.001d, slider.getMin(), 0.000_000_001d),
                    () -> assertEquals(0.199d, slider.getMax(), 0.000_000_001d),
                    () -> assertEquals(0, slider.getMinorTickCount())
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "0.5, 0.0, 1.0, -1",
            "0.5, 0.0, 1.0, 8",
            "0.00105, 0.00101, 0.00109, 2"
    })
    void testCreateLabeledPercentSliderWithDecimalPlacesRejectsInvalidArguments(double value, double min,
                                                                                double max, int decimalPlaces) {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(value, min, max);

            assertThrows(IllegalArgumentException.class, () -> FXComponentFactory.createLabeledPercentSlider(
                    property, decimalPlaces, PERCENT_LABEL_FORMAT, TOOLTIP, STYLE_CLASS));
        });
    }

    @Test
    void testCreateLabeledDoubleSlider() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.255d, 0.0d, 1.0d);

            FXComponentFactory.LabeledControl<Slider> control = FXComponentFactory.createLabeledDoubleSlider(
                    property,
                    2,
                    "%.2f",
                    TOOLTIP,
                    STYLE_CLASS);
            Slider slider = control.controlRegion();

            double initialRoundedValue = property.getValue();
            slider.setValue(0.333d);

            assertAll(
                    () -> assertEquals(0.26d, initialRoundedValue, 0.000_001d),
                    () -> assertEquals(0.33d, slider.getValue(), 0.000_001d),
                    () -> assertEquals(0.33d, property.getValue(), 0.000_001d),
                    // The label uses DoubleProperty.asString, which formats with the default locale.
                    () -> assertEquals(String.format("%.2f", 0.33d), control.label().getText()),
                    () -> assertEquals(0.01d, slider.getBlockIncrement(), 0.000_001d),
                    () -> assertSame(slider, control.label().getLabelFor())
            );
        });
    }

    @Test
    void testCreateLabeledDoubleSliderRoundsExternalPropertyChange() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.5d, 0.123d, 0.877d);
            Slider slider = FXComponentFactory.createLabeledDoubleSlider(
                    property, 2, "%.2f", TOOLTIP, STYLE_CLASS).controlRegion();

            property.setValue(0.333d);
            double roundedValue = property.getValue();
            double roundedSliderValue = slider.getValue();
            property.setValue(0.876d);

            assertAll(
                    () -> assertEquals(0.33d, roundedValue, 0.000_001d),
                    () -> assertEquals(0.33d, roundedSliderValue, 0.000_001d),
                    () -> assertEquals(0.877d, property.getValue(), 0.000_001d),
                    () -> assertEquals(0.877d, slider.getValue(), 0.000_001d)
            );
        });
    }

    @Test
    void testCreateLabeledDoubleSliderClampsRoundedValueToRange() {
        FXTestSupport.runAndWait(() -> {
            InputDoubleProperty property = InputDoubleProperty.of(0.5d, 0.123d, 0.877d);
            Slider slider = FXComponentFactory.createLabeledDoubleSlider(
                    property, 2, "%.2f", TOOLTIP, STYLE_CLASS).controlRegion();

            slider.setValue(0.0d);
            double valueAtMin = property.getValue();
            slider.setValue(1.0d);

            assertAll(
                    () -> assertEquals(0.123d, valueAtMin, 0.000_001d),
                    () -> assertEquals(0.877d, property.getValue(), 0.000_001d)
            );
        });
    }

    @Test
    void testCreateLabeledStringTextBox() {
        FXTestSupport.runAndWait(() -> {
            StringProperty inputProperty = new SimpleStringProperty("initial");
            StringProperty labelProperty = new SimpleStringProperty("label");

            FXComponentFactory.LabeledControl<HBox> control = FXComponentFactory.createLabeledStringTextBox(
                    inputProperty,
                    labelProperty,
                    "Label: %s",
                    "prompt",
                    TOOLTIP,
                    "clear",
                    STYLE_CLASS);
            TextField textField = (TextField) control.controlRegion().getChildren().getFirst();
            Button clearButton = (Button) control.controlRegion().getChildren().get(1);

            textField.setText("changed");
            String valueAfterTextChange = inputProperty.get();
            clearButton.fire();

            assertAll(
                    () -> assertEquals("changed", valueAfterTextChange),
                    () -> assertEquals("", inputProperty.get()),
                    () -> assertEquals("Label: label", control.label().getText()),
                    () -> assertEquals("prompt", textField.getPromptText()),
                    () -> assertSame(textField, control.label().getLabelFor()),
                    () -> assertEquals("clear", clearButton.getTooltip().getText()),
                    () -> assertEquals("clear", clearButton.getAccessibleText()),
                    () -> assertTrue(textField.getStyleClass().contains(STYLE_CLASS)),
                    () -> assertTrue(control.controlRegion().getStyleClass().contains(STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateLabeledStringTextBoxDisablesClearButtonWhileEmpty() {
        FXTestSupport.runAndWait(() -> {
            StringProperty inputProperty = new SimpleStringProperty("");
            Button clearButton = (Button) createTextBox(inputProperty).getChildren().get(1);

            boolean disabledInitially = clearButton.isDisabled();
            inputProperty.set("text");
            boolean disabledWithText = clearButton.isDisabled();
            clearButton.fire();

            assertAll(
                    () -> assertTrue(disabledInitially),
                    () -> assertFalse(disabledWithText),
                    () -> assertTrue(clearButton.isDisabled())
            );
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testCreateLabeledStringTextBoxSupportsFocusTraversal() {
        FXTestSupport.runAndWait(() -> {
            StringProperty inputProperty = new SimpleStringProperty("text");
            HBox textBox = createTextBox(inputProperty);
            TextField textField = (TextField) textBox.getChildren().getFirst();
            Button clearButton = (Button) textBox.getChildren().get(1);

            runWithFocusedStage(textBox, scene -> {
                Button nextButton = (Button) scene.getRoot().getChildrenUnmodifiable().get(1);

                assertFocusTraversal(scene, List.of(textField, clearButton, nextButton));
                inputProperty.set("");
                assertFocusTraversal(scene, List.of(textField, nextButton));
            });
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testCreateLabeledStringTextBoxShowsFocusBorder() {
        FXTestSupport.runAndWait(() -> {
            HBox textBox = createTextBox(new SimpleStringProperty("text"));
            Button clearButton = (Button) textBox.getChildren().get(1);

            runWithFocusedStage(textBox, scene -> assertFocusBorderKeepsLayout(scene, textBox, clearButton));
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @ParameterizedTest
    @EnumSource(value = KeyCode.class, names = {"SPACE", "ENTER"})
    void testCreateLabeledStringTextBoxFocusesTextFieldAfterAction(KeyCode keyCode) {
        FXTestSupport.runAndWait(() -> {
            HBox textBox = createTextBox(new SimpleStringProperty("text"));
            TextField textField = (TextField) textBox.getChildren().getFirst();
            Button clearButton = (Button) textBox.getChildren().get(1);

            runWithFocusedStage(textBox, _ -> {
                pressAndRelease(clearButton, keyCode);

                assertFocusedAtEnd(textField, "");
            });
        });
    }

    @Test
    void testCreateLabeledStringTextBoxWithAdopt() {
        FXTestSupport.runAndWait(() -> {
            StringProperty inputProperty = new SimpleStringProperty("initial");
            StringProperty labelProperty = new SimpleStringProperty("label");
            StringProperty adoptValueProperty = new SimpleStringProperty("adopted");

            FXComponentFactory.LabeledControl<HBox> control = FXComponentFactory.createLabeledStringTextBoxWithAdopt(
                    inputProperty,
                    labelProperty,
                    adoptValueProperty,
                    "Label: %s",
                    "prompt",
                    TOOLTIP,
                    "adopt",
                    "clear",
                    STYLE_CLASS);
            TextField textField = (TextField) control.controlRegion().getChildren().getFirst();
            Button adoptButton = (Button) control.controlRegion().getChildren().get(1);
            Button clearButton = (Button) control.controlRegion().getChildren().get(2);

            adoptButton.fire();
            String valueAfterAdopt = inputProperty.get();
            adoptValueProperty.set("");
            boolean disabledAfterEmptyAdoptValue = adoptButton.isDisabled();
            clearButton.fire();

            assertAll(
                    () -> assertEquals("adopted", valueAfterAdopt),
                    () -> assertTrue(disabledAfterEmptyAdoptValue),
                    () -> assertEquals("adopt", adoptButton.getAccessibleText()),
                    () -> assertEquals("clear", clearButton.getAccessibleText()),
                    () -> assertEquals("", inputProperty.get()),
                    () -> assertEquals("Label: label", control.label().getText()),
                    () -> assertSame(textField, control.label().getLabelFor())
            );
        });
    }

    @Test
    void testCreateLabeledStringTextBoxWithAdoptDisablesClearButtonWhileEmpty() {
        FXTestSupport.runAndWait(() -> {
            HBox textBox = createTextBoxWithAdopt(new SimpleStringProperty(""), new SimpleStringProperty("adopted"));
            Button adoptButton = (Button) textBox.getChildren().get(1);
            Button clearButton = (Button) textBox.getChildren().get(2);

            boolean disabledInitially = clearButton.isDisabled();
            adoptButton.fire();
            boolean disabledAfterAdopt = clearButton.isDisabled();
            clearButton.fire();

            assertAll(
                    () -> assertTrue(disabledInitially),
                    () -> assertFalse(disabledAfterAdopt),
                    () -> assertTrue(clearButton.isDisabled())
            );
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testCreateLabeledStringTextBoxWithAdoptSupportsFocusTraversal() {
        FXTestSupport.runAndWait(() -> {
            StringProperty inputProperty = new SimpleStringProperty("text");
            StringProperty adoptValueProperty = new SimpleStringProperty("adopted");
            HBox textBox = createTextBoxWithAdopt(inputProperty, adoptValueProperty);
            TextField textField = (TextField) textBox.getChildren().getFirst();
            Button adoptButton = (Button) textBox.getChildren().get(1);
            Button clearButton = (Button) textBox.getChildren().get(2);

            runWithFocusedStage(textBox, scene -> {
                Button nextButton = (Button) scene.getRoot().getChildrenUnmodifiable().get(1);

                assertFocusTraversal(scene, List.of(textField, adoptButton, clearButton, nextButton));
                inputProperty.set("");
                assertFocusTraversal(scene, List.of(textField, adoptButton, nextButton));
                adoptValueProperty.set("");
                assertFocusTraversal(scene, List.of(textField, nextButton));
            });
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testCreateLabeledStringTextBoxWithAdoptShowsFocusBorder() {
        FXTestSupport.runAndWait(() -> {
            HBox textBox = createTextBoxWithAdopt(new SimpleStringProperty("text"),
                    new SimpleStringProperty("adopted"));
            Button adoptButton = (Button) textBox.getChildren().get(1);
            Button clearButton = (Button) textBox.getChildren().get(2);

            runWithFocusedStage(textBox, scene -> {
                assertFocusBorderKeepsLayout(scene, textBox, adoptButton);
                assertFocusBorderKeepsLayout(scene, textBox, clearButton);
            });
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @ParameterizedTest
    @EnumSource(value = KeyCode.class, names = {"SPACE", "ENTER"})
    void testCreateLabeledStringTextBoxWithAdoptFocusesTextFieldAfterAction(KeyCode keyCode) {
        FXTestSupport.runAndWait(() -> {
            HBox textBox = createTextBoxWithAdopt(new SimpleStringProperty("text"),
                    new SimpleStringProperty("adopted"));
            TextField textField = (TextField) textBox.getChildren().getFirst();
            Button adoptButton = (Button) textBox.getChildren().get(1);
            Button clearButton = (Button) textBox.getChildren().get(2);

            runWithFocusedStage(textBox, _ -> {
                pressAndRelease(adoptButton, keyCode);
                assertFocusedAtEnd(textField, "adopted");

                pressAndRelease(clearButton, keyCode);
                assertFocusedAtEnd(textField, "");
            });
        });
    }

    @Test
    void testCreateLabeledControl() {
        FXTestSupport.runAndWait(() -> {
            TextField textField = new TextField("content");

            FXComponentFactory.LabeledControl<TextField> control = FXComponentFactory.createLabeledControl(
                    textField,
                    "Label",
                    TOOLTIP,
                    STYLE_CLASS);

            assertAll(
                    () -> assertSame(textField, control.controlRegion()),
                    () -> assertEquals("Label", control.label().getText()),
                    () -> assertTrue(control.label().getStyleClass().contains(STYLE_CLASS)),
                    () -> assertSame(textField, control.label().getLabelFor()),
                    () -> assertEquals(TOOLTIP, control.label().getTooltip().getText()),
                    () -> assertSame(control.label().getTooltip(), textField.getTooltip()),
                    () -> assertEquals("content", textField.getText()),
                    () -> assertFalse(textField.getStyleClass().contains(STYLE_CLASS))
            );
        });
    }

    @Test
    void testCreateTextListCell() {
        FXTestSupport.runAndWait(() -> {
            ListView<TestMode> listView = new ListView<>(FXCollections.observableArrayList(TestMode.BETA));
            ListCell<TestMode> cell = FXComponentFactory.createTextListCell(mode -> "Mode " + mode.name());
            cell.updateListView(listView);

            cell.updateIndex(0);
            String textForItem = cell.getText();
            cell.updateIndex(-1);

            assertAll(
                    () -> assertEquals("Mode BETA", textForItem),
                    () -> assertTrue(cell.isEmpty()),
                    () -> assertNull(cell.getText()),
                    () -> assertNull(cell.getGraphic())
            );
        });
    }

    private enum TestMode {
        ALPHA,
        BETA,
        GAMMA
    }

    private enum IntervalSide {
        LOWER,
        UPPER
    }

    private enum TestToggle {
        OFF,
        ON
    }

}
