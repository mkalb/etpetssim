package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppResources;
import javafx.scene.image.Image;

import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Loads the image resources of the application module as JavaFX images.
 *
 * <p>Missing or undecodable images are logged and returned as an empty {@link Optional} or skipped.
 */
public final class ImageResources {

    private ImageResources() {
    }

    /**
     * Loads an image from {@code /images/}.
     *
     * @param relativePath path below {@code /images/} without a leading slash
     * @return an {@link Optional} containing the decoded image, or empty on lookup/decode errors
     * @see AppResources#FOLDER_IMAGES
     */
    public static Optional<Image> getImage(String relativePath) {
        Optional<URL> url = AppResources.getResourceAsUrl(AppResources.FOLDER_IMAGES + relativePath);
        if (url.isEmpty()) {
            return Optional.empty();
        }
        // backgroundLoading=false => load/decoding completes in constructor
        Image image = new Image(url.get().toExternalForm(), 0, 0,
                true, true,
                false);
        if (image.isError()) {
            AppLogger.error(image.getException(),
                    "ImageResources: Failed to decode image: /" + AppResources.FOLDER_IMAGES + relativePath);
            return Optional.empty();
        }
        return Optional.of(image);
    }

    /**
     * Loads multiple images from {@code /images/}.
     *
     * @param relativePaths image paths without leading slashes
     * @return unmodifiable list of successfully loaded images; missing or undecodable resources are skipped
     * @see AppResources#FOLDER_IMAGES
     */
    public static List<Image> getImages(String... relativePaths) {
        return Arrays.stream(relativePaths)
                .map(ImageResources::getImage)
                .flatMap(Optional::stream)
                .toList();
    }

}
