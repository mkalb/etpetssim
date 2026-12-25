package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.converter.IntegerStringConverter;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

/**
 * Creates styled JavaFX controls and containers, and labeled controls bound to input properties.
 *
 * <p>A labeled control consists of a label that is bound to the value of the property, the control itself, and a
 * tooltip that the label and the control share.
 */
public final class FXComponentFactory {

    private static final String BUTTON_TEXT_ADOPT = "↩";
    private static final String BUTTON_TEXT_CLEAR = "✕";
    private static final int MAX_PERCENT_DECIMAL_PLACES = 7;
    private static final double LOGO_SIZE = 64.0d;

    private FXComponentFactory() {
    }

    public static Label createLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    public static HBox createHBox(String styleClass) {
        HBox hbox = new HBox();
        hbox.getStyleClass().add(styleClass);
        return hbox;
    }

    public static VBox createVBox(String styleClass) {
        VBox vbox = new VBox();
        vbox.getStyleClass().add(styleClass);
        return vbox;
    }

    /**
     * Creates a titled pane for a collapsible section of a view, with a localized accessible role description, which
     * requires initialized localization.
     *
     * @param title      the title of the section
     * @param content    the content of the section
     * @param styleClass the CSS style class to apply to the titled pane
     * @return the expanded titled pane
     */
    public static TitledPane createSectionPane(String title, Node content, String styleClass) {
        TitledPane titledPane = new TitledPane(title, content);
        // Without this description, JavaFX reports the control type on Windows as "title pane" in every language
        titledPane.setAccessibleRoleDescription(AppLocalization.getText(AppLocalizationKeys.SIMULATION_SECTION_ROLE));
        titledPane.getStyleClass().add(styleClass);
        return titledPane;
    }

    /**
     * Creates an image view that shows the application logo with a size of 64x64 pixels.
     *
     * <p>It uses the widest icon, so that the logo stays sharp with display scaling.
     *
     * @param icons application icons in different sizes
     * @return an {@link Optional} containing the image view, or empty if there are no icons
     */
    public static Optional<ImageView> createLogoView(List<Image> icons) {
        return icons.stream()
                .max(Comparator.comparingDouble(Image::getWidth))
                .map(FXComponentFactory::createLogoViewFromIcon);
    }

    /**
     * Creates a labeled group of radio buttons for selecting values from a fixed choice set, with display names,
     * formatted label, tooltip, and custom style class.
     *
     * <p>Each radio button represents a valid value from the provided InputChoiceProperty and shows the display name
     * supplied by the property's display name provider. All radio buttons are added to the given container pane,
     * which can be any Pane (e.g., VBox, HBox) for flexible layout. The radio buttons are grouped using a ToggleGroup,
     * ensuring only one can be selected at a time. Selection changes are synchronized with the property, and vice
     * versa. The label displays the current value using the provided format string.
     * Both the label and the radio buttons share the same tooltip for improved accessibility.
     *
     * @param inputChoiceProperty      the InputChoiceProperty defining valid values, display names, and value binding
     * @param radioButtonContainerPane the Pane to contain the radio buttons (e.g., VBox, HBox)
     * @param labelFormatString        the format string for the label (e.g., "%s")
     * @param tooltip                  the tooltip text for both the label and the radio buttons
     * @param styleClass               the CSS style class to apply to the radio buttons
     * @param <T>                      the choice value type
     * @param <P>                      the pane type
     * @return a LabeledControl containing the label and the container pane with radio buttons
     */
    @SuppressWarnings("unchecked")
    public static <T, P extends Pane> LabeledControl<P> createLabeledChoiceRadioButtons(
            InputChoiceProperty<T> inputChoiceProperty,
            P radioButtonContainerPane,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        ToggleGroup toggleGroup = new ToggleGroup();

        List<RadioButton> radioButtons = inputChoiceProperty.validValues()
                .stream()
                .map(value -> {
                    RadioButton radioButton = new RadioButton(inputChoiceProperty.displayNameProvider().apply(value));
                    radioButton.setToggleGroup(toggleGroup);
                    radioButton.getStyleClass().add(styleClass);
                    radioButton.setUserData(value);
                    return radioButton;
                })
                .toList();

        for (RadioButton rb : radioButtons) {
            if (inputChoiceProperty.isValue((T) rb.getUserData())) {
                rb.setSelected(true);
            }
        }

        toggleGroup.selectedToggleProperty().addListener((_, _, newToggle) -> {
            if (newToggle != null) {
                T selectedValue = (T) newToggle.getUserData();
                inputChoiceProperty.setValue(selectedValue);
            }
        });

        inputChoiceProperty.property().addListener((_, _, newVal) -> {
            for (RadioButton rb : radioButtons) {
                rb.setSelected(Objects.equals(rb.getUserData(), newVal));
            }
        });

        radioButtonContainerPane.getChildren().addAll(radioButtons);

        Label label = createBoundLabel(inputChoiceProperty.asStringBinding(labelFormatString), radioButtonContainerPane,
                tooltip, radioButtons.toArray(Control[]::new));
        return new LabeledControl<>(label, radioButtonContainerPane);
    }

