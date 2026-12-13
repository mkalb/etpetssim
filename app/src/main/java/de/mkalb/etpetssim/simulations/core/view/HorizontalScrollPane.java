package de.mkalb.etpetssim.simulations.core.view;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;

/**
 * Scroll pane whose preferred height for a given width includes the horizontal scroll bar when this width needs it.
 *
 * <p>The preferred height of a {@link ScrollPane} with a scroll bar shown as needed ignores the scroll bar, so that it
 * would cover the lowest part of the content.
 */
final class HorizontalScrollPane extends ScrollPane {

    HorizontalScrollPane(Node content) {
        super(content);
        setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setPannable(false);
    }

    @Override
    protected double computePrefHeight(double width) {
        if (width < 0.0d) {
            return super.computePrefHeight(width);
        }

        // The content is laid out with this width, also when it is wider than the viewport
        double contentWidth = isFitToWidth() ? getContent().minWidth(-1) : getContent().prefWidth(-1);
        double viewportWidth = width - snappedLeftInset() - snappedRightInset();
        if (contentWidth <= viewportWidth) {
            return super.computePrefHeight(width);
        }
        return super.computePrefHeight(contentWidth) + computeHorizontalBarHeight();
    }

    private double computeHorizontalBarHeight() {
        for (Node child : getChildrenUnmodifiable()) {
            if ((child instanceof ScrollBar scrollBar) && (scrollBar.getOrientation() == Orientation.HORIZONTAL)) {
                return snapSizeY(scrollBar.prefHeight(-1));
            }
        }
        return 0.0d;
    }

}
