package de.mkalb.etpetssim.simulations.conway.viewmodel;

import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetHexagon;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetSquare;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetSquareEdges;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetTriangle;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetTriangleEdges;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayTransitionRules;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Rule input of Conway's Game of Life with the preset selections and the editable rule string.
 *
 * <p>Five {@link InputChoiceProperty} instances hold the preset selections: one per
 * {@link de.mkalb.etpetssim.engine.CellShape}, and one each for triangle and square cells with edge neighbors only.
 * Selecting a preset applies the corresponding S/B rule string with {@link #applyRuleText(String)}, which triggers the
 * registered {@link #setRulesChangedListener(Consumer) rulesChangedListener} callback, also if the string equals the
 * current text, so the ViewModel can update the checkbox grid. Selecting an {@code EMPTY} preset keeps the current
 * text.
 *
 * <p>Manual text in S/B or B/S notation entered in the text field also triggers the callback; parsing errors
 * are silently ignored and the checkbox grid remains unchanged.
 * The combo boxes are never updated by manual checkbox or text-field changes.
 */
public final class ConwayRuleProperty {

    private static final ConwayRulePresetTriangle PRESET_TRIANGLE_DEFAULT = ConwayRulePresetTriangle.EMPTY;
    private static final ConwayRulePresetTriangleEdges PRESET_TRIANGLE_EDGES_DEFAULT =
            ConwayRulePresetTriangleEdges.EMPTY;
    private static final ConwayRulePresetSquare PRESET_SQUARE_DEFAULT = ConwayRulePresetSquare.EMPTY;
    private static final ConwayRulePresetSquareEdges PRESET_SQUARE_EDGES_DEFAULT = ConwayRulePresetSquareEdges.EMPTY;
    private static final ConwayRulePresetHexagon PRESET_HEXAGON_DEFAULT = ConwayRulePresetHexagon.EMPTY;

    private final StringProperty ruleString;
    private final StringProperty label;
    private final InputChoiceProperty<ConwayRulePresetTriangle> presetTriangle;
    private final InputChoiceProperty<ConwayRulePresetTriangleEdges> presetTriangleEdges;
    private final InputChoiceProperty<ConwayRulePresetSquare> presetSquare;
    private final InputChoiceProperty<ConwayRulePresetSquareEdges> presetSquareEdges;
    private final InputChoiceProperty<ConwayRulePresetHexagon> presetHexagon;
    private @Nullable Consumer<ConwayTransitionRules> rulesChangedListener;

    public ConwayRuleProperty() {
        ruleString = new SimpleStringProperty("");
        label = new SimpleStringProperty("");

        presetTriangle = InputChoiceProperty.ofEnum(PRESET_TRIANGLE_DEFAULT, ConwayRulePresetTriangle.class,
                ConwayRulePresetTriangle::displayName);
        presetTriangleEdges = InputChoiceProperty.ofEnum(PRESET_TRIANGLE_EDGES_DEFAULT,
                ConwayRulePresetTriangleEdges.class, ConwayRulePresetTriangleEdges::displayName);
        presetSquare = InputChoiceProperty.ofEnum(PRESET_SQUARE_DEFAULT, ConwayRulePresetSquare.class,
                ConwayRulePresetSquare::displayName);
        presetSquareEdges = InputChoiceProperty.ofEnum(PRESET_SQUARE_EDGES_DEFAULT,
                ConwayRulePresetSquareEdges.class, ConwayRulePresetSquareEdges::displayName);
        presetHexagon = InputChoiceProperty.ofEnum(PRESET_HEXAGON_DEFAULT, ConwayRulePresetHexagon.class,
                ConwayRulePresetHexagon::displayName);

        presetTriangle.property().addListener((_, _, newVal) -> applyRuleText(newVal.ruleString()));
        presetTriangleEdges.property().addListener((_, _, newVal) -> applyRuleText(newVal.ruleString()));
        presetSquare.property().addListener((_, _, newVal) -> applyRuleText(newVal.ruleString()));
        presetSquareEdges.property().addListener((_, _, newVal) -> applyRuleText(newVal.ruleString()));
        presetHexagon.property().addListener((_, _, newVal) -> applyRuleText(newVal.ruleString()));

        ruleString.addListener((_, _, newVal) -> handleRuleTextChange(newVal));
    }

    /**
     * Sets the callback that is invoked whenever a valid {@link ConwayTransitionRules} is
     * derived from a preset selection, a text-field change, or {@link #applyRuleText(String)}; replaces any previous
     * callback.
     *
     * <p>The parsed rules are not checked against the cell shape and neighborhood mode; the callback decides whether
     * to apply them.
     *
     * @param listener the consumer to call with the parsed rules
     */
    public void setRulesChangedListener(Consumer<ConwayTransitionRules> listener) {
        rulesChangedListener = listener;
    }

    /**
     * Returns the rule text input property, bound bidirectionally to the text field.
     *
     * @return the string property
     */
    public StringProperty stringProperty() {
        return ruleString;
    }

    /**
     * Returns the label property (always empty for Conway's Game of Life; present for API symmetry with Langton's ant).
     *
     * @return the label property
     */
    public StringProperty labelProperty() {
        return label;
    }

    public InputChoiceProperty<ConwayRulePresetTriangle> presetTriangleProperty() {
        return presetTriangle;
    }

    public InputChoiceProperty<ConwayRulePresetTriangleEdges> presetTriangleEdgesProperty() {
        return presetTriangleEdges;
    }

    public InputChoiceProperty<ConwayRulePresetSquare> presetSquareProperty() {
        return presetSquare;
    }

    public InputChoiceProperty<ConwayRulePresetSquareEdges> presetSquareEdgesProperty() {
        return presetSquareEdges;
    }

    public InputChoiceProperty<ConwayRulePresetHexagon> presetHexagonProperty() {
        return presetHexagon;
    }

    /**
     * Sets the rule text and applies it like a text-field change, also if it equals the current text.
     *
     * <p>Blank text, such as the rule string of an {@code EMPTY} preset, is ignored and keeps the current text. Text
     * with a parsing error is set but ignored like a text-field change.
     *
     * @param text the rule text in S/B or B/S notation
     */
    public void applyRuleText(String text) {
        if (text.isBlank()) {
            return;
        }
        if (text.equals(ruleString.get())) {
            handleRuleTextChange(text);
        } else {
            ruleString.set(text);
        }
    }

    private void handleRuleTextChange(@Nullable String text) {
        if ((text == null) || text.isBlank()) {
            return;
        }
        try {
            ConwayTransitionRules rules = ConwayTransitionRules.parse(text);
            if (rulesChangedListener != null) {
                rulesChangedListener.accept(rules);
            }
        } catch (IllegalArgumentException _) {
            // Silently ignore invalid rule input; the checkbox grid remains unchanged.
        }
    }

}
