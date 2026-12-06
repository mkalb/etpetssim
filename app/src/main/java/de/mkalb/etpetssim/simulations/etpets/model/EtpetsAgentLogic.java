package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.EdgeBehaviorAction;
import de.mkalb.etpetssim.engine.neighborhood.EdgeBehaviorResult;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.engine.neighborhood.RadiusRingCell;
import de.mkalb.etpetssim.simulations.etpets.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetActionType;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceBase;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Trail;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.SequencedMap;
import java.util.Set;
import java.util.SortedMap;

/**
 * Agent phase of an ET Pets step: the life cycle of eggs and pets and the selection and execution of pet actions.
 */
public final class EtpetsAgentLogic {

    private static final Comparator<GridCell<AgentEntity>> AGENT_ORDERING_STRATEGY =
            Comparator.comparingInt(cell -> cell.entity().id());

    // Debug/log formatting
    private static final int DISPLAY_STRING_CAPACITY_HINT = 80;
    private static final String LOG_COMPONENT = "EtpetsAgentLogic";

    private EtpetsAgentLogic() {
    }

    /**
     * Applies the agent phase of one step to the grid model.
     *
     * <p>Eggs incubate and hatch into pets. Living pets lose energy, may die from energy depletion or age, and
     * otherwise perform the best-scored of their candidate actions (wait, move, eat, or reproduce); ties are broken at
     * random. Waiting, moving, eating, and hatching leave or reinforce a trail on the cell of the pet. The parents pay
     * the energy with which the child hatches when they lay the egg. A pet that dies stays on the grid for one step and
     * is removed in the next step.
     *
     * <p>Agents are processed in ascending id order of a snapshot taken at the start of the phase. The statistics are
     * updated once after all agents are processed.
     *
     * @param gridModel  the grid model whose agent, resource, and terrain layers are updated
     * @param config     the configuration with the rules of the mutation, the fertility, and the aging
     * @param random     the random source for mortality, scoring, and tie-breaking
     * @param idSequence the id source for new eggs and pets
     * @param stepIndex  the index of the current step
     * @param statistics the statistics to update with the changed cell counts
     */
    public static void apply(EtpetsGridModel gridModel,
                             EtpetsConfig config,
                             Random random,
                             EtpetsIdSequence idSequence,
                             int stepIndex,
                             EtpetsStatistics statistics) {
        int activePetCountChange = 0;
        int eggCountChange = 0;
        int cumulativePetDeathCountChange = 0;
        GridStructure structure = gridModel.structure();
        WritableGridModel<AgentEntity> agentModel = gridModel.agentModel();

        // Snapshot of all non-default agent cells, sorted by id to ensure deterministic processing order.
        List<GridCell<AgentEntity>> agentCells = agentModel.nonDefaultCells();
        agentCells.sort(AGENT_ORDERING_STRATEGY);

        for (GridCell<AgentEntity> cell : agentCells) {
            GridCoordinate currentCoordinate = cell.coordinate();
            AgentEntity entity = cell.entity();

            checkSnapshotEntity(agentModel, currentCoordinate, entity);

            if (entity instanceof PetEgg egg) {
                egg.decrementIncubationRemaining();
                if (egg.incubationRemaining() < EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN) {
                    Pet newPet = hatchEgg(egg, stepIndex, idSequence);
                    agentModel.setEntity(currentCoordinate, newPet);
                    updateTrailAtCoordinate(gridModel, currentCoordinate);
                    eggCountChange--;
                    activePetCountChange++;
                    logEggHatched(egg, newPet, currentCoordinate);
                }
            } else if (entity instanceof Pet pet) {
                // Death-check: remove pets already marked dead from the previous step.
                if (pet.isDead()) {
                    agentModel.setEntityToDefault(currentCoordinate);
                    continue;
                }

                // Passive energy loss and reproduction cooldown decrement.
                pet.adjustEnergy(-EtpetsBalance.PET_STEP_ENERGY_LOSS);
                pet.decrementReproductionCooldownRemaining();

                boolean petDied = false;
                if (pet.currentEnergy() < EtpetsBalance.PET_CURRENT_ENERGY_MIN) {
                    logPetDiedFromEnergyDepletion(pet, currentCoordinate);
                    petDied = true;
                } else {
                    double ageMortalityChance = computeAgeMortalityChance(pet, stepIndex, config.agingEffectsAge());
                    if ((ageMortalityChance > 0.0d) && (random.nextDouble() < ageMortalityChance)) {
                        logPetDiedFromAgeMortality(pet, currentCoordinate, ageMortalityChance);
                        petDied = true;
                    }
                }
                if (petDied) {
                    pet.die();
                    cumulativePetDeathCountChange++;
                    activePetCountChange--;
                    continue; // Stays on grid for exactly 1 visual step.
                }

                ActionEffect effect = selectAndApplyAction(
                        pet,
                        currentCoordinate,
                        gridModel,
                        config,
                        structure,
                        stepIndex,
                        random,
                        idSequence);
                eggCountChange += effect.eggCountDelta();
            }
        }

        statistics.adjustActivePetCells(activePetCountChange);
        statistics.adjustEggCells(eggCountChange);
        statistics.adjustCumulativePetDeathCount(cumulativePetDeathCountChange);
    }

