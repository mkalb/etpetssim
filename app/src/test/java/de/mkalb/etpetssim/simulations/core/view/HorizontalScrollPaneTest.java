package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class HorizontalScrollPaneTest {

    private static final double CONTENT_MIN_WIDTH = 300.0d;
    private static final double CONTENT_PREF_WIDTH = 500.0d;
    private static final double CONTENT_HEIGHT = 100.0d;

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
    }

    private static Region createContent() {
        Region content = new Region();
        content.setMinSize(CONTENT_MIN_WIDTH, CONTENT_HEIGHT);
        content.setPrefSize(CONTENT_PREF_WIDTH, CONTENT_HEIGHT);
        return content;
    }

    @ParameterizedTest
    @CsvSource({
            "false, 600.0, false",
            "false, 400.0, true",
            "true, 400.0, false",
            "true, 200.0, true"
    })
    void testComputePrefHeight(boolean fitToWidth, double width, boolean expectedBar) {
        FXTestSupport.runAndWait(() -> {
            var scrollPane = new HorizontalScrollPane(createContent());
            scrollPane.setFitToWidth(fitToWidth);
            new Scene(scrollPane);
            scrollPane.applyCss();

            double heightWithoutBar = scrollPane.prefHeight(-1);
            double height = scrollPane.prefHeight(width);
            scrollPane.resize(width, height);
            scrollPane.layout();

            assertAll(
                    () -> assertEquals(expectedBar, height > heightWithoutBar),
                    () -> assertTrue(scrollPane.getViewportBounds().getHeight() >= CONTENT_HEIGHT)
            );
        });
    }

    @Test
    void testComputePrefHeightUsesSnappedInsets() {
        FXTestSupport.runAndWait(() -> {
            var scrollPane = new HorizontalScrollPane(createContent());
            scrollPane.setPadding(new Insets(1.5d));
            new Scene(scrollPane);
            scrollPane.applyCss();
            double width = CONTENT_PREF_WIDTH + 3.0d;

            scrollPane.resize(width, scrollPane.prefHeight(width));
            scrollPane.layout();

            assertTrue(scrollPane.getViewportBounds().getHeight() >= CONTENT_HEIGHT);
        });
    }

}
