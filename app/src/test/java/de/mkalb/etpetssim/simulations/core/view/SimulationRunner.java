package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.simulations.core.SimulationType;
import de.mkalb.etpetssim.simulations.core.model.SimulationConfig;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtrema;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremum;
import de.mkalb.etpetssim.simulations.core.model.StatisticsSample;
import de.mkalb.etpetssim.simulations.core.view.HeadlessSimulationTestSupport.RejectedRunException;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationTerminationCheckMode;
import de.mkalb.etpetssim.ui.ImageExport;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import javafx.application.Platform;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Manual utility that runs one simulation without a window for a given number of steps and writes an image of the whole
 * grid ({@code image.png}), the metrics of each step ({@code metrics.csv}), and a summary ({@code summary.txt}).
 *
 * <p>Each successful run creates a new folder in {@code .exchange/runs} in the working directory. Runs with the same
 * parameters on the same machine create identical files. A simulation that ends by itself stops the run early.
 *
 * <p>It needs no display. Run it from the repository root with
 * {@code app:testUtility "-PutilityClass=de.mkalb.etpetssim.simulations.core.view.SimulationRunner"
 * --args="--simulation=wator --seed=1 --steps=300"}. The parameters are described in
 * {@code docs/development/simulation-runner.md}.
 */
public final class SimulationRunner {

