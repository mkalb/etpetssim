# ET Pets - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #70 (ET Pets review, done), #124 (configuration presets), #123 (polygon shapes for entities), #122
(connected-area display mode), #197 (following the selected agent), #240 (insects as a rare but rich food source), #289
(polygon shapes of ET Pets), #291 (children and bites of the selected pet)

## Goal

ET Pets stands out from the more mathematical simulations as a pet simulation: pets have visible individuality,
inherited traits influence their behavior, and the user can follow single pets over a long time.

All planned improvements of ET Pets are collected in this plan; "Done in #70" summarizes the finished review. The
topics under "Ideas" are ordered by their dependencies.

## Current state

State after #289.

- Rules: `EtpetsConfig` has the fixed `neighborhoodMode` and three configurable rules: the mutation chance per trait,
  the fertility age, and the age from which the aging effects start (N3). All other behavior values (e.g., the
  mutation delta and the score weights) are constants in `EtpetsBalance`.
- Grid: the cell shape is fixed to hexagons with edge neighbors; the edge behavior (`BLOCK_XY`) and the cell display
  mode (`CIRCLE_BORDERED`) are fixed as well (`EtpetsConstraints`). The egg placement relies on the hexagons: an egg
  needs a common neighbor of both parents, which exists for hexagons (two cells) but not for triangles or squares with
  edge neighbors.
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
  the active pets to the primary chart group (window of 1,000 steps), while `ui-statistics-ideas.md` collects further
  metrics and charts. The observation view shows the details of the selected pet or egg (N1), the number of children,
  plant bites, and insect bites of a selected pet (#291), and the food of a selected plant or insect. For a cell without
  a resource and an agent, `EtpetsCell.entity()` returns the terrain, so that the observation view shows "Ground" or
  "Trail" as its type.
- Display: pets, eggs, plants, and insects are polygon shapes, and rock and water have a subtle pattern (#289). The body
  of a pet is `#EC62D2`, and its hue shifts with the genome quality (N2); the energy is shown only in the observation
  view. A dead pet keeps its body and color but has a dark X instead of the eye. Plants and insects have a dark teal
  background, so that all terrain and food cells that block pets are filled; the ground and the trails have no pattern,
  because the brightness shows the strength of a trail. The shapes are the only display: the fixed cell display mode of
  `EtpetsConstraints` does not affect them. The minimum cell edge length is 10 (raised from 5 in #239), the maximum
  grid size is 200 x 200.
- Editing: terrain and resources can be set, and pets and eggs can be removed (N4); pets and eggs cannot be placed.

## Done in #70

#70 reviewed ET Pets for the 1.0 release (pull request #180). The working part of this plan with all findings,
decisions, and commits is in the Git history; its last version is in commit `184aa484`.

- F1: the genome quality score counts only advantageous traits (`maxEnergy`, and `movementCostModifier` and
  `reproductionCooldown` as `1 - normalized`); `reproductionMinEnergy` is a threshold, not a quality.
- F2: the movement cost is rounded at random, so that its expected value equals `movementCostModifier`.
- F3: initial pets get random values for all four traits, and a child takes each trait from a random parent. The
  range of `reproductionMinEnergy` lies below the smallest `maxEnergy`, so that no pet is infertile.
- F4: the parents pay the birth energy of the child (30% of its `maxEnergy`).
- F5: an egg is placed on a random walkable common neighbor of both parents, also on a trail.
- F8: the logging in the step loop and the commented-out debug code are removed.
- N1 to N4: details of the selected pet or egg and the food of a plant or insect in the observation view, pet color
  by genome quality, three configurable rules, and an edit tool that removes a pet or an egg. A hatched pet keeps the
  ID of its egg.
- Colors: pets use the body color `#EC62D2` of the icon in 9 hue groups between -50 and +50 degrees, ordered by the
  genome quality score. Criterion, checked by `EtpetsMainViewTest`: every hue variant of a living pet has a contrast
  of at least 3:1 to the ground and 2:1 to the strongest trail. Rejected: a light border around the pets (contradicts
  the icon) and the brightness by energy together with a small hue spread (individuality hardly visible).
- Not changed: an initial pet count of 0 or 1 is intended (with 0 pets the run ends at once, one pet cannot
  reproduce), and the relation of the fertility age and the aging start is not validated, as for Wa-Tor.

## Ideas

### 1. Rules and population dynamics

- Make the rules configurable like in the other simulations: move selected values from `EtpetsBalance` into
  `EtpetsConfig`. N3 is the first step. Candidates:
    - Food supply: the regeneration, the energy gain, and the maximum amount of plants and insects. They limit the
      population: with the default configuration, all plants together supply up to about 60 energy per step, all insects
      only about 6.
    - Reproduction: the incubation time (20 steps), the birth energy (30% of the `maxEnergy` of the child), and the
      number of eggs (always one).
    - Initial pets: the age (0 to 100), the energy (at most 10 below `maxEnergy`), and the random traits. All initial
      pets become fertile at almost the same time. The maximum of 100 pets is very few for a grid of 200 x 200.
- Relatives: parents, children, and full and half siblings never reproduce with each other. A run with exactly two
  initial pets therefore always dies out, without a hint to the user. Make the restriction optional, or show a hint.
- Lifespan: pets with personality may live longer. A longer life means fewer generations, so reproduction must be
  slowed down accordingly. Only the age from which the aging effects start is configurable; the increase and the
  maximum of the mortality and of the waiting chance are fixed. Aging alone kills half of the pets within about 1,200
  steps after that age.
- Presets that set up a complete experience, built on #124: e.g., "Evolution" (fast-changing populations, frequent
  inheritance, small cells) and "Pets" (few long-living pets, rare inheritance, large display).

Open points:

- Which of the candidates become configurable, and as single values or combined (e.g., one factor for the food supply)?
- How are lifespan and reproduction balanced in both presets?

### 2. Individuality and inheritance

- Inherited traits have a real influence on behavior first; making them visible comes second. F1 to F4 are the
  first steps.
- Configurable mutation strength: only the mutation chance is configurable, while a mutation always changes a trait by
  5% of its value.
- Per-trait mutation rates; reproduction history and lineage tracking.
- Optional names for pets.
- Make inheritance visible in the observation view and the statistics (e.g., trait averages over time, building on
  Topic 3 of `ui-statistics-ideas.md`).

Open points:

- Which traits exist beyond the four of today, and how does each one change the behavior measurably? Candidates are the
  weights of the move score that are the same for all pets today: exploration (curious), partner and crowding
  (sociable), and the trail bonus (following trails).
- Are names generated, inherited, or both?

### 3. Perception and movement

- Revise sight range and path finding: pets see further and plan a path to a target instead of choosing only among
  neighboring cells.
- Line of sight: rock blocks the sight, pets can see across water.
- Optional memory of places with resources.
- Configurable durability of the trails: a new trail starts with intensity 50, gains 20 whenever a pet enters the cell,
  waits, or eats there, and loses 1 per step without a pet or an egg. A trail that is used once disappears after about
  50 steps.

Open points:

- How far do pets see, and how is line of sight computed for triangle, square, and hexagon cells?
- Which path finding fits the step budget for large grids (e.g., breadth-first search within the sight range)?
- Is memory worth it? It overlaps with the trails and makes balancing harder.

### 4. Terrain and resources

- Distinguish rock and water beyond the line of sight (see topic 3).
- Water as a source: fish (or water plants) as a third resource that pets hunt from the shore, water as a drinking
  source, or both.
- Resources that change their place: plants spread to neighboring cells, and insects move. Today, all resources start
  with their maximum amount, stay on their cell, and never disappear, so the food map is the same for the whole run
  unless the user edits it.
- Insects as feed from the alien owners: plants grow in the enclosure by themselves, while the owners place insects
  as feed. Insects then do not regenerate; an eaten insect leaves an empty cell, and new insects appear at intervals
  on random free ground cells, so that the food map changes during the run and exploration pays off. The insects are
  either stationary (dead feed) or move, so that pets hunt them.
- Terrain compatibility per resource type.
- Better terrain generation: clustered obstacles and organic patterns instead of uniform random placement; see
  `engine-initial-distributions.md`.

Open points:

- Fish, drinking, or both? Hunger and thirst together may become too complicated.
- Feed insects: stationary or moving? Moving insects are agents rather than resources and need their own step logic;
  how does the owner's feeding interval fit the configuration?
- Resources exist only on ground today; resources on or next to water also affect the edit action "Set Resource".

### 5. Display

- #289 added the polygon shapes, which also tell plants and insects apart with a blue-yellow color vision deficiency.
- The appearance of a pet follows its personality or traits. N2 is the first step; the brightness by energy was
  dropped.
- Draw rock and water as connected areas (#122).

Open points:

- Does the energy state need a visual indicator on the grid (e.g., a border or a small bar), or is the observation
  view enough?

### 6. Following a pet

- Statistics of the followed pet: #291 added the number of children, plant bites, and insect bites to the observation
  view.
- More details for the selected cell in the observation view, beyond N1.
- F7 More metrics: births, resources, average energy, and trait averages; Topic 3 of `ui-statistics-ideas.md`.
- Lineage visualization and analytics; may build on the statistics history (`ui-statistics-ideas.md`).

### 7. Editing

- An edit tool that places an egg from which a new pet hatches. It needs a deliberate design because pets carry IDs,
  traits, energy, age, last reproduction step, and parent metadata.
- N4 added the edit tool that removes pets and eggs.

Open points:

- Which traits does a pet from a placed egg get: random, or a personality chosen before placing?

## Maybe in the future

Not planned; possibly never.

- Footprints on the trails, with more of them on stronger trails. The brightness already shows the strength of a trail,
  and pets and eggs on it must stay easy to see (#289).
- Multiple species.
- Optional sex or gender model.
- Separate health model in addition to energy.
- Advanced sensing beyond sight: scent and probabilistic vision.
- Mendelian-like genetics model.
- Dynamic ecosystem balancing.
- Event system with disasters; may build on per-step events (Topic 11 of `ui-statistics-ideas.md`).

## Discarded

- Day and night, and seasons: too complicated for too little added value.
- Social behavior (avoidance, grouping, and territory): too complicated, and hard to make visible on the grid.
- Population soft or hard cap: rejected; food and free egg cells limit the population.
- Per-trait mutation rates for resource regeneration: the intent is no longer known.

## Covered elsewhere

- Replay and time travel: statistics history (`ui-statistics-ideas.md`) and edit history (Topic 3 of
  `ui-edit-mode-ideas.md`).
- Saving and loading configurations: configuration files (#43, #44); presets: #124.
