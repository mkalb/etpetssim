package de.mkalb.etpetssim.simulations.langton.shared;

/**
 * Preset rule sets of Langton's Ant for square cells.
 *
 * <p>Each constant provides a compact turn-sequence rule string for square grids.
 * {@link #EMPTY} represents no preset selection.
 *
 * <p>Declaration order: {@link #EMPTY} is first (no selection), followed by all other presets
 * sorted by increasing rule string length, then alphabetically.
 */
@SuppressWarnings("SpellCheckingInspection")
public enum LangtonRulePresetSquare implements LangtonRulePreset {

    EMPTY(""),
    RL("RL"),
    RLR("RLR"),
    RLLR("RLLR"),
    RNNU("RNNU"),
    RRLL("RRLL"),
    RLLLLLRRL("RLLLLLRRL"),
    RRLLLRLLLRRR("RRLLLRLLLRRR"),
    RRLLLRLRLRRL("RRLLLRLRLRRL");

    private final String ruleString;

    LangtonRulePresetSquare(String ruleString) {
        this.ruleString = ruleString;
    }

    @Override
    public String ruleString() {
        return ruleString;
    }

    @Override
    public String displayName() {
        return ruleString;
    }

}