    /**
     * Computes the energy cost of one move, rounded at random so that its expected value equals the modifier.
     *
     * <p>The cost is the integer part of the modifier, plus 1 with the probability of its fractional part (e.g., 1.3:
     * cost 1, or 2 with a chance of 30%).
     *
     * @param movementCostModifier the non-negative movement cost modifier of the pet
     * @param random               the random source for the rounding
     * @return the non-negative energy cost of the move
     */
    static int computeMovementCost(double movementCostModifier,
                                   Random random) {
        int integerPart = (int) Math.floor(movementCostModifier);
        double fractionalPart = movementCostModifier - integerPart;
        // A whole modifier needs no random draw; the early return keeps the random sequence of a seed stable.
        if (fractionalPart == 0.0d) {
            return integerPart;
        }
        return (random.nextDouble() < fractionalPart) ? (integerPart + 1) : integerPart;
    }

    @SuppressWarnings("ObjectEquality")
    private static void checkSnapshotEntity(WritableGridModel<AgentEntity> agentModel,
                                            GridCoordinate coordinate,
                                            AgentEntity snapshotEntity) {
        AgentEntity currentEntity = agentModel.getEntity(coordinate);
        if (currentEntity != snapshotEntity) {
            throw new IllegalStateException("Unable to process agent: snapshot entity mismatch, coordinate="
                    + coordinate.toDisplayString()
                    + ", expected=" + snapshotEntity.toDisplayString()
                    + ", actual=" + currentEntity.toDisplayString());
        }
    }

    @SuppressWarnings("CommentedOutCode")
    private static ActionEffect selectAndApplyAction(Pet pet,
                                                     GridCoordinate currentCoordinate,
                                                     EtpetsGridModel gridModel,
                                                     EtpetsConfig config,
                                                     GridStructure structure,
                                                     int stepIndex,
                                                     Random random,
                                                     EtpetsIdSequence idSequence) {
        List<ActionCandidate> actionCandidates = collectActionCandidates(
                pet,
                currentCoordinate,
                gridModel,
                config,
                structure,
                stepIndex,
                random);

        ActionCandidate selectedAction = pickBestCandidate(actionCandidates, random);

        // AppLogger.infof("Pet %s at %s has %d action candidates: %s. Selected: %s",
        //         pet.toDisplayString(),
        //         currentCoordinate.toDisplayString(),
        //         actionCandidates.size(),
        //         formatActionCandidates(actionCandidates),
        //         formatActionCandidate(selectedAction));

        return applyActionCandidate(
                selectedAction,
                pet,
                currentCoordinate,
                gridModel,
                config,
                stepIndex,
                random,
                idSequence);
    }

