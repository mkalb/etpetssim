package de.mkalb.etpetssim.simulations.rebounding.view;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractObservationView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingStatistics;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.Rebounder;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Observation view of the Rebound arena.
 */
public final class ReboundingObservationView
        extends AbstractObservationView<ReboundingEntity, GridCell<ReboundingEntity>, ReboundingStatistics> {

    private static final String REBOUNDING_OBSERVATION_DIRECTION = "rebounding.observation.direction";

    private final Label directionLabel = new Label();

    public ReboundingObservationView(ObservationViewModel<ReboundingEntity, GridCell<ReboundingEntity>,
                                             ReboundingStatistics> viewModel,
                                     GridEntityDescriptorRegistry entityDescriptorRegistry) {
        super(viewModel, entityDescriptorRegistry);

        registerSelectedCellListener(viewModel.selectedGridCellProperty());
    }

    @Override
    protected void handleSelectedGridCellChanged(@Nullable GridCell<ReboundingEntity> gridCell) {
        super.handleSelectedGridCellChanged(gridCell);
        setUnknownValues(directionLabel);

        if ((gridCell != null) && (gridCell.entity() instanceof Rebounder rebounder)) {
            directionLabel.setText(rebounder.direction().arrow());
        }
    }

    @Override
    protected Optional<String> formatCellTooltip(GridCell<ReboundingEntity> gridCell) {
        if (!(gridCell.entity() instanceof Rebounder rebounder)) {
            return Optional.empty();
        }
        return formatCellTooltipText(gridCell,
                formatCellTooltipLine(REBOUNDING_OBSERVATION_DIRECTION, rebounder.direction().arrow()));
    }

    @Override
    public Region buildObservationRegion() {
        Region statusSection = createStatusSection();
        Region gridSection = createGridSection();
        Region metricsSection = createGenericMetricSection(ReboundingStatistics.metrics());
        Region selectedCellSection = createExtendedSelectedCellSection(
                new String[]{
                        REBOUNDING_OBSERVATION_DIRECTION
                },
                new Label[]{
                        directionLabel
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
