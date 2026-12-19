package de.mkalb.etpetssim.engine.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class GridEntityDescriptorTest {

    private static final RgbaColor FILL_COLOR = RgbaColor.of(0, 128, 0);
    private static final RgbaColor BORDER_COLOR = RgbaColor.of(0, 0, 255);

    private static GridEntityDescriptor createDescriptorWithValues() {
        return new GridEntityDescriptor(
                "id-1",
                "Wall",
                "An obstacle",
                "🙂",
                FILL_COLOR,
                BORDER_COLOR
        );
    }

    private static GridEntityDescriptor createDescriptorWithoutValues() {
        return new GridEntityDescriptor(
                "id-2",
                "Name",
                "Description",
                null,
                null,
                null
        );
    }

    @Test
    void testEmojiAsOptional() {
        assertAll(
                () -> assertEquals("🙂", createDescriptorWithValues().emojiAsOptional().orElseThrow()),
                () -> assertTrue(createDescriptorWithoutValues().emojiAsOptional().isEmpty())
        );
    }

    @Test
    void testColorAsOptional() {
        assertAll(
                () -> assertEquals(FILL_COLOR, createDescriptorWithValues().colorAsOptional().orElseThrow()),
                () -> assertTrue(createDescriptorWithoutValues().colorAsOptional().isEmpty())
        );
    }

    @Test
    void testBorderColorAsOptional() {
        assertAll(
                () -> assertEquals(BORDER_COLOR, createDescriptorWithValues().borderColorAsOptional().orElseThrow()),
                () -> assertTrue(createDescriptorWithoutValues().borderColorAsOptional().isEmpty())
        );
    }

    @Test
    void testToDisplayString() {
        assertEquals("[Wall]", createDescriptorWithValues().toDisplayString());
    }

}
