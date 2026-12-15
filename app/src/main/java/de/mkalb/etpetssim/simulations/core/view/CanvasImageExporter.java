package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.ui.FXDialogStyler;
import de.mkalb.etpetssim.ui.ImageExport;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.jspecify.annotations.Nullable;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Exports the canvas of a main view as a PNG image: checks the snapshot, lets the user choose the file, and writes it
 * on a background thread.
 *
 * <p>Failures are shown in an error alert. The methods must be called on the JavaFX Application Thread.
 *
 * <p>Each main view has its own exporter, so {@link #writingProperty()} blocks only the exports of one view. An export
 * from the view of another simulation, started while an image is still being written, can therefore write the same
 * file at the same time; this rare case is accepted.
 */
final class CanvasImageExporter {

    private static final String FILE_NAME_FORMAT = "etpetssim_%s_step_%d.png";
    private static final String FILE_NAME_FALLBACK_FORMAT = "etpetssim_step_%d.png";
    private static final Pattern SIMULATION_VIEW_PACKAGE_PATTERN =
            Pattern.compile("de\\.mkalb\\.etpetssim\\.simulations\\.(?!core\\.)(\\w+)\\.view");
    private static final String FILE_PATTERN = "*.png";
    private static final String WRITER_THREAD_NAME = "image-export";
    private static final String USER_HOME_PROPERTY = "user.home";
    private static final String PICTURES_DIRECTORY_NAME = "Pictures";
    private static final String LOG_COMPONENT = "CanvasImageExporter";

    /**
     * Directory of the last exported image, shared by all exporters while the application runs; accessed only on the
     * JavaFX Application Thread.
     */
    private static @Nullable File lastDirectory;

    private final ReadOnlyBooleanWrapper writing = new ReadOnlyBooleanWrapper();
    private final BiFunction<FileChooser, @Nullable Window, @Nullable File> saveDialog;

    CanvasImageExporter() {
        this(FileChooser::showSaveDialog);
    }

    /**
     * Creates an exporter that lets the user choose the file with the given save dialog.
     *
     * @param saveDialog shows the configured file chooser for the owner window and returns the chosen file, or
     *                   {@code null} if the user canceled
     */
    CanvasImageExporter(BiFunction<FileChooser, @Nullable Window, @Nullable File> saveDialog) {
        this.saveDialog = saveDialog;
    }

    /**
     * Creates the proposed file name of an exported image.
     *
     * <p>The name contains the simulation package (e.g., {@code etpetssim_wator_step_5.png}) when the view lies in the
     * {@code view} package of a simulation, and otherwise only the step (e.g., {@code etpetssim_step_5.png}).
     *
     * @param viewPackageName the package name of the concrete main view
     * @param stepCount       the step count shown in the image
     * @return the proposed file name
     */
    static String createFileName(String viewPackageName, int stepCount) {
        Matcher matcher = SIMULATION_VIEW_PACKAGE_PATTERN.matcher(viewPackageName);
        return matcher.matches()
                ? String.format(Locale.ROOT, FILE_NAME_FORMAT, matcher.group(1), stepCount)
                : String.format(Locale.ROOT, FILE_NAME_FALLBACK_FORMAT, stepCount);
    }

    /**
     * Resolves the directory in which the file chooser starts.
     *
     * <p>The first existing directory wins: the directory of the last export, the {@code Pictures} directory in the
     * home directory, then the home directory.
     *
     * @param lastExportDirectory the directory of the last export, or {@code null} before the first export
     * @param userHome            the home directory of the user, or {@code null} if it is unknown
     * @return the initial directory, or {@code null} to keep the default of the platform
     */
    static @Nullable File resolveInitialDirectory(@Nullable File lastExportDirectory, @Nullable String userHome) {
        if ((lastExportDirectory != null) && lastExportDirectory.isDirectory()) {
            return lastExportDirectory;
        }
        if (userHome == null) {
            return null;
        }
        File homeDirectory = new File(userHome);
        File picturesDirectory = new File(homeDirectory, PICTURES_DIRECTORY_NAME);
        if (picturesDirectory.isDirectory()) {
            return picturesDirectory;
        }
        return homeDirectory.isDirectory() ? homeDirectory : null;
    }

    private static FileChooser createFileChooser(String viewPackageName, int stepCount) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE_FILTER), FILE_PATTERN));
        fileChooser.setInitialFileName(createFileName(viewPackageName, stepCount));
        File initialDirectory = resolveInitialDirectory(lastDirectory, System.getProperty(USER_HOME_PROPERTY));
        if (initialDirectory != null) {
            fileChooser.setInitialDirectory(initialDirectory);
        }
        return fileChooser;
    }

    private static void showErrorAlert(@Nullable Window owner, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        if (owner != null) {
            alert.initOwner(owner);
        }
        FXDialogStyler.applyAppStyle(alert,
                (owner instanceof Stage ownerStage) ? List.copyOf(ownerStage.getIcons()) : List.of());
        alert.setTitle(AppLocalization.getFormattedText(AppLocalizationKeys.WINDOW_TITLE,
                AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE)));
        alert.setHeaderText(AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE_ERROR_HEADER));
        alert.setContentText(content);
        alert.setGraphic(null);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.show();
    }

    private static void showRenderErrorAlert(@Nullable Window owner) {
        showErrorAlert(owner, AppLocalization.getText(SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE_ERROR_RENDER));
    }

    /**
     * Returns the property that is {@code true} while an exported image is written; a new export is ignored
     * meanwhile.
     *
     * @return the read-only writing property
     */
    ReadOnlyBooleanProperty writingProperty() {
        return writing.getReadOnlyProperty();
    }

    /**
     * Exports a snapshot of the canvas as a PNG image.
     *
     * <p>The snapshot is taken and checked before the file chooser opens, so that a running simulation does not change
     * the image; an image with transparent pixels was not rendered completely and is not saved. The file is encoded
     * and written on a background thread. Canceling the file chooser writes nothing; failures are shown in an error
     * alert.
     *
     * @param snapshotSupplier takes the snapshot of the canvas
     * @param viewPackageName  the package name of the concrete main view, for the proposed file name
     * @param stepCount        the step count shown in the snapshot, for the proposed file name
     * @param owner            the owner window of the file chooser and the alerts, or {@code null} if unknown
     */
    @SuppressWarnings("AssignmentToStaticFieldFromInstanceMethod")
    void exportImage(Supplier<? extends Image> snapshotSupplier,
                     String viewPackageName,
                     int stepCount,
                     @Nullable Window owner) {
        if (writing.get()) {
            AppLogger.warnf("%s: Ignoring image export request: the previous image is still being written",
                    LOG_COMPONENT);
            return;
        }

        BufferedImage image;
        try {
            image = ImageExport.toBufferedImage(snapshotSupplier.get());
        } catch (RuntimeException e) {
            AppLogger.errorf(e, "%s: Failed to take canvas snapshot: step=%d", LOG_COMPONENT, stepCount);
            showRenderErrorAlert(owner);
            return;
        }
        if (ImageExport.hasTransparentPixels(image)) {
            AppLogger.warnf("%s: Failed to export image: canvas snapshot is not rendered completely, step=%d, "
                    + "width=%d, height=%d", LOG_COMPONENT, stepCount, image.getWidth(), image.getHeight());
            showRenderErrorAlert(owner);
            return;
        }

        File file = saveDialog.apply(createFileChooser(viewPackageName, stepCount), owner);
        if (file == null) {
            AppLogger.infof("%s: Image export canceled by the user: step=%d", LOG_COMPONENT, stepCount);
            return;
        }
        lastDirectory = file.getParentFile();
        writing.set(true);
        Path path = file.toPath();
        Thread.ofPlatform()
                .name(WRITER_THREAD_NAME)
                .daemon(false)
                .start(() -> writeImage(image, path, stepCount, owner));
    }

    private void writeImage(BufferedImage image, Path file, int stepCount, @Nullable Window owner) {
        try {
            ImageExport.writePng(image, file);
            AppLogger.infof("%s: Image exported: step=%d, width=%d, height=%d, file=%s", LOG_COMPONENT, stepCount,
                    image.getWidth(), image.getHeight(), file);
        } catch (IOException | RuntimeException e) {
            AppLogger.errorf(e, "%s: Failed to write image: step=%d, file=%s", LOG_COMPONENT, stepCount, file);
            Platform.runLater(() -> showErrorAlert(owner, AppLocalization.getFormattedText(
                    SimulationLocalizationKeys.CONTROL_EXPORT_IMAGE_ERROR_WRITE, file)));
        } finally {
            Platform.runLater(() -> writing.set(false));
        }
    }

}
