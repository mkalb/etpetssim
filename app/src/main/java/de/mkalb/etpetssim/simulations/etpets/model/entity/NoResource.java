package de.mkalb.etpetssim.simulations.etpets.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntity;

/**
 * Represents the absence of a resource in the Extraterrestrial pets simulation.
 *
 * <p>This singleton enum is used as a placeholder when a cell does not contain any resource entity.
 */
public enum NoResource implements ResourceEntity, ConstantGridEntity {

    NO_RESOURCE;

    @Override
    public String descriptorId() {
        return EtpetsEntity.DESCRIPTOR_ID_NO_RESOURCE;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

}
