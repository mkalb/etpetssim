package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ImageExportTest {

    private static final int OPAQUE_RED = 0xFFFF_0000;
    private static final int OPAQUE_BLUE = 0xFF00_00FF;
    private static final int OPAQUE_WHITE = 0xFFFF_FFFF;
    private static final int TRANSLUCENT_RED = 0x80FF_0000;
    private static final int TRANSPARENT = 0x0000_0000;

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
    }

    private static BufferedImage createImage(int type, int argb) {
        BufferedImage image = new BufferedImage(3, 2, type);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                image.setRGB(x, y, argb);
            }
        }
        return image;
    }

    @Test
    void testCreateSnapshot() {
        WritableImage snapshot = FXTestSupport.supplyAndWaitNonNull(() -> {
            Rectangle rectangle = new Rectangle(10.0d, 5.0d, 20.0d, 10.0d);
            rectangle.setFill(Color.RED);
            Pane pane = new Pane(rectangle);
            pane.resize(40.0d, 30.0d);
            return ImageExport.createSnapshot(pane);
        });

        BufferedImage image = ImageExport.toBufferedImage(snapshot);
        assertAll(
                () -> assertEquals(40, image.getWidth()),
                () -> assertEquals(30, image.getHeight()),
                () -> assertEquals(OPAQUE_WHITE, image.getRGB(0, 0)),
                () -> assertEquals(OPAQUE_RED, image.getRGB(20, 10)),
                () -> assertFalse(ImageExport.hasTransparentPixels(image))
        );
    }

    @Test
    void testToBufferedImage() {
        WritableImage image = new WritableImage(3, 2);
        image.getPixelWriter().setArgb(0, 0, OPAQUE_RED);
        image.getPixelWriter().setArgb(2, 1, OPAQUE_BLUE);

        BufferedImage bufferedImage = ImageExport.toBufferedImage(image);

        assertAll(
                () -> assertEquals(BufferedImage.TYPE_INT_ARGB, bufferedImage.getType()),
                () -> assertEquals(3, bufferedImage.getWidth()),
                () -> assertEquals(2, bufferedImage.getHeight()),
                () -> assertEquals(OPAQUE_RED, bufferedImage.getRGB(0, 0)),
                () -> assertEquals(OPAQUE_BLUE, bufferedImage.getRGB(2, 1)),
                () -> assertEquals(TRANSPARENT, bufferedImage.getRGB(1, 0))
        );
    }

    @Test
    void testToBufferedImageCopiesPixels() {
        WritableImage image = new WritableImage(3, 2);
        BufferedImage bufferedImage = ImageExport.toBufferedImage(image);

        image.getPixelWriter().setArgb(0, 0, OPAQUE_RED);

        assertEquals(TRANSPARENT, bufferedImage.getRGB(0, 0));
    }

    @Test
    void testToBufferedImageRejectsImageWithoutPixels() {
        Image image = new Image(new ByteArrayInputStream(new byte[0]));

        assertThrows(IllegalArgumentException.class, () -> ImageExport.toBufferedImage(image));
    }

    @Test
    void testHasTransparentPixels() {
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, OPAQUE_RED);

        assertFalse(ImageExport.hasTransparentPixels(image));
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "2, 0",
            "2, 1"
    })
    void testHasTransparentPixelsReturnsTrueForOneTranslucentPixel(int x, int y) {
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, OPAQUE_RED);
        image.setRGB(x, y, TRANSLUCENT_RED);

        assertTrue(ImageExport.hasTransparentPixels(image));
    }

    @Test
    void testHasTransparentPixelsReturnsTrueForFullyTransparentImage() {
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, TRANSPARENT);

        assertTrue(ImageExport.hasTransparentPixels(image));
    }

    @Test
    void testHasTransparentPixelsReturnsTrueForOtherImageTypeWithAlpha() {
        BufferedImage image = createImage(BufferedImage.TYPE_4BYTE_ABGR, OPAQUE_RED);
        image.setRGB(2, 1, TRANSLUCENT_RED);

        assertTrue(ImageExport.hasTransparentPixels(image));
    }

    @Test
    void testHasTransparentPixelsChecksOnlyPixelsOfSubimage() {
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, OPAQUE_RED);
        image.setRGB(2, 1, TRANSLUCENT_RED);

        assertAll(
                () -> assertFalse(ImageExport.hasTransparentPixels(image.getSubimage(0, 0, 2, 2))),
                () -> assertTrue(ImageExport.hasTransparentPixels(image.getSubimage(1, 1, 2, 1)))
        );
    }

    @Test
    void testHasTransparentPixelsReturnsFalseWithoutAlphaChannel() {
        BufferedImage image = createImage(BufferedImage.TYPE_INT_RGB, OPAQUE_RED);

        assertFalse(ImageExport.hasTransparentPixels(image));
    }

    @Test
    void testWritePng(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("image.png");
        Files.writeString(file, "previous content");
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, OPAQUE_RED);
        image.setRGB(2, 1, OPAQUE_BLUE);

        ImageExport.writePng(image, file);

        BufferedImage readImage = ImageIO.read(file.toFile());
        assertNotNull(readImage);
        assertAll(
                () -> assertEquals(3, readImage.getWidth()),
                () -> assertEquals(2, readImage.getHeight()),
                () -> assertEquals(OPAQUE_RED, readImage.getRGB(0, 0)),
                () -> assertEquals(OPAQUE_BLUE, readImage.getRGB(2, 1))
        );
    }

    @Test
    void testWritePngThrowsForMissingDirectory(@TempDir Path tempDir) {
        Path file = tempDir.resolve("missing").resolve("image.png");
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, OPAQUE_RED);

        assertThrows(IOException.class, () -> ImageExport.writePng(image, file));
    }

    @Test
    void testWritePngKeepsTargetThatCannotBeOpened(@TempDir Path tempDir) throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("image.png"));
        Files.writeString(directory.resolve("content.txt"), "content");
        BufferedImage image = createImage(BufferedImage.TYPE_INT_ARGB, OPAQUE_RED);

        assertThrows(IOException.class, () -> ImageExport.writePng(image, directory));
        assertTrue(Files.exists(directory.resolve("content.txt")));
    }

}
