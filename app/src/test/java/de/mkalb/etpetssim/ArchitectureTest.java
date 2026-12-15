package de.mkalb.etpetssim;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.Utf8Entry;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ArchitectureTest {

    private static final String BASE_PACKAGE_PREFIX = "de.mkalb.etpetssim.";
    private static final String JAVAFX_PACKAGE = "javafx";
    private static final String SIMULATION_FACTORY = "simulations.core.SimulationFactory";

    private static final Pattern TOP_LEVEL_TYPE_PATTERN = Pattern.compile("(?:de/mkalb/etpetssim|javafx)/[\\w/]+");
    private static final Pattern SIMULATION_PACKAGE_PATTERN =
            Pattern.compile("(simulations\\.(?!core\\b)\\w+)(?:\\.(.+))?");
    private static final Pattern SIMULATION_PACKAGE_ROOT_FACTORY_PATTERN =
            Pattern.compile("simulations\\.(?!core\\b)(\\w+)\\.(?i:\\1)Factory");

    private static final Set<String> CORE = Set.of("core");
    private static final Set<String> ENGINE_BASE =
            Set.of("engine", "engine.model", "engine.model.entity", "engine.neighborhood");
    private static final Set<String> ENGINE = union(ENGINE_BASE, Set.of("engine.support", "engine.executor"));
    private static final Set<String> UI = Set.of("ui");
    private static final Set<String> SIMULATIONS_CORE_LAYERS = Set.of("simulations.core.model",
            "simulations.core.shared", "simulations.core.viewmodel", "simulations.core.view");
    private static final Set<String> SHUTDOWN_HANDLE = Set.of("simulations.core.SimulationShutdownHandle");

    private static final Set<String> JAVAFX = Set.of(JAVAFX_PACKAGE);
    private static final Set<String> JAVAFX_COLOR = Set.of("javafx.scene.paint.Color");
    private static final Set<String> JAVAFX_IMAGE = Set.of("javafx.scene.image.Image");
    private static final Set<String> JAVAFX_VALUE_TYPES =
            union(JAVAFX_COLOR, JAVAFX_IMAGE, Set.of("javafx.util.Duration"));

    private static Map<String, Set<String>> dependenciesByType;

    @BeforeAll
    static void setUpBeforeAll() throws IOException, URISyntaxException {
        Path mainClassesDirectory =
                Path.of(EtpetssimLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        dependenciesByType = new TreeMap<>();
        try (Stream<Path> paths = Files.walk(mainClassesDirectory)) {
            for (Path path : paths.filter(ArchitectureTest::isTypeClassFile).toList()) {
                ClassModel classModel = ClassFile.of().parse(path);
                String typeName = toTopLevelTypeName(classModel.thisClass().asInternalName());
                dependenciesByType.computeIfAbsent(typeName, _ -> new TreeSet<>())
                        .addAll(findReferencedTypes(classModel));
            }
        }
    }

    private static boolean isTypeClassFile(Path path) {
        String fileName = path.getFileName().toString();
        return fileName.endsWith(".class") && !"module-info.class".equals(fileName);
    }

    private static Set<String> findReferencedTypes(ClassModel classModel) {
        Set<String> typeNames = new TreeSet<>();
        for (PoolEntry entry : classModel.constantPool()) {
            if (entry instanceof Utf8Entry utf8Entry) {
                typeNames.addAll(TOP_LEVEL_TYPE_PATTERN.matcher(utf8Entry.stringValue())
                        .results()
                        .map(MatchResult::group)
                        .map(ArchitectureTest::toTopLevelTypeName)
                        .toList());
            }
        }
        return typeNames;
    }

    private static String toTopLevelTypeName(String internalName) {
        String typeName = internalName.replaceFirst("\\$.*", "").replace('/', '.');
        return typeName.startsWith(BASE_PACKAGE_PREFIX) ? typeName.substring(BASE_PACKAGE_PREFIX.length()) : typeName;
    }

    private static String toPackageName(String typeName) {
        return typeName.substring(0, Math.max(0, typeName.lastIndexOf('.')));
    }

    @SafeVarargs
    private static Set<String> union(Set<String>... sets) {
        return Stream.of(sets).flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());
    }

    private static boolean isAllowed(String typeName, String dependency) {
        String packageName = toPackageName(typeName);
        String dependencyPackageName = toPackageName(dependency);
        if (packageName.equals(dependencyPackageName)) {
            return true;
        }
        if (typeName.equals(SIMULATION_FACTORY)
                && SIMULATION_PACKAGE_ROOT_FACTORY_PATTERN.matcher(dependency).matches()) {
            return true;
        }
        Set<String> allowedDependencies = findAllowedDependencies(packageName).orElse(Set.of());
        return allowedDependencies.contains(dependency)
                || allowedDependencies.contains(dependencyPackageName)
                || (dependency.startsWith(JAVAFX_PACKAGE + ".") && allowedDependencies.contains(JAVAFX_PACKAGE));
    }

    private static Optional<Set<String>> findAllowedDependencies(String packageName) {
        return switch (packageName) {
            case "" -> Optional.of(
                    union(CORE, ENGINE, UI, Set.of("simulations.core"), SIMULATIONS_CORE_LAYERS, JAVAFX));
            case "core" -> Optional.of(JAVAFX_IMAGE);
            case "engine", "engine.model", "engine.neighborhood", "engine.support", "engine.executor" ->
                    Optional.of(union(CORE, ENGINE_BASE));
            case "engine.model.entity" -> Optional.of(union(CORE, ENGINE_BASE, JAVAFX_COLOR));
            case "ui" -> Optional.of(union(CORE, ENGINE, JAVAFX));
            case "simulations.core" -> Optional.of(union(CORE, ENGINE, UI, SIMULATIONS_CORE_LAYERS, JAVAFX));
            case "simulations.core.shared" -> Optional.of(union(CORE, ENGINE, JAVAFX_VALUE_TYPES));
            case "simulations.core.model" -> Optional.of(
                    union(CORE, ENGINE, Set.of("simulations.core.shared"), JAVAFX_VALUE_TYPES));
            case "simulations.core.viewmodel" -> Optional.of(union(CORE, ENGINE, UI,
                    Set.of("simulations.core.model", "simulations.core.shared"), SHUTDOWN_HANDLE, JAVAFX));
            case "simulations.core.view" -> Optional.of(
                    union(CORE, ENGINE, UI, SIMULATIONS_CORE_LAYERS, SHUTDOWN_HANDLE, JAVAFX));
            default -> findAllowedSimulationDependencies(packageName);
        };
    }

    private static Optional<Set<String>> findAllowedSimulationDependencies(String packageName) {
        Matcher matcher = SIMULATION_PACKAGE_PATTERN.matcher(packageName);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        String simulation = matcher.group(1);
        String layer = Optional.ofNullable(matcher.group(2)).orElse("");
        Set<String> shared = Set.of(simulation + ".shared");
        Set<String> viewModel = Set.of(simulation + ".viewmodel");
        Set<String> view = Set.of(simulation + ".view");
        Set<String> modelSubPackages = Set.of(simulation + ".model.entity", simulation + ".model.strategy");
        Set<String> model = union(Set.of(simulation + ".model"), modelSubPackages);
        return switch (layer) {
            case "" -> Optional.of(
                    union(CORE, ENGINE, UI, SIMULATIONS_CORE_LAYERS, model, shared, viewModel, view, JAVAFX));
            case "model", "model.entity", "model.strategy" -> Optional.of(union(CORE, ENGINE,
                    Set.of("simulations.core.model", "simulations.core.shared"), model, shared, JAVAFX_VALUE_TYPES));
            case "shared" -> Optional.of(union(CORE, ENGINE,
                    Set.of("simulations.core.shared"), modelSubPackages, JAVAFX_VALUE_TYPES));
            case "viewmodel" -> Optional.of(union(CORE, ENGINE, UI,
                    Set.of("simulations.core.model", "simulations.core.shared", "simulations.core.viewmodel"),
                    model, shared, JAVAFX));
            case "view" -> Optional.of(
                    union(CORE, ENGINE, UI, SIMULATIONS_CORE_LAYERS, model, shared, viewModel, JAVAFX));
            default -> Optional.empty();
        };
    }

    @Test
    void testProductionTypesAreFound() {
        assertFalse(dependenciesByType.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "simulations.core.SimulationFactory, simulations.conway.ConwayFactory",
            "core.AppResources, javafx.scene.image.Image",
            "simulations.core.view.SimulationMainView, simulations.core.SimulationShutdownHandle",
            "simulations.wator.model.WatorTerminationCondition, simulations.wator.model.entity.WatorEntity"
    })
    void testReferencedTypesAreFound(String typeName, String dependency) {
        Set<String> dependencies = dependenciesByType.getOrDefault(typeName, Set.of());

        // The last two types occur only in a method descriptor and only as a type argument
        assertTrue(dependencies.contains(dependency));
    }

    @Test
    void testEveryPackageIsCoveredByARule() {
        Set<String> uncoveredPackages = dependenciesByType.keySet().stream()
                .map(ArchitectureTest::toPackageName)
                .filter(packageName -> findAllowedDependencies(packageName).isEmpty())
                .collect(Collectors.toCollection(TreeSet::new));

        assertEquals(Set.of(), uncoveredPackages);
    }

    @Test
    void testProductionTypesUseOnlyAllowedDependencies() {
        List<String> violations = dependenciesByType.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .filter(dependency -> !isAllowed(entry.getKey(), dependency))
                        .map(dependency -> entry.getKey() + " must not use " + dependency))
                .toList();

        assertEquals(List.of(), violations);
    }

    @ParameterizedTest
    @CsvSource({
            "StartScreen, simulations.core.SimulationType",
            "simulations.core.SimulationFactory, simulations.conway.ConwayFactory",
            "simulations.core.view.AbstractMainView, simulations.core.SimulationShutdownHandle",
            "simulations.snake.shared.SnakeUserActionContext, simulations.snake.model.strategy.SnakeMoveStrategy",
            "simulations.conway.model.entity.ConwayEntity, javafx.scene.paint.Color",
            "simulations.conway.view.ConwayMainView, javafx.scene.layout.Region"
    })
    void testRulesAcceptAllowedDependencies(String typeName, String dependency) {
        assertTrue(isAllowed(typeName, dependency));
    }

    @ParameterizedTest
    @CsvSource({
            "core.AppLogger, EtpetssimLauncher",
            "core.AppLogger, engine.GridSize",
            "core.AppLogger, javafx.scene.paint.Color",
            "engine.GridSize, ui.FXStyleClasses",
            "engine.GridSize, engine.support.GridPatterns",
            "engine.GridSize, javafx.scene.paint.Color",
            "engine.support.GridPatterns, engine.executor.SimulationExecutor",
            "engine.executor.SimulationExecutor, engine.support.GridPatterns",
            "ui.FXStyleClasses, simulations.core.SimulationType",
            "StartScreen, simulations.conway.ConwayFactory",
            "simulations.core.SimulationType, simulations.conway.ConwayFactory",
            "simulations.core.SimulationFactory, simulations.conway.SnakeFactory",
            "simulations.core.SimulationFactory, simulations.conway.model.ConwayConfig",
            "simulations.core.model.SimulationConfig, ui.FXStyleClasses",
            "simulations.core.view.AbstractMainView, simulations.core.SimulationFactory",
            "simulations.conway.view.ConwayMainView, simulations.wator.view.WatorMainView",
            "simulations.conway.view.ConwayMainView, simulations.core.SimulationType",
            "simulations.conway.viewmodel.ConwayConfigViewModel, simulations.conway.view.ConwayMainView",
            "simulations.conway.model.ConwayConfig, simulations.conway.viewmodel.ConwayConfigViewModel",
            "simulations.conway.model.ConwayConfig, javafx.beans.property.ObjectProperty",
            "simulations.conway.shared.ConwayPatternChoice, simulations.conway.model.ConwayConfig"
    })
    void testRulesRejectForbiddenDependencies(String typeName, String dependency) {
        assertFalse(isAllowed(typeName, dependency));
    }

}