    private static List<ActionCandidate> collectActionCandidates(Pet pet,
                                                                 GridCoordinate currentCoordinate,
                                                                 EtpetsGridModel gridModel,
                                                                 EtpetsConfig config,
                                                                 GridStructure structure,
                                                                 int stepIndex,
                                                                 Random random) {
        int fertilityAge = config.fertilityAge();
        SortedMap<Integer, SortedMap<GridCoordinate, RadiusRingCell<EtpetsCell>>> neighborhoodCellsByRing =
                CellNeighborhoods.cellsByRadiusRings(currentCoordinate,
                        NeighborhoodMode.EDGES_ONLY,
                        structure,
                        2,
                        c -> EtpetsCell.from(gridModel, c));

        boolean canSelfReproduce = pet.isReproductionEligibleByState(stepIndex, fertilityAge);

        // Pass 1: Ring 2 -> determine which ring-1 cells gain look-ahead score bonuses.
        Set<GridCoordinate> ring1HasResourceBonus = new HashSet<>();
        Set<GridCoordinate> ring1HasPartnerBonus = new HashSet<>();
        SortedMap<GridCoordinate, RadiusRingCell<EtpetsCell>> ring2Cells =
                neighborhoodCellsByRing.getOrDefault(2, Collections.emptySortedMap());
        for (RadiusRingCell<EtpetsCell> ring2Cell : ring2Cells.values()) {
            EtpetsCell cell = ring2Cell.cell();
            if (toConsumableResource(cell.resourceEntity()).isPresent()) {
                ring1HasResourceBonus.addAll(ring2Cell.reachedFromPreviousRing());
            }
            if (canSelfReproduce && isValidReproductionPartner(pet, cell, stepIndex, fertilityAge)) {
                ring1HasPartnerBonus.addAll(ring2Cell.reachedFromPreviousRing());
            }
        }

        List<ActionCandidate> candidates = new ArrayList<>();

        // Pass 2: Ring 1 -> score and create MOVE candidates;
        //         collect EAT/REPRODUCE data for ring 0.
        SequencedMap<GridCoordinate, ResourceBase> ring0Consumables = new LinkedHashMap<>();
        List<ReproductionOption> ring0ReproductionOptions = new ArrayList<>();
        Set<GridCoordinate> ring1HasLowMobilityPenalty = new HashSet<>();
        Set<GridCoordinate> ring1HasCrowdingPenalty = new HashSet<>();
        SortedMap<GridCoordinate, RadiusRingCell<EtpetsCell>> ring1Cells =
                neighborhoodCellsByRing.getOrDefault(1, Collections.emptySortedMap());
        for (RadiusRingCell<EtpetsCell> ring1Cell : ring1Cells.values()) {
            EtpetsCell cell = ring1Cell.cell();
            GridCoordinate coordinate = ring1Cell.coordinate();

            // EAT candidates adjacent to the current position (ring 0).
            toConsumableResource(cell.resourceEntity())
                    .ifPresent(resource -> ring0Consumables.put(coordinate, resource));

            // REPRODUCE candidates adjacent to the current position (ring 0).
            if (canSelfReproduce && isValidReproductionPartner(pet, cell, stepIndex, fertilityAge)) {
                findEggPlacementCoordinate(structure, coordinate, ring1Cells, random)
                        .ifPresent(eggCoordinate -> ring0ReproductionOptions.add(
                                new ReproductionOption(cell, eggCoordinate)));
            }

            // MOVE candidates: only walkable ring-1 cells.
            if (cell.isWalkable()) {
                List<GridCoordinate> neighborCoordinates = computeValidNeighborCoordinates(structure, coordinate);
                if (hasLowMobilityPenalty(gridModel, neighborCoordinates)) {
                    ring1HasLowMobilityPenalty.add(coordinate);
                }
                if (hasCrowdingPenalty(gridModel, neighborCoordinates)) {
                    ring1HasCrowdingPenalty.add(coordinate);
                }

                int moveScore = computeMoveScore(
                        pet,
                        coordinate,
                        cell,
                        ring1HasResourceBonus,
                        ring1HasPartnerBonus,
                        ring1HasLowMobilityPenalty,
                        ring1HasCrowdingPenalty,
                        random);
                candidates.add(new ActionCandidate(PetActionType.MOVE, moveScore,
                        coordinate, coordinate, null));
            }
        }

        // Pass 3: Ring 0 (current position) -> score and create WAIT / EAT / REPRODUCE candidates.

        // WAIT (always available as fallback)
        int waitScore = computeWaitScore(pet, stepIndex, config.agingEffectsAge(), random);
        candidates.add(new ActionCandidate(PetActionType.WAIT, waitScore,
                currentCoordinate, currentCoordinate, null));

        // REPRODUCE (the options exist only if the pet can reproduce)
        for (ReproductionOption option : ring0ReproductionOptions) {
            int reproduceScore = computeReproduceScore(
                    pet,
                    option.partnerCell());
            candidates.add(new ActionCandidate(PetActionType.REPRODUCE, reproduceScore,
                    currentCoordinate, option.partnerCell().coordinate(), option.eggCoordinate()));
        }

        // EAT
        if (pet.canEat()) {
            for (Map.Entry<GridCoordinate, ResourceBase> consumable : ring0Consumables.entrySet()) {
                int eatScore = computeEatScore(
                        pet,
                        consumable.getValue(),
                        stepIndex);
                candidates.add(new ActionCandidate(PetActionType.EAT, eatScore,
                        currentCoordinate, consumable.getKey(), null));
            }
        }

        return candidates;
    }

