package de.mkalb.etpetssim.simulations.sugar.view;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractObservationView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.sugar.model.SugarCell;
import de.mkalb.etpetssim.simulations.sugar.model.SugarConfig;
import de.mkalb.etpetssim.simulations.sugar.model.SugarStatistics;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Observation view of Sugarscape.
 */
public final class SugarObservationView extends AbstractObservationView<SugarEntity, SugarCell, SugarStatistics> {

    private static final String SUGAR_OBSERVATION_AGE = "sugar.observation.age";
    private static final String SUGAR_OBSERVATION_CURRENT_AMOUNT = "sugar.observation.currentamount";
    private static final String SUGAR_OBSERVATION_CURRENT_ENERGY = "sugar.observation.currentenergy";
    private static final String SUGAR_OBSERVATION_MAX_AGE = "sugar.observation.maxage";
    private static final String SUGAR_OBSERVATION_MAX_AMOUNT = "sugar.observation.maxamount";
    private static final String SUGAR_OBSERVATION_METABOLISM_RATE = "sugar.observation.metabolismrate";
    private static final String SUGAR_OBSERVATION_VISION_RANGE = "sugar.observation.visionrange";

    private final Supplier<SugarConfig> currentConfig;
    private final Label currentEnergyLabel = new Label();
    private final Label ageLabel = new Label();
    private final Label maxAgeLabel = new Label();
    private final Label visionRangeLabel = new Label();
    private final Label metabolismRateLabel = new Label();
    private final Label currentAmountLabel = new Label();
    private final Label maxAmountLabel = new Label();

    /**
     * Creates the observation view.
     *
     * @param viewModel                the observation ViewModel
     * @param entityDescriptorRegistry the registry of the entity descriptors
     * @param currentConfig            the supplier of the config of the active simulation; called only while a cell is
     *                                 selected
     */
    public SugarObservationView(ObservationViewModel<SugarEntity, SugarCell, SugarStatistics> viewModel,
                                GridEntityDescriptorRegistry entityDescriptorRegistry,
                                Supplier<SugarConfig> currentConfig) {
        super(viewModel, entityDescriptorRegistry);
        this.currentConfig = currentConfig;

        registerSelectedCellListener(viewModel.selectedGridCellProperty());
    }

    @Override
    protected void handleSelectedGridCellChanged(@Nullable SugarCell gridCell) {
        super.handleSelectedGridCellChanged(gridCell);
        setUnknownValues(
                currentEnergyLabel,
                ageLabel,
                maxAgeLabel,
                visionRangeLabel,
                metabolismRateLabel,
                currentAmountLabel,
                maxAmountLabel);

        if (gridCell != null) {
            if (gridCell.agentEntity() instanceof Agent agent) {
                setFormattedIntegerValue(currentEnergyLabel, agent.currentEnergy());
                ageLabel.setText(formatAge(agent));
                // With permadeath, agents have no maximum age, so it stays unknown.
                if (currentConfig.get().deathMode() == SugarDeathMode.REPLACEMENT) {
                    setFormattedIntegerValue(maxAgeLabel, agent.maxAge());
                }
                setFormattedIntegerValue(visionRangeLabel, agent.visionRange());
                setFormattedIntegerValue(metabolismRateLabel, agent.metabolismRate());
            }
            if (gridCell.resourceEntity() instanceof Sugar sugar) {
                setFormattedIntegerValue(currentAmountLabel, sugar.currentAmount());
                setFormattedIntegerValue(maxAmountLabel, sugar.maxAmount());
            }
        }
    }

    @Override
    protected Optional<String> formatCellTooltip(SugarCell gridCell) {
        if (!(gridCell.agentEntity() instanceof Agent agent)) {
            return Optional.empty();
        }
        return formatCellTooltipText(gridCell,
                formatCellTooltipLine(SUGAR_OBSERVATION_CURRENT_ENERGY, formatInteger(agent.currentEnergy())),
                formatCellTooltipLine(SUGAR_OBSERVATION_AGE, formatAge(agent)),
                formatCellTooltipLine(SUGAR_OBSERVATION_VISION_RANGE, formatInteger(agent.visionRange())),
                formatCellTooltipLine(SUGAR_OBSERVATION_METABOLISM_RATE, formatInteger(agent.metabolismRate())));
    }

    @Override
    public Region buildObservationRegion() {
        Region statusSection = createStatusSection();
        Region gridSection = createGridSection();
        Region metricsSection = createGenericMetricSection(SugarStatistics.metrics());
        Region selectedCellSection = createExtendedSelectedCellSection(
                new String[]{
                        SUGAR_OBSERVATION_CURRENT_ENERGY,
                        SUGAR_OBSERVATION_AGE,
                        SUGAR_OBSERVATION_MAX_AGE,
                        SUGAR_OBSERVATION_VISION_RANGE,
                        SUGAR_OBSERVATION_METABOLISM_RATE,
                        SUGAR_OBSERVATION_CURRENT_AMOUNT,
                        SUGAR_OBSERVATION_MAX_AMOUNT
                },
                new Label[]{
                        currentEnergyLabel,
                        ageLabel,
                        maxAgeLabel,
                        visionRangeLabel,
                        metabolismRateLabel,
                        currentAmountLabel,
                        maxAmountLabel
                }
        );

        return createObservationScrollPane(
                statusSection,
                gridSection,
                metricsSection,
                createChartSection(),
                selectedCellSection
        );
    }

    private String formatAge(Agent agent) {
        return viewModel.getStatistics()
                .map(statistics -> formatInteger(agent.ageAtStepCount(statistics.stepCount())))
                .orElseGet(AbstractObservationView::unknownValue);
    }

}