    private static final Path OUTPUT_DIRECTORY = Path.of(".exchange", "runs");
    private static final DateTimeFormatter FOLDER_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT);
    private static final String PARAMETER_PREFIX = "--";
    private static final int MAX_BATCH_STEP_COUNT = 100;
    private static final int INITIAL_BUILDER_CAPACITY = 1_024;

    private SimulationRunner() {
    }

    /**
     * Runs the simulation given by the parameters, writes the result files, and prints the summary and the path of the
     * result folder. Ends the process with a non-zero exit code if a parameter is rejected or the run fails.
     *
     * @param args the parameters in the form {@code --key=value}
     */
    @SuppressWarnings("CallToSystemExit")
    static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        try {
            HeadlessSimulationTestSupport.initializeApplication();
            RunRequest request = parseRequest(args);
            RunResult result = executeRun(request);
            String summary = formatSummary(request, result);
            Path directory = writeResult(request, result, summary);
            System.out.print(summary);
            System.out.printf(Locale.ROOT, "%nResult folder: %s%n", directory);
        } catch (RejectedRunException e) {
            AppLogger.error("SimulationRunner: Rejecting run: " + e.getMessage());
            System.exit(1);
        } catch (IOException | RuntimeException | Error e) {
            AppLogger.error(e, "SimulationRunner: Failed to run simulation: " + String.join(" ", args));
            System.exit(1);
        }
        Platform.exit();
    }

    private static RunRequest parseRequest(String[] args) {
        Map<Parameter, String> values = new EnumMap<>(Parameter.class);
        for (String arg : args) {
            int separatorIndex = arg.indexOf('=');
            if (!arg.startsWith(PARAMETER_PREFIX) || (separatorIndex < 0)) {
                throw new RejectedRunException("argument must have the form --key=value, but was: " + arg);
            }
            Parameter parameter = parseParameter(arg.substring(PARAMETER_PREFIX.length(), separatorIndex));
            String value = arg.substring(separatorIndex + 1);
            if (value.isBlank()) {
                throw new RejectedRunException(parameter.key + " must not be blank, but was: \"" + value + '"');
            }
            if (values.putIfAbsent(parameter, value) != null) {
                throw new RejectedRunException(parameter.key + " must be given only once, but was: "
                        + String.join(" ", args));
            }
        }
        for (Parameter parameter : Parameter.values()) {
            if (parameter.required && !values.containsKey(parameter)) {
                throw new RejectedRunException(parameter.key + " must be given, but was: "
                        + String.join(" ", args));
            }
        }
        return new RunRequest(parseSimulationType(values.get(Parameter.SIMULATION)),
                parseSeed(values.get(Parameter.SEED)), parseStepCount(values.get(Parameter.STEPS)), values);
    }

    private static Parameter parseParameter(String key) {
        return Arrays.stream(Parameter.values())
                .filter(parameter -> parameter.key.equals(key))
                .findFirst()
                .orElseThrow(() -> new RejectedRunException("key must be one of "
                        + Arrays.stream(Parameter.values()).map(parameter -> parameter.key).toList()
                        + ", but was: " + key));
    }

    private static SimulationType parseSimulationType(String value) {
        return SimulationType.fromCliArgument(value)
                .orElseThrow(() -> new RejectedRunException(Parameter.SIMULATION.key + " must be one of "
                        + Arrays.stream(SimulationType.values()).map(SimulationRunner::simulationName).toList()
                        + " or another alias, but was: " + value));
    }

    private static long parseSeed(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException _) {
            throw new RejectedRunException(Parameter.SEED.key + " must be a long value, but was: " + value);
        }
    }

    private static int parseStepCount(String value) {
        int stepCount = parseInteger(Parameter.STEPS, value);
        if (stepCount < 0) {
            throw new RejectedRunException(Parameter.STEPS.key + " must be >= 0, but was: " + value);
        }
        return stepCount;
    }

    private static int parseInteger(Parameter parameter, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException _) {
            throw new RejectedRunException(parameter.key + " must be an int value, but was: " + value);
        }
    }

    private static <T extends Enum<T>> T parseChoice(Parameter parameter, String value, List<T> validValues) {
        return validValues.stream()
                .filter(choice -> choice.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new RejectedRunException(parameter.key + " must be one of " + validValues
                        + " for this simulation, but was: " + value));
    }

    private static void applySettings(AbstractConfigViewModel<?> configViewModel, RunRequest request) {
        applyChoice(request, Parameter.CELL_SHAPE, configViewModel.cellShapeProperty());
        applyChoice(request, Parameter.GRID_EDGE_BEHAVIOR, configViewModel.gridEdgeBehaviorProperty());
        applyInteger(request, Parameter.GRID_WIDTH, configViewModel.gridWidthProperty()::setValue);
        applyInteger(request, Parameter.GRID_HEIGHT, configViewModel.gridHeightProperty()::setValue);
        applyInteger(request, Parameter.CELL_EDGE_LENGTH, configViewModel.cellEdgeLengthProperty()::setValue);
        applyChoice(request, Parameter.CELL_DISPLAY_MODE, configViewModel.cellDisplayModeProperty());
    }

    private static <T extends Enum<T>> void applyChoice(RunRequest request, Parameter parameter,
                                                        InputChoiceProperty<T> property) {
        String value = request.values().get(parameter);
        if (value != null) {
            property.setValue(parseChoice(parameter, value, property.validValues()));
        }
    }

    private static void applyInteger(RunRequest request, Parameter parameter, Consumer<Integer> setter) {
        String value = request.values().get(parameter);
        if (value != null) {
            setter.accept(parseInteger(parameter, value));
        }
    }

    private static RunResult executeRun(RunRequest request) {
        try (var simulation = new HeadlessSimulationTestSupport(request.simulationType())) {
            simulation.configure(request.seed(), configViewModel -> applySettings(configViewModel, request));
            simulation.startPaused(SimulationTerminationCheckMode.CHECKED);
            simulation.checkCanvasSize();

            List<StatisticsSample> samples = new ArrayList<>(simulation.statisticsHistory());
            int executedStepCount = 0;
            boolean endedByItself = false;
            while ((executedStepCount < request.stepCount()) && !endedByItself) {
                simulation.executeBatch(Math.min(request.stepCount() - executedStepCount, MAX_BATCH_STEP_COUNT));
                int previousStepCount = executedStepCount;
                samples.addAll(simulation.statisticsHistory().stream()
                        .filter(sample -> sample.stepCount() > previousStepCount)
                        .toList());
                executedStepCount = simulation.stepCount();
                endedByItself = simulation.isSimulationFinished();
            }
            checkSamples(samples, executedStepCount);
            return new RunResult(simulation.currentConfig(), executedStepCount, endedByItself, samples,
                    simulation.statisticsExtrema(), simulation.createSnapshot(executedStepCount));
        }
    }

    private static void checkSamples(List<StatisticsSample> samples, int executedStepCount) {
        if (samples.size() != (executedStepCount + 1)) {
            throw new IllegalStateException("samples must contain each step from 0 to " + executedStepCount
                    + ", but was: size=" + samples.size());
        }
        for (int i = 0; i < samples.size(); i++) {
            if (samples.get(i).stepCount() != i) {
                throw new IllegalStateException("samples must contain each step in order, but was: index=" + i
                        + ", stepCount=" + samples.get(i).stepCount());
            }
        }
    }

    private static Path writeResult(RunRequest request, RunResult result, String summary) throws IOException {
        String metrics = formatMetrics(result.samples());
        Files.createDirectories(OUTPUT_DIRECTORY);
        Path directory = Files.createDirectory(OUTPUT_DIRECTORY.resolve(
                FOLDER_TIME_FORMATTER.format(LocalDateTime.now()) + '-' + simulationName(request.simulationType())));
        ImageExport.writePng(result.image(), directory.resolve("image.png"));
        Files.writeString(directory.resolve("metrics.csv"), metrics);
        Files.writeString(directory.resolve("summary.txt"), summary);
        return directory;
    }

    private static String simulationName(SimulationType simulationType) {
        return simulationType.cliArguments().getFirst();
    }

    private static String formatMetrics(List<StatisticsSample> samples) {
        StringBuilder csv = new StringBuilder("step");
        samples.getFirst().values().keySet().forEach(key -> csv.append(',').append(key));
        csv.append('\n');
        for (StatisticsSample sample : samples) {
            csv.append(sample.stepCount());
            sample.values().values().forEach(value -> csv.append(',').append(formatNumber(value)));
            csv.append('\n');
        }
        return csv.toString();
    }

    private static String formatSummary(RunRequest request, RunResult result) {
        StringBuilder summary = new StringBuilder(INITIAL_BUILDER_CAPACITY);
        summary.append("Simulation: ").append(simulationName(request.simulationType())).append('\n');
        summary.append("Configuration: ").append(result.config()).append('\n');
        summary.append("Requested steps: ").append(request.stepCount()).append('\n');
        summary.append("Executed steps: ").append(result.executedStepCount()).append('\n');
        summary.append("Ended by itself: ").append(result.endedByItself() ? "yes" : "no").append('\n');
        summary.append("Metrics:\n");
        StatisticsExtrema extrema = result.extrema();
        result.samples().getLast().values().forEach((key, value) -> {
            summary.append("- ").append(key).append(": last=").append(formatNumber(value));
            appendExtremum(summary, "min", extrema.minimumValues().get(key));
            appendExtremum(summary, "max", extrema.maximumValues().get(key));
            summary.append('\n');
        });
        return summary.toString();
    }

    private static void appendExtremum(StringBuilder summary, String name, StatisticsExtremum extremum) {
        if (extremum != null) {
            summary.append(", ").append(name).append('=').append(formatNumber(extremum.value()));
            summary.append(" (step ").append(extremum.stepCount()).append(')');
        }
    }

    private static String formatNumber(double value) {
        if (Double.isNaN(value)) {
            return "NaN";
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private enum Parameter {
        SIMULATION("simulation", true),
        SEED("seed", true),
        STEPS("steps", true),
        CELL_SHAPE("cell-shape", false),
        GRID_EDGE_BEHAVIOR("grid-edge-behavior", false),
        GRID_WIDTH("grid-width", false),
        GRID_HEIGHT("grid-height", false),
        CELL_EDGE_LENGTH("cell-edge-length", false),
        CELL_DISPLAY_MODE("cell-display-mode", false);

        private final String key;
        private final boolean required;

        Parameter(String key, boolean required) {
            this.key = key;
            this.required = required;
        }

    }

    private record RunRequest(SimulationType simulationType, long seed, int stepCount,
                              Map<Parameter, String> values) {
    }

    private record RunResult(SimulationConfig config, int executedStepCount, boolean endedByItself,
                             List<StatisticsSample> samples, StatisticsExtrema extrema, BufferedImage image) {
    }

}
