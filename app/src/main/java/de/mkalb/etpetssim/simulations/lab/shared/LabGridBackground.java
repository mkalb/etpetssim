package de.mkalb.etpetssim.simulations.lab.shared;

/**
 * Visibility of the grid background of the Simulation lab, which lies between the black canvas background and the
 * content of the base layer.
 */
public enum LabGridBackground {

    /**
     * The grid background is drawn in the color of the color mode and covers the canvas background within the grid.
     */
    SHOWN("labgridbackground.shown"),

    /**
     * No grid background is drawn; the canvas background stays visible wherever the base layer draws nothing.
     */
    HIDDEN("labgridbackground.hidden");

    private final String resourceKey;

    LabGridBackground(String resourceKey) {
        this.resourceKey = resourceKey;
    }

    /**
     * Returns the resource key of the label for this enum type as a whole.
     *
     * @return the resource key of the type label
     */
    public static String labelResourceKey() {
        return "labgridbackground.label";
    }

    /**
     * Returns the resource key of the display text for this constant.
     *
     * @return the resource key of this constant
     */
    public String resourceKey() {
        return resourceKey;
    }

}