    private static ActionCandidate pickBestCandidate(Collection<ActionCandidate> actionCandidates,
                                                     Random random) {
        int maxScore = actionCandidates.stream()
                .mapToInt(ActionCandidate::score)
                .max()
                .orElseThrow();
        List<ActionCandidate> topCandidates = actionCandidates.stream()
                .filter(candidate -> candidate.score() == maxScore)
                .toList();

        // The early return without a tie consumes no random value and keeps the random sequence of a seed stable.
        if (topCandidates.size() == 1) {
            return topCandidates.getFirst();
        }
        return topCandidates.get(random.nextInt(topCandidates.size()));
    }

    private static ActionEffect applyActionCandidate(ActionCandidate actionCandidate,
                                                     Pet pet,
                                                     GridCoordinate currentCoordinate,
                                                     EtpetsGridModel gridModel,
                                                     EtpetsConfig config,
                                                     int stepIndex,
                                                     Random random,
                                                     EtpetsIdSequence idSequence) {
        pet.recordLastAction(actionCandidate.type(), actionCandidate.score());
        return switch (actionCandidate.type()) {
            case WAIT -> applyWaitAction(currentCoordinate, gridModel);
            case MOVE -> applyMoveAction(pet, currentCoordinate, actionCandidate.moveTarget(), gridModel, random);
            case EAT -> applyEatAction(actionCandidate, pet, currentCoordinate, actionCandidate.interactionTarget(),
                    gridModel);
            case REPRODUCE ->
                    applyReproduceAction(actionCandidate, pet, gridModel, config, stepIndex, random, idSequence);
        };
    }

    private static ActionEffect applyWaitAction(GridCoordinate petCoordinate,
                                                EtpetsGridModel gridModel) {
        updateTrailAtCoordinate(gridModel, petCoordinate);

        return ActionEffect.none();
    }

    private static ActionEffect applyMoveAction(Pet pet,
                                                GridCoordinate fromCoordinate,
                                                GridCoordinate toCoordinate,
                                                EtpetsGridModel gridModel,
                                                Random random) {
        pet.adjustEnergy(-computeMovementCost(pet.traits().movementCostModifier(), random));

        pet.recordMoveFrom(fromCoordinate);
        gridModel.agentModel().setEntityToDefault(fromCoordinate);
        gridModel.agentModel().setEntity(toCoordinate, pet);

        updateTrailAtCoordinate(gridModel, toCoordinate);

        return ActionEffect.none();
    }

    private static ActionEffect applyEatAction(ActionCandidate actionCandidate,
                                               Pet pet,
                                               GridCoordinate petCoordinate,
                                               GridCoordinate resourceCoordinate,
                                               EtpetsGridModel gridModel) {
        if (!(gridModel.resourceModel().getEntity(resourceCoordinate) instanceof ResourceBase resource)
                || !resource.canConsume()) {
            throw new IllegalStateException("Unable to apply EAT action: resource is missing or not consumable, "
                    + "actionCandidate=" + actionCandidate);
        }

        resource.consume();
        pet.adjustEnergy(resource.energyGainPerAct());
        updateTrailAtCoordinate(gridModel, petCoordinate);

        return ActionEffect.none();
    }