    /**
     * Creates a labeled checkbox for a choice property with two valid values, mapping checked and unchecked states to
     * specific values.
     *
     * <p>The checkbox reflects the current value of the InputChoiceProperty and updates the property when toggled.
     * The label displays the current value using the provided format string.
     * Both the label and the checkbox share the same tooltip for improved accessibility.
     *
     * <p>This method is suitable for choice properties with exactly two valid values.
     * It validates the mapping values fail-fast and does not modify the property during initialization.
     *
     * @param inputChoiceProperty the InputChoiceProperty defining valid values and value binding
     * @param checkedValue        the value to set when the checkbox is checked; must be part of valid values
     * @param uncheckedValue      the value to set when the checkbox is unchecked; must be part of valid values
     * @param labelFormatString   the format string for the label (e.g., "%s")
     * @param tooltip             the tooltip text for both the label and the checkbox
     * @param styleClass          the CSS style class to apply to the checkbox
     * @param <T>                 the choice value type
     * @return a LabeledControl containing the label and the checkbox
     * @throws IllegalArgumentException if the property does not define exactly two valid values,
     *                                  if either mapping value is not valid, or if both mapping values are equal
     */
    public static <T> LabeledControl<CheckBox> createLabeledChoiceCheckBox(
            InputChoiceProperty<T> inputChoiceProperty,
            T checkedValue,
            T uncheckedValue,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        List<T> validValues = inputChoiceProperty.validValues();
        if (validValues.size() != 2) {
            throw new IllegalArgumentException(
                    "validValues of inputChoiceProperty must contain exactly 2 values, but was: " + validValues);
        }
        if (!validValues.contains(checkedValue)) {
            throw new IllegalArgumentException("checkedValue must be one of validValues " + validValues
                    + ", but was: " + checkedValue);
        }
        if (!validValues.contains(uncheckedValue)) {
            throw new IllegalArgumentException("uncheckedValue must be one of validValues " + validValues
                    + ", but was: " + uncheckedValue);
        }
        if (Objects.equals(checkedValue, uncheckedValue)) {
            throw new IllegalArgumentException("checkedValue must be different from uncheckedValue, but was: "
                    + checkedValue);
        }

        CheckBox checkBox = new CheckBox();
        checkBox.setSelected(inputChoiceProperty.isValue(checkedValue));
        checkBox.getStyleClass().add(styleClass);

        checkBox.selectedProperty().addListener((_, _, isSelected) -> {
            if (isSelected) {
                inputChoiceProperty.setValue(checkedValue);
            } else {
                inputChoiceProperty.setValue(uncheckedValue);
            }
        });
        inputChoiceProperty.property()
                .addListener((_, _, newVal) -> checkBox.setSelected(Objects.equals(newVal, checkedValue)));

        Label label = createBoundLabel(inputChoiceProperty.asStringBinding(labelFormatString), checkBox, tooltip,
                checkBox);
        return new LabeledControl<>(label, checkBox);
    }

    /**
     * Creates a labeled combo box for selecting values from a fixed choice set, with display names,
     * formatted label, tooltip, and custom style class.
     *
     * <p>The combo box displays only valid values as provided by the InputChoiceProperty.
     * Display names for each value are supplied by the property's display name provider.
     * Selection changes are synchronized with the property, and vice versa.
     * Null selections from the combo box are ignored.
     * The label displays the current value using the provided format string.
     * Both the label and the combo box share the same tooltip for improved accessibility.
     *
     * @param inputChoiceProperty the InputChoiceProperty defining valid values, display names, and value binding
     * @param labelFormatString   the format string for the label (e.g., "%s")
     * @param tooltip             the tooltip text for both the label and the combo box
     * @param styleClass          the CSS style class to apply to the combo box
     * @param <T>                 the choice value type
     * @return a LabeledControl containing the label and the combo box
     */
    public static <T> LabeledControl<ComboBox<T>> createLabeledChoiceComboBox(
            InputChoiceProperty<T> inputChoiceProperty,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        return createLabeledChoiceComboBox(inputChoiceProperty, labelFormatString, tooltip, styleClass, _ -> {});
    }

    /**
     * Creates a labeled combo box for selecting values from a fixed choice set and registers cleanup for listeners and
     * bindings created by this factory method.
     *
     * @param inputChoiceProperty the InputChoiceProperty defining valid values, display names, and value binding
     * @param labelFormatString   the format string for the label (e.g., "%s")
     * @param tooltip             the tooltip text for both the label and the combo box
     * @param styleClass          the CSS style class to apply to the combo box
     * @param cleanupRegistrar    accepts a cleanup action that removes listeners and bindings created by this method
     * @param <T>                 the choice value type
     * @return a LabeledControl containing the label and the combo box
     */
    public static <T> LabeledControl<ComboBox<T>> createLabeledChoiceComboBox(
            InputChoiceProperty<T> inputChoiceProperty,
            String labelFormatString,
            String tooltip,
            String styleClass,
            Consumer<Runnable> cleanupRegistrar) {
        ComboBox<T> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(inputChoiceProperty.validValues());
        comboBox.setValue(inputChoiceProperty.getValue());
        Function<T, String> textProvider = inputChoiceProperty.displayNameProvider();
        comboBox.setCellFactory(_ -> createTextListCell(textProvider));
        comboBox.setButtonCell(createTextListCell(textProvider));
        comboBox.getStyleClass().add(styleClass);

        ChangeListener<@Nullable T> comboBoxSelectionListener = (_, _, newVal) -> {
            if (newVal != null) {
                inputChoiceProperty.setValue(newVal);
            }
        };
        comboBox.getSelectionModel().selectedItemProperty().addListener(comboBoxSelectionListener);

        ChangeListener<T> inputChoicePropertyListener = (_, _, newVal) -> comboBox.setValue(newVal);
        inputChoiceProperty.property().addListener(inputChoicePropertyListener);

        var labelTextBinding = inputChoiceProperty.asStringBinding(labelFormatString);
        Label label = createBoundLabel(labelTextBinding, comboBox, tooltip, comboBox);

        cleanupRegistrar.accept(() -> {
            comboBox.getSelectionModel().selectedItemProperty().removeListener(comboBoxSelectionListener);
            inputChoiceProperty.property().removeListener(inputChoicePropertyListener);
            label.textProperty().unbind();
            labelTextBinding.dispose();
        });

        return new LabeledControl<>(label, comboBox);
    }

