package de.mkalb.etpetssim.simulations.wator.view;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractObservationView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.wator.model.WatorStatistics;
import de.mkalb.etpetssim.simulations.wator.model.entity.CreatureBase;
import de.mkalb.etpetssim.simulations.wator.model.entity.Shark;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Observation view of Wa-Tor.
 */
public final class WatorObservationView
        extends AbstractObservationView<WatorEntity, GridCell<WatorEntity>, WatorStatistics> {

    private static final String WATOR_OBSERVATION_AGE = "wator.observation.age";
    private static final String WATOR_OBSERVATION_ENERGY = "wator.observation.energy";
    private static final String WATOR_OBSERVATION_OFFSPRING = "wator.observation.offspring";

    private final Label ageLabel = new Label();
    private final Label energyLabel = new Label();
    private final Label offspringLabel = new Label();

    public WatorObservationView(ObservationViewModel<WatorEntity, GridCell<WatorEntity>,
                                        WatorStatistics> viewModel,
                                GridEntityDescriptorRegistry entityDescriptorRegistry) {
        super(viewModel, entityDescriptorRegistry);

        registerSelectedCellListener(viewModel.selectedGridCellProperty());
    }

    @Override
    protected void handleSelectedGridCellChanged(@Nullable GridCell<WatorEntity> gridCell) {
        super.handleSelectedGridCellChanged(gridCell);
        setUnknownValues(ageLabel, energyLabel, offspringLabel);

        if (gridCell != null) {
            Optional<WatorStatistics> statistics = viewModel.getStatistics();
            if (statistics.isPresent() && (gridCell.entity() instanceof CreatureBase creature)) {
                setFormattedIntegerValue(ageLabel, creature.ageAtStepCount(statistics.get().stepCount()));
                setFormattedIntegerValue(offspringLabel, creature.reproductionCount());
                if (creature instanceof Shark shark) {
                    setFormattedIntegerValue(energyLabel, shark.currentEnergy());
                }
            }
        }
    }

    @Override
    public Region buildObservationRegion() {
        Region statusSection = createStatusSection();
        Region gridSection = createGridSection();
        Region metricsSection = createGenericMetricSection(WatorStatistics.metrics());
        Region selectedCellSection = createExtendedSelectedCellSection(
                new String[]{
                        WATOR_OBSERVATION_AGE,
                        WATOR_OBSERVATION_ENERGY,
                        WATOR_OBSERVATION_OFFSPRING
                },
                new Label[]{
                        ageLabel,
                        energyLabel,
                        offspringLabel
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

}
