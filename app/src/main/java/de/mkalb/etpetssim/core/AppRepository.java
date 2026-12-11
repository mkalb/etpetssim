package de.mkalb.etpetssim.core;

import org.jspecify.annotations.Nullable;

/**
 * Access to the URLs of the GitHub repository of the application.
 *
 * <p>Links to repository files point to the version that matches the running application.
 */
public final class AppRepository {

    /**
     * URL of the GitHub repository, without a trailing slash.
     */
    public static final String REPOSITORY_URL = "https://github.com/mkalb/etpetssim";

    private static final String MAIN_BRANCH = "main";
    private static final String TAG_PREFIX = "v";
    private static final String SNAPSHOT_SUFFIX = "-SNAPSHOT";
    private static final String DIRTY_SUFFIX = "-dirty";

    private AppRepository() {
    }

    /**
     * Resolves the URL of a repository file in the version of the running application.
     *
     * <p>A release or pre-release links to its Git tag. All other builds and an application without a manifest link to
     * the {@code main} branch.
     *
     * @param path path of the file relative to the repository root, with {@code /} as separator, already URL-encoded
     * @return the URL of the file on GitHub
     */
    public static String resolveFileUrl(String path) {
        return resolveFileUrl(path, AppManifest.readMainAttributes().get(AppManifest.IMPLEMENTATION_VERSION));
    }

    /**
     * Resolves the URL of a repository file as {@link #resolveFileUrl(String)} does, for an application version.
     *
     * @param path    path of the file relative to the repository root, with {@code /} as separator, already URL-encoded
     * @param version application version, or {@code null} if it is unknown
     * @return the URL of the file on GitHub
     */
    static String resolveFileUrl(String path, @Nullable String version) {
        return REPOSITORY_URL + "/blob/" + resolveGitReference(version) + "/" + path;
    }

    private static String resolveGitReference(@Nullable String version) {
        if ((version == null) || version.endsWith(SNAPSHOT_SUFFIX) || version.endsWith(DIRTY_SUFFIX)) {
            return MAIN_BRANCH;
        }
        return TAG_PREFIX + version;
    }

}
