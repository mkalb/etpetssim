# Wa-Tor - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #71 (Wa-Tor review, done), #124 (configuration presets), #58 (statistics history and
charts), #155 (performance and stability in the running application), #52 (non-uniform initial distributions)

## Goal

Wa-Tor is a predator-prey simulation of the wolf-sheep family: fish multiply, sharks hunt them and starve without
prey, and both populations rise and fall in waves.

## Current state

State after #71.

- Rules: a fish swims to a random neighboring free cell and, after its reproduction age and interval, leaves a new
  fish in the cell it came from. A shark moves to a neighboring fish and eats it, or else swims to a free cell; it
  loses energy each step, dies without energy, and reproduces like a fish once it also has the minimum reproduction
  energy. The child shark gets the birth energy, and the parent keeps its energy.
- Lifespan: fish and sharks have a maximum age of at most 1,000 steps (`WatorConstraints`); the initial creatures start
  with a random age up to their maximum age. Initial sharks start with the birth energy.
- Order: the creatures act one after another in the order of their position.
- Grid: three cell shapes, the edge behaviors `BLOCK_XY`, `WRAP_XY`, `BLOCK_X_WRAP_Y`, and `WRAP_X_BLOCK_Y`, and both
  neighborhood modes. The default rules suit square cells with `EDGES_ONLY` (see #124).
- Termination: the run ends only when no shark is left and the fish have died out or fill more than 90% of all
  cells; after the sharks die out, it continues otherwise, so that the fish can still be observed.
- Wa-Tor corresponds to the "sheep-wolves" variant of the wolf-sheep models
  (`docs/development/simulation-docs/wator.md`).

## Ideas

### 1. Food for fish (wolf-sheep-grass)

From #71.

- Food cells (e.g., plankton) that grow back after a delay, energy for fish, and death of fish by starvation. With
  food for fish, Wa-Tor corresponds to the "sheep-wolves-grass" variant of the wolf-sheep models.

Open points:

- An option or variant within Wa-Tor, or a separate wolf-sheep-grass simulation?

### 2. Original model and model variants

From #71 and #195.

- Unlimited maximum age, so that the original model (immortal fish; sharks die only by starvation) can be reproduced.
  The initial random age up to the maximum age then needs another rule.
- Energy split on reproduction: the parent shark passes part of its energy to its child, as in the Mesa and NetLogo
  models, instead of the child getting the birth energy in addition.
- Random processing order of the creatures in each step instead of the order by position.
- Configurable reproduction chance per step: today, a creature that meets all conditions and moves always gets exactly
  one child. With the default configuration, a fish gets at most 6 children and a shark at most 9, and creatures of the
  same age stay in step with each other.

Open points:

- Is each variant a configurable rule, or does one replace the current behavior?

### 3. Behavior of fish and sharks

From #71 and #195.

- Swarm behavior and escape of the fish, and hunting of the sharks (e.g., moving toward fish that are farther away).
- Configurable hunting success: today, a shark next to a fish always eats exactly one fish per step, so the user can
  change the success of the sharks only indirectly through their energy values.
- Own speed or neighborhood mode per species: today, fish and sharks both move at most one cell per step and share one
  neighborhood mode.
- Configurable maximum energy of the sharks, optionally with sharks that do not hunt while they are full: today, the
  energy has no upper limit, and sharks hunt regardless of it. This matters little with the default energy gain of 2
  per fish; with a gain of 5, a newborn shark that eats a fish in each of its first 8 steps can no longer starve before
  its maximum age.

### 4. References

From #71.

- Unevaluated results of a web search for ideas, all on wolf-sheep models: Agents.jl
  (https://juliadynamics.github.io/Agents.jl/v4.1/examples/predator_prey/), krABMaga
  (https://krabmaga.github.io/wolfsheepgrass/ and https://github.com/krABMaga/examples, directory `wolfsheepgrass`),
  Mesa (https://mesa.readthedocs.io/stable/examples/advanced/wolf_sheep.html), NetLogo
  (https://ccl.northwestern.edu/netlogo/models/WolfSheepPredation), and MARS
  (https://github.com/MARS-Group-HAW/model-wolf-sheep).
- A source is added to the knowledge file `docs/development/simulation-docs/wator.md` according to the rule in
  "Sources" of `docs/development/simulation-docs/README.md`, i.e., when an idea from it is implemented. Today, the docs
  keep the Wikipedia link as their only reference.

### 5. Agent proposals

Not from #71; proposed by the agent during the roadmap update.

- Random initial energy of the sharks: today, all initial sharks start with the birth energy, so many of them may
  starve in the same step early in the run. A random initial energy, like the random initial age, would spread this.
  With the default configuration, all initial sharks that find no fish starve in step 8.
- Random time since the last reproduction of the initial creatures: today, they start with a random age, but count as
  never having reproduced, so the reproduction interval does not delay their first child. With the default
  configuration, 80% of the initial fish and 65% of the initial sharks are old enough to reproduce in the first step,
  which causes a wave of births that does not come from the hunting.
- Phase plot: a chart of the shark count over the fish count, which shows the predator-prey cycles as a closed curve,
  as known from the Lotka-Volterra equations. Check whether it belongs to #58 as a general chart type.

## Maybe in the future

Not planned; possibly never.

- Islands as obstacles, and reefs that only fish can enter as a refuge: today, the whole grid is open water.

## Discarded

- Validation of combined limits (a minimum reproduction age at or above the maximum age): decided in #71; a species
  that never reproduces is allowed.
- Ending the run when the sharks die out: decided in #71; the fish can still be observed.

## Covered elsewhere

- Presets for hexagon cells and `EDGES_AND_VERTICES`, for which the default rules do not suit: #124.
- Derived and aggregate metrics, e.g., sharks per fish and the mean shark energy: #58 (ideas 3 and 9).
- The step time on large grids, mostly spent in `CellNeighborhoods.neighborEdgeBehaviorResults` (measured in #71),
  needs changes to the engine; performance in the running application: #155.
- Animated movement of the creatures and a torus view for wrapping edges: `ui-animated-and-spatial-rendering.md`.
- Non-uniform initial distributions (e.g., clusters of fish): #52.
