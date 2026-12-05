package de.mkalb.etpetssim.simulations.sugar.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class NoResourceTest {

    @Test
    void testDescriptorId() {
        assertEquals(EntityDescriptors.TERRAIN.descriptorId(), NoResource.NO_RESOURCE.descriptorId());
    }

}
