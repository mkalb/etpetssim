package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.geometry.Bounds;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Pane for one row of controls that scrolls horizontally with two arrow buttons at its right end instead of a scroll
 * bar.
 *
 * <p>The arrow buttons are visible only while the content is wider than the pane, and a button without hidden content
 * on its side is disabled. A click scrolls by about one visible width, so that a control cut off at the edge is
 * completely visible afterward. The mouse wheel also scrolls the content, and a control in the content that receives
 * the focus is scrolled into view.
 */
final class ArrowScrollPane extends Region {

    private static final String BUTTON_TEXT_LEFT = "«";
    private static final String BUTTON_TEXT_RIGHT = "»";
    private static final double BUTTON_SPACING = 5.0d;
    /** Space next to a control that is scrolled into view, so that its focus border is not cut off. */
    private static final double FOCUS_BORDER_MARGIN = 1.0d;
    /** Hidden content of less than one pixel results only from rounding. */
    private static final double MIN_HIDDEN_WIDTH = 1.0d;

    private final Region content;
    private final ScrollPane scrollPane;
    private final Button scrollLeftButton;
    private final Button scrollRightButton;

    ArrowScrollPane(Region content) {
        this.content = content;

        scrollPane = new ScrollPane(content);
        scrollPane.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_SCROLLPANE);
        scrollPane.setFitToHeight(true);
        scrollPane.setFitToWidth(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(false);
        // The default minimum size reserves space for scroll bars and is higher than a row of controls
        scrollPane.setMinSize(0.0d, 0.0d);

        scrollLeftButton = createScrollButton(BUTTON_TEXT_LEFT,
                SimulationLocalizationKeys.SIMULATION_TOOLBAR_SCROLL_LEFT_TOOLTIP);
        scrollLeftButton.setOnAction(_ -> scrollTo(computePreviousPageOffset()));
        scrollRightButton = createScrollButton(BUTTON_TEXT_RIGHT,
                SimulationLocalizationKeys.SIMULATION_TOOLBAR_SCROLL_RIGHT_TOOLTIP);
        scrollRightButton.setOnAction(_ -> scrollTo(computeNextPageOffset()));

        getChildren().addAll(scrollPane, scrollLeftButton, scrollRightButton);

        scrollPane.hvalueProperty().addListener((_, _, _) -> updateScrollButtonStates());
        addEventFilter(ScrollEvent.SCROLL, this::handleScroll);
        sceneProperty()
                .flatMap(Scene::focusOwnerProperty)
                .addListener((_, _, focusOwner) -> handleFocusOwnerChanged(focusOwner));
    }

