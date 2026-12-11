package de.mkalb.etpetssim.simulations.conway.viewmodel;

import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.conway.model.ConwayPatterns;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayPatternChoice;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayUserActionContext;
import de.mkalb.etpetssim.simulations.core.viewmodel.ConfigDependentChoices;

import java.util.Optional;

/**
 * Edit tool bar ViewModel of Conway's Game of Life with the pattern choices available for the current configuration.
 */
public final class ConwayEditToolBarViewModel {

    private final ConfigDependentChoices<ConwayPatternChoice> patternChoices = new ConfigDependentChoices<>();

    public ConfigDependentChoices<ConwayPatternChoice> patternChoices() {
        return patternChoices;
    }

    public void updateAvailablePatternChoices(ConwayConfig config) {
        patternChoices.updateAvailableChoices(ConwayPatterns.availableChoices(config));
    }

    public Optional<ConwayUserActionContext.PlacePattern> resolveSelectedPatternContext() {
        return Optional.ofNullable(patternChoices.getSelectedChoice())
                .map(ConwayUserActionContext.PlacePattern::new);
    }

}
