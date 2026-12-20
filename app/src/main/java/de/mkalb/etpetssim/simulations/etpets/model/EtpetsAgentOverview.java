package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.etpets.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Rows and value columns of the agent overview of Extraterrestrial pets.
 */
public final class EtpetsAgentOverview {

    static final String STATUS_KEY_ALIVE = "etpets.observation.status.alive";
    static final String STATUS_KEY_DEAD = "etpets.observation.status.dead";
    static final String STATUS_KEY_EGG = "etpets.observation.status.egg";

    private static final List<String> VALUE_LABEL_KEYS = List.of(
            "etpets.observation.age",
            "etpets.observation.currentenergy");

    private EtpetsAgentOverview() {
    }

    /**
     * Returns the localization keys of the value columns.
     *
     * @return the unmodifiable keys in the order of {@link AgentOverviewRow#values()}
     */
    public static List<String> valueLabelKeys() {
        return VALUE_LABEL_KEYS;
    }

    /**
     * Creates one row for each pet, living or dead, and each egg on the grid.
     *
     * <p>The age and the energy of an egg and the energy of a dead pet are unknown.
     *
     * @param model     the grid model to read
     * @param stepCount the step count of the grid model
     * @return the rows sorted by ID
     */
    public static List<AgentOverviewRow> createRows(EtpetsGridModel model, int stepCount) {
        List<AgentOverviewRow> rows = new ArrayList<>();
        for (GridCell<AgentEntity> cell : model.agentModel().nonDefaultCells()) {
            switch (cell.entity()) {
                case Pet pet -> rows.add(new AgentOverviewRow(
                        pet.id(),
                        cell.coordinate(),
                        pet.isDead() ? STATUS_KEY_DEAD : STATUS_KEY_ALIVE,
                        Arrays.asList(pet.ageAtStepCount(stepCount), pet.isDead() ? null : pet.currentEnergy())));
                case PetEgg egg -> rows.add(new AgentOverviewRow(
                        egg.id(),
                        cell.coordinate(),
                        STATUS_KEY_EGG,
                        Arrays.asList(null, null)));
                case NoAgent _ -> {
                    // The default entity is never part of the non-default cells.
                }
            }
        }
        rows.sort(Comparator.comparingLong(AgentOverviewRow::id));
        return List.copyOf(rows);
    }

}