    private static ActionEffect applyReproduceAction(ActionCandidate actionCandidate,
                                                     Pet pet,
                                                     EtpetsGridModel gridModel,
                                                     EtpetsConfig config,
                                                     int stepIndex,
                                                     Random random,
                                                     EtpetsIdSequence idSequence) {
        if (!(gridModel.agentModel().getEntity(actionCandidate.interactionTarget()) instanceof Pet partnerPet)
                || !canReproduce(pet, partnerPet, stepIndex, config.fertilityAge())) {
            throw new IllegalStateException("Unable to apply REPRODUCE action: partner is missing or cannot reproduce, "
                    + "actionCandidate=" + actionCandidate);
        }

        if (!(actionCandidate.eggTarget() instanceof GridCoordinate eggCoordinate)
                || !EtpetsCell.from(gridModel, eggCoordinate).isWalkable()) {
            throw new IllegalStateException("Unable to apply REPRODUCE action: egg target is missing or not walkable, "
                    + "actionCandidate=" + actionCandidate);
        }

        PetGenome genome = PetGenome.fromParents(
                pet.traitsGenome(),
                partnerPet.traitsGenome(),
                random,
                config.mutationChancePerTrait(),
                EtpetsBalance.PET_GENOME_MUTATION_DELTA
        );

        int parentAId = Math.min(pet.id(), partnerPet.id());
        int parentBId = Math.max(pet.id(), partnerPet.id());

        PetEgg egg = new PetEgg(
                idSequence.next(),
                parentAId,
                parentBId,
                genome,
                stepIndex,
                EtpetsBalance.PET_EGG_INCUBATION_REMAINING_DEFAULT
        );
        gridModel.agentModel().setEntity(eggCoordinate, egg);

        // The parents pay the birth energy of the child together; the acting pet pays the larger half.
        int birthEnergy = computeBirthEnergy(genome.traits());
        int partnerShare = birthEnergy / 2;
        pet.adjustEnergy(-(birthEnergy - partnerShare));
        partnerPet.adjustEnergy(-partnerShare);

        pet.resetReproductionCooldown();
        partnerPet.resetReproductionCooldown();

        return new ActionEffect(1);
    }

    private static int computeMoveScore(Pet pet,
                                        GridCoordinate coordinate,
                                        EtpetsCell cell,
                                        Set<GridCoordinate> ring1HasResourceBonus,
                                        Set<GridCoordinate> ring1HasPartnerBonus,
                                        Set<GridCoordinate> ring1HasLowMobilityPenalty,
                                        Set<GridCoordinate> ring1HasCrowdingPenalty,
                                        Random random) {
        double energyRatio = EtpetsScoreMath.clampToUnitRange((double) pet.currentEnergy() / pet.traits().maxEnergy());
        boolean isGroundWithoutTrail = false;
        int trailIntensity = 0;
        TerrainEntity terrain = cell.terrainEntity();
        if (terrain instanceof Trail trail) {
            trailIntensity = trail.intensity();
        } else if (terrain == TerrainConstant.GROUND) {
            isGroundWithoutTrail = true;
        }
        boolean hasOscillationHistoryMatch = pet.hasCoordinateInMovementHistory(coordinate);

        double rawScore = EtpetsScoreMath.computeRawMoveScore(
                energyRatio,
                pet.traits().movementCostModifier(),
                ring1HasResourceBonus.contains(coordinate),
                ring1HasPartnerBonus.contains(coordinate),
                ring1HasLowMobilityPenalty.contains(coordinate),
                ring1HasCrowdingPenalty.contains(coordinate),
                isGroundWithoutTrail,
                trailIntensity,
                hasOscillationHistoryMatch);

        // Rare exploration spike on fresh ground to help break local movement loops.
        if (isGroundWithoutTrail
                && (rawScore > EtpetsBalance.PET_MOVE_SCORE_BASE)
                && (random.nextDouble() < EtpetsBalance.PET_MOVE_EXPLORATION_SPIKE_CHANCE)) {
            rawScore *= EtpetsBalance.PET_MOVE_EXPLORATION_SPIKE_MULTIPLIER;
        }

        int roundedScore = Math.toIntExact(Math.round(rawScore));
        return Math.clamp(roundedScore,
                EtpetsBalance.PET_MOVE_SCORE_MIN,
                EtpetsBalance.PET_MOVE_SCORE_MAX);
    }

