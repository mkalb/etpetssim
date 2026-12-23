# Sugarscape - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #75 (Sugarscape review, done), #155 (performance and stability in the running application)

## Goal

Sugarscape follows the basic model of Epstein and Axtell's *Growing Artificial Societies* (1996): agents with
different vision and metabolism gather sugar that grows back on a landscape of sugar hills; without the replacement of
dead agents, the landscape decides which agents survive.

## Current state

State after #75. The knowledge file `docs/development/simulation-docs/sugar.md` describes the rules, the deliberate
deviations from the reference, and the references.

- Rules: G (growback), M (movement), and R (replacement), applied in this order in each step; the agents move in
  random order. Each agent has its own vision, metabolism, maximum age, and initial energy, drawn from configurable
  ranges.
- Death mode: "Replacement" (rule R) or "Permadeath" (no aging, death only by starvation; the population shrinks to
  the carrying capacity).
- Landscape: up to 5 sugar peaks with bands of falling capacity (band width and maximum capacity configurable). The
  distance to a peak is counted in steps over the edge neighbors, without wrapping, so the bands form diamonds on
  square cells and hexagons on hexagon cells.
- Grid: square and hexagon cells, the neighborhood mode is fixed to `EDGES_ONLY`; up to 500 x 500 cells.
- Statistics: sugar cells, agents, total sugar, the Gini index of the agent energy, and the cumulative deaths by
  starvation and by age.

## Ideas

### 1. Euclidean distance for the sugar landscape

From a comment on #75, written after the colors were checked in the running application.

- Compute the distance to the nearest peak as the Euclidean distance in grid coordinates, without wrapping, instead
  of the breadth-first search, for both cell shapes. This gives round hills as in the reference (Epstein and Axtell,
  Agents.jl) and is simpler than the search. Today, the diamonds on square cells are larger along the axes and smaller
  by a factor of about 1.4 along the diagonals, and the valley is a uniform straight strip.
- On hexagon cells, columns and rows are not equally spaced, so the hills are slightly distorted; exact circles would
  need the distance between the cell centers, which `GridGeometry.computeCenterDistance(..)` in `engine` computes
  (#229). Its unit is the cell edge length, so neighboring hexagon centers are about 1.73 apart, and the band width
  would have to be scaled. `engine-cell-geometry.md` collects further ideas for circles.
- The default band width 7 still fits distances in grid coordinates: the valley center is about 21 units from both
  peaks (capacity 1), and the corners are about 40 to 41 units away (desert).
- This revises the decision of #75 that accepted the diamonds. The band tests in `SugarSimulationManagerTest`, the
  golden values in `SimulationManagerTest`, the knowledge file, and `docs/simulations/sugar.md` change; the random
  sequence of a seed stays the same.

The topic is concrete enough to become an issue.

### 2. Rules of the later chapters of *Growing Artificial Societies*

From #75 and #195.

- Environment: seasons and pollution.
- Slower growback, as a basis for the seasons: today, the sugar of a cell grows by at least 1 per step, so with the
  default configuration, an empty cell is full again after at most 4 steps. Growth by 1 only every n steps would make
  sugar scarce. In a simplified copy of the rules (50 x 50 square cells, "Permadeath", 1,000 initial agents), about 445
  agents are left after 500 steps with growth in every step, about 320 with growth in every second step, and about 173
  in every eighth step.
- Society: reproduction, inheritance, culture, and combat.
- Economy: a second resource (spice) and trade between agents.

Open points:

- Which rules are offered, and in which order? The book builds them on each other in its chapters II to IV.
- Are they options of Sugarscape (e.g., like the death mode), or do some of them need a separate simulation?
- Which observation values and colors does each rule need (e.g., culture as an agent color)?

### 3. Sugar landscape

From #195. The numbers apply to the default grid of 50 x 50 square cells and the distance in steps; topic 1 changes
them.

- Position and shape of the peaks: today, the peaks are at fixed positions (one quarter, the middle, and three
  quarters of the grid), and all have the same height and width. Another seed changes only the agents, never the
  landscape. With 4 or 5 peaks and otherwise default values, no desert is left, compared with 20% of the cells with 2
  peaks. Offer random positions and different heights and widths as an option; the distributions belong to
  `engine-initial-distributions.md`.
- Separate height and size of the peaks: today, the capacity falls by exactly 1 per band, so the radius of a hill is
  the maximum capacity times the band width. Raising only the maximum capacity from 4 to 20 gives larger instead of
  steeper hills: the poorest cell then has a capacity of 13, and the desert disappears. Make the radius or the decrease
  per band configurable.

Open points:

- Are random peaks an additional choice next to the fixed positions, and may they overlap?
- Which value is easier to understand: the radius of a hill or the decrease per band?

### 4. Initial agents

From #195.

- Random initial age: today, all initial agents start with age 0. With "Replacement" and the default configuration, no
  agent dies of old age before step 60, and all initial agents that are still alive die by step 100. In a simplified
  copy of the rules, the mean energy falls from about 65 to about 38 in this time, and a weaker second wave follows
  around steps 160 to 180; a random initial age largely removes both.
- Start area: today, the initial agents are always placed uniformly at random on the whole grid. A start in a corner or
  in a block would show how the agents migrate to the sugar and spread over the landscape.

### 5. Agent proposals

Not from #75; proposed by the agent during the roadmap update.

- Vision of the selected agent: highlight the cells that the selected agent sees in its directions, and the cell it
  will choose, so that rule M becomes visible.
- Agent color by attribute: a display option that colors the agents by vision or metabolism instead of energy; with
  "Permadeath", the selection of agents with a long vision and a low metabolism then becomes visible on the grid.

## Maybe in the future

Not planned; possibly never.

## Discarded

- Options for the old movement (step-wise movement, vision blocked by occupied cells, ties broken by direction):
  decided in #75; they were artifacts of the earlier implementation, not model features.
- A switch "identical/varied" agents instead of the attribute ranges: decided in #75; equal lower and upper values
  give identical agents.
- The krABMaga Sugarscape example as a reference: decided in #75.

## Covered elsewhere

- Mean vision and mean metabolism of the living agents, and a histogram or Lorenz curve of the agent energy:
  `ui-statistics-ideas.md` (Topics 3 and 8).
- The step time with a high vision (raised to at most 20 after the measurement in #75) and on the largest grid:
  #155.
