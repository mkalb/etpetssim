# ET Pets - Roadmap

**Status:** in progress (working plan for #70 until the 1.0 release; roadmap for the time after it)

**Related issues:** #70 (ET Pets review for 1.0), #102 (regenerate the simulation docs), #124 (configuration presets),
#123 (polygon shapes for entities), #122 (connected-area display mode), #58 (statistics history and charts)

## Goal

ET Pets stands out from the more mathematical simulations as a pet simulation: pets have visible individuality,
inherited traits influence their behavior, and the user can follow single pets over a long time.

All planned improvements of ET Pets are collected in this plan, not in #70. They are split by time:

- "Before the 1.0 release": fixes of errors and weaknesses, and a few small features. The effort must stay small.
- "After the 1.0 release": the larger topics, ordered by their dependencies. Turn a topic into an issue when it is
  planned.
- "Maybe in the future": vague ideas that may never be implemented.

## Current state

State after #70.

- Rules: `EtpetsConfig` has the fixed `neighborhoodMode` and three configurable rules: the mutation chance per trait,
  the fertility age, and the age from which the aging effects start (N3). All other behavior values (e.g., the
  mutation delta and the score weights) are constants in `EtpetsBalance`.
- Grid: the cell shape is fixed to hexagons with edge neighbors; the edge behavior (`BLOCK_XY`) and the cell display
  mode (`SHAPE`) are fixed as well (`EtpetsConstraints`). The egg placement relies on the hexagons: an egg needs a
  common neighbor of both parents, which exists for hexagons (two cells) but not for triangles or squares with edge
  neighbors.
- Perception: a pet only sees two rings around its cell (`CellNeighborhoods.cellsByRadiusRings(..)` in
  `EtpetsAgentLogic`); ring 2 only adds a look-ahead bonus to the cells of ring 1. There is no path planning and no
  line of sight.
- Terrain: rock and water are both impassable; resources (plants and insects) exist only on ground. A cell with a
  resource is not walkable; pets eat from a neighboring cell.
- Actions: a pet performs the best-scored action. The reproduce score is at least 30 and grows with the genome quality
  of both partners, the move score is at most 40, and the eat score of a pet with enough energy to reproduce is
  usually lower. An eligible pair with a free egg cell therefore reproduces almost always; the parents pay the birth
  energy of the child (F4).
- Genetics: initial pets get random values for all four traits; a child takes each trait from a random parent, and
  one mutation chance applies to all traits (configurable, default 8% per trait, change of 5% of the value).
- Statistics: three metrics (active pets, eggs, cumulative deaths); `EtpetsStatistics` already assigns the metric of
  the active pets to the primary chart group (window of 1,000 steps), while #58 (open, `needs-refinement`) covers
  further statistics history and charts. The observation view shows the details of the selected pet or egg (N1) and
  the food of a selected plant or insect. For a cell without a resource and an agent, `EtpetsCell.entity()` returns
  the terrain, so that the observation view shows "Ground" or "Trail" as its type.
- Display: pets are circles in `#EC62D2` whose hue shifts with their genome quality (N2); the energy is shown only in
  the observation view. The minimum cell edge length is 5, the maximum grid size is 200 x 200.
- Editing: terrain and resources can be set, and pets and eggs can be removed (N4); pets and eggs cannot be placed.

## Before the 1.0 release

Working part of #70. The findings come from the analysis of 2026-11-10; the decisions are by the maintainer
(2026-11-10 and 2026-12-05). Each fix changes the behavior of the simulation and the random sequence of a seed; observe
the result in the running simulation.

### Progress (2026-12-06)

Implementation of #70 on the local feature branch `70-etpets-review` (not pushed); a new session continues there with
the open tasks of the issue in this order.

Done, one commit each:

- `0ea587b1` plan update with the decisions of 2026-12-05,
- `828897c1` F1, `4c6b29c5` F2, `c29f190a` F3, `440c0e6a` F4, `cbd566ea` F5,
- `48cbbaaf` N3, `89ff86a1` N4, `f6a080fa` N1, `179d1934` colors and N2,
- `85085dd5` task 5 (tests and the ET Pets golden values in `SimulationManagerTest`, 1,000 steps),
- `c49468cf` task 6 (F8 and the removal of the three `PET_TRAITS_*_DEFAULT` constants; the random sequence is
  unchanged),
- `i18n-consistency` (PASS) and `app:build` (successful) after task 6,
- task 7: step performance measured and posted in #70 (median about 0.1 ms at 50 x 20 with 10 pets, about 1.2 to
  2.0 ms at 200 x 200 with 100 pets; uncritical),