    private static int computeWaitScore(Pet pet,
                                        int stepIndex,
                                        int agingEffectsAge,
                                        Random random) {
        if (!pet.hasReachedAgingEffectsAge(stepIndex, agingEffectsAge)) {
            return 0;
        }

        int agingSteps = pet.agingStepsAtStepIndex(stepIndex, agingEffectsAge);
        double rawWaitChance = EtpetsBalance.PET_AGING_WAIT_CHANCE_BASE
                + (agingSteps * EtpetsBalance.PET_AGING_WAIT_CHANCE_INCREASE_PER_STEP);
        double waitChance = Math.clamp(rawWaitChance, 0.0d, EtpetsBalance.PET_AGING_WAIT_CHANCE_MAX);
        if (random.nextDouble() >= waitChance) {
            return 0;
        }

        int rawWaitScore = 1 + (agingSteps / EtpetsBalance.PET_AGING_WAIT_SCORE_INCREASE_STEP_SPAN);
        return Math.clamp(rawWaitScore, 1, EtpetsBalance.PET_AGING_WAIT_SCORE_MAX);
    }

    private static int computeReproduceScore(Pet pet,
                                             EtpetsCell partnerCell) {
        if (!(partnerCell.agentEntity() instanceof Pet partnerPet)) {
            throw new IllegalStateException("partnerCell must contain a Pet agent, but was: "
                    + partnerCell.agentEntity());
        }

        double petQualityScore = pet.traits().genomeQualityScore();
        double partnerQualityScore = partnerPet.traits().genomeQualityScore();

        double rawScore = EtpetsScoreMath.computeRawReproduceScore(
                petQualityScore,
                partnerQualityScore);
        int roundedScore = Math.toIntExact(Math.round(rawScore));
        return Math.clamp(roundedScore,
                EtpetsBalance.PET_REPRODUCTION_SCORE_MIN,
                EtpetsBalance.PET_REPRODUCTION_SCORE_MAX);
    }

    private static int computeEatScore(Pet pet,
                                       ResourceBase resource,
                                       int stepIndex) {
        int currentEnergy = pet.currentEnergy();
        int maxEnergy = pet.traits().maxEnergy();
        int resourceGain = resource.energyGainPerAct();
        int age = pet.ageAtStepIndex(stepIndex);

        double rawScore = EtpetsScoreMath.computeRawEatScore(
                currentEnergy,
                maxEnergy,
                resourceGain,
                age);
        int roundedScore = Math.toIntExact(Math.round(rawScore));
        return Math.clamp(roundedScore,
                EtpetsBalance.PET_EAT_SCORE_MIN,
                EtpetsBalance.PET_EAT_SCORE_MAX);
    }

    private static double computeAgeMortalityChance(Pet pet,
                                                    int stepIndex,
                                                    int agingEffectsAge) {
        if (!pet.hasReachedAgingEffectsAge(stepIndex, agingEffectsAge)) {
            return 0.0d;
        }

        int agingSteps = pet.agingStepsAtStepIndex(stepIndex, agingEffectsAge);
        double rawChance = EtpetsBalance.PET_AGING_MORTALITY_CHANCE_BASE
                + (agingSteps * EtpetsBalance.PET_AGING_MORTALITY_CHANCE_INCREASE_PER_STEP);
        return Math.clamp(rawChance, 0.0d, EtpetsBalance.PET_AGING_MORTALITY_CHANCE_MAX);
    }

    private static boolean isValidReproductionPartner(Pet pet,
                                                      EtpetsCell partnerCell,
                                                      int stepIndex,
                                                      int fertilityAge) {
        if (!(partnerCell.agentEntity() instanceof Pet partnerPet)) {
            return false;
        }
        return canReproduce(pet, partnerPet, stepIndex, fertilityAge);
    }

    private static boolean canReproduce(Pet firstPet,
                                        Pet secondPet,
                                        int stepIndex,
                                        int fertilityAge) {
        return firstPet.isReproductionEligibleByState(stepIndex, fertilityAge)
                && secondPet.isReproductionEligibleByState(stepIndex, fertilityAge)
                && !areDirectRelatives(firstPet, secondPet);
    }

    private static boolean areDirectRelatives(Pet firstPet,
                                              Pet secondPet) {
        Set<Integer> idsA = new HashSet<>();
        idsA.add(firstPet.id());
        if (firstPet.parentAId() != null) {
            idsA.add(firstPet.parentAId());
        }
        if (firstPet.parentBId() != null) {
            idsA.add(firstPet.parentBId());
        }
        if (idsA.contains(secondPet.id())) {
            return true;
        }
        if ((secondPet.parentAId() != null) && idsA.contains(secondPet.parentAId())) {
            return true;
        }
        return (secondPet.parentBId() != null) && idsA.contains(secondPet.parentBId());
    }

