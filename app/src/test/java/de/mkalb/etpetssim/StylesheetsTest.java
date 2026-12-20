package de.mkalb.etpetssim;

import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.testsupport.ConstantTestSupport;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.css.CssParser;
import javafx.css.Rule;
import javafx.css.Selector;
import javafx.css.Stylesheet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.module.ModuleReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class StylesheetsTest {

    private static final String CLASS_FILE_SUFFIX = ".class";

    private static final Set<String> JAVAFX_STYLE_CLASSES = Set.of(
            "arrow",
            "arrow-button",
            "axis",
            "axis-label",
            "axis-minor-tick-mark",
            "axis-tick-mark",
            "box",
            "button",
            "button-bar",
            "chart-content",
            "chart-horizontal-grid-lines",
            "chart-horizontal-zero-line",
            "chart-legend",
            "chart-legend-item",
            "chart-legend-item-symbol",
            "chart-plot-background",
            "chart-series-line",
            "chart-title",
            "chart-vertical-grid-lines",
            "chart-vertical-zero-line",
            "column-header",
            "column-header-background",
            "combo-box-popup",
            "container",
            "content",
            "context-menu",
            "corner",
            "decrement-arrow",
            "decrement-arrow-button",
            "decrement-button",
            "default-color0",
            "default-color1",
            "default-color2",
            "default-color3",
            "dot",
            "filler",
            "focus-indicator",
            "header-panel",
            "headers-region",
            "increment-arrow",
            "increment-arrow-button",
            "increment-button",
            "label",
            "line",
            "list-cell",
            "list-view",
            "mark",
            "menu-item",
            "popup",
            "radio",
            "root",
            "scroll-bar",
            "scroll-pane",
            "separator-menu-item",
            "split-pane-divider",
            "tab",
            "tab-content-area",
            "tab-header-area",
            "tab-header-background",
            "tab-label",
            "tab-pane",
            "table-cell",
            "table-row-cell",
            "text-area",
            "text-field",
            "thumb",
            "title",
            "tooltip",
            "track",
            "viewport"
    );

    private static List<String> parseErrors;
    private static Set<String> selectorStyleClasses;
    private static Set<String> constantStyleClasses;

    @BeforeAll
    static void setUpBeforeAll() throws IOException {
        FXTestSupport.ensureStarted();

        List<String> resourceNames = listModuleResourceNames();
        parseErrors = new ArrayList<>();
        selectorStyleClasses = new TreeSet<>();
        for (String resourceName : resourceNames) {
            if (resourceName.matches("css/(?!test_).+\\.css")) {
                Stylesheet stylesheet = FXTestSupport.supplyAndWait(() -> parseStylesheet(resourceName));
                for (Rule rule : stylesheet.getRules()) {
                    for (Selector selector : rule.getSelectors()) {
                        selectorStyleClasses.addAll(selector.getStyleClassNames());
                    }
                }
            }
        }
        constantStyleClasses = resourceNames.stream()
                .filter(resourceName -> resourceName.endsWith("StyleClasses" + CLASS_FILE_SUFFIX))
                .map(StylesheetsTest::loadClass)
                .flatMap(type -> ConstantTestSupport.stringConstants(type).values().stream())
                .collect(Collectors.toSet());
    }

    private static List<String> listModuleResourceNames() throws IOException {
        Module module = StylesheetsTest.class.getModule();
        try (ModuleReader reader = module.getLayer().configuration().findModule(module.getName()).orElseThrow()
                .reference().open();
             Stream<String> resourceNames = reader.list()) {
            return resourceNames.sorted().toList();
        }
    }

    private static Stylesheet parseStylesheet(String resourceName) {
        URL url = AppResources.getResourceAsUrl(resourceName).orElseThrow();
        List<CssParser.ParseError> errors = CssParser.errorsProperty();
        int previousErrorCount = errors.size();
        try {
            Stylesheet stylesheet = new CssParser().parse(url);
            for (CssParser.ParseError error : errors.subList(previousErrorCount, errors.size())) {
                parseErrors.add(resourceName + ": " + error.getMessage());
            }
            return stylesheet;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Class<?> loadClass(String resourceName) {
        String className = resourceName.substring(0, resourceName.length() - CLASS_FILE_SUFFIX.length())
                .replace('/', '.');
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new AssertionError("Unable to load class: " + className, e);
        }
    }

    private static Set<String> difference(Collection<String> values, Collection<String> excludedValues) {
        Set<String> difference = new TreeSet<>(values);
        difference.removeAll(excludedValues);
        return difference;
    }

    @Test
    void testStylesheetsParseWithoutErrors() {
        assertEquals(List.of(), parseErrors);
    }

    @Test
    void testStyleClassConstantsAreUsedBySelectors() {
        assertEquals(Set.of(), difference(constantStyleClasses, selectorStyleClasses));
    }

    @Test
    void testSelectorStyleClassesHaveConstants() {
        Set<String> ownStyleClasses = difference(selectorStyleClasses, JAVAFX_STYLE_CLASSES);

        assertEquals(Set.of(), difference(ownStyleClasses, constantStyleClasses));
    }

    @Test
    void testJavaFxStyleClassesAreUsedBySelectors() {
        assertEquals(Set.of(), difference(JAVAFX_STYLE_CLASSES, selectorStyleClasses));
    }

}
