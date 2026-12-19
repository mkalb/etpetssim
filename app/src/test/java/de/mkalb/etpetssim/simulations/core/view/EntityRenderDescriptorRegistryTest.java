package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class EntityRenderDescriptorRegistryTest {

    private static final String ID_WITH_COLORS = "withColors";
    private static final String ID_WITHOUT_COLORS = "withoutColors";

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
    }

    private static GridEntityDescriptorRegistry createEntityDescriptorRegistry() {
        return GridEntityDescriptorRegistry.of(
                createProvider(ID_WITH_COLORS, RgbaColor.of(46, 139, 87), new RgbaColor(255, 69, 0, 0.5d)),
                createProvider(ID_WITHOUT_COLORS, null, null));
    }

    private static TestDescriptorProvider createProvider(String descriptorId, RgbaColor color,
                                                         RgbaColor borderColor) {
        return new TestDescriptorProvider(new GridEntityDescriptorSpec(descriptorId,
                "conway.entity.alive.name", "conway.entity.alive.description", null, color, borderColor));
    }

    @Test
    void testFrom() {
        GridEntityDescriptorRegistry entityRegistry = createEntityDescriptorRegistry();

        EntityRenderDescriptor descriptor = EntityRenderDescriptorRegistry.from(entityRegistry)
                .requireByDescriptorId(ID_WITH_COLORS);

        assertAll(
                () -> assertSame(entityRegistry.requireByDescriptorId(ID_WITH_COLORS), descriptor.entityDescriptor()),
                () -> assertEquals(Color.SEAGREEN, descriptor.color()),
                () -> assertEquals(Color.rgb(255, 69, 0, 0.5d), descriptor.borderColor())
        );
    }

    @Test
    void testFromKeepsMissingColors() {
        EntityRenderDescriptor descriptor = EntityRenderDescriptorRegistry.from(createEntityDescriptorRegistry())
                .requireByDescriptorId(ID_WITHOUT_COLORS);

        assertAll(
                () -> assertNull(descriptor.color()),
                () -> assertNull(descriptor.borderColor()),
                () -> assertEquals(Color.BLACK, descriptor.colorOrFallback()),
                () -> assertEquals(Color.BLACK, descriptor.borderColorOrFallback())
        );
    }

    @Test
    void testFindByDescriptorId() {
        EntityRenderDescriptorRegistry registry =
                EntityRenderDescriptorRegistry.from(createEntityDescriptorRegistry());

        assertEquals(Optional.of(registry.requireByDescriptorId(ID_WITH_COLORS)),
                registry.findByDescriptorId(ID_WITH_COLORS));
    }

    @Test
    void testFindByDescriptorIdReturnsEmptyForUnknownId() {
        EntityRenderDescriptorRegistry registry =
                EntityRenderDescriptorRegistry.from(createEntityDescriptorRegistry());

        assertTrue(registry.findByDescriptorId("missing").isEmpty());
    }

    @Test
    void testRequireByDescriptorIdReturnsSameInstance() {
        EntityRenderDescriptorRegistry registry =
                EntityRenderDescriptorRegistry.from(createEntityDescriptorRegistry());

        assertSame(registry.requireByDescriptorId(ID_WITH_COLORS), registry.requireByDescriptorId(ID_WITH_COLORS));
    }

    @Test
    void testRequireByDescriptorIdThrowsForUnknownId() {
        EntityRenderDescriptorRegistry registry =
                EntityRenderDescriptorRegistry.from(createEntityDescriptorRegistry());

        assertThrows(NoSuchElementException.class, () -> registry.requireByDescriptorId("missing"));
    }

    private record TestDescriptorProvider(GridEntityDescriptorSpec descriptorSpec)
            implements SpecBackedGridEntityDescriptorProvider {
    }

}