    private static Optional<GridCoordinate> findEggPlacementCoordinate(
            GridStructure structure,
            GridCoordinate partnerCoordinate,
            Map<GridCoordinate, RadiusRingCell<EtpetsCell>> ring1CellsByCoordinate,
            Random random) {
        // The egg cell is a walkable common neighbor of both parents; ring 1 holds the neighbors of the acting pet.
        List<GridCoordinate> candidates = new ArrayList<>();
        for (GridCoordinate coordinate : computeValidNeighborCoordinates(structure, partnerCoordinate)) {
            RadiusRingCell<EtpetsCell> ring1Cell = ring1CellsByCoordinate.get(coordinate);
            if ((ring1Cell != null) && ring1Cell.cell().isWalkable()) {
                candidates.add(coordinate);
            }
        }

        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        // A single candidate needs no random draw; the early return keeps the random sequence of a seed stable.
        if (candidates.size() == 1) {
            return Optional.of(candidates.getFirst());
        }
        return Optional.of(candidates.get(random.nextInt(candidates.size())));
    }

    private static List<GridCoordinate> computeValidNeighborCoordinates(GridStructure structure,
                                                                        GridCoordinate originCoordinate) {
        Collection<EdgeBehaviorResult> results =
                CellNeighborhoods.neighborEdgeBehaviorResults(originCoordinate, NeighborhoodMode.EDGES_ONLY, structure);
        List<GridCoordinate> valid = new ArrayList<>(results.size());
        for (EdgeBehaviorResult result : results) {
            if (result.action() == EdgeBehaviorAction.VALID) {
                valid.add(result.mapped());
            }
        }
        return valid;
    }

    private static boolean hasLowMobilityPenalty(EtpetsGridModel gridModel,
                                                 List<GridCoordinate> neighborCoordinates) {
        int walkableCount = 0;
        for (GridCoordinate neighbor : neighborCoordinates) {
            if (EtpetsCell.from(gridModel, neighbor).isWalkable()) {
                walkableCount++;
            }
        }
        return walkableCount < EtpetsBalance.PET_MOVE_LOW_MOBILITY_THRESHOLD;
    }

    private static boolean hasCrowdingPenalty(EtpetsGridModel gridModel,
                                              List<GridCoordinate> neighborCoordinates) {
        int petCount = 0;
        for (GridCoordinate neighbor : neighborCoordinates) {
            AgentEntity agent = gridModel.agentModel().getEntity(neighbor);
            if ((agent instanceof Pet pet) && !pet.isDead()) {
                petCount++;
            }
        }
        return petCount >= EtpetsBalance.PET_MOVE_CROWDING_THRESHOLD;
    }

    private static void updateTrailAtCoordinate(EtpetsGridModel gridModel,
                                                GridCoordinate coordinate) {
        // Add a fresh trail on ground, otherwise reinforce existing trail intensity.
        TerrainEntity terrain = gridModel.terrainModel().getEntity(coordinate);
        if (terrain == TerrainConstant.GROUND) {
            gridModel.terrainModel().setEntity(coordinate, new Trail(EtpetsBalance.TRAIL_INTENSITY_DEFAULT));
        } else if (terrain instanceof Trail trail) {
            trail.adjustIntensity(EtpetsBalance.TRAIL_INTENSITY_INCREASE_PER_ENTRY);
        }
    }

    private static Pet hatchEgg(PetEgg egg,
                                int stepIndex,
                                EtpetsIdSequence idSequence) {
        PetTraits traits = egg.petGenome().traits();
        // Hatched pets have no reproduction cooldown.
        return new Pet(
                idSequence.next(),
                egg.parentAId(),
                egg.parentBId(),
                stepIndex,
                computeBirthEnergy(traits),
                EtpetsBalance.PET_REPRODUCTION_COOLDOWN_REMAINING_MIN,
                traits);
    }

    private static int computeBirthEnergy(PetTraits childTraits) {
        return Math.toIntExact(Math.round(childTraits.maxEnergy() * EtpetsBalance.PET_CURRENT_ENERGY_BIRTH_FACTOR));
    }

