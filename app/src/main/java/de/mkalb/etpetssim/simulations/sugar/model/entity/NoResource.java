package de.mkalb.etpetssim.simulations.sugar.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntity;

/**
 * Represents the absence of a resource in the Sugarscape simulation.
 *
 * <p>This singleton enum is used as a placeholder when a cell does not contain any resource entity. It uses the
 * descriptor of the terrain, because a cell without sugar shows the bare terrain.
 */
public enum NoResource implements ResourceEntity, ConstantGridEntity {

    NO_RESOURCE;

    @Override
    public String descriptorId() {
        return SugarEntity.DESCRIPTOR_ID_TERRAIN;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

}
