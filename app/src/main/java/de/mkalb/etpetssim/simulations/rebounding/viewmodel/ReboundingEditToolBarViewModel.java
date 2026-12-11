package de.mkalb.etpetssim.simulations.rebounding.viewmodel;

import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.viewmodel.ConfigDependentChoices;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConfig;
import de.mkalb.etpetssim.simulations.rebounding.shared.ReboundingUserActionContext;

import java.util.Optional;

/**
 * Edit tool bar ViewModel of the Rebound Arena with the direction of new rebounders.
 */
public final class ReboundingEditToolBarViewModel {

    private final ConfigDependentChoices<CompassDirection> directionChoices = new ConfigDependentChoices<>();

    public ConfigDependentChoices<CompassDirection> directionChoices() {
        return directionChoices;
    }

    public void updateAvailableDirections(ReboundingConfig config) {
        directionChoices.updateAvailableChoices(
                CellNeighborhoods.directionRing(config.neighborhoodMode(), config.cellShape()));
    }

    public Optional<ReboundingUserActionContext.AddRebounder> resolveSelectedAddRebounderContext() {
        return Optional.ofNullable(directionChoices.getSelectedChoice())
                .map(ReboundingUserActionContext.AddRebounder::new);
    }

}
