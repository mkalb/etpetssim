package de.mkalb.etpetssim.core;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class AppLoggerTest {

    private static final String MESSAGE = "Test message";
    private static final Throwable THROWABLE = new RuntimeException("Test exception");

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
    }

    private static RecordingHandler initializeWithRecordingHandler(AppLogger.LogLevel logLevel) {
        AppLogger.initialize(logLevel, true, null);
        RecordingHandler handler = new RecordingHandler();
        Logger.getLogger("").addHandler(handler);
        handler.records.clear();
        return handler;
    }

    private static void assertSingleRecord(RecordingHandler handler, Level level, String message,
                                           Throwable thrown) {
        assertEquals(1, handler.records.size());
        LogRecord record = handler.records.getFirst();
        assertAll(
                () -> assertEquals(level, record.getLevel()),
                () -> assertEquals(message, record.getMessage()),
                () -> assertSame(thrown, record.getThrown())
        );
    }

    @BeforeEach
    void setUpBeforeEach() {
        AppLogger.resetForTesting();
    }

    @Test
    void testInitialize() {
        AppLogger.initialize(AppLogger.LogLevel.WARN, true, null);

        assertAll(
                () -> assertTrue(AppLogger.isInitialized()),
                () -> assertEquals(1, AppLogger.handlerCount()),
                () -> assertEquals(Level.WARNING, Logger.getLogger("").getLevel())
        );
    }

    @Test
    void testInitializeWritesLogFile(@TempDir Path tempDir) throws IOException {
        Path logPath = tempDir.resolve(AppLogger.LOG_FILE_NAME);

        AppLogger.initialize(AppLogger.LogLevel.INFO, false, logPath);
        AppLogger.info(MESSAGE);
        AppLogger.resetForTesting();

        assertTrue(Files.readString(logPath).contains(MESSAGE));
    }

    @Test
    void testInitializeWritesLogFileWithPercentInPath(@TempDir Path tempDir) {
        Path logPath = tempDir.resolve("log%t%u%%.log");

        AppLogger.initialize(AppLogger.LogLevel.INFO, false, logPath);
        Optional<Path> activeLogFile = AppLogger.activeLogFile();
        AppLogger.info(MESSAGE);
        AppLogger.resetForTesting();

        assertAll(
                () -> assertEquals(Optional.of(logPath.toAbsolutePath()), activeLogFile),
                () -> assertTrue(Files.readString(logPath).contains(MESSAGE))
        );
    }

    @Test
    void testInitializeDisablesLoggingWithoutHandlers(@TempDir Path tempDir) {
        Path logPath = tempDir.resolve("missing").resolve(AppLogger.LOG_FILE_NAME);

        AppLogger.initialize(AppLogger.LogLevel.INFO, false, logPath);

        assertAll(
                () -> assertTrue(AppLogger.isInitialized()),
                () -> assertEquals(0, AppLogger.handlerCount()),
                () -> assertEquals(Level.OFF, Logger.getLogger("").getLevel()),
                () -> assertFalse(Files.exists(logPath))
        );
    }

    @Test
    void testInitializeLogsFileFailureToConsole(@TempDir Path tempDir) {
        Path logPath = tempDir.resolve("missing").resolve(AppLogger.LOG_FILE_NAME);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;

        System.setErr(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            AppLogger.initialize(AppLogger.LogLevel.INFO, true, logPath);
        } finally {
            AppLogger.resetForTesting();
            System.setErr(originalErr);
        }
        String consoleText = output.toString(StandardCharsets.UTF_8);

        assertAll(
                () -> assertTrue(consoleText.contains("Parent directory for log file does not exist")),
                () -> assertTrue(consoleText.contains("log file: none"))
        );
    }

    @Test
    void testInitializeThrowsWhenInitializedTwice() {
        AppLogger.initialize(AppLogger.LogLevel.INFO, true, null);

        assertThrows(IllegalStateException.class, () -> AppLogger.initialize(AppLogger.LogLevel.DEBUG, true, null));
    }

    @Test
    void testIsInitialized() {
        assertFalse(AppLogger.isInitialized());

        AppLogger.initialize(AppLogger.LogLevel.INFO, true, null);

        assertTrue(AppLogger.isInitialized());
    }

    @Test
    void testActiveLogFile(@TempDir Path tempDir) {
        Path logPath = tempDir.resolve(AppLogger.LOG_FILE_NAME);

        AppLogger.initialize(AppLogger.LogLevel.INFO, false, logPath);
        Optional<Path> activeLogFile = AppLogger.activeLogFile();
        AppLogger.resetForTesting();

        assertAll(
                () -> assertEquals(Optional.of(logPath.toAbsolutePath()), activeLogFile),
                () -> assertEquals(Optional.empty(), AppLogger.activeLogFile())
        );
    }

    @Test
    void testActiveLogFileReturnsEmptyWithoutFileLogging() {
        AppLogger.initialize(AppLogger.LogLevel.INFO, true, null);

        assertEquals(Optional.empty(), AppLogger.activeLogFile());
    }

    @Test
    void testActiveLogFileReturnsEmptyWhenLogFileCannotBeOpened(@TempDir Path tempDir) {
        Path logPath = tempDir.resolve("missing").resolve(AppLogger.LOG_FILE_NAME);

        AppLogger.initialize(AppLogger.LogLevel.INFO, true, logPath);

        assertEquals(Optional.empty(), AppLogger.activeLogFile());
    }

    @Test
    void testInitializeForTesting() {
        AppLogger.initializeForTesting();

        assertAll(
                () -> assertTrue(AppLogger.isInitialized()),
                () -> assertEquals(1, AppLogger.handlerCount()),
                () -> assertEquals(Level.FINE, Logger.getLogger("").getLevel())
        );
    }

    @Test
    void testShutdown() {
        AppLogger.initialize(AppLogger.LogLevel.INFO, true, null);

        AppLogger.shutdown();

        assertAll(
                () -> assertFalse(AppLogger.isInitialized()),
                () -> assertEquals(0, AppLogger.handlerCount())
        );
    }

    @Test
    void testShutdownClearsActiveLogFile(@TempDir Path tempDir) {
        AppLogger.initialize(AppLogger.LogLevel.INFO, false, tempDir.resolve(AppLogger.LOG_FILE_NAME));

        AppLogger.shutdown();

        assertEquals(Optional.empty(), AppLogger.activeLogFile());
    }

    @Test
    void testDebug() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.DEBUG);

        AppLogger.debug(MESSAGE);

        assertSingleRecord(handler, Level.FINE, MESSAGE, null);
    }

    @Test
    void testDebugIgnoresMessageBelowLogLevel() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.INFO);

        AppLogger.debug(MESSAGE);

        assertTrue(handler.records.isEmpty());
    }

    @Test
    void testDebugWithSupplier() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.DEBUG);

        AppLogger.debug(() -> MESSAGE);

        assertSingleRecord(handler, Level.FINE, MESSAGE, null);
    }

    @Test
    void testDebugf() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.DEBUG);

        AppLogger.debugf("Test %s %d", "message", 1);

        assertSingleRecord(handler, Level.FINE, "Test message 1", null);
    }

    @Test
    void testInfo() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.INFO);

        AppLogger.info(MESSAGE);

        assertSingleRecord(handler, Level.INFO, MESSAGE, null);
    }

    @Test
    void testInfoWithSupplier() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.INFO);

        AppLogger.info(() -> MESSAGE);

        assertSingleRecord(handler, Level.INFO, MESSAGE, null);
    }

    @Test
    void testInfof() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.INFO);

        AppLogger.infof("Test %s %d", "message", 2);

        assertSingleRecord(handler, Level.INFO, "Test message 2", null);
    }

    @Test
    void testWarn() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.WARN);

        AppLogger.warn(MESSAGE);

        assertSingleRecord(handler, Level.WARNING, MESSAGE, null);
    }

    @Test
    void testWarnWithSupplier() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.WARN);

        AppLogger.warn(() -> MESSAGE);

        assertSingleRecord(handler, Level.WARNING, MESSAGE, null);
    }

    @Test
    void testWarnf() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.WARN);

        AppLogger.warnf("Test %s %d", "message", 3);

        assertSingleRecord(handler, Level.WARNING, "Test message 3", null);
    }

    @Test
    void testWarnfLogsUnformattedMessageForInvalidFormat() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.WARN);

        AppLogger.warnf("Test %d", "message");

        assertAll(
                () -> assertEquals(1, handler.records.size()),
                () -> assertTrue(handler.records.getFirst().getMessage().startsWith("Test %d [message]"))
        );
    }

    @Test
    void testError() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.ERROR);

        AppLogger.error(MESSAGE);

        assertSingleRecord(handler, Level.SEVERE, MESSAGE, null);
    }

    @Test
    void testErrorWithSupplier() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.ERROR);

        AppLogger.error(() -> MESSAGE);

        assertSingleRecord(handler, Level.SEVERE, MESSAGE, null);
    }

    @Test
    void testErrorWithThrowable() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.ERROR);

        AppLogger.error(THROWABLE, MESSAGE);

        assertSingleRecord(handler, Level.SEVERE, MESSAGE, THROWABLE);
    }

    @Test
    void testErrorf() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.ERROR);

        AppLogger.errorf("Test %s %d", "message", 4);

        assertSingleRecord(handler, Level.SEVERE, "Test message 4", null);
    }

    @Test
    void testErrorfWithThrowable() {
        RecordingHandler handler = initializeWithRecordingHandler(AppLogger.LogLevel.ERROR);

        AppLogger.errorf(THROWABLE, "Test %s %d", "message", 5);

        assertSingleRecord(handler, Level.SEVERE, "Test message 5", THROWABLE);
    }

    @Test
    void testResetForTesting() {
        AppLogger.initialize(AppLogger.LogLevel.WARN, true, null);

        AppLogger.resetForTesting();

        assertAll(
                () -> assertFalse(AppLogger.isInitialized()),
                () -> assertEquals(0, AppLogger.handlerCount()),
                () -> assertEquals(AppLogger.DEFAULT_LOG_LEVEL.toJavaLogLevel(), Logger.getLogger("").getLevel())
        );
    }

    @Test
    void testLogLevelFromLevelName() {
        assertAll(
                () -> assertEquals(Optional.of(AppLogger.LogLevel.DEBUG), AppLogger.LogLevel.fromLevelName("debug")),
                () -> assertEquals(Optional.of(AppLogger.LogLevel.INFO), AppLogger.LogLevel.fromLevelName("INFO")),
                () -> assertEquals(Optional.of(AppLogger.LogLevel.WARN), AppLogger.LogLevel.fromLevelName("Warn")),
                () -> assertEquals(Optional.of(AppLogger.LogLevel.ERROR), AppLogger.LogLevel.fromLevelName("error")),
                () -> assertEquals(Optional.empty(), AppLogger.LogLevel.fromLevelName("verbose"))
        );
    }

    @Test
    void testLogLevelToJavaLogLevel() {
        assertAll(
                () -> assertEquals(Level.FINE, AppLogger.LogLevel.DEBUG.toJavaLogLevel()),
                () -> assertEquals(Level.INFO, AppLogger.LogLevel.INFO.toJavaLogLevel()),
                () -> assertEquals(Level.WARNING, AppLogger.LogLevel.WARN.toJavaLogLevel()),
                () -> assertEquals(Level.SEVERE, AppLogger.LogLevel.ERROR.toJavaLogLevel())
        );
    }

    @Test
    void testFormatIncludesCurrentThreadNameAfterLogLevel() {
        LogRecord record = new LogRecord(Level.INFO, "Info message");

        String formatted = new AppLogger.AppLogFormatter().format(record);

        assertTrue(formatted.contains("[INFO   ] [" + Thread.currentThread().getName() + "] Info message"));
    }

    @Test
    void testFormatAbbreviatesJavaFxApplicationThreadName() throws InterruptedException {
        AtomicReference<String> formattedReference = new AtomicReference<>();
        Thread thread = Thread.ofPlatform().name("JavaFX Application Thread").start(
                () -> formattedReference.set(
                        new AppLogger.AppLogFormatter().format(new LogRecord(Level.INFO, "Info message")))
        );

        thread.join();

        assertTrue(formattedReference.get().contains("[INFO   ] [FX] Info message"));
    }

    @Test
    void testFormatAppendsStackTrace() {
        LogRecord record = new LogRecord(Level.SEVERE, "Error message");
        record.setThrown(THROWABLE);

        String formatted = new AppLogger.AppLogFormatter().format(record);

        assertAll(
                () -> assertTrue(formatted.contains("[SEVERE ] [")),
                () -> assertTrue(formatted.contains(THROWABLE.toString())),
                () -> assertTrue(formatted.contains("\tat "))
        );
    }

    @Test
    void testFormatAppendsCauseAndSuppressedExceptions() {
        IOException cause = new IOException("Cause exception");
        IllegalStateException suppressed = new IllegalStateException("Suppressed exception");
        RuntimeException thrown = new RuntimeException("Outer exception", cause);
        thrown.addSuppressed(suppressed);
        LogRecord record = new LogRecord(Level.SEVERE, "Error message");
        record.setThrown(thrown);

        String formatted = new AppLogger.AppLogFormatter().format(record);

        assertAll(
                () -> assertTrue(formatted.contains(thrown.toString())),
                () -> assertTrue(formatted.contains("Caused by: " + cause)),
                () -> assertTrue(formatted.contains("Suppressed: " + suppressed))
        );
    }

    private static final class RecordingHandler extends Handler {

        private final List<LogRecord> records = new ArrayList<>();

        @Override
        public void publish(LogRecord record) {
            records.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }

    }

}
