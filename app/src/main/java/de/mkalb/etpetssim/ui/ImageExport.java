package de.mkalb.etpetssim.ui;

import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Takes snapshots of nodes and writes them as PNG images.
 *
 * <p>Uses only JavaFX and the image packages of {@code java.desktop} ({@code javax.imageio} and
 * {@code java.awt.image}), without {@code javafx.swing}. The steps are separate, so that a caller can take the snapshot
 * on the JavaFX Application Thread and write the file on a background thread.
 */
public final class ImageExport {

    private static final String PNG_FORMAT_NAME = "png";
    private static final int ALPHA_SHIFT = 24;
    private static final int OPAQUE_ALPHA = 0xFF;

    private ImageExport() {
    }

    /**
     * Takes a snapshot of a node in its logical size, independent of the display scaling.
     *
     * <p>One unit of the node is one pixel of the image: the snapshot uses no scale transform. The default opaque
     * fill of {@link SnapshotParameters} is kept, so that a correctly rendered image has no transparent pixels; JavaFX
     * returns a fully transparent image without an exception when it cannot render the node (e.g., when the node
     * exceeds the texture size), which {@link #hasTransparentPixels(BufferedImage)} detects.
     *
     * <p><strong>Threading:</strong> Must be called on the JavaFX Application Thread.
     *
     * @param node the node to take the snapshot of, including its children
     * @return the snapshot in the size of the bounds of the node
     */
    public static WritableImage createSnapshot(Node node) {
        return node.snapshot(new SnapshotParameters(), null);
    }

    /**
     * Converts a JavaFX image to a {@link BufferedImage} of type {@link BufferedImage#TYPE_INT_ARGB}.
     *
     * <p>The pixels are copied, so that the result is independent of the JavaFX image and can be used on any thread.
     *
     * @param image the image to convert
     * @return a new image with the size and the non-premultiplied ARGB pixels of the given image
     * @throws IllegalArgumentException if the image has no pixel reader (e.g., while it is still loading) or is empty
     */
    @SuppressWarnings("NumericCastThatLosesPrecision")
    public static BufferedImage toBufferedImage(Image image) {
        PixelReader pixelReader = image.getPixelReader();
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        if ((pixelReader == null) || (width <= 0) || (height <= 0)) {
            throw new IllegalArgumentException("Unable to convert image: pixelReader=" + pixelReader
                    + ", width=" + width + ", height=" + height);
        }
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = ((DataBufferInt) bufferedImage.getRaster().getDataBuffer()).getData();
        pixelReader.getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
        return bufferedImage;
    }

    /**
     * Checks whether an image contains at least one pixel that is not fully opaque.
     *
     * <p>A snapshot taken with {@link #createSnapshot(Node)} is fully opaque; transparent pixels mean that JavaFX could
     * not render the node, and the image should not be saved.
     *
     * @param image the image to check
     * @return {@code true} if any pixel has an alpha value below the maximum
     */
    public static boolean hasTransparentPixels(BufferedImage image) {
        if (!image.getColorModel().hasAlpha()) {
            return false;
        }
        if ((image.getType() == BufferedImage.TYPE_INT_ARGB) && (image.getRaster().getParent() == null)
                && (image.getRaster().getDataBuffer() instanceof DataBufferInt dataBuffer)
                && (dataBuffer.getSize() == (image.getWidth() * image.getHeight()))) {
            // Fast path for the images of toBufferedImage(..): one int per pixel without conversion
            return containsTransparentArgb(dataBuffer.getData());
        }
        int width = image.getWidth();
        int[] row = new int[width];
        for (int y = 0; y < image.getHeight(); y++) {
            image.getRGB(0, y, width, 1, row, 0, width);
            if (containsTransparentArgb(row)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Writes an image as a PNG file; an existing file is overwritten.
     *
     * <p>If the file cannot be opened, it stays unchanged. If writing fails after the file was opened, the partly
     * written file is deleted. Encoding and writing may take a while for large images; call it on a background thread
     * from the user interface.
     *
     * @param image the image to write
     * @param file  the target file
     * @throws IOException if the file cannot be written or no PNG writer is available
     */
    public static void writePng(BufferedImage image, Path file) throws IOException {
        OutputStream fileStream = Files.newOutputStream(file);
        try (OutputStream outputStream = new BufferedOutputStream(fileStream)) {
            if (!ImageIO.write(image, PNG_FORMAT_NAME, outputStream)) {
                throw new IOException("Unable to write image: no PNG writer found, file=" + file);
            }
        } catch (IOException | RuntimeException e) {
            deleteAfterFailedWrite(file, e);
            throw e;
        }
    }

    private static boolean containsTransparentArgb(int[] argbPixels) {
        for (int argb : argbPixels) {
            if ((argb >>> ALPHA_SHIFT) != OPAQUE_ALPHA) {
                return true;
            }
        }
        return false;
    }

    private static void deleteAfterFailedWrite(Path file, Exception writeException) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException deleteException) {
            writeException.addSuppressed(deleteException);
        }
    }

}
