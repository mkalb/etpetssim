package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EntityRenderDescriptorTest {

    private static EntityRenderDescriptor createDescriptor(Color color, Color borderColor) {
        return new EntityRenderDescriptor(
                new GridEntityDescriptor("id", "Name", "Description", null, null, null), color, borderColor);
    }

    @Test
    void testColorOrFallback() {
        assertAll(
                () -> assertEquals(Color.GREEN, createDescriptor(Color.GREEN, Color.BLUE).colorOrFallback()),
                () -> assertEquals(Color.BLACK, createDescriptor(null, Color.BLUE).colorOrFallback())
        );
    }

    @Test
    void testBorderColorAsOptional() {
        assertAll(
                () -> assertEquals(Color.BLUE,
                        createDescriptor(Color.GREEN, Color.BLUE).borderColorAsOptional().orElseThrow()),
                () -> assertTrue(createDescriptor(Color.GREEN, null).borderColorAsOptional().isEmpty())
        );
    }

    @Test
    void testBorderColorOrFallback() {
        assertAll(
                () -> assertEquals(Color.BLUE, createDescriptor(Color.GREEN, Color.BLUE).borderColorOrFallback()),
                () -> assertEquals(Color.BLACK, createDescriptor(Color.GREEN, null).borderColorOrFallback())
        );
    }

}
