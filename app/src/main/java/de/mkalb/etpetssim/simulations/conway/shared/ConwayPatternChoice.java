package de.mkalb.etpetssim.simulations.conway.shared;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.engine.support.GridPattern;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;

import java.util.function.Supplier;

/**
 * Pattern choice of Conway's Game of Life that the edit toolbar offers for placement on the grid.
 *
 * <p>The pattern is created on demand by the supplier; the availability rule decides for which cell shape,
 * neighborhood mode, and transition rules the pattern is offered.
 *
 * @param choiceId         stable identifier of the choice, distinct from {@code labelKey}
 * @param labelKey         localization key for the display text of the pattern
 * @param patternSupplier  supplier of the pattern
 * @param availabilityRule rule that decides whether the pattern is offered for a configuration
 */
public record ConwayPatternChoice(
        String choiceId,
        String labelKey,
        Supplier<GridPattern<ConwayEntity>> patternSupplier,
        AvailabilityRule availabilityRule) {

    /**
     * Creates a pattern choice.
     *
     * @throws IllegalArgumentException if {@code choiceId} or {@code labelKey} is blank, or if both are equal
     */
    public ConwayPatternChoice {
        if (choiceId.isBlank()) {
            throw new IllegalArgumentException("choiceId must not be blank, but was: \"" + choiceId + '"');
        }
        if (labelKey.isBlank()) {
            throw new IllegalArgumentException("labelKey must not be blank, but was: \"" + labelKey + '"');
        }
        if (choiceId.equals(labelKey)) {
            throw new IllegalArgumentException("choiceId must be different from labelKey, but was: " + choiceId);
        }
    }

    /**
     * Returns a new pattern from the supplier, normalized to the origin.
     *
     * @return normalized pattern; each call asks the supplier again
     */
    public GridPattern<ConwayEntity> pattern() {
        return patternSupplier.get().normalize();
    }

    public boolean isAvailableFor(CellShape cellShape,
                                  NeighborhoodMode neighborhoodMode,
                                  ConwayTransitionRules transitionRules) {
        return availabilityRule.isAvailable(cellShape, neighborhoodMode, transitionRules);
    }

    /**
     * Availability rule of a pattern choice of Conway's Game of Life.
     */
    @FunctionalInterface
    public interface AvailabilityRule {

        /**
         * Checks whether the pattern is offered for the given part of a configuration.
         *
         * @param cellShape        the cell shape of the grid
         * @param neighborhoodMode the neighborhood mode used for transition evaluation
         * @param transitionRules  the survive/birth rule set
         * @return {@code true} if the pattern is offered, otherwise {@code false}
         */
        boolean isAvailable(CellShape cellShape,
                            NeighborhoodMode neighborhoodMode,
                            ConwayTransitionRules transitionRules);

    }

}
