package de.mkalb.etpetssim.simulations.conway.shared;

/**
 * Common sealed interface of the rule presets of Conway's Game of Life.
 *
 * <p>Exactly five implementations are permitted: {@link ConwayRulePresetSquare} and {@link ConwayRulePresetTriangle}
 * for square and triangle cells with edge and vertex neighbors, {@link ConwayRulePresetSquareEdges} and
 * {@link ConwayRulePresetTriangleEdges} for these cells with edge neighbors only, and {@link ConwayRulePresetHexagon}
 * for hexagon cells in all neighborhood modes.
 * Each implementation provides an S/B rule string, a human-readable
 * display name, and a recommended initial cell density.
 */
public sealed interface ConwayRulePreset
        permits ConwayRulePresetHexagon, ConwayRulePresetSquare, ConwayRulePresetSquareEdges,
        ConwayRulePresetTriangle, ConwayRulePresetTriangleEdges {

    /**
     * Returns the S/B rule string for this preset, or an empty string for the {@code EMPTY} preset.
     *
     * @return the S/B rule string
     * @see ConwayTransitionRules#parse(String)
     */
    String ruleString();

    /**
     * Returns the human-readable display name for this preset, suitable for use in a ComboBox.
     * Returns an empty string for the {@code EMPTY} preset (no selection).
     *
     * <p>The name is a proper name and is not localized. The names of the presets of {@link ConwayRulePresetSquare} can
     * be looked up in LifeWiki.
     *
     * @return the display name
     */
    String displayName();

    /**
     * Returns the recommended initial density of alive cells as a percentage (0-100),
     * based on the birth and survival conditions of this rule.
     * Returns {@code -1} for the {@code EMPTY} preset (no selection) and for presets that start from a single living
     * cell.
     *
     * @return the recommended starting density in percent, or {@code -1} if not applicable
     */
    int recommendedDensityPercent();

    /**
     * Returns whether this preset is meant to start from a single living cell instead of a random distribution.
     *
     * @return {@code true} if the rule grows its shape from a single living cell, otherwise {@code false}
     */
    default boolean startsFromSingleCell() {
        return false;
    }

}