    /**
     * Creates a labeled integer slider with a bound double value, formatted label, tooltip, and custom style class.
     *
     * <p>The slider is configured for integer values in the range defined by the given InputDoubleIntRangeProperty.
     * The slider's value is bidirectionally bound to the underlying DoubleProperty of the record.
     * The label displays the current value using the provided format string. Both the label and the slider share
     * the same tooltip for improved accessibility.
     *
     * <p>This method is suitable for sliders with a moderate integer value range.
     *
     * @param inputDoubleIntRangeProperty the InputDoubleIntRangeProperty defining the integer range and value binding
     * @param labelFormatString           the format string for the label (e.g., "%d px")
     * @param tooltip                     the tooltip text for both the label and the slider
     * @param styleClass                  the CSS style class to apply to the slider
     * @return a LabeledControl containing the label and the slider
     */
    public static LabeledControl<Slider> createLabeledIntSlider(
            InputDoubleIntRangeProperty inputDoubleIntRangeProperty,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        Slider slider = createIntSlider(inputDoubleIntRangeProperty, styleClass);

        Label label = createBoundLabel(inputDoubleIntRangeProperty.asStringBinding(labelFormatString), slider, tooltip,
                slider);
        return new LabeledControl<>(label, slider);
    }

    /**
     * Creates a labeled integer spinner with a bound value, formatted label, tooltip, and custom style class.
     *
     * <p>The spinner is configured for integer values in the range and step defined by the given InputIntegerProperty.
     * The spinner and the property are kept in sync via listeners and normalization logic. The label displays the
     * current value using the provided format string. Both the label and the spinner share the same tooltip for
     * improved accessibility.
     *
     * <p>The spinner is editable, allowing direct user input, and uses the specified CSS style class.
     * Input is validated and normalized to ensure only valid values are accepted. Its accessible role description is
     * localized, which requires initialized localization.
     *
     * <p>This method is suitable for spinners with integer values and step-based constraints.
     *
     * @param inputIntegerProperty the InputIntegerProperty defining range, step, and value binding
     * @param labelFormatString    the format string for the label (e.g., "Width: %d")
     * @param tooltip              the tooltip text for both the label and the spinner
     * @param styleClass           the CSS style class to apply to the spinner
     * @return a LabeledControl containing the label and the spinner
     */
    public static LabeledControl<Spinner<Integer>> createLabeledIntSpinner(
            InputIntegerProperty inputIntegerProperty,
            String labelFormatString,
            String tooltip,
            String styleClass) {

        Spinner<Integer> spinner = createIntSpinner(
                inputIntegerProperty.property(),
                new SpinnerValueFactory.IntegerSpinnerValueFactory(
                        inputIntegerProperty.min(),
                        inputIntegerProperty.max(),
                        inputIntegerProperty.getValue(),
                        inputIntegerProperty.step()),
                inputIntegerProperty::adjustValue,
                styleClass);

        Label label = createBoundLabel(inputIntegerProperty.asStringBinding(labelFormatString), spinner, tooltip,
                spinner);
        return new LabeledControl<>(label, spinner);
    }

