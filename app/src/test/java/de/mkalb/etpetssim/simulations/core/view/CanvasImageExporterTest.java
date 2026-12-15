package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.simulations.conway.view.ConwayMainView;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class CanvasImageExporterTest {

    private static final int IMAGE_WIDTH = 4;
    private static final int IMAGE_HEIGHT = 3;
    private static final int STEP_COUNT = 7;

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static WritableImage createOpaqueImage() {
        WritableImage image = new WritableImage(IMAGE_WIDTH, IMAGE_HEIGHT);
        PixelWriter pixelWriter = image.getPixelWriter();
        for (int y = 0; y < IMAGE_HEIGHT; y++) {
            for (int x = 0; x < IMAGE_WIDTH; x++) {
                pixelWriter.setColor(x, y, Color.RED);
            }
        }
        return image;
    }

    private static CountDownLatch registerWritingFinishedLatch(CanvasImageExporter exporter) {
        CountDownLatch writingFinished = new CountDownLatch(1);
        exporter.writingProperty().addListener((_, _, writing) -> {
            if (!writing) {
                writingFinished.countDown();
            }
        });
        return writingFinished;
    }

    private static void exportImage(CanvasImageExporter exporter) {
        exporter.exportImage(CanvasImageExporterTest::createOpaqueImage, ConwayMainView.class.getPackageName(),
                STEP_COUNT, null);
    }

    @ParameterizedTest
    @CsvSource({
            "de.mkalb.etpetssim.simulations.wator.view, 5, etpetssim_wator_step_5.png",
            "de.mkalb.etpetssim.simulations.lab.view, 0, etpetssim_lab_step_0.png",
            "de.mkalb.etpetssim.simulations.sugar.view, 12345, etpetssim_sugar_step_12345.png",
            "de.mkalb.etpetssim.simulations.core.view, 5, etpetssim_step_5.png",
            "de.mkalb.etpetssim.simulations.wator.viewmodel, 5, etpetssim_step_5.png",
            "de.mkalb.etpetssim.ui, 5, etpetssim_step_5.png"
    })
    void testCreateFileName(String viewPackageName, int stepCount, String expectedFileName) {
        assertEquals(expectedFileName, CanvasImageExporter.createFileName(viewPackageName, stepCount));
    }

    @Test
    void testCreateFileNameForMainViewOfSimulation() {
        assertEquals("etpetssim_conway_step_7.png",
                CanvasImageExporter.createFileName(ConwayMainView.class.getPackageName(), 7));
    }

    @Test
    void testResolveInitialDirectory(@TempDir Path tempDir) throws IOException {
        File lastDirectory = Files.createDirectory(tempDir.resolve("last")).toFile();
        File homeDirectory = Files.createDirectory(tempDir.resolve("home")).toFile();
        File picturesDirectory = Files.createDirectory(tempDir.resolve("home").resolve("Pictures")).toFile();

        assertAll(
                () -> assertEquals(lastDirectory,
                        CanvasImageExporter.resolveInitialDirectory(lastDirectory, homeDirectory.getPath())),
                () -> assertEquals(picturesDirectory,
                        CanvasImageExporter.resolveInitialDirectory(null, homeDirectory.getPath())),
                () -> assertEquals(picturesDirectory, CanvasImageExporter.resolveInitialDirectory(
                        tempDir.resolve("deleted").toFile(), homeDirectory.getPath()))
        );
    }

    @Test
    void testResolveInitialDirectoryReturnsHomeWithoutPictures(@TempDir Path tempDir) {
        assertEquals(tempDir.toFile(), CanvasImageExporter.resolveInitialDirectory(null, tempDir.toString()));
    }

    @Test
    void testResolveInitialDirectoryReturnsNullWithoutExistingDirectory(@TempDir Path tempDir) {
        assertAll(
                () -> assertNull(CanvasImageExporter.resolveInitialDirectory(null, null)),
                () -> assertNull(CanvasImageExporter.resolveInitialDirectory(null,
                        tempDir.resolve("missing").toString()))
        );
    }

    @Test
    void testExportImage(@TempDir Path tempDir) throws InterruptedException, IOException {
        File file = tempDir.resolve("image.png").toFile();
        List<String> initialFileNames = new ArrayList<>();
        CanvasImageExporter exporter = new CanvasImageExporter((fileChooser, _) -> {
            initialFileNames.add(fileChooser.getInitialFileName());
            return file;
        });
        CountDownLatch writingFinished = registerWritingFinishedLatch(exporter);

        boolean writingAfterStart = FXTestSupport.supplyAndWaitNonNull(() -> {
            exportImage(exporter);
            return exporter.writingProperty().get();
        });

        assertTrue(writingFinished.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        BufferedImage writtenImage = ImageIO.read(file);
        assertAll(
                () -> assertTrue(writingAfterStart),
                () -> assertEquals(List.of("etpetssim_conway_step_7.png"), initialFileNames),
                () -> assertEquals(IMAGE_WIDTH, writtenImage.getWidth()),
                () -> assertEquals(IMAGE_HEIGHT, writtenImage.getHeight()),
                () -> assertEquals(0xFFFF_0000, writtenImage.getRGB(0, 0))
        );
    }

    @Test
    void testExportImageWritesNothingWhenCanceled() {
        AtomicInteger dialogCalls = new AtomicInteger();
        CanvasImageExporter exporter = new CanvasImageExporter((_, _) -> {
            dialogCalls.incrementAndGet();
            return null;
        });

        boolean writingAfterCancel = FXTestSupport.supplyAndWaitNonNull(() -> {
            exportImage(exporter);
            return exporter.writingProperty().get();
        });

        assertAll(
                () -> assertEquals(1, dialogCalls.get()),
                () -> assertFalse(writingAfterCancel)
        );
    }

    @Test
    void testExportImageIgnoresRequestWhileWriting(@TempDir Path tempDir) throws InterruptedException {
        File file = tempDir.resolve("image.png").toFile();
        AtomicInteger dialogCalls = new AtomicInteger();
        CanvasImageExporter exporter = new CanvasImageExporter((_, _) -> {
            dialogCalls.incrementAndGet();
            return file;
        });
        CountDownLatch writingFinished = registerWritingFinishedLatch(exporter);

        FXTestSupport.runAndWait(() -> {
            exportImage(exporter);
            exportImage(exporter);
        });

        assertTrue(writingFinished.await(FXTestSupport.DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertAll(
                () -> assertEquals(1, dialogCalls.get()),
                () -> assertTrue(file.isFile())
        );
    }

}
