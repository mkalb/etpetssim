package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class MainRegionPaneTest {

    private static final double DELTA = 1.0e-9;
    private static final double WIDTH = 800.0d;
    private static final double CONFIG_MIN_HEIGHT = 40.0d;
    private static final double CONFIG_PREF_HEIGHT = 400.0d;
    private static final double CENTER_PREF_HEIGHT = 480.0d;
    private static final double CONTROL_HEIGHT = 150.0d;
    private static final double HEADER_HEIGHT = 94.0d;
    private static final double LOW_WINDOW_HEIGHT = 400.0d;

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
    }

    private static Region createRegion(double minHeight, double prefHeight) {
        Region region = new Region();
        region.setMinHeight(minHeight);
        region.setPrefHeight(prefHeight);
        return region;
    }

    @Test
    void testComputeMinHeight() {
        FXTestSupport.runAndWait(() -> {
            var pane = new MainRegionPane(createRegion(CONFIG_MIN_HEIGHT, CONFIG_PREF_HEIGHT),
                    createRegion(0.0d, CENTER_PREF_HEIGHT), createRegion(0.0d, CONTROL_HEIGHT));

            assertEquals(CONFIG_MIN_HEIGHT + CONTROL_HEIGHT, pane.minHeight(-1), DELTA);
        });
    }

    @Test
    void testComputeMinHeightKeepsControlRegionVisibleInLowWindow() {
        FXTestSupport.runAndWait(() -> {
            Region headerRegion = createRegion(HEADER_HEIGHT, HEADER_HEIGHT);
            Region controlRegion = createRegion(0.0d, CONTROL_HEIGHT);
            var pane = new MainRegionPane(createRegion(CONFIG_MIN_HEIGHT, CONFIG_PREF_HEIGHT),
                    createRegion(0.0d, CENTER_PREF_HEIGHT), controlRegion);
            VBox.setVgrow(pane, Priority.ALWAYS);
            VBox root = new VBox(headerRegion, pane);

            root.resize(WIDTH, LOW_WINDOW_HEIGHT);
            root.layout();

            assertAll(
                    () -> assertEquals(LOW_WINDOW_HEIGHT - HEADER_HEIGHT, pane.getHeight(), DELTA),
                    () -> assertEquals(pane.getHeight(), controlRegion.getLayoutY() + controlRegion.getHeight(), DELTA)
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "1030.0, 400.0, 480.0",
            "1200.0, 400.0, 650.0",
            "750.0, 400.0, 200.0",
            "749.0, 399.0, 200.0",
            "500.0, 150.0, 200.0",
            "390.0, 40.0, 200.0",
            "300.0, 40.0, 110.0"
    })
    void testLayoutChildren(double height, double expectedConfigHeight, double expectedCenterHeight) {
        FXTestSupport.runAndWait(() -> {
            Region configRegion = createRegion(CONFIG_MIN_HEIGHT, CONFIG_PREF_HEIGHT);
            Region centerRegion = createRegion(0.0d, CENTER_PREF_HEIGHT);
            Region controlRegion = createRegion(0.0d, CONTROL_HEIGHT);
            var pane = new MainRegionPane(configRegion, centerRegion, controlRegion);

            pane.resize(WIDTH, height);
            pane.layout();

            assertAll(
                    () -> assertEquals(expectedConfigHeight, configRegion.getHeight(), DELTA),
                    () -> assertEquals(expectedConfigHeight, centerRegion.getLayoutY(), DELTA),
                    () -> assertEquals(expectedCenterHeight, centerRegion.getHeight(), DELTA),
                    () -> assertEquals(height - CONTROL_HEIGHT, controlRegion.getLayoutY(), DELTA),
                    () -> assertEquals(CONTROL_HEIGHT, controlRegion.getHeight(), DELTA),
                    () -> assertEquals(WIDTH, centerRegion.getWidth(), DELTA)
            );
        });
    }

}
