package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.simulations.core.SimulationType;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationTerminationCheckMode;
import de.mkalb.etpetssim.simulations.etpets.viewmodel.EtpetsConfigViewModel;
import de.mkalb.etpetssim.simulations.lab.shared.LabColorMode;
import de.mkalb.etpetssim.simulations.lab.viewmodel.LabConfigViewModel;
import de.mkalb.etpetssim.simulations.rebounding.viewmodel.ReboundingConfigViewModel;
import de.mkalb.etpetssim.simulations.snake.viewmodel.SnakeConfigViewModel;
import de.mkalb.etpetssim.ui.ImageExport;
import javafx.application.Platform;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Manual utility that creates reproducible grid screenshots of all simulations. Each screenshot has a fixed
 * configuration, seed, and step count, so that repeated runs on the same machine create identical files. The list
 * {@code SCREENSHOTS} is the only record of these values; change or extend it to change or add a screenshot.
 *
 * <p>The images show the top left part of the grid and are written to {@code .exchange/screenshots} in the working
 * directory. The run stops at the first screenshot that cannot be created.
 *
 * <p>It needs no display. Run it from the repository root with
 * {@code app:testUtility "-PutilityClass=de.mkalb.etpetssim.simulations.core.view.ScreenshotRunner"}.
 */
public final class ScreenshotRunner {

    private static final int IMAGE_WIDTH = 800;
    private static final int IMAGE_HEIGHT = 400;
    private static final Path OUTPUT_DIRECTORY = Path.of(".exchange", "screenshots");
    private static final Consumer<AbstractConfigViewModel<?>> DEFAULT_SETTINGS = _ -> {
    };
    private static final List<Screenshot> SCREENSHOTS = List.of(
            new Screenshot("screenshot_etpets_01.png", SimulationType.ET_PETS, 1L, 500,
                    new GridSettings(CellShape.HEXAGON, 54, 23, 10, CellDisplayMode.CIRCLE_BORDERED),
                    settings(EtpetsConfigViewModel.class, config -> config.petCountProperty().setValue(15))),
            new Screenshot("screenshot_wator_01.png", SimulationType.WATOR, 1L, 300,
                    new GridSettings(CellShape.SQUARE, 200, 100, 4, CellDisplayMode.SHAPE),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_sugar_01.png", SimulationType.SUGARSCAPE, 1L, 50,
                    new GridSettings(CellShape.SQUARE, 80, 40, 10, CellDisplayMode.CIRCLE_BORDERED),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_langton_01.png", SimulationType.LANGTONS_ANT, 1L, 10_812,
                    new GridSettings(CellShape.SQUARE, 200, 100, 6, CellDisplayMode.SHAPE),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_snake_01.png", SimulationType.SNAKE, 1L, 1_000,
                    new GridSettings(CellShape.HEXAGON, 68, 29, 8, CellDisplayMode.SHAPE_BORDERED),
                    settings(SnakeConfigViewModel.class, config -> {
                        config.gridEdgeBehaviorProperty().setValue(GridEdgeBehavior.WRAP_XY);
                        config.verticalWallsProperty().setValue(4);
                        config.foodCellsProperty().setValue(30);
                        config.snakesProperty().setValue(10);
                    })),
            new Screenshot("screenshot_rebounding_01.png", SimulationType.REBOUND_ARENA, 1L, 50,
                    new GridSettings(CellShape.HEXAGON, 54, 24, 10, CellDisplayMode.CIRCLE),
                    settings(ReboundingConfigViewModel.class, config -> {
                        config.verticalWallsProperty().setValue(3);
                        config.rebounderPercentProperty().setValue(0.03d);
                    })),
            new Screenshot("screenshot_conway_01.png", SimulationType.CONWAYS_LIFE, 1L, 200,
                    new GridSettings(CellShape.SQUARE, 160, 80, 5, CellDisplayMode.SHAPE_BORDERED),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_forest_01.png", SimulationType.FOREST_FIRE, 3L, 247,
                    new GridSettings(CellShape.HEXAGON, 90, 40, 6, CellDisplayMode.CIRCLE_BORDERED),
                    DEFAULT_SETTINGS),
            new Screenshot("screenshot_lab_01.png", SimulationType.SIMULATION_LAB, 1L, 0,
                    new GridSettings(CellShape.HEXAGON, 24, 16, 40, CellDisplayMode.SHAPE_BORDERED),
                    settings(LabConfigViewModel.class, config -> config.highlightedPercentProperty().setValue(0.0d))),
            new Screenshot("screenshot_lab_02.png", SimulationType.SIMULATION_LAB, 1L, 0,
                    new GridSettings(CellShape.TRIANGLE, 16, 8, 101, CellDisplayMode.SHAPE_BORDERED),
                    settings(LabConfigViewModel.class, config -> {
                        config.colorModeProperty().setValue(LabColorMode.GRAYSCALE);
                        config.highlightedPercentProperty().setValue(0.0d);
                    })));