- task 10: final review of the branch; the Javadoc of `EtpetsAgentLogic.apply(..)` names all uses of the `Random`,
- task 9: `35221446` user docs after the maintainer's `/per-simulation-docs etpets` run (eggs on trails, birth energy,
  random initial traits); comments posted on #87 and #58; the entity descriptions in the bundles stay unchanged,
- task 11: review by the reviewer subagent; `76eb681b` fixes its findings (current state of this plan, glossary
  terms, a test of the pet color by genome quality, a shared test setup, the German button text of N4),
- manual test by the maintainer: `00b1910e` a hatched pet keeps the ID of its egg, `cb15d9d2` the observation view
  shows the ID, parents, and traits of an egg, `2774e904` it shows the food of a plant or insect, `259b3cb8` it shows
  a dead pet as died without energy; `20e34096` plans shapes for plants and insects (hard to tell apart with a
  blue-yellow color vision deficiency) in topic 5,
- second review by the reviewer subagent; `53e5a03b` fixes its findings (a test of the egg and parent IDs, the
  glossary, this plan); the maintainer checked the fixes in the running application.

Decisions made during the implementation:

- N3 components: `mutationChancePerTrait`, `fertilityAge`, and `agingEffectsAge` in `EtpetsConfig`.
- N4 constant: `EtpetsUserActionContext.FixedAction.REMOVE_AGENT`.
- Colors: 9 hue groups between -50 and +50 degrees around `#EC62D2`, ordered by the genome quality score;
  `TRAIL_MAX_FACTOR_DELTA` 0.2. `EtpetsMainViewTest` checks the contrast criterion.
- N1 shows ID, parents, age, energy, the four traits (movement cost factor with two decimals), and the last action;
  the labels follow Wa-Tor and Sugarscape (e.g., "Min reproduction energy" / "Min. Vermehrungsenergie").

Open tasks: none; the branch goes into `main` by a pull request.

Notes for the final report:

- `EtpetsDeterminism` and its test were removed with F5 as dead code.
- `EtpetsBalanceTest` got no `@SuppressWarnings("ConstantValue")` for its new constant relations, because adding
  suppressions needs the maintainer's review.
- With the new pet color, the dead pet (darkened by the factor 0.2) is hardly visible on the ground.
- The test support keeps the former default trait values (1.0, 60, 200) as its own constants
  (`EtpetsLogicTestSupport`, `PetTraitsTest`), so that the existing tests keep their expectations.

### Fixes

#### F1 Genome quality score rewards disadvantageous traits

- Finding: `PetTraits.genomeQualityScore()` averages the normalized values (0 to 1) of all four traits. A higher
  `movementCostModifier` (0.5 to 1.5) and a longer `reproductionCooldown` (100 to 300) are disadvantages, but they
  raise the score; a pet with all traits at their minimum scores `0.0`. The only caller is
  `EtpetsAgentLogic.computeReproduceScore(..)`. Because an eligible pair reproduces almost always (see "Current
  state"), the score effectively only decides between several possible partners.
- Decision: count `movementCostModifier` and `reproductionCooldown` as `1 - normalized`, remove
  `reproductionMinEnergy` from the score (a threshold, not a quality), and keep `maxEnergy` with the same weight as
  the other terms.
- Affected: `PetTraits` (Javadoc), `PetTraitsTest`.
- Origin: deferred finding of the record plan of #23 (`code-record-types.md`, category 7; deleted, see the Git
  history).
- Implemented in `828897c1`.

#### F2 `movementCostModifier` has almost no effect on the movement cost

- Finding: `EtpetsAgentLogic.applyMoveAction(..)` computes the cost as
  `Math.max(1, Math.round(movementCostModifier))`. Within 0.5 to 1.5, the result is always 1, except 2 for exactly
  1.5. The trait only influences the exploration bonus of the move score.
- Decision: round the cost at random, so that its expected value equals the modifier: the integer part plus 1 with
  the probability of the fractional part (e.g., 1.3: cost 1, or 2 with a chance of 30%; 0.5: cost 0 or 1 with a
  chance of 50% each). The minimum cost of 1 is dropped; otherwise, values below 1 have no effect.
