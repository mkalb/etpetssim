package de.mkalb.etpetssim.simulations.etpets.model.entity;

/**
 * Contract for resource entities in the Extraterrestrial pets simulation.
 */
public sealed interface ResourceEntity extends EtpetsEntity
        permits NoResource, ResourceBase {
}
