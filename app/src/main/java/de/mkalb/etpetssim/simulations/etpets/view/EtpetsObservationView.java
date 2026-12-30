package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractObservationView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsAgentOverview;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsCell;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsStatistics;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetActionType;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceBase;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.text.NumberFormat;
import java.util.Optional;

/**
 * Observation view of Extraterrestrial pets.
 */
public final class EtpetsObservationView extends AbstractObservationView<EtpetsEntity, EtpetsCell, EtpetsStatistics> {

    private static final String ETPETS_OBSERVATION_AGE = "etpets.observation.age";
    private static final String ETPETS_OBSERVATION_CHILDREN = "etpets.observation.children";
    private static final String ETPETS_OBSERVATION_CURRENT_ENERGY = "etpets.observation.currentenergy";
    private static final String ETPETS_OBSERVATION_FOOD = "etpets.observation.food";
    private static final String ETPETS_OBSERVATION_INSECT_BITES = "etpets.observation.insectbites";
    private static final String ETPETS_OBSERVATION_LAST_ACTION = "etpets.observation.lastaction";
    private static final String ETPETS_OBSERVATION_LAST_ACTION_DIED = "etpets.observation.lastaction.died";
    private static final String ETPETS_OBSERVATION_LAST_ACTION_EAT = "etpets.observation.lastaction.eat";
    private static final String ETPETS_OBSERVATION_LAST_ACTION_MOVE = "etpets.observation.lastaction.move";
    private static final String ETPETS_OBSERVATION_LAST_ACTION_REPRODUCE = "etpets.observation.lastaction.reproduce";
    private static final String ETPETS_OBSERVATION_LAST_ACTION_WAIT = "etpets.observation.lastaction.wait";
    private static final String ETPETS_OBSERVATION_MAX_ENERGY = "etpets.observation.maxenergy";
    private static final String ETPETS_OBSERVATION_MAX_FOOD = "etpets.observation.maxfood";
    private static final String ETPETS_OBSERVATION_MOVEMENT_COST_MODIFIER = "etpets.observation.movementcostmodifier";
    private static final String ETPETS_OBSERVATION_PARENTS = "etpets.observation.parents";
    private static final String ETPETS_OBSERVATION_PET_ID = "etpets.observation.petid";
    private static final String ETPETS_OBSERVATION_PLANT_BITES = "etpets.observation.plantbites";
    private static final String ETPETS_OBSERVATION_REPRODUCTION_COOLDOWN = "etpets.observation.reproductioncooldown";
    private static final String ETPETS_OBSERVATION_REPRODUCTION_MIN_ENERGY =
            "etpets.observation.reproductionminenergy";
    private static final int FOOD_FRACTION_DIGITS = 1;
    private static final int MOVEMENT_COST_MODIFIER_FRACTION_DIGITS = 2;
    private static final String PARENT_ID_SEPARATOR = ", ";

    private final NumberFormat foodFormat;
    private final NumberFormat movementCostModifierFormat;
    private final Label petIdLabel = new Label();
    private final Label parentsLabel = new Label();
    private final Label childrenLabel = new Label();
    private final Label ageLabel = new Label();
    private final Label currentEnergyLabel = new Label();
    private final Label maxEnergyLabel = new Label();
    private final Label movementCostModifierLabel = new Label();
    private final Label reproductionMinEnergyLabel = new Label();
    private final Label reproductionCooldownLabel = new Label();
    private final Label lastActionLabel = new Label();
    private final Label plantBitesLabel = new Label();
    private final Label insectBitesLabel = new Label();
    private final Label foodLabel = new Label();
    private final Label maxFoodLabel = new Label();

    public EtpetsObservationView(ObservationViewModel<EtpetsEntity, EtpetsCell, EtpetsStatistics> viewModel,
                                 GridEntityDescriptorRegistry entityDescriptorRegistry) {
        super(viewModel, entityDescriptorRegistry);
        foodFormat = createFixedFractionFormat(FOOD_FRACTION_DIGITS);
        movementCostModifierFormat = createFixedFractionFormat(MOVEMENT_COST_MODIFIER_FRACTION_DIGITS);

        registerSelectedCellListener(viewModel.selectedGridCellProperty());
    }