- Affected: `EtpetsAgentLogic.applyMoveAction(..)`, which takes the `Random` of the step as a new parameter, and
  `EtpetsAgentLogicTest`. A fractional part of 0 needs no random draw; keep this early return and explain it in a
  comment (`.claude/rules/simulations.md`), because it keeps the random sequence of a seed stable.
- Decision (2026-12-05): the comment of the early return no longer refers to the default modifier 1.0, because F3
  removes the default.
- Implemented in `4c6b29c5`.

#### F3 Traits have hardly any diversity

- Finding: the initial pets differ only in `maxEnergy`; the other three traits start with their default values for
  all pets (`EtpetsSimulationManager.initializePets(..)`). `PetGenome.fromParents(..)` averages the traits of both
  parents, which halves the variance in each generation, and the mutation is rare and small. The population
  converges to its mean, and individuality hardly arises.
- Decision: initial pets get random values for all four traits over their full ranges. A child takes each trait
  from one of its parents at random instead of the average. The mutation stays as today (chance 8%, change of 5%)
  for now; adjust it after observing the running simulation.
- Decision: there must be no infertile pets. With random values, `reproductionMinEnergy` (30 to 80) could exceed
  `maxEnergy` (75 to 150). The range of `reproductionMinEnergy` is therefore lowered to 30 to 70
  (`PET_TRAITS_REPRODUCTION_MIN_ENERGY_MAX`), so that it is always below the smallest `maxEnergy`.
- Decision (2026-12-05): initial pets draw the four traits in the order of the `PetTraits` components, then the age
  and the energy as today. `movementCostModifier` is drawn uniformly as a `double` without rounding; N1 shows it with
  two decimals.
- Decision (2026-12-05): a child draws per trait, in the order of the `PetTraits` components, first the parent that
  passes it on, then the mutation.
- Decision (2026-12-05): after F3 and F8, `PET_TRAITS_MOVEMENT_COST_MODIFIER_DEFAULT`,
  `PET_TRAITS_REPRODUCTION_MIN_ENERGY_DEFAULT`, and `PET_TRAITS_REPRODUCTION_COOLDOWN_DEFAULT` are removed from
  `EtpetsBalance`; the tests that use them get their own values (e.g., in `EtpetsLogicTestSupport`).
- Affected: `EtpetsSimulationManager.initializePets(..)`, `PetGenome.fromParents(..)` (Javadoc), `EtpetsBalance`,
  `PetGenomeTest`, and a relation test for the two ranges in `EtpetsBalanceTest`.
- Implemented in `c29f190a`.

#### F4 Reproduction costs no energy

- Finding: `reproductionMinEnergy` is only a threshold; the parents only get a cooldown. The child starts with 30% of
  its `maxEnergy` (`PET_CURRENT_ENERGY_BIRTH_FACTOR`), which comes from nothing. A low `reproductionMinEnergy` is
  therefore always an advantage.
- Decision: the parents pay the birth energy of the child, each one half (11 to 23 with the current ranges, which
  is below the minimum of `reproductionMinEnergy`, so that no parent dies from it). The energy is deducted when the
  egg is laid, together with the cooldown. `reproductionMinEnergy` then becomes a real trade-off between early
  reproduction and the risk of starving afterwards.
- Decision (2026-12-05): the parents pay `round(0.3 x maxEnergy)` of the child together; for an odd amount, the
  acting pet pays the larger half. The child starts with exactly this amount.
- Expected effect: the population grows more slowly, because the parents have to eat again after reproducing.
- Affected: `EtpetsAgentLogic.applyReproduceAction(..)` and `hatchEgg(..)` (the birth energy is computed in one
  place), `EtpetsAgentLogicTest`.
- Implemented in `440c0e6a`.

#### F5 Egg placement is restrictive and deterministic

- Finding: `EtpetsAgentLogic.findEggPlacementCoordinate(..)` accepts only a common neighbor of both parents that is
  plain ground without a trail, a resource, or an agent. Pets leave trails around them, so that both candidate cells
  are often rejected. Among several candidates, the first one by coordinate order is chosen, not a random one. The
  method has two TODOs ("Optimize method" and "replace compareCoordinates with random or better solution").