    /**
     * Creates a labeled pair of coupled integer spinners for an interval, with bound values, formatted label,
     * tooltip, and custom style class.
     *
     * <p>Each spinner behaves like the spinner of
     * {@link #createLabeledIntSpinner(InputIntegerProperty, String, String, String)} and is kept in sync with its
     * property. The spinners limit each other: the lower spinner cannot go above the current upper value, and the
     * upper spinner not below the current lower value; an entered value beyond this limit is set to the limit. The
     * label displays the text of {@link InputIntegerIntervalProperty#asStringBinding(String)} for the given format
     * string and is connected to the lower spinner. The label and both spinners share the same tooltip. The accessible
     * text of each spinner consists of the label text and the localized word for the minimum or maximum, which
     * requires initialized localization.
     *
     * <p>The spinners lie side by side in an {@link HBox} with the style class
     * {@link FXStyleClasses#CONFIG_SPINNER_HBOX}, the lower spinner first. Its CSS rule fits both spinners into the
     * width of one only for the style class {@link FXStyleClasses#CONFIG_SPINNER}.
     *
     * @param inputIntegerIntervalProperty the InputIntegerIntervalProperty defining range, step, and value binding
     * @param labelFormatString            the format string for the label (e.g., "Age"), with the lower value as
     *                                     {@code %1$d} and the upper value as {@code %2$d}
     * @param tooltip                      the tooltip text for the label and both spinners
     * @param styleClass                   the CSS style class to apply to both spinners
     * @return a LabeledControl containing the label and the HBox with the lower and the upper spinner
     */
    public static LabeledControl<HBox> createLabeledIntIntervalSpinners(
            InputIntegerIntervalProperty inputIntegerIntervalProperty,
            String labelFormatString,
            String tooltip,
            String styleClass) {

        var lowerValueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(
                inputIntegerIntervalProperty.min(),
                inputIntegerIntervalProperty.max(),
                inputIntegerIntervalProperty.getLower(),
                inputIntegerIntervalProperty.step());
        // The arrow buttons stop at the other value.
        lowerValueFactory.maxProperty().bind(inputIntegerIntervalProperty.upperProperty());
        Spinner<Integer> lowerSpinner = createIntSpinner(
                inputIntegerIntervalProperty.lowerProperty(),
                lowerValueFactory,
                value -> Math.min(inputIntegerIntervalProperty.adjustValue(value),
                        inputIntegerIntervalProperty.getUpper()),
                styleClass);

        var upperValueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(
                inputIntegerIntervalProperty.min(),
                inputIntegerIntervalProperty.max(),
                inputIntegerIntervalProperty.getUpper(),
                inputIntegerIntervalProperty.step());
        upperValueFactory.minProperty().bind(inputIntegerIntervalProperty.lowerProperty());
        Spinner<Integer> upperSpinner = createIntSpinner(
                inputIntegerIntervalProperty.upperProperty(),
                upperValueFactory,
                value -> Math.max(inputIntegerIntervalProperty.adjustValue(value),
                        inputIntegerIntervalProperty.getLower()),
                styleClass);

        HBox hBox = createHBox(FXStyleClasses.CONFIG_SPINNER_HBOX);
        hBox.getChildren().addAll(lowerSpinner, upperSpinner);

        Label label = createBoundLabel(inputIntegerIntervalProperty.asStringBinding(labelFormatString), lowerSpinner,
                tooltip, lowerSpinner, upperSpinner);
        bindIntervalAccessibleText(lowerSpinner, label, AppLocalizationKeys.CONFIG_INTERVAL_MIN);
        bindIntervalAccessibleText(upperSpinner, label, AppLocalizationKeys.CONFIG_INTERVAL_MAX);
        return new LabeledControl<>(label, hBox);
    }

    /**
     * Creates a labeled percent slider for whole percent values with a bound value, formatted label, tooltip, and
     * custom style class.
     *
     * <p>Equivalent to {@link #createLabeledPercentSlider(InputDoubleProperty, int, String, String, String)} with
     * {@code 0} decimal places.
     *
     * @param inputDoubleProperty the InputDoubleProperty defining range and value binding
     * @param labelFormatString   the format string for the label, which receives the formatted percentage as
     *                            {@code %1$s} (e.g., "Density: %1$s")
     * @param tooltip             the tooltip text for both the label and the slider
     * @param styleClass          the CSS style class to apply to the slider
     * @return a LabeledControl containing the label and the slider
     * @throws IllegalArgumentException if the range of the property, limited to 0.0..1.0 and rounded inward to whole
     *                                  percent, does not contain at least two whole percent values
     */
    public static LabeledControl<Slider> createLabeledPercentSlider(
            InputDoubleProperty inputDoubleProperty,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        return createLabeledPercentSlider(inputDoubleProperty, 0, labelFormatString, tooltip, styleClass);
    }

    /**
     * Creates a labeled percent slider with a bound value, formatted label, tooltip, and custom style class.
     *
     * <p>The slider is configured for percent values in the range defined by the given InputDoubleProperty, with a
     * step of {@code 10^-decimalPlaces} percent. The slider's value is bidirectionally bound to the property.
     * The label displays the current value as percentage of the active locale
     * ({@link AppLocalization#formatPercent(double, int, int)}, which requires initialized localization) with exactly
     * {@code decimalPlaces} decimal places, so that its width does not change while sliding. Both the label and the
     * slider share the same tooltip for improved accessibility.
     *
     * <p>This method is suitable for percent values between 0.0 and 1.0 (inclusive).
     * The range is limited to 0.0..1.0 and rounded inward to the step, so that the slider stays within the range of
     * the property. As a side effect, the current value and each later value of the property are rounded and clamped
     * to this range.
     *
     * @param inputDoubleProperty the InputDoubleProperty defining range and value binding
     * @param decimalPlaces       the number of decimal places of the percent value, in the range 0..7
     * @param labelFormatString   the format string for the label, which receives the formatted percentage as
     *                            {@code %1$s} (e.g., "Density: %1$s")
     * @param tooltip             the tooltip text for both the label and the slider
     * @param styleClass          the CSS style class to apply to the slider
     * @return a LabeledControl containing the label and the slider
     * @throws IllegalArgumentException if {@code decimalPlaces} is outside 0..7, or if the range of the property,
     *                                  limited to 0.0..1.0 and rounded inward to the step, does not contain at least
     *                                  two steps
     */
    public static LabeledControl<Slider> createLabeledPercentSlider(
            InputDoubleProperty inputDoubleProperty,
            int decimalPlaces,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        if ((decimalPlaces < 0) || (decimalPlaces > MAX_PERCENT_DECIMAL_PLACES)) {
            throw new IllegalArgumentException("decimalPlaces must be in [0, " + MAX_PERCENT_DECIMAL_PLACES
                    + "], but was: " + decimalPlaces);
        }
        long stepsPerPercent = Math.round(Math.pow(10.0d, decimalPlaces));
        long stepsPerUnit = 100L * stepsPerPercent;
        // Clamping before the conversion to steps avoids an overflow for very large bounds.
        long minSteps = roundInwardToSteps(Math.clamp(inputDoubleProperty.min(), 0.0d, 1.0d), stepsPerUnit, true);
        long maxSteps = roundInwardToSteps(Math.clamp(inputDoubleProperty.max(), 0.0d, 1.0d), stepsPerUnit, false);
        if (minSteps >= maxSteps) {
            throw new IllegalArgumentException("minSteps must be < maxSteps, but was: minSteps=" + minSteps
                    + ", maxSteps=" + maxSteps + ", min=" + inputDoubleProperty.min()
                    + ", max=" + inputDoubleProperty.max() + ", decimalPlaces=" + decimalPlaces);
        }
        long stepRange = maxSteps - minSteps;
        int wholePercentRange = ((stepRange % stepsPerPercent) == 0)
                ? Math.toIntExact(stepRange / stepsPerPercent) : 0;

        Slider slider = createRoundingSlider(inputDoubleProperty,
                minSteps / (double) stepsPerUnit, maxSteps / (double) stepsPerUnit, stepsPerUnit,
                computeMinorTickCountForPercentSlider(wholePercentRange), styleClass);

        StringBinding labelTextBinding = Bindings.createStringBinding(
                () -> labelFormatString.formatted(
                        AppLocalization.formatPercent(inputDoubleProperty.getValue(), decimalPlaces, decimalPlaces)),
                inputDoubleProperty.property());
        Label label = createBoundLabel(labelTextBinding, slider, tooltip, slider);
        return new LabeledControl<>(label, slider);
    }

