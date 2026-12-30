package de.mkalb.etpetssim.simulations.conway.shared;

/**
 * Rule presets of Conway's Game of Life for square cells with edge neighbors only.
 *
 * <p>Each constant provides an S/B rule string for square grids in which each cell has at most 4 neighbors, so the
 * valid digit range is 0-4. The rules grow a shape from a single living cell and therefore have no recommended density.
 * {@link #EMPTY} represents no preset selection.
 *
 * <p>Declaration order: {@link #EMPTY} is first (no selection), followed by all other presets
 * sorted alphabetically by display name.
 */
public enum ConwayRulePresetSquareEdges implements ConwayRulePreset {

    EMPTY("", ""),
    /**
     * Grows a diamond-shaped fractal that repeatedly breaks up into small copies.
     */
    SQUARE_FRACTAL("/1", "Square Fractal"),
    /**
     * Grows the branched diamond of the Ulam-Warburton cellular automaton, in which no cell dies.
     */
    ULAM_WARBURTON("01234/1", "Ulam-Warburton");

    private final String ruleString;
    private final String displayName;

    ConwayRulePresetSquareEdges(String ruleString, String displayName) {
        this.ruleString = ruleString;
        this.displayName = displayName;
    }

    @Override
    public String ruleString() {
        return ruleString;
    }

    @Override
    public String displayName() {
        return displayName;
    }

    @Override
    public int recommendedDensityPercent() {
        return -1;
    }

    @Override
    public boolean startsFromSingleCell() {
        return this != EMPTY;
    }

}
