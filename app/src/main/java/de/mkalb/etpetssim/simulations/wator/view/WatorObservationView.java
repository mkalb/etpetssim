package de.mkalb.etpetssim.simulations.wator.view;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractObservationView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.wator.model.WatorStatistics;
import de.mkalb.etpetssim.simulations.wator.model.entity.CreatureBase;
import de.mkalb.etpetssim.simulations.wator.model.entity.Fish;
import de.mkalb.etpetssim.simulations.wator.model.entity.Shark;
import de.mkalb.etpetssim.simulations.wator.model.entity.TerrainConstant;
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
            if (gridCell.entity() instanceof CreatureBase creature) {
                ageLabel.setText(formatAge(creature));
                setFormattedIntegerValue(offspringLabel, creature.reproductionCount());
                if (creature instanceof Shark shark) {
                    setFormattedIntegerValue(energyLabel, shark.currentEnergy());
                }
            }
        }
    }

    @Override
    protected Optional<String> formatCellTooltip(GridCell<WatorEntity> gridCell) {
        return switch (gridCell.entity()) {
            case Shark shark -> formatCellTooltipText(gridCell,
                    formatCellTooltipLine(WATOR_OBSERVATION_AGE, formatAge(shark)),
                    formatCellTooltipLine(WATOR_OBSERVATION_ENERGY, formatInteger(shark.currentEnergy())),
                    formatCellTooltipLine(WATOR_OBSERVATION_OFFSPRING, formatInteger(shark.reproductionCount())));
            case Fish fish -> formatCellTooltipText(gridCell,
                    formatCellTooltipLine(WATOR_OBSERVATION_AGE, formatAge(fish)),
                    formatCellTooltipLine(WATOR_OBSERVATION_OFFSPRING, formatInteger(fish.reproductionCount())));
            case TerrainConstant _ -> Optional.empty();
        };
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

    private String formatAge(CreatureBase creature) {
        return viewModel.getStatistics()
                .map(statistics -> formatInteger(creature.ageAtStepCount(statistics.stepCount())))
                .orElseGet(AbstractObservationView::unknownValue);
    }

}
