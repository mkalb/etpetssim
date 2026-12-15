package de.mkalb.etpetssim;

import org.junit.jupiter.api.Test;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.Utf8Entry;
import java.lang.module.ModuleDescriptor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ApplicationModuleTest {

    private static final Set<String> EXPECTED_REQUIRED_MODULES =
            Set.of("java.base", "java.desktop", "java.logging", "javafx.controls", "org.jspecify");
    private static final String DESKTOP_MODULE = "java.desktop";
    private static final String IMAGEIO_PACKAGE = "javax.imageio";
    private static final String AWT_IMAGE_PACKAGE = "java.awt.image";
    private static final Pattern JDK_TYPE_PATTERN = Pattern.compile("(?:java|javax|sun|com/sun)/[\\w/$]+");

    private static Set<String> findReferencedPackages(ClassModel classModel) {
        Set<String> packageNames = new TreeSet<>();
        for (PoolEntry entry : classModel.constantPool()) {
            if (entry instanceof Utf8Entry utf8Entry) {
                packageNames.addAll(JDK_TYPE_PATTERN.matcher(utf8Entry.stringValue())
                        .results()
                        .map(MatchResult::group)
                        .map(ApplicationModuleTest::toPackageName)
                        .toList());
            }
        }
        return packageNames;
    }

    private static String toPackageName(String internalName) {
        return internalName.substring(0, Math.max(0, internalName.lastIndexOf('/'))).replace('/', '.');
    }

    private static boolean isAllowedDesktopPackage(String packageName) {
        return packageName.equals(AWT_IMAGE_PACKAGE)
                || packageName.equals(IMAGEIO_PACKAGE)
                || packageName.startsWith(IMAGEIO_PACKAGE + ".");
    }

    @Test
    void testModuleRequiresOnlyExpectedModules() {
        ModuleDescriptor descriptor = ApplicationModuleTest.class.getModule().getDescriptor();
        assertNotNull(descriptor, "Tests must run patched into the application module");

        Set<String> requiredModules = descriptor.requires().stream()
                .map(ModuleDescriptor.Requires::name)
                .collect(Collectors.toSet());

        assertEquals(EXPECTED_REQUIRED_MODULES, requiredModules);
    }

    @Test
    void testMainClassesUseOnlyAllowedDesktopPackages() throws Exception {
        Set<String> desktopPackages = ModuleLayer.boot().findModule(DESKTOP_MODULE).orElseThrow().getPackages();
        Path mainClassesDirectory =
                Path.of(EtpetssimLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Set<String> usedDesktopPackages = new TreeSet<>();
        List<String> violations = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(mainClassesDirectory)) {
            for (Path path : paths.filter(p -> p.getFileName().toString().endsWith(".class")).toList()) {
                ClassModel classModel = ClassFile.of().parse(path);
                for (String packageName : findReferencedPackages(classModel)) {
                    if (desktopPackages.contains(packageName)) {
                        usedDesktopPackages.add(packageName);
                        if (!isAllowedDesktopPackage(packageName)) {
                            violations.add(classModel.thisClass().asInternalName() + " must not use " + packageName);
                        }
                    }
                }
            }
        }

        // The image export uses javax.imageio, so an empty set would mean that the check finds nothing
        assertAll(
                () -> assertTrue(usedDesktopPackages.contains(IMAGEIO_PACKAGE)),
                () -> assertEquals(List.of(), violations)
        );
    }

}
