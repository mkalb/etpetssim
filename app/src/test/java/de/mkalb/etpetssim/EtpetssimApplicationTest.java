package de.mkalb.etpetssim;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppRepository;
import de.mkalb.etpetssim.simulations.core.SimulationScreen;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.SimulationType;
import de.mkalb.etpetssim.simulations.core.view.SimulationMainView;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class EtpetssimApplicationTest {

    private static final Rectangle2D VISUAL_BOUNDS = new Rectangle2D(-1_920.0d, 40.0d, 1_920.0d, 1_000.0d);

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
    }

    private static List<Hyperlink> createDocumentLinks(SimulationType simulationType) {
        return FXTestSupport.supplyAndWait(() -> new EtpetssimApplication().createDocumentLinkRow(simulationType)
                .orElseThrow()
                .getChildren().stream()
                .map(Hyperlink.class::cast)
                .toList());
    }

    private static SimulationScreen createScreen(SimulationType simulationType, SimulationMainView view) {
        return new SimulationScreen(simulationType, view, new Region());
    }

    @BeforeEach
    void setUpBeforeEach() {
        // Rule deviation (junit.md): stop() shuts down the AppLogger
        AppLogger.initializeForTesting();
    }

    @Test
    void testResolveManualUrl() {
        String url = EtpetssimApplication.resolveManualUrl(SimulationType.WATOR).orElseThrow();

        assertAll(
                () -> assertTrue(url.startsWith(AppRepository.REPOSITORY_URL + "/blob/"), url),
                () -> assertTrue(url.endsWith("/docs/simulations/wator.md"), url)
        );
    }

    @Test
    void testResolveManualUrlReturnsEmptyForSimulationLab() {
        assertTrue(EtpetssimApplication.resolveManualUrl(SimulationType.SIMULATION_LAB).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "-1500, 200, 1000, 700",
            "-1500, 200, 1001, 701",
            "-1500, 200, 960, 600",
            "-2100, 200, 960, 600",
            "-1500, 900, 960, 600"
    })
    void testComputeWindowBoundsReturnsCurrentBoundsWhenContentFits(double x, double y, double requiredWidth,
                                                                    double requiredHeight) {
        Rectangle2D currentBounds = new Rectangle2D(x, y, 1_000.0d, 700.0d);

        assertEquals(currentBounds, EtpetssimApplication.computeWindowBounds(
                currentBounds, requiredWidth, requiredHeight, VISUAL_BOUNDS));
    }

    @ParameterizedTest
    @CsvSource({
            "-1500, 200, 1002, 700, -1501, 200, 1002, 700",
            "-1500, 200, 1200, 800, -1600, 150, 1200, 800",
            "-1500, 200, 1200, 600, -1600, 200, 1200, 700",
            "-1500, 200, 900, 800, -1500, 150, 1000, 800",
            "-1900, 60, 1200, 800, -1920, 40, 1200, 800",
            "-1020, 320, 1200, 800, -1200, 240, 1200, 800",
            "-1500, 200, 2500, 1500, -1920, 40, 1920, 1000"
    })
    void testComputeWindowBoundsGrowsAroundCenterWithinVisualBounds(double x, double y, double requiredWidth,
                                                                    double requiredHeight, double expectedX,
                                                                    double expectedY, double expectedWidth,
                                                                    double expectedHeight) {
        Rectangle2D currentBounds = new Rectangle2D(x, y, 1_000.0d, 700.0d);

        assertEquals(new Rectangle2D(expectedX, expectedY, expectedWidth, expectedHeight),
                EtpetssimApplication.computeWindowBounds(
                        currentBounds, requiredWidth, requiredHeight, VISUAL_BOUNDS));
    }

    @Test
    void testComputeWindowBoundsIgnoresExcessWithinTolerance() {
        Rectangle2D currentBounds = new Rectangle2D(-2_100.0d, 200.0d, 1_000.0d, 1_000.5d);

        assertEquals(currentBounds, EtpetssimApplication.computeWindowBounds(
                currentBounds, 960.0d, 600.0d, VISUAL_BOUNDS));
    }

    @ParameterizedTest
    @CsvSource({
            "-2000, 0, 2400, 1200, -1920, 40, 1920, 1000",
            "-1500, 0, 1000, 1200, -1500, 40, 1000, 1000",
            "-2000, 200, 2400, 700, -1920, 200, 1920, 700"
    })
    void testComputeWindowBoundsShrinksToVisualBounds(double x, double y, double width, double height,
                                                      double expectedX, double expectedY, double expectedWidth,
                                                      double expectedHeight) {
        assertEquals(new Rectangle2D(expectedX, expectedY, expectedWidth, expectedHeight),
                EtpetssimApplication.computeWindowBounds(
                        new Rectangle2D(x, y, width, height), 960.0d, 600.0d, VISUAL_BOUNDS));
    }

    @Test
    void testStopShutsDownCurrentSimulationOnce() {
        CountingMainView view = new CountingMainView();
        EtpetssimApplication application = new EtpetssimApplication();

        FXTestSupport.runAndWait(() -> {
            SimulationScreen screen = createScreen(SimulationType.WATOR, view);
            application.setCurrentSimulationScreen(screen);

            application.stop();
            application.stop();

            assertAll(
                    () -> assertEquals(1, view.shutdownCount()),
                    () -> assertEquals(1, view.shutdownHandle().awaitCount()),
                    () -> assertTrue(screen.region().isDisabled())
            );
        });
    }

    @Test
    void testStopDoesNotShutDownTwiceAfterCloseRequest() {
        CountingMainView view = new CountingMainView();
        EtpetssimApplication application = new EtpetssimApplication();

        FXTestSupport.runAndWait(() -> {
            application.setCurrentSimulationScreen(createScreen(SimulationType.SNAKE, view));

            application.shutdownCurrentSimulation();
            application.stop();
        });

        assertEquals(1, view.shutdownCount());
    }

    @Test
    void testStopEscalatesWhenTerminationDoesNotComplete() {
        CountingShutdownHandle shutdownHandle =
                new CountingShutdownHandle(TerminationAwaitOutcome.INCOMPLETE);
        EtpetssimApplication application = new EtpetssimApplication();

        FXTestSupport.runAndWait(() -> {
            application.setCurrentSimulationScreen(
                    createScreen(SimulationType.FOREST_FIRE, new CountingMainView(shutdownHandle)));
            application.stop();
        });

        assertAll(
                () -> assertEquals(1, shutdownHandle.awaitCount()),
                () -> assertEquals(1, shutdownHandle.shutdownNowCount())
        );
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @Test
    void testStopInterruptsTerminationWaitAndRestoresInterruptStatus() {
        CountingShutdownHandle shutdownHandle =
                new CountingShutdownHandle(TerminationAwaitOutcome.INTERRUPTED);
        EtpetssimApplication application = new EtpetssimApplication();
        AtomicBoolean interrupted = new AtomicBoolean();

        FXTestSupport.runAndWait(() -> {
            try {
                application.setCurrentSimulationScreen(
                        createScreen(SimulationType.SUGARSCAPE, new CountingMainView(shutdownHandle)));
                application.stop();
                interrupted.set(Thread.currentThread().isInterrupted());
            } finally {
                Thread.interrupted();
            }
        });

        assertAll(
                () -> assertEquals(1, shutdownHandle.awaitCount()),
                () -> assertEquals(1, shutdownHandle.shutdownNowCount()),
                () -> assertTrue(interrupted.get())
        );
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @Test
    void testStopEscalatesEveryPendingTerminationWhenInterrupted() {
        CountingShutdownHandle interruptedShutdownHandle =
                new CountingShutdownHandle(TerminationAwaitOutcome.INTERRUPTED);
        CountingShutdownHandle pendingShutdownHandle =
                new CountingShutdownHandle(TerminationAwaitOutcome.TERMINATED);
        EtpetssimApplication application = new EtpetssimApplication();

        FXTestSupport.runAndWait(() -> {
            try {
                application.setCurrentSimulationScreen(
                        createScreen(SimulationType.SUGARSCAPE, new CountingMainView(interruptedShutdownHandle)));
                application.shutdownCurrentSimulation();
                application.setCurrentSimulationScreen(
                        createScreen(SimulationType.WATOR, new CountingMainView(pendingShutdownHandle)));
                application.stop();
            } finally {
                Thread.interrupted();
            }
        });

        assertAll(
                () -> assertEquals(1, interruptedShutdownHandle.awaitCount()),
                () -> assertEquals(1, interruptedShutdownHandle.shutdownNowCount()),
                () -> assertEquals(0, pendingShutdownHandle.awaitCount()),
                () -> assertEquals(1, pendingShutdownHandle.shutdownNowCount())
        );
    }

    @Test
    void testStopSharesTerminationTimeoutBudgetAcrossPendingTerminations() {
        CountingShutdownHandle firstShutdownHandle = new CountingShutdownHandle(
                TerminationAwaitOutcome.TERMINATED, TimeUnit.MILLISECONDS.toNanos(10));
        CountingShutdownHandle secondShutdownHandle =
                new CountingShutdownHandle(TerminationAwaitOutcome.TERMINATED);
        EtpetssimApplication application = new EtpetssimApplication();

        FXTestSupport.runAndWait(() -> {
            application.setCurrentSimulationScreen(
                    createScreen(SimulationType.CONWAYS_LIFE, new CountingMainView(firstShutdownHandle)));
            application.shutdownCurrentSimulation();
            application.setCurrentSimulationScreen(
                    createScreen(SimulationType.WATOR, new CountingMainView(secondShutdownHandle)));
            application.stop();
        });

        assertAll(
                () -> assertEquals(1, firstShutdownHandle.awaitCount()),
                () -> assertEquals(1, secondShutdownHandle.awaitCount()),
                () -> assertTrue(
                        secondShutdownHandle.awaitedTimeoutNanos() < firstShutdownHandle.awaitedTimeoutNanos())
        );
    }

    @Test
    void testCreateDocumentLinkRow() {
        List<Hyperlink> links = createDocumentLinks(SimulationType.WATOR);

        assertAll(
                () -> assertEquals(
                        List.of(AppLocalization.getText(AppLocalizationKeys.HEADER_MANUAL_LINK),
                                AppLocalization.getText(AppLocalizationKeys.HEADER_WIKIPEDIA_LINK)),
                        links.stream().map(Hyperlink::getText).toList()),
                () -> assertEquals(
                        List.of(AppLocalization.getText(AppLocalizationKeys.HEADER_MANUAL_TOOLTIP),
                                SimulationType.WATOR.url().orElseThrow()),
                        links.stream().map(link -> link.getTooltip().getText()).toList())
        );
    }

    @Test
    void testCreateDocumentLinkRowOmitsMissingWikipediaLink() {
        assertEquals(List.of(AppLocalization.getText(AppLocalizationKeys.HEADER_MANUAL_LINK)),
                createDocumentLinks(SimulationType.ET_PETS).stream().map(Hyperlink::getText).toList());
    }

    @Test
    void testCreateDocumentLinkRowReturnsEmptyForSimulationLab() {
        assertTrue(FXTestSupport.supplyAndWait(
                () -> new EtpetssimApplication().createDocumentLinkRow(SimulationType.SIMULATION_LAB)).isEmpty());
    }

    private enum TerminationAwaitOutcome {
        TERMINATED,
        INCOMPLETE,
        INTERRUPTED
    }

    private static final class CountingMainView implements SimulationMainView {

        private final AtomicInteger shutdownCount = new AtomicInteger();
        private final CountingShutdownHandle shutdownHandle;

        private CountingMainView() {
            this(new CountingShutdownHandle(TerminationAwaitOutcome.TERMINATED));
        }

        private CountingMainView(CountingShutdownHandle shutdownHandle) {
            this.shutdownHandle = shutdownHandle;
        }

        @NonNull
        @Override
        public Region buildMainRegion() {
            return new Region();
        }

        @NonNull
        @Override
        public SimulationShutdownHandle shutdownSimulation() {
            shutdownCount.incrementAndGet();
            return shutdownHandle;
        }

        int shutdownCount() {
            return shutdownCount.get();
        }

        CountingShutdownHandle shutdownHandle() {
            return shutdownHandle;
        }

    }

    private static final class CountingShutdownHandle implements SimulationShutdownHandle {

        private final AtomicInteger awaitCount = new AtomicInteger();
        private final AtomicInteger shutdownNowCount = new AtomicInteger();
        private final AtomicLong awaitedTimeoutNanos = new AtomicLong(-1L);
        private final TerminationAwaitOutcome awaitOutcome;
        private final long awaitDelayNanos;

        private CountingShutdownHandle(TerminationAwaitOutcome awaitOutcome) {
            this(awaitOutcome, 0L);
        }

        private CountingShutdownHandle(TerminationAwaitOutcome awaitOutcome, long awaitDelayNanos) {
            this.awaitOutcome = awaitOutcome;
            this.awaitDelayNanos = awaitDelayNanos;
        }

        @Override
        public boolean awaitTermination(long timeout, @NonNull TimeUnit unit) throws InterruptedException {
            awaitCount.incrementAndGet();
            awaitedTimeoutNanos.set(unit.toNanos(timeout));
            if (awaitDelayNanos > 0L) {
                LockSupport.parkNanos(awaitDelayNanos);
            }
            return switch (awaitOutcome) {
                case TERMINATED -> true;
                case INCOMPLETE -> false;
                case INTERRUPTED -> throw new InterruptedException("Test interruption");
            };
        }

        @Override
        public void shutdownNow() {
            shutdownNowCount.incrementAndGet();
        }

        int awaitCount() {
            return awaitCount.get();
        }

        int shutdownNowCount() {
            return shutdownNowCount.get();
        }

        long awaitedTimeoutNanos() {
            return awaitedTimeoutNanos.get();
        }

    }

}