- Decision: the egg cell stays a common neighbor of both parents; ET Pets has only hexagon cells. Every walkable
  common neighbor is accepted (`EtpetsCell.isWalkable()`, which includes trails and matches the check in
  `applyReproduceAction(..)`). Among two candidates, the egg cell is chosen at random (no random draw for a single
  candidate). The method is simplified so that both TODOs are resolved.
- Decision: the trail behavior under an egg stays as the current code defines it: laying an egg does
  not change the terrain. A trail does not decay while an agent is on its cell (`EtpetsTerrainLogic`), so that the
  trail under an egg keeps its intensity during the incubation (20 steps). Hatching creates a trail on ground
  (intensity 50) or reinforces the existing trail (by 20), like every other pet action on a cell. Check the visual
  result in the running simulation.
- Affected: `EtpetsAgentLogic.findEggPlacementCoordinate(..)`, `EtpetsAgentLogicTest`.
- Implemented in `cbd566ea`.

#### F8 Logging in the step loop

- Finding: `EtpetsAgentLogic` logs hatching and death at `info` inside the step loop, and it contains one
  commented-out log call in `selectAndApplyAction(..)`. The helper methods `formatActionCandidates(..)` and
  `formatActionCandidate(..)` serve only that call.
- Decision: the logging stays during the development. As the last code change of #70 (decision of 2026-12-05,
  instead of directly before the 1.0 release, so that #70 can be closed on its own; the step performance is measured
  after it), the `info` log calls in the step loop and the commented-out log call are removed (exception to the rule
  in `.claude/rules/java.md` that commented-out `AppLogger` calls may be kept; approved by the maintainer). The
  commented-out blocks "Only for testing / debugging" in `EtpetsSimulationManager` are removed as well.
- Consequences of the removal: the `log...` methods, the two `format...` methods, the constants `LOG_COMPONENT` and
  `DISPLAY_STRING_CAPACITY_HINT`, and the imports `AppLogger` and `Locale` become unused and are removed.
  The `@SuppressWarnings` that only cover the removed code (`"CommentedOutCode"` on `selectAndApplyAction(..)` and on
  the three methods `initializeTerrain(..)`, `initializeResources(..)`, and `initializePets(..)`, and `"unused"` on
  `formatActionCandidates(..)`) are removed too; the suppressions policy requires the review of the maintainer.
- Implemented in `c49468cf`.

### New features

Decision: all four features are implemented before the 1.0 release. The effort must stay small; the larger parts of
their topics follow after the release.

- N1 Details of the selected pet in the observation view: age, energy, traits, parents, and last action (resolves
  the TODO in `EtpetsObservationView`; first step of topic 6). Small effort. Implemented in `f6a080fa`.
- N2 Pet color by individual or trait, e.g., a slight hue variation, in addition to the brightness by energy (first
  step of topic 5). Small effort. Implemented in `179d1934`.
- N3 Three configurable rules, moved from `EtpetsBalance` into `EtpetsConfig` (first step of topic 1): the mutation
  chance per trait (today 8%), the fertility age (today 400), and the age from which the aging effects start (today
  4000). No further values before the 1.0 release. Small to medium effort (config, constraints, config view, texts
  in both languages, tests). The values are not yet reachable from the logic: `Pet` reads the two ages directly from
  `EtpetsBalance` (`hasReachedAgingEffectsAge(..)`, `agingStepsAtStepIndex(..)`, and
  `isReproductionEligibleByState(..)`), `EtpetsAgentLogic` reads the mutation chance, and `EtpetsStepRunner` has no
  config yet. The config must be passed through `EtpetsSimulationManager`, `EtpetsStepRunner` (constructor order:
  grid model, config, further inputs; see `.claude/rules/simulations.md`), and `EtpetsAgentLogic` to these methods.
  The `Balance` constants become `Constraints` defaults and limits. Implemented in `48cbbaaf`.
- N4 An edit tool that removes a pet or an egg (part of topic 7). The agent is taken out of the simulation: it
  disappears at once, without the darkened step of a dead pet, and it is not counted as a death; the count of
  active pets or eggs is adjusted. A dead pet stays on the grid for one step and is already excluded from the active
  pets (`EtpetsAgentLogic`); removing it must not decrease the count a second time. Removing the last agent ends the
  simulation like an extinction (`EtpetsTerminationCondition` checks the counts of active pets and eggs). Medium
  effort. Implemented in `89ff86a1`.

Decisions of 2026-12-05 on the features:

- N1: the details of the selected pet are shown in the selected-cell section of the observation view, in English and
  German.
