package de.mkalb.etpetssim.core;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Files of the application in the per-user directories for application data, logs, and cache files.
 *
 * <p>Directory locations are selected per operating system and created on demand. The log directory can also be
 * supplied by the caller.
 */
public final class AppStorage {

    /**
     * The name of the application, used to create directories for app data, logs, and cache.
     */
    public static final String APP_NAME = "ExtraterrestrialPetsSimulation";

    private AppStorage() {
    }

    /**
     * Resolves a file path inside the application data directory.
     *
     * @param fileName file name relative to the data directory
     * @param os       operating system
     * @return resolved file path
     * @throws IllegalArgumentException if {@code fileName} is empty or blank
     * @throws IOException              if the data directory cannot be created/validated or {@code fileName} escapes
     *                                  or resolves to that directory
     */
    public static Path getAppDataFile(String fileName, OperatingSystem os) throws IOException {
        return resolveFileInDirectory(getOrCreateAppDataDir(os), fileName);
    }

    /**
     * Creates a new file in the application data directory.
     *
     * @param fileName file name relative to the data directory
     * @param os       operating system
     * @return path to the created file
     * @throws IllegalArgumentException if {@code fileName} is empty or blank
     * @throws IOException              if directory validation fails, file creation fails, or the file already exists
     */
    public static Path createAppDataFile(String fileName, OperatingSystem os) throws IOException {
        return Files.createFile(getAppDataFile(fileName, os));
    }

    /**
     * Deletes a file from the application data directory.
     *
     * @param fileName file name relative to the data directory
     * @param os       operating system
     * @return {@code true} if a regular file existed and was deleted; otherwise {@code false}
     * @throws IllegalArgumentException if {@code fileName} is empty or blank
     * @throws IOException              if directory validation fails or deletion fails
     */
    public static boolean deleteAppDataFile(String fileName, OperatingSystem os) throws IOException {
        Path path = getAppDataFile(fileName, os);
        return Files.isRegularFile(path) && Files.deleteIfExists(path);
    }

    /**
     * Resolves a file path inside the log directory.
     *
     * @param fileName file name relative to the log directory
     * @param os       operating system
     * @return resolved log file path
     * @throws IllegalArgumentException if {@code fileName} is empty or blank
     * @throws IOException              if the log directory cannot be created/validated or {@code fileName} escapes
     *                                  or resolves to that directory
     */
    public static Path getLogFile(String fileName, OperatingSystem os) throws IOException {
        return resolveFileInDirectory(getOrCreateLogDir(os), fileName);
    }

    /**
     * Resolves a file path inside a supplied log directory instead of the per-user log directory.
     *
     * <p>A relative directory is resolved against the working directory of the process. The directory is normalized
     * and created, including its parents, if it is missing.
     *
     * @param fileName     file name relative to the log directory
     * @param logDirectory path of the log directory
     * @return resolved log file path, absolute and normalized
     * @throws IllegalArgumentException if {@code fileName} or {@code logDirectory} is empty or blank
     * @throws IOException              if {@code logDirectory} is not a valid path, the log directory cannot be
     *                                  created/validated, or {@code fileName} escapes or resolves to that directory
     */
    public static Path getLogFile(String fileName, String logDirectory) throws IOException {
        if (logDirectory.isBlank()) {
            throw new IllegalArgumentException("logDirectory must not be blank, but was: \"" + logDirectory + '"');
        }

        Path directory;
        try {
            directory = Path.of(logDirectory).toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            throw new IOException("logDirectory must be a valid path, but was: " + logDirectory, e);
        }
        return resolveFileInDirectory(createAndCheckDirectory(directory), fileName);
    }

    /**
     * Creates a temporary file in the cache directory.
     *
     * @param prefix required prefix string
     * @param suffix optional suffix string, may be {@code null}
     * @param os     operating system
     * @return path to the created temporary file
     * @throws IOException if cache directory validation or temp-file creation fails
     */
    public static Path createTempCacheFile(String prefix, @Nullable String suffix, OperatingSystem os)
            throws IOException {
        return Files.createTempFile(getOrCreateCacheDir(os), prefix, suffix);
    }

