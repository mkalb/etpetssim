package de.mkalb.etpetssim.engine.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

final class SpecBackedGridEntityDescriptorProviderTest {

    private static final RgbaColor FILL_COLOR = RgbaColor.of(255, 0, 0);
    private static final RgbaColor BORDER_COLOR = RgbaColor.of(255, 165, 0);

    @Test
    void testDefaultAccessorsDelegateToDescriptorSpec() {
        GridEntityDescriptorSpec spec = new GridEntityDescriptorSpec(
                "entity-id",
                "name.key",
                "description.key",
                "emoji.key",
                FILL_COLOR,
                BORDER_COLOR
        );
        SpecBackedGridEntityDescriptorProvider provider = new TestSpecBackedProvider(spec);

        assertAll(
                () -> assertEquals("entity-id", provider.descriptorId()),
                () -> assertEquals("name.key", provider.nameKey()),
                () -> assertEquals("description.key", provider.descriptionKey()),
                () -> assertEquals("emoji.key", provider.emojiKey()),
                () -> assertEquals(FILL_COLOR, provider.color()),
                () -> assertEquals(BORDER_COLOR, provider.borderColor())
        );
    }

    @Test
    void testDefaultAccessorsReturnNullForUnsetOptionalValues() {
        GridEntityDescriptorSpec spec = new GridEntityDescriptorSpec(
                "entity-id",
                "name.key",
                "description.key",
                null,
                null,
                null
        );
        SpecBackedGridEntityDescriptorProvider provider = new TestSpecBackedProvider(spec);

        assertAll(
                () -> assertNull(provider.emojiKey()),
                () -> assertNull(provider.color()),
                () -> assertNull(provider.borderColor())
        );
    }

    private record TestSpecBackedProvider(GridEntityDescriptorSpec descriptorSpec)
            implements SpecBackedGridEntityDescriptorProvider {
    }

}
