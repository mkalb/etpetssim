package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class ArrowScrollPaneTest {

    private static final int CONTROL_COUNT = 10;
    private static final double CONTROL_WIDTH = 100.0d;
    private static final double CONTENT_WIDTH = CONTROL_COUNT * CONTROL_WIDTH;
    private static final double WIDE = CONTENT_WIDTH + 100.0d;
    private static final double NARROW = 450.0d;
    private static final double HEIGHT = 40.0d;

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static Fixture createFixture(double width) {
        HBox content = new HBox();
        for (int i = 0; i < CONTROL_COUNT; i++) {
            Button control = new Button();
            control.setMinWidth(CONTROL_WIDTH);
            control.setMaxWidth(CONTROL_WIDTH);
            control.setPrefWidth(CONTROL_WIDTH);
            content.getChildren().add(control);
        }
        ArrowScrollPane pane = new ArrowScrollPane(content);
        Pane root = new Pane(pane);
        new Scene(root);
        root.applyCss();
        Fixture fixture = new Fixture(pane, content);
        fixture.resize(width);
        return fixture;
    }

    private static ScrollEvent createWheelEvent(double deltaY) {
        return new ScrollEvent(ScrollEvent.SCROLL, 0.0d, 0.0d, 0.0d, 0.0d, false, false, false, false, false, false,
                0.0d, deltaY, 0.0d, 0.0d, ScrollEvent.HorizontalTextScrollUnits.NONE, 0.0d,
                ScrollEvent.VerticalTextScrollUnits.NONE, 0.0d, 0, null);
    }

    @Test
    void testConstructorNamesScrollButtons() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);
            String leftText = AppLocalization.getText(
                    SimulationLocalizationKeys.SIMULATION_TOOLBAR_SCROLL_LEFT_TOOLTIP);
            String rightText = AppLocalization.getText(
                    SimulationLocalizationKeys.SIMULATION_TOOLBAR_SCROLL_RIGHT_TOOLTIP);

            assertAll(
                    () -> assertEquals(leftText, fixture.leftButton().getAccessibleText()),
                    () -> assertEquals(leftText, fixture.leftButton().getTooltip().getText()),
                    () -> assertFalse(fixture.leftButton().isFocusTraversable()),
                    () -> assertEquals(rightText, fixture.rightButton().getAccessibleText()),
                    () -> assertEquals(rightText, fixture.rightButton().getTooltip().getText()),
                    () -> assertFalse(fixture.rightButton().isFocusTraversable())
            );
        });
    }

    @Test
    void testLayoutChildrenShowsScrollButtonsOnlyWhenContentDoesNotFit() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(WIDE);
            List<Boolean> visibleWhenWide = fixture.scrollButtonsVisible();
            fixture.resize(NARROW);
            List<Boolean> visibleWhenNarrow = fixture.scrollButtonsVisible();
            double rightEdge = fixture.rightButton().getBoundsInParent().getMaxX();
            fixture.rightButton().fire();
            fixture.resize(WIDE);

            assertAll(
                    () -> assertEquals(List.of(false, false), visibleWhenWide),
                    () -> assertEquals(List.of(true, true), visibleWhenNarrow),
                    () -> assertEquals(NARROW, rightEdge, 1.0d),
                    () -> assertEquals(List.of(false, false), fixture.scrollButtonsVisible()),
                    () -> assertEquals(0.0d, fixture.pane().scrollPane().getHvalue(), 0.0d)
            );
        });
    }

    @Test
    void testLayoutChildrenHidesScrollButtonsWhenContentJustFits() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);
            double fittingWidth = fixture.pane().prefWidth(-1);

            fixture.resize(fittingWidth);
            List<Boolean> visibleWhenFitting = fixture.scrollButtonsVisible();
            fixture.resize(fittingWidth - 1.0d);

            assertAll(
                    () -> assertEquals(List.of(false, false), visibleWhenFitting),
                    () -> assertEquals(List.of(true, true), fixture.scrollButtonsVisible())
            );
        });
    }

    @Test
    void testScrollToNode() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);

            fixture.pane().scrollToNode(fixture.control(1));
            double offsetForVisibleControl = fixture.offset();
            fixture.pane().scrollToNode(fixture.control(CONTROL_COUNT - 1));
            boolean lastVisible = fixture.isCompletelyVisible(CONTROL_COUNT - 1);
            List<Boolean> disabledAtEnd = fixture.scrollButtonsDisabled();
            fixture.pane().scrollToNode(fixture.control(2));

            assertAll(
                    () -> assertEquals(0.0d, offsetForVisibleControl, 0.0d),
                    () -> assertTrue(lastVisible),
                    () -> assertEquals(List.of(false, true), disabledAtEnd),
                    () -> assertTrue(fixture.isCompletelyVisible(2)),
                    () -> assertFalse(fixture.isCompletelyVisible(CONTROL_COUNT - 1))
            );
        });
    }

    @Test
    void testHandleScrollScrollsWithMouseWheel() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);

            Event.fireEvent(fixture.control(0), createWheelEvent(-60.0d));
            double offsetAfterWheelDown = fixture.offset();
            Event.fireEvent(fixture.control(0), createWheelEvent(20.0d));
            double offsetAfterWheelUp = fixture.offset();
            Event.fireEvent(fixture.rightButton(), createWheelEvent(-60.0d));

            assertAll(
                    () -> assertEquals(60.0d, offsetAfterWheelDown, 1.0d),
                    () -> assertEquals(40.0d, offsetAfterWheelUp, 1.0d),
                    () -> assertEquals(100.0d, fixture.offset(), 1.0d)
            );
        });
    }

    @Test
    void testHandleFocusOwnerChangedScrollsToFocusedControl() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);

            fixture.control(7).requestFocus();

            assertTrue(fixture.isCompletelyVisible(7));
        });
    }

    @Test
    void testComputeNextPageOffsetStartsWithCutOffControl() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);
            int cutOffControl = (int) (fixture.visibleWidth() / CONTROL_WIDTH);
            List<Boolean> disabledAtStart = fixture.scrollButtonsDisabled();

            fixture.rightButton().fire();
            double offsetAfterFirstClick = fixture.offset();
            List<Boolean> disabledInTheMiddle = fixture.scrollButtonsDisabled();
            Set<Integer> seenControls = fixture.clickThroughPages(fixture.rightButton());

            assertAll(
                    () -> assertEquals(List.of(true, false), disabledAtStart),
                    () -> assertEquals(cutOffControl * CONTROL_WIDTH, offsetAfterFirstClick, 1.0d),
                    () -> assertEquals(List.of(false, false), disabledInTheMiddle),
                    () -> assertEquals(List.of(false, true), fixture.scrollButtonsDisabled()),
                    () -> assertEquals(CONTROL_COUNT - cutOffControl, seenControls.size())
            );
        });
    }

    @Test
    void testComputeNextPageOffsetScrollsControlWiderThanVisiblePart() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);
            fixture.resize((NARROW - fixture.visibleWidth()) + (CONTROL_WIDTH / 2.0d));

            fixture.clickThroughPages(fixture.rightButton());
            List<Boolean> disabledAtEnd = fixture.scrollButtonsDisabled();
            fixture.clickThroughPages(fixture.leftButton());

            assertAll(
                    () -> assertEquals(List.of(false, true), disabledAtEnd),
                    () -> assertEquals(List.of(true, false), fixture.scrollButtonsDisabled())
            );
        });
    }

    @Test
    void testComputePreviousPageOffsetEndsWithCutOffControl() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture(NARROW);
            fixture.clickThroughPages(fixture.rightButton());
            int cutOffControl = (int) (fixture.offset() / CONTROL_WIDTH);

            fixture.leftButton().fire();
            double visibleEndAfterFirstClick = fixture.offset() + fixture.visibleWidth();
            Set<Integer> seenControls = fixture.clickThroughPages(fixture.leftButton());

            assertAll(
                    () -> assertEquals((cutOffControl + 1) * CONTROL_WIDTH, visibleEndAfterFirstClick, 1.0d),
                    () -> assertEquals(List.of(true, false), fixture.scrollButtonsDisabled()),
                    () -> assertEquals(cutOffControl + 1, seenControls.size())
            );
        });
    }

    private record Fixture(ArrowScrollPane pane, HBox content) {

        void resize(double width) {
            pane.resize(width, HEIGHT);
            pane.layout();
        }

        Button leftButton() {
            return pane.scrollLeftButton();
        }

        Button rightButton() {
            return pane.scrollRightButton();
        }

        List<Boolean> scrollButtonsVisible() {
            return List.of(leftButton().isVisible(), rightButton().isVisible());
        }

        List<Boolean> scrollButtonsDisabled() {
            return List.of(leftButton().isDisabled(), rightButton().isDisabled());
        }

        Set<Integer> clickThroughPages(Button button) {
            Set<Integer> seenControls = new TreeSet<>();
            int maxClickCount = 10 * CONTROL_COUNT;
            for (int click = 0; click <= maxClickCount; click++) {
                for (int i = 0; i < CONTROL_COUNT; i++) {
                    if (isCompletelyVisible(i)) {
                        seenControls.add(i);
                    }
                }
                button.fire();
            }
            return seenControls;
        }

        Node control(int index) {
            return content.getChildren().get(index);
        }

        double visibleWidth() {
            return pane.scrollPane().getViewportBounds().getWidth();
        }

        double offset() {
            return pane.scrollPane().getHvalue() * (CONTENT_WIDTH - visibleWidth());
        }

        boolean isCompletelyVisible(int index) {
            return AbstractMainView.isRangeVisible(control(index).getLayoutX(),
                    control(index).getLayoutX() + CONTROL_WIDTH, pane.scrollPane().getHvalue(), visibleWidth(),
                    CONTENT_WIDTH);
        }

    }

}