    private static NumberFormat createFixedFractionFormat(int fractionDigits) {
        NumberFormat format = NumberFormat.getNumberInstance(AppLocalization.locale());
        format.setMinimumFractionDigits(fractionDigits);
        format.setMaximumFractionDigits(fractionDigits);
        return format;
    }

    private static String lastActionKey(PetActionType type) {
        return switch (type) {
            case EAT -> ETPETS_OBSERVATION_LAST_ACTION_EAT;
            case REPRODUCE -> ETPETS_OBSERVATION_LAST_ACTION_REPRODUCE;
            case MOVE -> ETPETS_OBSERVATION_LAST_ACTION_MOVE;
            case WAIT -> ETPETS_OBSERVATION_LAST_ACTION_WAIT;
        };
    }

    private static String formatLastAction(Pet pet) {
        // The last action of a dead pet is from the step before
        if (pet.isDead()) {
            return AppLocalization.getText(ETPETS_OBSERVATION_LAST_ACTION_DIED);
        }
        Pet.PetLastAction lastAction = pet.lastAction();
        return (lastAction != null) ? AppLocalization.getText(lastActionKey(lastAction.type())) : unknownValue();
    }

    private static String formatParents(@Nullable Long parentAId, @Nullable Long parentBId) {
        return ((parentAId != null) && (parentBId != null))
                ? (formatAgentId(parentAId) + PARENT_ID_SEPARATOR + formatAgentId(parentBId))
                : unknownValue();
    }

    @Override
    protected void handleSelectedGridCellChanged(@Nullable EtpetsCell gridCell) {
        super.handleSelectedGridCellChanged(gridCell);
        setUnknownValues(
                petIdLabel,
                parentsLabel,
                childrenLabel,
                ageLabel,
                currentEnergyLabel,
                maxEnergyLabel,
                movementCostModifierLabel,
                reproductionMinEnergyLabel,
                reproductionCooldownLabel,
                lastActionLabel,
                plantBitesLabel,
                insectBitesLabel,
                foodLabel,
                maxFoodLabel);

        if (gridCell != null) {
            switch (gridCell.agentEntity()) {
                case Pet pet -> updatePetLabels(pet);
                case PetEgg egg -> updatePetEggLabels(egg);
                case NoAgent _ -> {
                    // An empty agent layer keeps the unknown values.
                }
            }
            if (gridCell.resourceEntity() instanceof ResourceBase resource) {
                foodLabel.setText(formatFood(resource));
                maxFoodLabel.setText(foodFormat.format(resource.maxAmount()));
            }
        }
    }

    @Override
    protected Optional<String> formatCellTooltip(EtpetsCell gridCell) {
        return switch (gridCell.entity()) {
            case Pet pet -> formatCellTooltipText(gridCell,
                    formatCellTooltipLine(ETPETS_OBSERVATION_PET_ID, formatAgentId(pet.id())),
                    formatCellTooltipLine(ETPETS_OBSERVATION_AGE, formatAge(pet)),
                    formatCellTooltipLine(ETPETS_OBSERVATION_CURRENT_ENERGY, formatCurrentEnergy(pet)),
                    formatCellTooltipLine(ETPETS_OBSERVATION_LAST_ACTION, formatLastAction(pet)));
            case PetEgg egg -> formatCellTooltipText(gridCell,
                    formatCellTooltipLine(ETPETS_OBSERVATION_PET_ID, formatAgentId(egg.id())),
                    formatCellTooltipLine(ETPETS_OBSERVATION_PARENTS,
                            formatParents(egg.parentAId(), egg.parentBId())));
            case ResourceBase resource -> formatCellTooltipText(gridCell,
                    formatCellTooltipLine(ETPETS_OBSERVATION_FOOD, formatFood(resource)));
            default -> Optional.empty();
        };
    }

