package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.engine.GridCoordinate;
import javafx.animation.PauseTransition;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.stage.Screen;
import javafx.util.Duration;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;

/**
 * Tooltip with details of the cell under the mouse pointer, which follows the pointer.
 *
 * <p>The tooltip is shown, moved, and hidden by this class. It is not installed on a node, because an installed tooltip
 * has its own delays and does not follow the pointer from cell to cell.
 */
final class CellTooltip {

    /**
     * The delay before the first appearance; a visible tooltip shows the text of the next cell immediately.
     */
    static final Duration SHOW_DELAY = Duration.millis(300.0d);
    /**
     * The distance between the pointer and the tooltip in pixels in both directions. It keeps the tooltip away from the
     * pointer; otherwise, the owner node would lose the mouse, and the tooltip would flicker.
     */
    static final double POINTER_OFFSET = 16.0d;

    private final Node ownerNode;
    private final Function<GridCoordinate, Optional<String>> textProvider;
    private final Tooltip tooltip = new Tooltip();
    private final PauseTransition showDelay = new PauseTransition(SHOW_DELAY);
    private Point2D pointer = Point2D.ZERO;
    private @Nullable GridCoordinate currentCoordinate;

    /**
     * Creates a hidden tooltip.
     *
     * @param ownerNode    the node below the pointer; it must be in a window whenever the tooltip appears
     * @param textProvider returns the text for a cell, or an empty result for no tooltip; called only when the pointer
     *                     reaches another cell
     */
    CellTooltip(Node ownerNode, Function<GridCoordinate, Optional<String>> textProvider) {
        this.ownerNode = ownerNode;
        this.textProvider = textProvider;
        // The automatic correction could move the tooltip under the pointer
        tooltip.setAutoFix(false);
        showDelay.setOnFinished(_ -> showTooltip());
    }

    /**
     * Computes the top left corner of the tooltip: to the bottom right of the pointer or, in each direction in which
     * the tooltip does not fit on the screen, on the opposite side of the pointer.
     *
     * @param pointer      the position of the pointer on the screen
     * @param width        the width of the tooltip
     * @param height       the height of the tooltip
     * @param screenBounds the bounds of the screen that contains the pointer
     * @return the position on the screen; the tooltip never contains the pointer there
     */
    static Point2D computePosition(Point2D pointer, double width, double height, Rectangle2D screenBounds) {
        return new Point2D(
                computeStart(pointer.getX(), width, screenBounds.getMaxX()),
                computeStart(pointer.getY(), height, screenBounds.getMaxY()));
    }

    private static double computeStart(double pointerPosition, double length, double screenEnd) {
        double start = pointerPosition + POINTER_OFFSET;
        return ((start + length) <= screenEnd) ? start : (pointerPosition - POINTER_OFFSET - length);
    }

    private static Rectangle2D findScreenBounds(Point2D point) {
        return Screen.getScreens().stream()
                .filter(screen -> screen.getBounds().contains(point))
                .findFirst()
                .orElseGet(Screen::getPrimary)
                .getVisualBounds();
    }

    /**
     * Handles a movement of the pointer within a cell or to another cell.
     *
     * @param coordinate    the coordinate of the cell under the pointer
     * @param screenPointer the position of the pointer on the screen
     */
    void handlePointerMoved(GridCoordinate coordinate, Point2D screenPointer) {
        pointer = screenPointer;
        if (!coordinate.equals(currentCoordinate)) {
            currentCoordinate = coordinate;
            textProvider.apply(coordinate).ifPresentOrElse(this::updateText, this::hideTooltip);
        }
        if (tooltip.isShowing()) {
            updatePosition();
        }
    }

    /**
     * Hides the tooltip, stops a running delay, and forgets the current cell, so that the tooltip appears again only
     * after the next movement of the pointer.
     */
    void hide() {
        hideTooltip();
        currentCoordinate = null;
    }

    Tooltip tooltip() {
        return tooltip;
    }

    PauseTransition showDelay() {
        return showDelay;
    }

    private void updateText(String text) {
        tooltip.setText(text);
        if (tooltip.isShowing()) {
            // Otherwise, the size would follow the text only with the next layout pass
            tooltip.sizeToScene();
        } else {
            showDelay.playFromStart();
        }
    }

    private void showTooltip() {
        Point2D estimatedPosition = computeCurrentPosition();
        tooltip.show(ownerNode, estimatedPosition.getX(), estimatedPosition.getY());
        // The size is only known once the tooltip is shown
        updatePosition();
    }

    private void updatePosition() {
        Point2D position = computeCurrentPosition();
        tooltip.setAnchorX(position.getX());
        tooltip.setAnchorY(position.getY());
    }

    private Point2D computeCurrentPosition() {
        // The size is NaN before the tooltip is shown for the first time
        double width = Double.isNaN(tooltip.getWidth()) ? 0.0d : tooltip.getWidth();
        double height = Double.isNaN(tooltip.getHeight()) ? 0.0d : tooltip.getHeight();
        return computePosition(pointer, width, height, findScreenBounds(pointer));
    }

    private void hideTooltip() {
        showDelay.stop();
        tooltip.hide();
    }

}
