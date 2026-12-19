package de.mkalb.etpetssim.simulations.langton.model.entity;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import org.jspecify.annotations.Nullable;

/**
 * Entity descriptor for the Langton's ant simulation.
 *
 * <p>Provides visual and metadata specifications for the ant entity.
 */
public enum EntityDescriptors implements SpecBackedGridEntityDescriptorProvider {
    ANT(
            LangtonEntity.DESCRIPTOR_ID_ANT,
            "langton.entity.ant.name",
            "langton.entity.ant.description",
            null,
            RgbaColor.parseHex("#ff0000"), // Red
            RgbaColor.parseHex("#000000") // Black
    );

    private final GridEntityDescriptorSpec spec;

    @SuppressWarnings("SameParameterValue")
    EntityDescriptors(String descriptorId,
                      String nameKey,
                      String descriptionKey,
                      @Nullable String emojiKey,
                      @Nullable RgbaColor color,
                      @Nullable RgbaColor borderColor) {
        spec = new GridEntityDescriptorSpec(
                descriptorId,
                nameKey,
                descriptionKey,
                emojiKey,
                color,
                borderColor);
    }

    @Override
    public GridEntityDescriptorSpec descriptorSpec() {
        return spec;
    }

}