    /**
     * Creates a directory (if needed) and validates accessibility.
     *
     * @param path directory path to validate
     * @return the validated directory path
     * @throws IOException if creation fails, path is not a directory, or directory is not writable
     */
    private static Path createAndCheckDirectory(Path path) throws IOException {
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        if (!Files.isDirectory(path)) {
            throw new IOException("path must be a directory, but was: " + path);
        }
        if (!Files.isWritable(path)) {
            throw new IOException("path must be writable, but was: " + path);
        }
        return path;
    }

    /**
     * Returns the application data directory for the given OS.
     *
     * @param os operating system
     * @return writable data directory path
     * @throws IOException if the directory cannot be created or validated
     */
    private static Path getOrCreateAppDataDir(OperatingSystem os) throws IOException {
        Path path = switch (os) {
            case WINDOWS -> Path.of(userHome(), "AppData", "Local", APP_NAME);
            case MAC -> Path.of(userHome(), "Library", "Application Support", APP_NAME);
            case LINUX -> Path.of(userHome(), ".config", APP_NAME);
        };
        return createAndCheckDirectory(path);
    }

    /**
     * Returns the log directory for the given OS.
     *
     * @param os operating system
     * @return writable log directory path
     * @throws IOException if the directory cannot be created or validated
     */
    private static Path getOrCreateLogDir(OperatingSystem os) throws IOException {
        Path path = switch (os) {
            case WINDOWS, LINUX -> getOrCreateAppDataDir(os).resolve("logs");
            case MAC -> Path.of(userHome(), "Library", "Logs", APP_NAME);
        };
        return createAndCheckDirectory(path);
    }

    /**
     * Returns the cache directory for the given OS.
     *
     * @param os operating system
     * @return writable cache directory path
     * @throws IOException if the directory cannot be created or validated
     */
    private static Path getOrCreateCacheDir(OperatingSystem os) throws IOException {
        Path path = switch (os) {
            case WINDOWS -> Path.of(userHome(), "AppData", "Local", APP_NAME, "cache");
            case MAC -> Path.of(userHome(), "Library", "Caches", APP_NAME);
            case LINUX -> Path.of(userHome(), ".cache", APP_NAME);
        };
        return createAndCheckDirectory(path);
    }

    /**
     * Resolves a file name against a directory and enforces that the normalized result stays within that directory.
     *
     * @param directory base directory
     * @param fileName  file name relative to {@code directory}
     * @return the normalized absolute file path
     * @throws IllegalArgumentException if {@code fileName} is empty or blank
     * @throws IOException              if {@code fileName} resolves outside of {@code directory} or to
     *                                  {@code directory} itself
     */
    private static Path resolveFileInDirectory(Path directory, String fileName) throws IOException {
        if (fileName.isBlank()) {
            throw new IllegalArgumentException("fileName must not be blank, but was: \"" + fileName + '"');
        }

        Path normalizedDirectory = directory.toAbsolutePath().normalize();
        Path resolvedPath = normalizedDirectory.resolve(fileName).toAbsolutePath().normalize();
        if (!resolvedPath.startsWith(normalizedDirectory) || resolvedPath.equals(normalizedDirectory)) {
            throw new IOException("fileName must resolve to a file inside directory " + normalizedDirectory
                    + ", but was: " + fileName);
        }
        return resolvedPath;
    }

    private static String userHome() {
        return System.getProperty("user.home");
    }

    /**
     * Operating systems supported by storage path resolution.
     */
    public enum OperatingSystem {
        WINDOWS,
        MAC,
        LINUX;

        /**
         * Detects the current operating system from {@code os.name}.
         * <ul>
         *   <li>{@link #WINDOWS} if the lower-case name contains {@code "win"}</li>
         *   <li>{@link #MAC} if the lower-case name contains {@code "mac"}</li>
         *   <li>{@link #LINUX} otherwise</li>
         * </ul>
         *
         * @return detected operating system
         */
        public static OperatingSystem detect() {
            String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            if (osName.contains("win")) {
                return OperatingSystem.WINDOWS;
            } else if (osName.contains("mac")) {
                return OperatingSystem.MAC;
            } else {
                return OperatingSystem.LINUX;
            }
        }

    }

}
