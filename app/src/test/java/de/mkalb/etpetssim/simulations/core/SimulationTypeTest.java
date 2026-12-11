package de.mkalb.etpetssim.simulations.core;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppResources;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Stream;

import static de.mkalb.etpetssim.testsupport.LocalizationTestSupport.assertKeysInAllBundles;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class SimulationTypeTest {

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
    }

    @Test
    void testDeclarationOrder() {
        assertArrayEquals(
                new SimulationType[]{
                        SimulationType.ET_PETS,
                        SimulationType.WATOR,
                        SimulationType.SUGARSCAPE,
                        SimulationType.LANGTONS_ANT,
                        SimulationType.SNAKE,
                        SimulationType.REBOUND_ARENA,
                        SimulationType.CONWAYS_LIFE,
                        SimulationType.FOREST_FIRE,
                        SimulationType.SIMULATION_LAB
                },
                SimulationType.values()
        );
    }

    @Test
    void testTitleKey() {
        assertKeysInAllBundles(Arrays.stream(SimulationType.values()).map(SimulationType::titleKey).toList());
    }

    @Test
    void testSubtitleKey() {
        assertKeysInAllBundles(Arrays.stream(SimulationType.values()).map(SimulationType::subtitleKey).toList());
    }

    @Test
    void testUrlKey() {
        assertKeysInAllBundles(Arrays.stream(SimulationType.values()).map(SimulationType::urlKey).toList());
    }

    @ParameterizedTest
    @EnumSource(AppLocalization.CountryLocale.class)
    void testUrlKeyRefersToWikipediaOfLocale(AppLocalization.CountryLocale countryLocale) {
        Locale locale = countryLocale.countryLocale();
        ResourceBundle bundle = AppResources.getBundle(locale).orElseThrow();
        String wikipediaUrl = "https://" + locale.getLanguage() + ".wikipedia.org/";

        assertAll(Arrays.stream(SimulationType.values())
                .map(simulationType -> () -> {
                    String url = bundle.getString(simulationType.urlKey());
                    assertTrue(url.isEmpty() || url.startsWith(wikipediaUrl),
                            () -> simulationType.name() + ": " + url);
                }));
    }

    @Test
    void testDocFileNameMatchesSimulationDocs() throws IOException {
        List<String> linkedFileNames = Arrays.stream(SimulationType.values())
                .flatMap(simulationType -> simulationType.docFileName().stream())
                .sorted()
                .toList();

        try (Stream<Path> files = Files.list(Path.of(System.getProperty("simulationDocs.directory")))) {
            List<String> existingFileNames = files
                    .map(file -> file.getFileName().toString())
                    .filter(fileName -> fileName.endsWith(".md"))
                    .sorted()
                    .toList();
            assertEquals(existingFileNames, linkedFileNames);
        }
    }

    @Test
    void testDocFileNameIsEmptyOnlyForSimulationLab() {
        assertEquals(List.of(SimulationType.SIMULATION_LAB),
                Arrays.stream(SimulationType.values())
                        .filter(simulationType -> simulationType.docFileName().isEmpty())
                        .toList());
    }

    @Test
    void testFromCliArgument() {
        assertEquals(Optional.of(SimulationType.ET_PETS), SimulationType.fromCliArgument("etpets"));
        assertEquals(Optional.of(SimulationType.ET_PETS), SimulationType.fromCliArgument("ETPETS"));
        assertEquals(Optional.of(SimulationType.WATOR), SimulationType.fromCliArgument("wator"));
        assertEquals(Optional.of(SimulationType.WATOR), SimulationType.fromCliArgument("WA-TOR"));
        assertEquals(Optional.of(SimulationType.CONWAYS_LIFE), SimulationType.fromCliArgument("conway"));
        assertEquals(Optional.of(SimulationType.SIMULATION_LAB), SimulationType.fromCliArgument("lab"));

        assertEquals(Optional.empty(), SimulationType.fromCliArgument("start"));
        assertEquals(Optional.empty(), SimulationType.fromCliArgument("unknown"));
    }

    @Test
    void testCategory() {
        assertAll(
                () -> assertEquals(Optional.of(SimulationCategory.AGENT_AND_MOVEMENT_BASED_MODEL),
                        SimulationType.ET_PETS.category()),
                () -> assertEquals(Optional.of(SimulationCategory.AGENT_AND_MOVEMENT_BASED_MODEL),
                        SimulationType.WATOR.category()),
                () -> assertEquals(Optional.of(SimulationCategory.AGENT_AND_MOVEMENT_BASED_MODEL),
                        SimulationType.SUGARSCAPE.category()),
                () -> assertEquals(Optional.of(SimulationCategory.AGENT_AND_MOVEMENT_BASED_MODEL),
                        SimulationType.LANGTONS_ANT.category()),
                () -> assertEquals(Optional.of(SimulationCategory.AGENT_AND_MOVEMENT_BASED_MODEL),
                        SimulationType.SNAKE.category()),
                () -> assertEquals(Optional.of(SimulationCategory.AGENT_AND_MOVEMENT_BASED_MODEL),
                        SimulationType.REBOUND_ARENA.category()),
                () -> assertEquals(Optional.of(SimulationCategory.CELLULAR_AUTOMATON),
                        SimulationType.CONWAYS_LIFE.category()),
                () -> assertEquals(Optional.of(SimulationCategory.CELLULAR_AUTOMATON),
                        SimulationType.FOREST_FIRE.category()),
                () -> assertEquals(Optional.empty(), SimulationType.SIMULATION_LAB.category())
        );
    }

    @SuppressWarnings("SpellCheckingInspection")
    @Test
    void testCliArguments() {
        assertEquals(List.of("etpets"), SimulationType.ET_PETS.cliArguments());
        assertEquals(List.of("wator", "wa-tor"), SimulationType.WATOR.cliArguments());
        assertEquals(List.of("sugarscape", "sugar"), SimulationType.SUGARSCAPE.cliArguments());
        assertEquals(List.of("conwayslife", "conways-life", "conway", "conways", "life", "cgol"),
                SimulationType.CONWAYS_LIFE.cliArguments());
        assertEquals(List.of("langton", "langtonsant", "langtons-ant", "ant"),
                SimulationType.LANGTONS_ANT.cliArguments());
        assertEquals(List.of("forestfire", "forest-fire", "forest", "fire", "forestfiremodel"),
                SimulationType.FOREST_FIRE.cliArguments());
        assertEquals(List.of("snake", "snakes"), SimulationType.SNAKE.cliArguments());
        assertEquals(List.of("reboundarena", "rebound-arena", "reboundingentities", "rebounding-entities",
                        "rebounding-entity", "rebounding", "rebound", "rebounders"),
                SimulationType.REBOUND_ARENA.cliArguments());
        assertEquals(List.of("simulationlab", "lab"), SimulationType.SIMULATION_LAB.cliArguments());
    }

    @Test
    void testCliArgumentsReturnsUnmodifiableList() {
        assertThrows(UnsupportedOperationException.class, () -> SimulationType.ET_PETS.cliArguments().add("other"));
    }

    @Test
    void testCliArgumentsAreUniqueAndLowercase() {
        List<String> allArguments = Arrays.stream(SimulationType.values())
                .flatMap(simulationType -> simulationType.cliArguments().stream())
                .toList();
        assertAll(
                () -> assertEquals(allArguments.size(), Set.copyOf(allArguments).size()),
                () -> assertTrue(allArguments.stream()
                        .allMatch(argument -> argument.equals(argument.toLowerCase(Locale.ROOT))))
        );
    }

    @Test
    void testTitle() {
        for (SimulationType simulationType : SimulationType.values()) {
            assertFalse(simulationType.title().isBlank(), simulationType.name());
        }
    }

    @Test
    void testUri() {
        for (SimulationType simulationType : SimulationType.values()) {
            assertEquals(simulationType.url().isPresent(), simulationType.uri().isPresent(), simulationType.name());
        }
    }

    @Test
    void testCssUrl() {
        for (SimulationType simulationType : SimulationType.values()) {
            assertEquals(!simulationType.cssPath().isBlank(), simulationType.cssUrl().isPresent(),
                    simulationType.name());
        }
    }

}
