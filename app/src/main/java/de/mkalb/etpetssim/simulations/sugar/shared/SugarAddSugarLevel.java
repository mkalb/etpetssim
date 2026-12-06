package de.mkalb.etpetssim.simulations.sugar.shared;

/**
 * Discrete capacity levels used by the add sugar action of Sugarscape.
 *
 * <p>Each level sets the sugar capacity of the cell to a fixed fraction of the configured maximum sugar amount; the
 * cell starts full.
 */
public enum SugarAddSugarLevel {
    LOW("sugar.toolbar.addsugar.level.low", 0.25d),
    MEDIUM("sugar.toolbar.addsugar.level.medium", 0.50d),
    HIGH("sugar.toolbar.addsugar.level.high", 1.00d);

    private final String labelKey;
    private final double factorOfMaxSugarAmount;

    SugarAddSugarLevel(String labelKey,
                       double factorOfMaxSugarAmount) {
        this.labelKey = labelKey;
        this.factorOfMaxSugarAmount = factorOfMaxSugarAmount;
    }

    public String labelKey() {
        return labelKey;
    }

    /**
     * Computes the sugar capacity that this level gives a cell for the given maximum sugar amount.
     *
     * <p>The fraction of the maximum is rounded to the nearest integer, with ties rounded up.
     *
     * @param maxSugarAmount the configured maximum sugar amount of a cell
     * @return the rounded sugar capacity, at least {@code 1}
     */
    public int computeSugarAmount(int maxSugarAmount) {
        return Math.max(1, Math.toIntExact(Math.round(maxSugarAmount * factorOfMaxSugarAmount)));
    }

}