- Colors and N2: the pet icon in `assets/icon/etpetssim.svg` is the template.
    - The pet fill becomes the body color of the icon, `#ec62d2`; living pets have no border.
    - The brightness by energy is removed; the energy is shown by N1. The dead pet stays darkened (factor 0.2).
    - N2: the hue of a pet shifts by its genome quality score (after F1), clearly visible, about +-45 to 60 degrees
      around the magenta, in a few hue groups (e.g., 8 to 10) that are computed once per simulation like the
      brightness variants today.
    - The trails brighten less with their intensity (`TRAIL_MAX_FACTOR_DELTA` from 0.5 to about 0.2), so that they
      stay dark like the background of the icon.
    - Criterion: every hue variant of a living pet has a contrast of about 3:1 or more to the ground and 2:1 or more
      to the strongest trail (relative luminance); a test checks it. Today, a pet with low energy has about 1.9:1 to
      the ground and about 1.1:1 to a strong trail.
    - Unchanged: the egg, the dead pet, and the white selection ring.
    - Rejected: a light border around the pets (contradicts the icon) and keeping the brightness by energy together
      with a small hue spread (individuality hardly visible).
    - The maintainer checks the colors with the Windows color filters after the implementation (checklist of #24,
      section 3).
- N3 limits; the maintainer judges them and the config view after the implementation:

  | Rule                             | Default | Min | Max    | Step | Input                              |
  |----------------------------------|---------|-----|--------|------|------------------------------------|
  | Mutation chance per trait        | 8%      | 0%  | 50%    | -    | percent value like the rock share  |
  | Fertility age                    | 400     | 50  | 2,000  | 50   | spinner                            |
  | Start of the aging effects (age) | 4,000   | 500 | 20,000 | 500  | spinner                            |

  The three rules follow `neighborhoodMode` in the section `// Rules`, in English and German. The relation of the
  fertility age and the start of the aging effects is not validated, as for Wa-Tor (F7 of #71). The mutation delta
  (5%) stays in `EtpetsBalance`.
- N4: a button "Remove pet or egg" / "Haustier oder Ei entfernen" with a tooltip, and a nested enum `FixedAction` in
  `EtpetsUserActionContext` (like `SugarUserActionContext`). Removing a living pet decreases the active pets,
  removing an egg decreases the eggs, removing a dead pet changes no count; none counts as a death. An empty cell is
  not changed, and a trail under the agent stays. Removing the last agent ends the run in the next step by the
  existing termination condition. If the removed pet is selected, the selected-cell section shows the empty cell.

Closed points:

- N2: the genome quality score determines the hue of a pet (decision of 2026-12-05, see above).
- F10 Type of an empty cell (found in #23, 2026-11-12): not applicable to ET Pets (decision of 2026-12-05).
  `EtpetsCell.entity()` returns the terrain for a cell without a resource and an agent, so the observation view shows
  "Ground" or "Trail", not `-` (see B2 in #75).

### Verification

- The effect of the fixes and the development of the traits over many generations are observed in the running
  simulation. Decision: no manual headless runner is added.
- The colors (checked in the running application) and the step duration with large grids (checklist of #24, sections
  3 and 4) are tracked in #70; the other checks in the running application belong to #155.
- Step performance (decision of 2026-12-05): measured after F8 in a subagent as in #77, through
  `EtpetsSimulationManager.executeSteps`, as the median step duration after warm-up steps, with the default grid
  (50 x 20 cells, 10 pets) and the largest grid (200 x 200 cells, 100 pets).
- No knowledge file `docs/development/simulation-docs/etpets.md` (decision of 2026-12-05), because ET Pets has no
  reference model and this plan holds the rationale.

### Not changed

- F6 Initial pet count of 0 or 1: with 0 pets the simulation is finished at once, and one pet cannot reproduce.
  Decision: intended, the minimum stays 0.
- F9 Docs: `docs/simulations/etpets.md` does not mention the non-walkable resource cells, the fertility age, the
  exclusion of direct relatives, and the end of the simulation. Decision: no change here; the docs are created anew
  in #102.

## After the 1.0 release

### 1. Rules and population dynamics

- Make the rules configurable like in the other simulations: move selected values from `EtpetsBalance` into
  `EtpetsConfig`. N3 is the first step.
- Lifespan: pets with personality may live longer. A longer life means fewer generations, so reproduction must be
  slowed down accordingly.
- Presets that set up a complete experience, built on #124: e.g., "Evolution" (fast-changing populations, frequent
  inheritance, small cells) and "Pets" (few long-living pets, rare inheritance, large display).

Open points:

- Which further `EtpetsBalance` values become configurable, and which stay fixed?
- How are lifespan and reproduction balanced in both presets?

### 2. Individuality and inheritance

- Inherited traits have a real influence on behavior first; making them visible comes second. F1 to F4 are the
  first steps.
- Per-trait mutation rates; reproduction history and lineage tracking.
- Optional names for pets.
- Make inheritance visible in the observation view and the statistics (e.g., trait averages over time, building on
  #58).

Open points:

- Which traits exist beyond the four of today, and how does each one change the behavior measurably?
- Are names generated, inherited, or both?

### 3. Perception and movement

- Revise sight range and path finding: pets see further and plan a path to a target instead of choosing only among
  neighboring cells.
- Line of sight: rock blocks the sight, pets can see across water.
- Optional memory of places with resources.

Open points:

- How far do pets see, and how is line of sight computed for triangle, square, and hexagon cells?
- Which path finding fits the step budget for large grids (e.g., breadth-first search within the sight range)?
- Is memory worth it? It overlaps with the trails and makes balancing harder.

### 4. Terrain and resources

- Make the difference between plants and insects clearer and visible (e.g., in regeneration, energy, or movement);
  test the actual effect on the population first.
- Distinguish rock and water beyond the line of sight (see topic 3).
- Water as a source: fish (or water plants) as a third resource that pets hunt from the shore, water as a drinking
  source, or both.
- Terrain compatibility per resource type.
- Better terrain generation: clustered obstacles and organic patterns instead of uniform random placement.

Open points:

- Fish, drinking, or both? Hunger and thirst together may become too complicated.
- Resources exist only on ground today; resources on or next to water also affect the edit action "Set Resource".

### 5. Display

- Draw pets more expressively than a circle, also if drawing gets somewhat slower; build on the polygon shapes of #123.
- The appearance of a pet follows its personality or traits; the brightness by energy may be dropped. N2 is the
  first step.
- Draw rock and water as connected areas (#122).
- Rework the pet color adjustment in `EtpetsMainView`.
- Tell plants and insects apart by shape, not only by color: with a blue-yellow color vision deficiency (checked with
  the Windows color filters for #70), the green plant and the yellow insect are hard to tell apart. Both are food,
  and the observation view names the type, so the colors stay unchanged for 1.0; use the polygon shapes of #123.

Open points:

- How is the energy state shown when the brightness is dropped (e.g., a border, a small bar, or only in the
  observation view)?
- Raise the minimum cell edge length (today 5, e.g., to 10)? It must fit the maximum grid size (200 x 200) so that the
  grid stays visible; at edge length 10, a square grid of 200 x 200 is 2000 x 2000 pixels.

### 6. Following a pet

- Select a pet and follow it over a long time, with its own statistics such as age, number of children, and consumed
  resources.
- More details for the selected cell in the observation view, beyond N1.
- F7 More metrics: births, resources, average energy, and trait averages; candidates for #58.
- Lineage visualization and analytics; may build on the statistics history (#58).

### 7. Editing

- An edit tool that places an egg from which a new pet hatches. It needs a deliberate design because pets carry IDs,
  traits, energy, age, cooldown, and parent metadata.
- The edit tool that removes pets and eggs is N4.

Open points:

- Which traits does a pet from a placed egg get: random, or a personality chosen before placing?

## Maybe in the future

Not planned; possibly never.

- Multiple species.
- Optional sex or gender model.
- Separate health model in addition to energy.
- Advanced sensing beyond sight: scent and probabilistic vision.
- Mendelian-like genetics model.
- Dynamic ecosystem balancing.
- Event system with disasters; may build on per-step events (#58, idea 6).

## Discarded

- Day and night, and seasons: too complicated for too little added value.
- Social behavior (avoidance, grouping, and territory).
- Population soft or hard cap: rejected; food and free egg cells limit the population.
- Per-trait mutation rates for resource regeneration: the intent is no longer known.

## Covered elsewhere

- Replay and time travel: statistics history (#58) and edit history (#59).
- Saving and loading configurations: configuration files (#43, #44); presets: #124.
- Simulation docs: #102.
