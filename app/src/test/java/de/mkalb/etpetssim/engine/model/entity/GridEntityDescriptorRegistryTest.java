package de.mkalb.etpetssim.engine.model.entity;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class GridEntityDescriptorRegistryTest {

    private static final GridEntityDescriptorProvider PROVIDER_A = new TestDescriptorProvider(
            "entity.a",
            "conway.entity.alive.name",
            "conway.entity.alive.description",
            null,
            RgbaColor.of(0, 128, 0),
            null
    );
    private static final GridEntityDescriptorProvider PROVIDER_B = new TestDescriptorProvider(
            "entity.b",
            "conway.entity.dead.name",
            "conway.entity.dead.description",
            "forest.entity.tree.emoji",
            RgbaColor.of(169, 169, 169),
            RgbaColor.of(128, 128, 128)
    );
    private static final GridEntityDescriptorProvider PROVIDER_B_REPLACEMENT = new TestDescriptorProvider(
            "entity.b",
            "conway.entity.alive.name",
            "conway.entity.alive.description",
            null,
            RgbaColor.of(0, 0, 0),
            RgbaColor.of(255, 255, 255)
    );

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
    }

    private static void assertRegisteredDescriptor(GridEntityDescriptorRegistry registry,
                                                   GridEntityDescriptorProvider provider) {
        GridEntityDescriptor descriptor = registry.requireByDescriptorId(provider.descriptorId());
        String expectedEmoji = Optional.ofNullable(provider.emojiKey())
                .map(AppLocalization::getText)
                .orElse(null);

        assertAll(
                () -> assertEquals(provider.descriptorId(), descriptor.descriptorId()),
                () -> assertEquals(AppLocalization.getText(provider.nameKey()), descriptor.name()),
                () -> assertEquals(AppLocalization.getText(provider.descriptionKey()), descriptor.description()),
                () -> assertEquals(expectedEmoji, descriptor.emoji()),
                () -> assertEquals(provider.color(), descriptor.color()),
                () -> assertEquals(provider.borderColor(), descriptor.borderColor())
        );
    }

    @Test
    void testOf() {
        GridEntityDescriptorRegistry registry = GridEntityDescriptorRegistry.of(PROVIDER_A, PROVIDER_B);

        assertRegisteredDescriptor(registry, PROVIDER_A);
        assertRegisteredDescriptor(registry, PROVIDER_B);
    }

    @Test
    void testOfKeepsLastProviderForSameDescriptorId() {
        GridEntityDescriptorRegistry registry = GridEntityDescriptorRegistry.of(PROVIDER_B, PROVIDER_B_REPLACEMENT);

        assertRegisteredDescriptor(registry, PROVIDER_B_REPLACEMENT);
    }

    @Test
    void testOfCollection() {
        GridEntityDescriptorRegistry registry =
                GridEntityDescriptorRegistry.ofCollection(List.of(PROVIDER_A, PROVIDER_B));

        assertRegisteredDescriptor(registry, PROVIDER_A);
        assertRegisteredDescriptor(registry, PROVIDER_B);
    }

    @Test
    void testDescriptors() {
        GridEntityDescriptorRegistry registry = GridEntityDescriptorRegistry.of(PROVIDER_A, PROVIDER_B);

        Collection<GridEntityDescriptor> descriptors = registry.descriptors();

        assertAll(
                () -> assertEquals(2, descriptors.size()),
                () -> assertEquals(
                        Set.of(registry.requireByDescriptorId(PROVIDER_A.descriptorId()),
                                registry.requireByDescriptorId(PROVIDER_B.descriptorId())),
                        Set.copyOf(descriptors)),
                () -> assertThrows(UnsupportedOperationException.class, descriptors::clear)
        );
    }

    @Test
    void testFindByDescriptorId() {
        GridEntityDescriptorRegistry registry = GridEntityDescriptorRegistry.of(PROVIDER_A);

        assertEquals(Optional.of(registry.requireByDescriptorId(PROVIDER_A.descriptorId())),
                registry.findByDescriptorId(PROVIDER_A.descriptorId()));
    }

    @Test
    void testFindByDescriptorIdReturnsEmptyForUnknownId() {
        GridEntityDescriptorRegistry registry = GridEntityDescriptorRegistry.of(PROVIDER_A);

        assertTrue(registry.findByDescriptorId("missing").isEmpty());
    }

    @Test
    void testRequireByDescriptorIdThrowsForUnknownId() {
        GridEntityDescriptorRegistry registry = GridEntityDescriptorRegistry.of();

        assertThrows(NoSuchElementException.class, () -> registry.requireByDescriptorId("missing"));
    }

    private record TestDescriptorProvider(
            String descriptorId,
            String nameKey,
            String descriptionKey,
            String emojiKey,
            RgbaColor color,
            RgbaColor borderColor
    ) implements GridEntityDescriptorProvider {
    }

}
