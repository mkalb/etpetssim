package de.mkalb.etpetssim.core;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class AppRepositoryTest {

    private static final String PATH = "docs/simulations/wator.md";

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
    }

    @Test
    void testResolveFileUrl() {
        String version = AppManifest.readMainAttributes().get(AppManifest.IMPLEMENTATION_VERSION);

        assertEquals(AppRepository.resolveFileUrl(PATH, version), AppRepository.resolveFileUrl(PATH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.2.3", "1.0.0-rc.1"})
    void testResolveFileUrlWithVersionReturnsTagUrlForRelease(String version) {
        assertEquals("https://github.com/mkalb/etpetssim/blob/v" + version + "/docs/simulations/wator.md",
                AppRepository.resolveFileUrl(PATH, version));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1.2.4-SNAPSHOT", "1.2.4-SNAPSHOT-dirty", "1.2.3-dirty", "1.0.0-rc.1-dirty"})
    void testResolveFileUrlWithVersionReturnsMainUrlForOtherBuilds(String version) {
        assertEquals("https://github.com/mkalb/etpetssim/blob/main/docs/simulations/wator.md",
                AppRepository.resolveFileUrl(PATH, version));
    }

}
