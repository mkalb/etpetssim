package de.mkalb.etpetssim.simulations.sugar.model.entity;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import org.jspecify.annotations.Nullable;

/**
 * Entity descriptors for the Sugarscape simulation.
 *
 * <p>Provides visual and metadata specifications for terrain, sugar resources, and agents.
 */
public enum EntityDescriptors implements SpecBackedGridEntityDescriptorProvider {
    TERRAIN(
            SugarEntity.DESCRIPTOR_ID_TERRAIN,
            "sugar.entity.terrain.name",
            "sugar.entity.terrain.description",
            null,
            RgbaColor.parseHex("#453525"),
            null
    ),
    SUGAR(
            SugarEntity.DESCRIPTOR_ID_SUGAR,
            "sugar.entity.sugar.name",
            "sugar.entity.sugar.description",
            null,
            RgbaColor.parseHex("#D7BE13"),
            null
    ),
    AGENT(
            SugarEntity.DESCRIPTOR_ID_AGENT,
            "sugar.entity.agent.name",
            "sugar.entity.agent.description",
            null,
            RgbaColor.parseHex("#1B5ABA"),
            RgbaColor.parseHex("#DCDCDC")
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