    /**
     * Creates a labeled double slider with configurable decimal precision, formatted label, tooltip, and custom style
     * class.
     *
     * <p>The slider is configured for double values in the range defined by the given InputDoubleProperty.
     * The decimal places parameter is clamped to the range [0, 9] to avoid excessively large precision and
     * non-finite scaling factors. The slider's value is rounded to the specified number of decimal places and is
     * bidirectionally bound to the property. The label displays the current value using the provided format string.
     * Both the label and the slider share the same tooltip for improved accessibility.
     *
     * <p>This method is suitable for sliders requiring decimal precision and a continuous value range.
     * As a side effect, the current value and each later value of the property are rounded and clamped to the property
     * range.
     *
     * @param inputDoubleProperty the InputDoubleProperty defining range and value binding
     * @param decimalPlaces       the requested number of decimal places to round the slider's value to; will be
     *                            clamped to the range 0..9
     * @param labelFormatString   the format string for the label (e.g., "%.2f")
     * @param tooltip             the tooltip text for both the label and the slider
     * @param styleClass          the CSS style class to apply to the slider
     * @return a LabeledControl containing the label and the slider
     */
    public static LabeledControl<Slider> createLabeledDoubleSlider(
            InputDoubleProperty inputDoubleProperty,
            int decimalPlaces,
            String labelFormatString,
            String tooltip,
            String styleClass) {
        double factor = Math.pow(10.0d, Math.clamp(decimalPlaces, 0, 9));
        Slider slider = createRoundingSlider(inputDoubleProperty, inputDoubleProperty.min(), inputDoubleProperty.max(),
                factor, 0, styleClass);

        Label label = createBoundLabel(inputDoubleProperty.asStringBinding(labelFormatString), slider, tooltip, slider);
        return new LabeledControl<>(label, slider);
    }

    /**
     * Creates a labeled text box with a clear button, formatted label, prompt text, tooltips, and custom style class.
     *
     * <p>The text field is bidirectionally bound to the given StringProperty. The label displays the current value
     * using the provided format string and is bound to the given label property. A clear button allows users to quickly
     * clear the text field and includes its own tooltip; it is disabled while the text field is empty. Both the label
     * and the text field share the same tooltip for improved accessibility. The entire control is wrapped in an HBox
     * for layout.
     *
     * <p>The button can be reached with the Tab key. After its action, the text field has the focus, and its caret is
     * at the end of the text.
     *
     * <p>This method is suitable for string input fields with a clear button and formatted label.
     *
     * @param inputProperty      the StringProperty to bind to the text field
     * @param labelProperty      the StringProperty to bind to the label
     * @param labelFormatString  the format string for the label (e.g., "Name: %s")
     * @param promptText         the prompt text to display in the text field
     * @param tooltip            the tooltip text for both the label and the text field
     * @param tooltipClearButton the tooltip text and accessible text for the clear button
     * @param styleClass         the CSS style class to apply to the text field and container
     * @return a LabeledControl containing the label and the HBox with the text field and clear button
     */
    public static LabeledControl<HBox> createLabeledStringTextBox(
            StringProperty inputProperty,
            StringProperty labelProperty,
            String labelFormatString,
            String promptText,
            String tooltip,
            String tooltipClearButton,
            String styleClass) {
        TextField textField = createBoundTextField(inputProperty, promptText, styleClass);
        Button clearButton = createClearButton(textField, tooltipClearButton);

        HBox hBox = new HBox(textField, clearButton);
        hBox.getStyleClass().add(styleClass);

        Label label = createBoundLabel(Bindings.format(labelFormatString, labelProperty), textField, tooltip,
                textField);
        return new LabeledControl<>(label, hBox);
    }