    private ScreenshotRunner() {
    }

    /**
     * Creates all screenshots and prints the file, seed, and step count of each image.
     * Ends the process with a non-zero exit code if a screenshot cannot be created.
     */
    @SuppressWarnings("CallToSystemExit")
    static void main() {
        Locale.setDefault(Locale.ROOT);
        String currentTask = "initialization";
        try {
            HeadlessSimulationTestSupport.initializeApplication();
            Files.createDirectories(OUTPUT_DIRECTORY);
            for (Screenshot screenshot : SCREENSHOTS) {
                currentTask = screenshot.fileName();
                createScreenshot(screenshot);
            }
        } catch (IOException | RuntimeException | Error e) {
            AppLogger.error(e, "ScreenshotRunner: Failed to create screenshots: " + currentTask);
            System.exit(1);
        }
        Platform.exit();
    }

    private static <VM extends AbstractConfigViewModel<?>> Consumer<AbstractConfigViewModel<?>> settings(
            Class<VM> configViewModelClass, Consumer<VM> settings) {
        return configViewModel -> settings.accept(configViewModelClass.cast(configViewModel));
    }

    private static void createScreenshot(Screenshot screenshot) throws IOException {
        Path file = OUTPUT_DIRECTORY.resolve(screenshot.fileName());
        ImageExport.writePng(createImage(screenshot), file);
        System.out.printf(Locale.ROOT, "%-50s seed=%d, steps=%d%n", file, screenshot.seed(), screenshot.stepCount());
    }

    private static BufferedImage createImage(Screenshot screenshot) {
        try (var simulation = new HeadlessSimulationTestSupport(screenshot.simulationType())) {
            simulation.configure(screenshot.seed(), configViewModel -> applySettings(configViewModel, screenshot));
            simulation.startPaused(SimulationTerminationCheckMode.UNCHECKED);
            executeSteps(simulation, screenshot.stepCount());
            return cropSnapshot(simulation.createSnapshot(screenshot.stepCount()));
        }
    }

    private static void applySettings(AbstractConfigViewModel<?> configViewModel, Screenshot screenshot) {
        GridSettings gridSettings = screenshot.gridSettings();
        configViewModel.cellShapeProperty().setValue(gridSettings.cellShape());
        configViewModel.gridWidthProperty().setValue(gridSettings.gridWidth());
        configViewModel.gridHeightProperty().setValue(gridSettings.gridHeight());
        configViewModel.cellEdgeLengthProperty().setValue(gridSettings.cellEdgeLength());
        configViewModel.cellDisplayModeProperty().setValue(gridSettings.cellDisplayMode());
        screenshot.furtherSettings().accept(configViewModel);
    }

    private static void executeSteps(HeadlessSimulationTestSupport simulation, int stepCount) {
        int remainingStepCount = stepCount;
        while (remainingStepCount > 0) {
            int batchStepCount = Math.min(remainingStepCount, simulation.maxBatchStepCount());
            simulation.executeBatch(batchStepCount);
            remainingStepCount -= batchStepCount;
        }
    }

    private static BufferedImage cropSnapshot(BufferedImage snapshot) {
        if ((snapshot.getWidth() < IMAGE_WIDTH) || (snapshot.getHeight() < IMAGE_HEIGHT)) {
            throw new IllegalStateException("snapshot must be at least " + IMAGE_WIDTH + " x " + IMAGE_HEIGHT
                    + " px, but was: " + snapshot.getWidth() + " x " + snapshot.getHeight() + " px");
        }
        return snapshot.getSubimage(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    private record GridSettings(CellShape cellShape, int gridWidth, int gridHeight, int cellEdgeLength,
                                CellDisplayMode cellDisplayMode) {
    }

    private record Screenshot(String fileName, SimulationType simulationType, long seed, int stepCount,
                              GridSettings gridSettings,
                              Consumer<AbstractConfigViewModel<?>> furtherSettings) {
    }

}
