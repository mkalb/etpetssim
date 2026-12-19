package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.scene.image.Image;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class ImageResourcesTest {

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        FXTestSupport.ensureStarted();
    }

    @Test
    void testGetImage() {
        Optional<Image> image = ImageResources.getImage("etpetssim16.png");

        assertEquals(16.0, image.orElseThrow().getWidth(), 0.0);
    }

    @Test
    void testGetImageReturnsEmptyForMissingImage() {
        assertTrue(ImageResources.getImage("unknown.png").isEmpty());
    }

    @Test
    void testGetImageReturnsEmptyForIllegalImage() {
        assertTrue(ImageResources.getImage("test_illegal_image.png").isEmpty());
    }

    @Test
    void testGetImages() {
        List<Image> images = ImageResources.getImages("etpetssim16.png", "etpetssim16.png", "unknown.png",
                "etpetssim32.png");

        assertAll(
                () -> assertEquals(3, images.size()),
                () -> assertThrows(UnsupportedOperationException.class, images::clear)
        );
    }

}
