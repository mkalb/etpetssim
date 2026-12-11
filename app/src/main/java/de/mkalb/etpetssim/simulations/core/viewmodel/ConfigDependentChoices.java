package de.mkalb.etpetssim.simulations.core.viewmodel;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Choice list of an edit toolbar ViewModel whose choices depend on the config (e.g., the directions of the cell shape),
 * with a {@code @Nullable} selection.
 *
 * <p>The selection is always {@code null} or an element of the choice list; values are compared with
 * {@link Object#equals(Object)}.
 *
 * @param <T> the choice type
 */
public final class ConfigDependentChoices<T> {

    private final ObservableList<T> availableChoices = FXCollections.observableArrayList();
    private final ObservableList<T> availableChoicesView =
            FXCollections.unmodifiableObservableList(availableChoices);
    private final ReadOnlyBooleanWrapper choicesAvailable = new ReadOnlyBooleanWrapper();
    private final ReadOnlyObjectWrapper<@Nullable T> selectedChoice = new ReadOnlyObjectWrapper<>();

    /**
     * Returns the available choices as an unmodifiable view.
     *
     * @return the available choices; empty while no choice fits the config
     */
    public ObservableList<T> availableChoices() {
        return availableChoicesView;
    }

    /**
     * Returns the property that says whether at least one choice fits the config, e.g., as the availability condition
     * of a {@link SimulationUserActionDescriptor}.
     *
     * @return the read-only property; always the same object
     */
    public ReadOnlyBooleanProperty choicesAvailableProperty() {
        return choicesAvailable.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<@Nullable T> selectedChoiceProperty() {
        return selectedChoice.getReadOnlyProperty();
    }

    /**
     * Returns the selected choice.
     *
     * @return the selected choice, or {@code null} if no choice is selected
     */
    public @Nullable T getSelectedChoice() {
        return selectedChoice.get();
    }

    /**
     * Selects the given choice if it is {@code null} or one of the available choices; otherwise, the selection stays
     * unchanged.
     *
     * @param choice the choice to select, or {@code null} to clear the selection
     */
    public void setSelectedChoice(@Nullable T choice) {
        if ((choice == null) || availableChoices.contains(choice)) {
            selectedChoice.set(choice);
        }
    }

    /**
     * Replaces the available choices, e.g., after a restart with a new config.
     *
     * <p>The selected choice stays selected if it is one of the new choices; otherwise, the first new choice is
     * selected, or {@code null} if the list is empty.
     *
     * @param choices the new available choices in display order
     */
    public void updateAvailableChoices(List<? extends T> choices) {
        // Resolve the selection before the list changes, because a bound combo box may clear it meanwhile.
        T newChoice = resolveSelectedChoice(choices);
        availableChoices.setAll(choices);
        selectedChoice.set(newChoice);
        choicesAvailable.set(!choices.isEmpty());
    }

    private @Nullable T resolveSelectedChoice(List<? extends T> choices) {
        T currentChoice = selectedChoice.get();
        if ((currentChoice != null) && choices.contains(currentChoice)) {
            return currentChoice;
        }
        return choices.isEmpty() ? null : choices.getFirst();
    }

}