    /**
     * Creates a labeled text box with an adopt button and a clear button, formatted label, prompt text, tooltips, and
     * custom style class.
     *
     * <p>The text field is bidirectionally bound to the given StringProperty. The label displays the current value
     * using the provided format string and is bound to the given label property. An adopt button allows users to
     * transfer the value from the read-only adopt value property into the text field; it is disabled when
     * the adopt value property is empty. A clear button allows users to quickly clear the text field; it is disabled
     * while the text field is empty. Both the label and the text field share the same tooltip for improved
     * accessibility. The entire control is wrapped in an HBox for layout.
     *
     * <p>Both buttons can be reached with the Tab key. After the action of either button, the text field has the focus,
     * and its caret is at the end of the text.
     *
     * <p>This method is suitable for string input fields with adopt and clear buttons and formatted label.
     *
     * @param inputProperty      the StringProperty to bind to the text field
     * @param labelProperty      the StringProperty to bind to the label
     * @param adoptValueProperty the ReadOnlyStringProperty providing the value to adopt into the text field
     * @param labelFormatString  the format string for the label (e.g., "Name: %s")
     * @param promptText         the prompt text to display in the text field
     * @param tooltip            the tooltip text for both the label and the text field
     * @param tooltipAdoptButton the tooltip text and accessible text for the adopt button
     * @param tooltipClearButton the tooltip text and accessible text for the clear button
     * @param styleClass         the CSS style class to apply to the text field and container
     * @return a LabeledControl containing the label and the HBox with the text field, adopt button, and clear button
     */
    public static LabeledControl<HBox> createLabeledStringTextBoxWithAdopt(
            StringProperty inputProperty,
            StringProperty labelProperty,
            ReadOnlyStringProperty adoptValueProperty,
            String labelFormatString,
            String promptText,
            String tooltip,
            String tooltipAdoptButton,
            String tooltipClearButton,
            String styleClass) {
        TextField textField = createBoundTextField(inputProperty, promptText, styleClass);
        Button adoptButton = createTextFieldButton(textField, BUTTON_TEXT_ADOPT, tooltipAdoptButton,
                () -> textField.setText(adoptValueProperty.get()));
        adoptButton.disableProperty().bind(adoptValueProperty.isEmpty());
        Button clearButton = createClearButton(textField, tooltipClearButton);

        HBox hBox = new HBox(textField, adoptButton, clearButton);
        hBox.getStyleClass().add(styleClass);

        Label label = createBoundLabel(Bindings.format(labelFormatString, labelProperty), textField, tooltip,
                textField);
        return new LabeledControl<>(label, hBox);
    }

    /**
     * Creates a label with a fixed text for an existing control.
     *
     * <p>The label is connected to the control with {@code setLabelFor(..)}, and both share the same tooltip. The
     * control itself is not changed otherwise; its content, style, and listeners remain the caller's responsibility.
     *
     * @param control         the existing control to label
     * @param labelText       the text of the label
     * @param tooltip         the tooltip text for both the label and the control
     * @param labelStyleClass the CSS style class to apply to the label
     * @param <R>             the type of the control
     * @return a LabeledControl containing the new label and the given control
     */
    public static <R extends Control> LabeledControl<R> createLabeledControl(
            R control,
            String labelText,
            String tooltip,
            String labelStyleClass) {
        Label label = createLabel(labelText, labelStyleClass);
        connectLabel(label, control, tooltip, control);
        return new LabeledControl<>(label, control);
    }