    @Override
    public Region buildObservationRegion() {
        Region statusSection = createStatusSection();
        Region gridSection = createGridSection();
        Region metricsSection = createGenericMetricSection(EtpetsStatistics.metrics());
        Region selectedCellSection = createExtendedSelectedCellSection(
                new String[]{
                        ETPETS_OBSERVATION_PET_ID,
                        ETPETS_OBSERVATION_PARENTS,
                        ETPETS_OBSERVATION_CHILDREN,
                        ETPETS_OBSERVATION_AGE,
                        ETPETS_OBSERVATION_CURRENT_ENERGY,
                        ETPETS_OBSERVATION_MAX_ENERGY,
                        ETPETS_OBSERVATION_MOVEMENT_COST_MODIFIER,
                        ETPETS_OBSERVATION_REPRODUCTION_MIN_ENERGY,
                        ETPETS_OBSERVATION_REPRODUCTION_COOLDOWN,
                        ETPETS_OBSERVATION_LAST_ACTION,
                        ETPETS_OBSERVATION_PLANT_BITES,
                        ETPETS_OBSERVATION_INSECT_BITES,
                        ETPETS_OBSERVATION_FOOD,
                        ETPETS_OBSERVATION_MAX_FOOD
                },
                new Label[]{
                        petIdLabel,
                        parentsLabel,
                        childrenLabel,
                        ageLabel,
                        currentEnergyLabel,
                        maxEnergyLabel,
                        movementCostModifierLabel,
                        reproductionMinEnergyLabel,
                        reproductionCooldownLabel,
                        lastActionLabel,
                        plantBitesLabel,
                        insectBitesLabel,
                        foodLabel,
                        maxFoodLabel
                }
        );

        return createObservationScrollPane(
                statusSection,
                gridSection,
                metricsSection,
                createChartSection(),
                createAgentOverviewSection(EtpetsAgentOverview.valueLabelKeys()),
                selectedCellSection
        );
    }

    private void updatePetLabels(Pet pet) {
        updateIdLabels(pet.id(), pet.parentAId(), pet.parentBId());
        setFormattedIntegerValue(childrenLabel, pet.childCount());
        ageLabel.setText(formatAge(pet));
        updateTraitLabels(pet.traits());
        currentEnergyLabel.setText(formatCurrentEnergy(pet));
        lastActionLabel.setText(formatLastAction(pet));
        setFormattedIntegerValue(plantBitesLabel, pet.plantBiteCount());
        setFormattedIntegerValue(insectBitesLabel, pet.insectBiteCount());
    }

    private void updatePetEggLabels(PetEgg egg) {
        // The traits of the future pet are fixed when the egg is laid.
        updateIdLabels(egg.id(), egg.parentAId(), egg.parentBId());
        updateTraitLabels(egg.petGenome().traits());
    }

    private void updateIdLabels(long id,
                                @Nullable Long parentAId,
                                @Nullable Long parentBId) {
        petIdLabel.setText(formatAgentId(id));
        parentsLabel.setText(formatParents(parentAId, parentBId));
    }

    private void updateTraitLabels(PetTraits traits) {
        setFormattedIntegerValue(maxEnergyLabel, traits.maxEnergy());
        movementCostModifierLabel.setText(movementCostModifierFormat.format(traits.movementCostModifier()));
        setFormattedIntegerValue(reproductionMinEnergyLabel, traits.reproductionMinEnergy());
        setFormattedIntegerValue(reproductionCooldownLabel, traits.reproductionCooldown());
    }

    private String formatAge(Pet pet) {
        return viewModel.getStatistics()
                .map(statistics -> formatInteger(pet.ageAtStepCount(statistics.stepCount())))
                .orElseGet(AbstractObservationView::unknownValue);
    }

    private String formatCurrentEnergy(Pet pet) {
        // A dead pet is shown for one step; its energy is meaningless
        return pet.isDead() ? unknownValue() : formatInteger(pet.currentEnergy());
    }

    private String formatFood(ResourceBase resource) {
        return foodFormat.format(resource.currentAmount());
    }

}
