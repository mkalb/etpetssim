package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Values of a Sugarscape grid model that the statistics recount from the whole model.
 *
 * @param resourceCells          the number of cells with a sugar entity, also with amount 0
 * @param agentCells             the number of agents
 * @param totalSugar             the sum of the current sugar amounts of all cells
 * @param agentEnergyGiniPercent the Gini coefficient of the agent energy in percent, rounded to an integer
 */
record SugarCensus(int resourceCells, int agentCells, int totalSugar, int agentEnergyGiniPercent) {

    /**
     * Counts the values of the grid model.
     *
     * @param gridModel the grid model to count
     * @return the counted values
     */
    static SugarCensus from(SugarGridModel gridModel) {
        int resourceCells = 0;
        long totalSugar = 0L;
        for (GridCell<ResourceEntity> cell : gridModel.resourceModel().nonDefaultCells()) {
            if (cell.entity() instanceof Sugar sugar) {
                resourceCells++;
                totalSugar += sugar.currentAmount();
            }
        }
        List<Integer> agentEnergies = new ArrayList<>();
        for (GridCell<AgentEntity> cell : gridModel.agentModel().nonDefaultCells()) {
            if (cell.entity() instanceof Agent agent) {
                agentEnergies.add(agent.currentEnergy());
            }
        }
        return new SugarCensus(resourceCells, agentEnergies.size(), Math.toIntExact(totalSugar),
                computeGiniPercent(agentEnergies));
    }

    /**
     * Computes the Gini coefficient of non-negative values in percent, rounded to an integer.
     *
     * <p>The coefficient is {@code (2 * sum(i * x_i)) / (n * sum(x_i)) - (n + 1) / n} over the values {@code x_i}
     * sorted in ascending order with the rank {@code i} from {@code 1} to {@code n}.
     *
     * @param values the non-negative values; the list is not changed
     * @return the Gini coefficient from {@code 0} to {@code 100}; {@code 0} for no values or a sum of {@code 0}
     */
    static int computeGiniPercent(List<Integer> values) {
        List<Integer> sortedValues = new ArrayList<>(values);
        Collections.sort(sortedValues);
        int count = sortedValues.size();
        long sum = 0L;
        long rankWeightedSum = 0L;
        for (int i = 0; i < count; i++) {
            int value = sortedValues.get(i);
            sum += value;
            rankWeightedSum += (i + 1L) * value;
        }
        if (sum == 0L) {
            return 0;
        }
        double gini = ((2.0d * rankWeightedSum) / ((double) count * sum)) - ((count + 1.0d) / count);
        return Math.toIntExact(Math.round(gini * 100.0d));
    }

}