    /**
     * Creates a list cell that shows a text for its item, e.g., for the cell factory and the button cell of a
     * {@link ComboBox}.
     *
     * <p>An empty cell or a cell with a {@code null} item shows neither text nor graphic.
     *
     * @param textProvider returns the text for a non-null item
     * @param <T>          the item type
     * @return a new list cell
     */
    public static <T> ListCell<T> createTextListCell(Function<T, String> textProvider) {
        return new ListCell<>() {
            @SuppressWarnings({"ConstantValue", "DataFlowIssue"})
            @Override
            protected void updateItem(@Nullable T item, boolean empty) {
                // Follow the JavaFX Cell#updateItem(...) contract: call super first and clear the cell for empty or
                // null items.
                super.updateItem(item, empty);
                if (empty || (item == null)) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(textProvider.apply(item));
                }
            }
        };
    }

    private static ImageView createLogoViewFromIcon(Image icon) {
        ImageView logoView = new ImageView(icon);
        logoView.setFitWidth(LOGO_SIZE);
        logoView.setFitHeight(LOGO_SIZE);
        logoView.setPreserveRatio(true);
        logoView.setSmooth(true);
        return logoView;
    }

    /**
     * Creates an editable integer spinner that is kept in sync with a property in both directions.
     *
     * <p>The editor accepts only integer input. The editor text is normalized with the given adjuster when the
     * spinner commits it, on focus loss, and on the Enter key.
     *
     * @param property     the property that holds the value of the spinner
     * @param valueFactory the value factory with the range, the step, and the initial value of the spinner
     * @param adjuster     fits a parsed value to the valid values of the spinner
     * @param styleClass   the CSS style class to apply to the spinner
     * @return the configured spinner
     */
    private static Spinner<Integer> createIntSpinner(
            IntegerProperty property,
            SpinnerValueFactory.IntegerSpinnerValueFactory valueFactory,
            IntUnaryOperator adjuster,
            String styleClass) {
        Spinner<Integer> spinner = new Spinner<>(valueFactory);
        // Without this description, screen readers on German Windows announce the control type as "Netz" (web)
        spinner.setAccessibleRoleDescription(AppLocalization.getText(AppLocalizationKeys.CONFIG_SPINNER_ROLE));
        spinner.setEditable(true);
        spinner.getStyleClass().add(styleClass);

        // Only allow integer input in the editor.
        TextFormatter<Integer> formatter = new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("-?\\d*")) {
                return change;
            }
            return null;
        });
        spinner.getEditor().setTextFormatter(formatter);
        // The spinner commits the editor text with this converter, e.g., on focus loss and before each step.
        valueFactory.setConverter(new IntegerStringConverter() {
            @Override
            public Integer fromString(String value) {
                return parseSpinnerValue(value, property, adjuster);
            }
        });

        property.addListener((_, _, newVal) -> {
            int newValue = newVal.intValue();
            if (valueFactory.getValue() != newValue) {
                valueFactory.setValue(newValue);
            }
        });

        spinner.valueProperty().addListener((_, _, _) -> normalizeAndSyncSpinnerValue(spinner, property, adjuster));
        spinner.getEditor().focusedProperty().addListener((_, _, isNowFocused) -> {
            if (!isNowFocused) {
                normalizeAndSyncSpinnerValue(spinner, property, adjuster);
            }
        });
        // The editor fires its action on the Enter key.
        spinner.getEditor().setOnAction(_ -> normalizeAndSyncSpinnerValue(spinner, property, adjuster));
        return spinner;
    }

    /**
     * Normalizes and synchronizes the value of a Spinner's editor with its value factory and the associated
     * property.
     *
     * <p>Parses the editor text with {@link #parseSpinnerValue(String, IntegerProperty, IntUnaryOperator)} and updates
     * the editor text, the spinner, and the property with the normalized value.
     *
     * @param spinner  the Spinner whose editor input is to be normalized and synchronized
     * @param property the property that holds the value of the spinner
     * @param adjuster fits a parsed value to the valid values of the spinner
     */
    private static void normalizeAndSyncSpinnerValue(
            Spinner<Integer> spinner,
            IntegerProperty property,
            IntUnaryOperator adjuster) {
        SpinnerValueFactory<Integer> valueFactory = spinner.getValueFactory();
        if (valueFactory != null) {
            String text = spinner.getEditor().getText();
            int normalizedValue = parseSpinnerValue(text, property, adjuster);
            String normalizedText = String.valueOf(normalizedValue);
            if (!text.equals(normalizedText)) {
                spinner.getEditor().setText(normalizedText);
            }
            if (property.get() != normalizedValue) {
                property.set(normalizedValue);
            }
            if (!valueFactory.getValue().equals(normalizedValue)) {
                valueFactory.setValue(normalizedValue);
            }
        }
    }

    /**
     * Parses spinner editor text and fits it to the valid values with the given adjuster.
     *
     * <p>A number beyond the {@code int} range is treated as the nearest {@code int} limit, so that it is fitted to
     * the spinner maximum or minimum.
     *
     * @param text     the editor text
     * @param property the property that holds the current value of the spinner
     * @param adjuster fits a parsed value to the valid values of the spinner
     * @return the normalized value, or the current property value if the text is not a number (e.g., empty or a
     * single minus sign)
     */
    private static int parseSpinnerValue(String text, IntegerProperty property, IntUnaryOperator adjuster) {
        if (!text.matches("-?\\d+")) {
            return property.get();
        }
        return adjuster.applyAsInt(parseClampedToIntRange(text));
    }

    private static int parseClampedToIntRange(String digits) {
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException _) {
            return digits.startsWith("-") ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        }
    }

    /**
     * Computes the number of minor tick marks for a percent slider based on the given range.
     *
     * <p>Determines the number of minor ticks by checking if the range is divisible
     * by specific divisors. If a divisor matches, the method returns the divisor minus one.
     * If no divisor matches, it returns 0.
     *
     * <p>The range is expected to be between 2 and 100 (inclusive). If the range is outside this
     * interval, the method will return 0 without performing any calculations.
     *
     * @param range the range of the slider in whole percent (difference between max and min values multiplied by
     *              100), or {@code 0} if the range is not a whole number of percent
     * @return the number of minor ticks (divisor - 1) if a matching divisor is found, or 0 otherwise
     */
    private static int computeMinorTickCountForPercentSlider(int range) {
        if ((range >= 2) && (range <= 100)) {
            int[] divisors = {10, 8, 6, 4, 9, 7, 5, 11, 13, 17, 19, 3, 2};
            for (int divisor : divisors) {
                if ((range % divisor) == 0) {
                    return divisor - 1;
                }
            }
        }
        return 0;
    }

    /**
     * Creates a slider whose value is rounded to {@code 1 / factor} and bidirectionally bound to the property.
     *
     * <p>As a side effect, the current value and each later value of the property are rounded and clamped to the range.
     *
     * @param inputDoubleProperty the property to bind to the slider
     * @param min                 the minimum value of the slider
     * @param max                 the maximum value of the slider
     * @param factor              the rounding factor, a power of ten (e.g., {@code 100.0} for two decimal places)
     * @param minorTickCount      the number of minor ticks between the major ticks at {@code min} and {@code max}
     * @param styleClass          the CSS style class to apply to the slider
     * @return the configured slider
     */
    private static Slider createRoundingSlider(InputDoubleProperty inputDoubleProperty, double min, double max,
                                               double factor, int minorTickCount, String styleClass) {
        double value = roundAndClamp(inputDoubleProperty.getValue(), factor, min, max);
        inputDoubleProperty.setValue(value);

        Slider slider = new Slider(min, max, value);
        slider.setShowTickLabels(false);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(max - min);
        slider.setMinorTickCount(minorTickCount);
        slider.setBlockIncrement(1.0d / factor);
        slider.setSnapToTicks(false);
        slider.getStyleClass().add(styleClass);
        slider.valueProperty().bindBidirectional(inputDoubleProperty.property());
        // Clamping keeps a rounded value inside the range; otherwise the slider would clamp it back and loop.
        slider.valueProperty().addListener((_, _, newValue) ->
                slider.setValue(roundAndClamp(newValue.doubleValue(), factor, min, max)));
        // The binding ignores changes of the slider while it updates the slider, so the property is rounded separately.
        // The listener does not reference the slider, so the property does not keep the slider reachable.
        inputDoubleProperty.property().addListener((_, _, newValue) ->
                inputDoubleProperty.setValue(roundAndClamp(newValue.doubleValue(), factor, min, max)));
        return slider;
    }

    private static double roundAndClamp(double value, double factor, double min, double max) {
        return Math.clamp(Math.round(value * factor) / factor, min, max);
    }

    /**
     * Rounds a fraction to whole steps toward the inside of a range, so that the result does not leave the range.
     *
     * @param fraction     the range bound as fraction (e.g., {@code 0.25} for 25 percent)
     * @param stepsPerUnit the number of steps per {@code 1.0} (e.g., {@code 100} for whole percent)
     * @param lowerBound   {@code true} to round a lower bound up, {@code false} to round an upper bound down
     * @return the rounded bound in steps
     */
    private static long roundInwardToSteps(double fraction, long stepsPerUnit, boolean lowerBound) {
        // Round first and correct afterward; ceil and floor would move exact bounds such as 0.07 (7.000000000000001).
        long steps = Math.round(fraction * stepsPerUnit);
        if (lowerBound && ((steps / (double) stepsPerUnit) < fraction)) {
            steps++;
        } else if (!lowerBound && ((steps / (double) stepsPerUnit) > fraction)) {
            steps--;
        }
        return steps;
    }

    private static Slider createIntSlider(InputDoubleIntRangeProperty inputDoubleIntRangeProperty, String styleClass) {
        Slider slider = new Slider(inputDoubleIntRangeProperty.min(), inputDoubleIntRangeProperty.max(),
                inputDoubleIntRangeProperty.getValue());
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(inputDoubleIntRangeProperty.max() - inputDoubleIntRangeProperty.min());
        slider.setMinorTickCount(inputDoubleIntRangeProperty.max() - inputDoubleIntRangeProperty.min() - 1);
        slider.setBlockIncrement(1.0d);
        slider.setSnapToTicks(true);
        slider.getStyleClass().add(styleClass);
        slider.valueProperty().bindBidirectional(inputDoubleIntRangeProperty.property());
        return slider;
    }

    private static Label createBoundLabel(ObservableValue<String> text, Node labelFor, String tooltip,
                                          Control... tooltipControls) {
        Label label = new Label();
        label.textProperty().bind(text);
        connectLabel(label, labelFor, tooltip, tooltipControls);
        return label;
    }

    private static void connectLabel(Label label, Node labelFor, String tooltip, Control... tooltipControls) {
        label.setLabelFor(labelFor);

        Tooltip sharedTooltip = new Tooltip(tooltip);
        label.setTooltip(sharedTooltip);
        for (Control control : tooltipControls) {
            control.setTooltip(sharedTooltip);
        }
    }

    private static void bindIntervalAccessibleText(Spinner<Integer> spinner, Label label, String boundKey) {
        spinner.accessibleTextProperty().bind(
                label.textProperty().concat(", " + AppLocalization.getText(boundKey)));
    }

    private static TextField createBoundTextField(StringProperty inputProperty, String promptText, String styleClass) {
        TextField textField = new TextField();
        textField.textProperty().bindBidirectional(inputProperty);
        textField.getStyleClass().add(styleClass);
        textField.setPromptText(promptText);
        return textField;
    }

    private static Button createClearButton(TextField textField, String tooltip) {
        Button button = createTextFieldButton(textField, BUTTON_TEXT_CLEAR, tooltip, textField::clear);
        button.disableProperty().bind(textField.textProperty().isEmpty());
        return button;
    }

    private static Button createTextFieldButton(TextField textField, String text, String tooltip, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(_ -> {
            action.run();
            focusAtEnd(textField);
        });
        button.setTooltip(new Tooltip(tooltip));
        button.setAccessibleText(tooltip);
        return button;
    }

    private static void focusAtEnd(TextField textField) {
        textField.requestFocus();
        // JavaFX selects the whole text when the text field receives the focus
        textField.end();
    }

    /**
     * Bundles a Label and a Region for use in UIs.
     *
     * <p>The control region can be either a direct Control (e.g., Slider, Spinner)
     * or a Region that itself contains one or more controls (e.g., HBox, VBox).
     * This record is typically used to return both the label and the associated region as a pair.
     *
     * <p>The record groups the label and the control region without copying them.
     *
     * @param <R>           the type of the control region
     * @param label         the label describing the control or region
     * @param controlRegion the UI region (control or container) associated with the label
     */
    public record LabeledControl<R extends Region>(Label label, R controlRegion) {
    }

}
