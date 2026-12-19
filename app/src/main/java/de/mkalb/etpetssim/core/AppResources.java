package de.mkalb.etpetssim.core;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Access to the resources of the application module: resource bundles, CSS files, streams, text, and URLs.
 *
 * <p>Missing or unreadable resources are logged and returned as an empty {@link Optional}.
 */
public final class AppResources {

    /**
     * The base name of the resource bundle used for internationalization.
     */
    public static final String BUNDLE_BASE_NAME = "i18n.messages";
    /**
     * The folder path for CSS resources.
     */
    public static final String FOLDER_CSS = "css/";
    /**
     * The folder path for image resources.
     */
    public static final String FOLDER_IMAGES = "images/";

    private AppResources() {
    }

    /**
     * Loads the default localization bundle for a locale.
     *
     * @param locale bundle locale
     * @return an {@link Optional} containing the bundle, or empty if unavailable
     */
    public static Optional<ResourceBundle> getBundle(Locale locale) {
        return getBundle(BUNDLE_BASE_NAME, locale);
    }

    /**
     * Loads a resource bundle for a base name and locale.
     *
     * @param baseName bundle base name
     * @param locale   bundle locale
     * @return an {@link Optional} containing the bundle, or empty if unavailable
     */
    public static Optional<ResourceBundle> getBundle(String baseName, Locale locale) {
        try {
            return Optional.of(ResourceBundle.getBundle(baseName, locale));
        } catch (MissingResourceException e) {
            AppLogger.error(e, "AppResources: Resource bundle not found: " + baseName + ", locale: " + locale);
            return Optional.empty();
        }
    }

    /**
     * Resolves a CSS resource to its external URL string.
     *
     * @param relativePath path below {@code /css/} without a leading slash
     * @return an {@link Optional} containing the external URL string, or empty if missing
     * @see #FOLDER_CSS
     */
    public static Optional<String> getCssUrl(String relativePath) {
        return getResourceAsUrl(FOLDER_CSS + relativePath).map(URL::toExternalForm);
    }

    /**
     * Opens a resource of the application module as stream.
     *
     * <p>The caller owns the returned stream and must close it.
     *
     * @param relativePath resource path without leading slash
     * @return an {@link Optional} containing the stream, or empty if missing
     */
    public static Optional<InputStream> getResourceAsStream(String relativePath) {
        InputStream stream = AppResources.class.getResourceAsStream("/" + relativePath);
        if (stream == null) {
            AppLogger.error("AppResources: Resource not found: /" + relativePath);
            return Optional.empty();
        }
        return Optional.of(stream);
    }

    /**
     * Loads a resource of the application module as text.
     *
     * @param relativePath resource path without leading slash
     * @param charset      charset used to decode bytes
     * @return an {@link Optional} containing resource text, or empty on lookup/read errors
     */
    public static Optional<String> getResourceAsString(String relativePath, Charset charset) {
        return getResourceAsStream(relativePath).flatMap(stream -> {
            try (stream) {
                return Optional.of(new String(stream.readAllBytes(), charset));
            } catch (IOException e) {
                AppLogger.error(e, "AppResources: Failed to read resource as string: /" + relativePath);
                return Optional.empty();
            }
        });
    }

    /**
     * Resolves a resource of the application module to a URL.
     *
     * @param relativePath resource path without leading slash
     * @return an {@link Optional} containing the URL, or empty if missing
     */
    public static Optional<URL> getResourceAsUrl(String relativePath) {
        URL url = AppResources.class.getResource("/" + relativePath);
        if (url == null) {
            AppLogger.error("AppResources: Resource not found: /" + relativePath);
            return Optional.empty();
        }
        return Optional.of(url);
    }

}
