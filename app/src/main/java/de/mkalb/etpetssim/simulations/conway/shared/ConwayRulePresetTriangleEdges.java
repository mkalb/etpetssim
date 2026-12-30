package de.mkalb.etpetssim.simulations.conway.shared;

/**
 * Rule presets of Conway's Game of Life for triangle cells with edge neighbors only.
 *
 * <p>Each constant provides an S/B rule string for triangular grids in which each cell has at most 3 neighbors, so the
 * valid digit range is 0-3. The rules grow a shape from a single living cell and therefore have no recommended density.
 * {@link #EMPTY} represents no preset selection.
 *
 * <p>Declaration order: {@link #EMPTY} is first (no selection), followed by all other presets
 * sorted alphabetically by display name.
 */
public enum ConwayRulePresetTriangleEdges implements ConwayRulePreset {

    EMPTY("", ""),
    /**
     * Grows a hexagonal fractal with triangular holes.
     */
    TRI_FRACTAL("/1", "Tri Fractal"),
    /**
     * Grows a dense hexagonal "snowflake" with triangular holes.
     */
    TRI_SNOWFLAKE("0123/1", "Tri Snowflake");

    private final String ruleString;
    private final String displayName;

    ConwayRulePresetTriangleEdges(String ruleString, String displayName) {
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
