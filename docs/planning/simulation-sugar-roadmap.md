# Sugarscape - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #75 (Sugarscape review, done), #58 (statistics history and charts), #155 (performance and
stability in the running application)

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
  need the cell geometry of `ui`, which the model must not use.
- The default band width 7 still fits: the valley center is about 21 units from both peaks (capacity 1), and the
  corners are about 40 to 41 units away (desert).
- This revises the decision of #75 that accepted the diamonds. The band tests in `SugarSimulationManagerTest`, the
  golden values in `SimulationManagerTest`, the knowledge file, and `docs/simulations/sugar.md` change; the random
  sequence of a seed stays the same.

The topic is concrete enough to become an issue.

### 2. Rules of the later chapters of *Growing Artificial Societies*

From #75.

- Environment: seasons and pollution.
- Society: reproduction, inheritance, culture, and combat.
- Economy: a second resource (spice) and trade between agents.

Open points:

- Which rules are offered, and in which order? The book builds them on each other in its chapters II to IV.
- Are they options of Sugarscape (e.g., like the death mode), or do some of them need a separate simulation?
- Which observation values and colors does each rule need (e.g., culture as an agent color)?

### 3. Agent proposals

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

- Mean vision and mean metabolism of the living agents, and a histogram or Lorenz curve of the agent energy: #58
  (comment from #75).
- The step time with a high vision (raised to at most 20 after the measurement in #75) and on the largest grid:
  #155.