    private static Button createScrollButton(String text, String tooltipKey) {
        String tooltipText = AppLocalization.getText(tooltipKey);
        Button button = new Button(text);
        button.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_BUTTON);
        button.setTooltip(new Tooltip(tooltipText));
        button.setAccessibleText(tooltipText);
        button.setFocusTraversable(false);
        button.setVisible(false);
        return button;
    }

    private static void collectVisibleControls(Parent parent, List<Node> controls) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (!node.isVisible()) {
                continue;
            }
            if (node instanceof Control) {
                controls.add(node);
            } else if (node instanceof Parent childParent) {
                collectVisibleControls(childParent, controls);
            }
        }
    }

    @Override
    protected double computeMinWidth(double height) {
        return snappedLeftInset() + scrollButtonsWidth() + snappedRightInset();
    }

    @Override
    protected double computePrefWidth(double height) {
        return snappedLeftInset() + scrollPaneInsetsWidth() + contentWidth() + snappedRightInset();
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected double computePrefHeight(double width) {
        double childHeight = Math.max(scrollPane.prefHeight(-1),
                Math.max(scrollLeftButton.prefHeight(-1), scrollRightButton.prefHeight(-1)));
        return snappedTopInset() + snapSizeY(childHeight) + snappedBottomInset();
    }

    @Override
    protected void layoutChildren() {
        double x = snappedLeftInset();
        double y = snappedTopInset();
        double width = getWidth() - x - snappedRightInset();
        double height = getHeight() - y - snappedBottomInset();

        // Decided without the width of the buttons, so that showing them cannot change the result
        boolean overflowing = (scrollPaneInsetsWidth() + contentWidth()) > width;
        double scrollPaneWidth = overflowing ? Math.max(0.0d, width - scrollButtonsWidth()) : width;
        layoutInArea(scrollPane, x, y, scrollPaneWidth, height, 0.0d, HPos.LEFT, VPos.CENTER);

        double leftButtonWidth = snapSizeX(scrollLeftButton.prefWidth(-1));
        double rightButtonWidth = snapSizeX(scrollRightButton.prefWidth(-1));
        double leftButtonX = x + scrollPaneWidth + BUTTON_SPACING;
        layoutInArea(scrollLeftButton, leftButtonX, y, leftButtonWidth, height, 0.0d, HPos.LEFT, VPos.CENTER);
        layoutInArea(scrollRightButton, leftButtonX + leftButtonWidth + BUTTON_SPACING, y, rightButtonWidth, height,
                0.0d, HPos.LEFT, VPos.CENTER);

        scrollLeftButton.setVisible(overflowing);
        scrollRightButton.setVisible(overflowing);
        if (!overflowing) {
            scrollPane.setHvalue(0.0d);
        }
        updateScrollButtonStates();
    }

    /**
     * Scrolls as little as possible, so that a control in the content is completely visible. A control wider than the
     * visible part is shown from its start.
     *
     * @param node the control, a direct or indirect child of the content
     */
    void scrollToNode(Node node) {
        Bounds bounds = boundsInContent(node);
        double min = bounds.getMinX() - FOCUS_BORDER_MARGIN;
        double max = bounds.getMaxX() + FOCUS_BORDER_MARGIN;
        double offset = offset();
        if ((min < offset) || ((max - min) > viewportWidth())) {
            scrollTo(min);
        } else if (max > (offset + viewportWidth())) {
            scrollTo(max - viewportWidth());
        }
    }

    ScrollPane scrollPane() {
        return scrollPane;
    }

    Button scrollLeftButton() {
        return scrollLeftButton;
    }

    Button scrollRightButton() {
        return scrollRightButton;
    }

    private void handleScroll(ScrollEvent event) {
        double delta = (Math.abs(event.getDeltaX()) > 0.0d)
                ? event.getDeltaX()
                : -event.getDeltaY();
        if ((delta == 0.0d) || (maxOffset() <= 0.0d)) {
            return;
        }
        scrollTo(offset() + delta);
        event.consume();
    }

    private void handleFocusOwnerChanged(@Nullable Node focusOwner) {
        if (focusOwner == null) {
            return;
        }
        for (Node parent = focusOwner.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == content) {
                scrollToNode(focusOwner);
                return;
            }
        }
    }

    /**
     * Computes the offset at which the first control that is cut off or hidden at the right edge starts the visible
     * part. A control wider than the visible part is scrolled by the visible width.
     *
     * @return the offset, possibly larger than the maximum offset
     */
    private double computeNextPageOffset() {
        double offset = offset();
        double visibleEnd = offset + viewportWidth();
        for (Node control : visibleControls()) {
            Bounds bounds = boundsInContent(control);
            if (bounds.getMaxX() > visibleEnd) {
                double pageOffset = bounds.getMinX() - FOCUS_BORDER_MARGIN;
                return ((pageOffset - offset) >= MIN_HIDDEN_WIDTH) ? pageOffset : visibleEnd;
            }
        }
        return visibleEnd;
    }

    /**
     * Computes the offset at which the last control that is cut off or hidden at the left edge ends the visible part. A
     * control wider than the visible part is scrolled by the visible width.
     *
     * @return the offset, possibly negative
     */
    private double computePreviousPageOffset() {
        double offset = offset();
        for (Node control : visibleControls().reversed()) {
            Bounds bounds = boundsInContent(control);
            if (bounds.getMinX() < offset) {
                double pageOffset = (bounds.getMaxX() + FOCUS_BORDER_MARGIN) - viewportWidth();
                return ((offset - pageOffset) >= MIN_HIDDEN_WIDTH) ? pageOffset : (offset - viewportWidth());
            }
        }
        return offset - viewportWidth();
    }

    private List<Node> visibleControls() {
        List<Node> controls = new ArrayList<>();
        collectVisibleControls(content, controls);
        return controls;
    }

    private Bounds boundsInContent(Node node) {
        return content.sceneToLocal(node.localToScene(node.getLayoutBounds()));
    }

    private void scrollTo(double offset) {
        double maxOffset = maxOffset();
        if (maxOffset > 0.0d) {
            scrollPane.setHvalue(Math.clamp(offset / maxOffset, 0.0d, 1.0d));
        }
    }

    private void updateScrollButtonStates() {
        double offset = offset();
        scrollLeftButton.setDisable(offset < MIN_HIDDEN_WIDTH);
        scrollRightButton.setDisable((maxOffset() - offset) < MIN_HIDDEN_WIDTH);
    }

    private double offset() {
        return scrollPane.getHvalue() * maxOffset();
    }

    private double maxOffset() {
        return Math.max(0.0d, contentWidth() - viewportWidth());
    }

    private double viewportWidth() {
        return Math.max(0.0d, scrollPane.getWidth() - scrollPaneInsetsWidth());
    }

    private double contentWidth() {
        return snapSizeX(content.prefWidth(-1));
    }

    private double scrollPaneInsetsWidth() {
        return scrollPane.snappedLeftInset() + scrollPane.snappedRightInset();
    }

    private double scrollButtonsWidth() {
        return BUTTON_SPACING + snapSizeX(scrollLeftButton.prefWidth(-1))
                + BUTTON_SPACING + snapSizeX(scrollRightButton.prefWidth(-1));
    }

}