    private static Optional<ResourceBase> toConsumableResource(ResourceEntity resourceEntity) {
        if ((resourceEntity instanceof ResourceBase resource) && resource.canConsume()) {
            return Optional.of(resource);
        }
        return Optional.empty();
    }

    private static void logEggHatched(PetEgg egg,
                                      Pet newPet,
                                      GridCoordinate coordinate) {
        AppLogger.infof("%s: Egg %s hatched into pet %s at %s",
                LOG_COMPONENT,
                egg.toDisplayString(),
                newPet.toDisplayString(),
                coordinate.toDisplayString());
    }

    private static void logPetDiedFromEnergyDepletion(Pet pet,
                                                      GridCoordinate coordinate) {
        AppLogger.infof("%s: Pet %s died of energy depletion at %s",
                LOG_COMPONENT,
                pet.toDisplayString(),
                coordinate.toDisplayString());
    }

    private static void logPetDiedFromAgeMortality(Pet pet,
                                                   GridCoordinate coordinate,
                                                   double mortalityChance) {
        AppLogger.infof("%s: Pet %s died of age at %s, mortalityChance: %.6f",
                LOG_COMPONENT,
                pet.toDisplayString(),
                coordinate.toDisplayString(),
                mortalityChance);
    }

    @SuppressWarnings("unused")
    private static String formatActionCandidates(List<ActionCandidate> actionCandidates) {
        StringBuilder sb = new StringBuilder(actionCandidates.size() * DISPLAY_STRING_CAPACITY_HINT);
        for (int i = 0; i < actionCandidates.size(); i++) {
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(formatActionCandidate(actionCandidates.get(i)));
        }
        return sb.toString();
    }

    private static String formatActionCandidate(ActionCandidate actionCandidate) {
        String egg = (actionCandidate.eggTarget() != null) ? actionCandidate.eggTarget().toDisplayString() : "-";
        return String.format(Locale.ROOT,
                "%s(score=%d, move=%s, target=%s, egg=%s)",
                actionCandidate.type(),
                actionCandidate.score(),
                actionCandidate.moveTarget().toDisplayString(),
                actionCandidate.interactionTarget().toDisplayString(),
                egg);
    }

    /**
     * Candidate action of a pet with its score.
     *
     * @param type              the type of the action
     * @param score             the non-negative score of the action
     * @param moveTarget        the coordinate the pet occupies after the action (its current coordinate unless it
     *                          moves)
     * @param interactionTarget the coordinate of the cell the action targets (the move target, the resource, or the
     *                          partner)
     * @param eggTarget         the coordinate of the new egg for {@code REPRODUCE}, otherwise {@code null}
     */
    private record ActionCandidate(PetActionType type,
                                   int score,
                                   GridCoordinate moveTarget,
                                   GridCoordinate interactionTarget,
                                   @Nullable GridCoordinate eggTarget) {

        /**
         * Creates an action candidate.
         *
         * @throws IllegalArgumentException if {@code score} is negative, or if {@code eggTarget} is missing for
         *                                  {@code REPRODUCE} or present for another type
         */
        private ActionCandidate {
            if (score < 0) {
                throw new IllegalArgumentException("score must be >= 0, but was: " + score);
            }
            switch (type) {
                case WAIT, MOVE, EAT -> {
                    if (eggTarget != null) {
                        throw new IllegalArgumentException("eggTarget must be null if type is not REPRODUCE, but was: "
                                + "eggTarget=" + eggTarget + ", type=" + type);
                    }
                }
                case REPRODUCE -> {
                    if (eggTarget == null) {
                        throw new IllegalArgumentException(
                                "eggTarget must not be null if type is REPRODUCE, but was: null");
                    }
                }
            }
        }

    }

    private record ReproductionOption(EtpetsCell partnerCell,
                                      GridCoordinate eggCoordinate) {

        private ReproductionOption {
            if (!(partnerCell.agentEntity() instanceof Pet)) {
                throw new IllegalArgumentException("partnerCell must contain a Pet agent, but was: "
                        + partnerCell.agentEntity());
            }
        }

    }

    private record ActionEffect(int eggCountDelta) {

        private ActionEffect {
            if (eggCountDelta < 0) {
                throw new IllegalArgumentException("eggCountDelta must be >= 0, but was: " + eggCountDelta);
            }
        }

        private static ActionEffect none() {
            return new ActionEffect(0);
        }

    }

}
