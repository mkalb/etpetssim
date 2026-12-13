package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;

/**
 * Pane that stacks the config, center, and control regions of a simulation and divides the height among them.
 *
 * <p>The control region always gets its preferred height. The config region gets its preferred height as long as at
 * least {@value #MIN_CENTER_HEIGHT} pixels remain for the center region, and otherwise the rest, but at least its
 * minimum height, so that it has to scroll. The center region gets the remaining height, which is less than
 * {@value #MIN_CENTER_HEIGHT} pixels only when the config region already has its minimum height.
 *
 * <p>The minimum height of the pane does not include the center region, so that the center region shrinks before the
 * control region is pushed out of a very low window. Like the preferred height, it does not include the horizontal
 * scroll bars of the config and control regions, which depend on the width.
 */
final class MainRegionPane extends BorderPane {

    private static final double MIN_CENTER_HEIGHT = 200.0d;

    private final Region configRegion;
    private final Region centerRegion;
    private final Region controlRegion;

    MainRegionPane(Region configRegion, Region centerRegion, Region controlRegion) {
        this.configRegion = configRegion;
        this.centerRegion = centerRegion;
        this.controlRegion = controlRegion;

        getStyleClass().add(FXStyleClasses.MAIN_BORDERPANE);
        setTop(configRegion);
        setCenter(centerRegion);
        setBottom(controlRegion);
    }

    @Override
    protected double computeMinHeight(double width) {
        Insets insets = getInsets();
        return insets.getTop()
                + snapSizeY(configRegion.minHeight(-1))
                + snapSizeY(controlRegion.prefHeight(-1))
                + insets.getBottom();
    }

    @Override
    protected void layoutChildren() {
        Insets insets = getInsets();
        double x = insets.getLeft();
        double y = insets.getTop();
        double width = getWidth() - x - insets.getRight();
        double height = getHeight() - y - insets.getBottom();

        double controlHeight = snapSizeY(controlRegion.prefHeight(width));
        double maxConfigHeight = Math.max(snapSizeY(configRegion.minHeight(-1)),
                height - controlHeight - MIN_CENTER_HEIGHT);
        double configHeight = Math.min(snapSizeY(configRegion.prefHeight(width)), maxConfigHeight);
        double centerHeight = Math.max(0.0d, height - configHeight - controlHeight);

        layoutRegion(configRegion, x, y, width, configHeight);
        layoutRegion(centerRegion, x, y + configHeight, width, centerHeight);
        layoutRegion(controlRegion, x, y + configHeight + centerHeight, width, controlHeight);
    }

    private void layoutRegion(Region region, double x, double y, double width, double height) {
        layoutInArea(region, x, y, width, height, 0.0d, HPos.LEFT, VPos.TOP);
    }

}
