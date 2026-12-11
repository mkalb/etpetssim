package de.mkalb.etpetssim.simulations.langton.viewmodel;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.viewmodel.ConfigDependentChoices;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConfig;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonDirectionOptions;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonUserActionContext;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Edit tool bar ViewModel of Langton's Ant with the initial directions available for the current cell shape.
 */
public final class LangtonEditToolBarViewModel {

    private final ConfigDependentChoices<CompassDirection> directionChoices = new ConfigDependentChoices<>();

    public ConfigDependentChoices<CompassDirection> directionChoices() {
        return directionChoices;
    }

    public void updateAvailableDirections(LangtonConfig config) {
        directionChoices.updateAvailableChoices(
                LangtonDirectionOptions.selectableInitialDirections(config.cellShape()));
    }

    public Optional<LangtonUserActionContext.AddAnt> resolveSelectedAddAntContext(
            LangtonConfig config,
            @Nullable GridCoordinate selectedCoordinate) {
        return LangtonDirectionOptions.resolveInitialDirection(config.cellShape(), selectedCoordinate,
                        directionChoices.getSelectedChoice())
                .map(LangtonUserActionContext.AddAnt::new);
    }

}
