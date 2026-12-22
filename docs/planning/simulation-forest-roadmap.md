# Forest-fire model - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #74 (Forest-fire model review, done)

## Goal

The Forest-fire model shows a forest in which trees slowly grow back on empty ground, while lightning sparks fires
that spread from tree to tree and sweep through the forest.

## Current state

State after #74.

- Rules: the Drossel-Schwabl model with synchronous updates. An empty cell grows a tree with probability p, a tree
  catches fire if a neighbor burns or otherwise with probability f, and a burning tree becomes empty in the next step.
  The defaults (p = 1%, f = 0.002%, ratio 500) aim at the typical regime of rare, large fires.
- States: empty, tree, and burning tree; a burned-down tree becomes an empty cell again.
- Grid: three cell shapes, both neighborhood modes, and the edge behaviors `BLOCK_XY` and `WRAP_XY`.
- Statistics: cell counts and the cumulative metrics "Total lightning strikes" and "Total burned trees".
- Editing: the edit action cycles a cell through empty, tree, and burning tree.
- Termination: the run ends when no tree and no burning tree is left, also when trees could grow again.

## Ideas

The measured values below come from a simplified copy of the rules, not from the application: the default configuration
before #239 (100 x 50 hexagon cells, `BLOCK_XY`, tree growth 1%, lightning 0.002%) unless stated otherwise, 100 runs
each, steps 1,001 to 5,000. The sizes of fires that meet are assigned only approximately.

### 1. Percolation variant

From #74.

- No tree growth and no lightning; the fire starts from a line of burning trees. The examples of Agents.jl
  and krABMaga (topic 2) use the first column; alternatives are a selectable edge or the center, vertical or
  horizontal.
- New state "burned" for a tree that has burned down and does not grow again, distinct from an empty cell.
- Statistic: share of burned trees.

Open points:

- Where does the start line lie, and how does it work for triangle, square, and hexagon cells?
- Is the variant an option of the Forest-fire model (e.g., p = 0 and f = 0 with a start line), or a mode with its own
  rules and states?
- Is the "burned" state used only in the percolation variant, or also in the regular model (see the recovery time in
  topic 4)?

### 2. References

From #74.

- Unevaluated results of a web search for ideas: the Agents.jl forest fire example
  (https://juliadynamics.github.io/Agents.jl/v4.1/examples/forest_fire/) and the krABMaga forest fire example
  (https://github.com/krABMaga/examples, directory `forestfire`).
- A source is added to a knowledge file `docs/development/simulation-docs/forest.md` according to the rule in
  "Sources" of `docs/development/simulation-docs/README.md`, i.e., when an idea from it is implemented.

### 3. Agent proposals

Not from #74; proposed by the agent during the roadmap update.

- Fire size distribution: record the size of each fire and show its distribution (e.g., a histogram on logarithmic
  axes). The power law of the fire sizes is the hallmark of self-organized criticality in this model. Builds on the
  per-step events of `ui-statistics-ideas.md` (Topic 11).
- Wind: a configurable wind direction in which the fire spreads with a higher probability, so that the fires form
  elongated shapes instead of round fronts.
- Immunity: a probability that a tree does not catch fire from a burning neighbor, a known extension of the
  Drossel-Schwabl model; it changes the size and shape of the fires. Today, a fire always spreads to every neighboring
  tree. Measured with a chance per burning neighbor:

  | Immunity | Share of trees | Fires that burn at least 10% of the grid cells |
  |----------|----------------|------------------------------------------------|
  | 0%       | 39.5%          | 40%                                            |
  | 25%      | 45%            | 33%                                            |
  | 50%      | 58%            | 21%                                            |
  | 75%      | 97%            | none                                           |

Open points:

- Does the immunity apply per burning neighbor, or once per step regardless of the number of burning neighbors?

### 4. Fire and regrowth

From #195.

- Pause the tree growth while a fire burns, as an option. Today, fire and growth run at the same pace: a fire spreads by
  one cell per step, and trees grow again directly behind it. With the defaults, there is a fire in 80% of the steps,
  for up to 537 steps without a break (median of the longest phase per run), and the largest fire burned 13,879 trees on
  5,000 cells, so it passed the same areas several times. On a grid of 300 x 150 (20 runs) or with 5% tree growth, the
  fire never went out. With the pause, there is a fire in 62% of the steps, for up to 149 steps without a break.
- Configurable burn duration: today, a tree always burns for one step. Durations of 2 to 5 steps make the fire front
  wider and change the share of trees only a little (39% and 37% instead of 39.5%). With 10 steps, there is a fire in
  98% of the steps; with 20 steps, it never goes out, and the share of trees drops to 17%.
- Configurable recovery time of burned ground, shown with the "burned" state of topic 1: today, a tree can grow again in
  the step after the fire. A recovery time of 50 steps shortens the longest fire phase from 537 to 163 steps and lowers
  the share of trees to 32.5%; 100 steps shorten it to 133 steps and lower the share to 29.5%.

Open points:

- Are both the pause and the recovery time needed? Their effect is similar, but the recovery time is easier to see.
- How does a run go on when a fire burns all trees during the pause? This ended 2 of 100 runs.

### 5. Growth from neighboring trees

From #195.

- A separate, lower growth probability for empty cells without a neighboring tree, so that the forest grows back from
  its edges and forms patches. Today, trees grow with the same probability everywhere. With 0.1% for these cells, a tree
  has 2.1 times as many neighboring trees as in a random distribution (today 1.24 times), with 0.01% 3.7 times.

Open points:

- What is the lower limit of the probability? With 0%, the forest died out in all 100 runs, after 581 steps (median).

### 6. Terrain and firebreaks

From #195.

- Cells that never burn and on which no tree grows, e.g., water, rock, or paths, placed during the initialization and in
  the edit mode. Today, every empty cell can grow a tree: a firebreak cleared in the edit mode is half overgrown after
  about 69 steps (calculated for 1% tree growth).

Open points:

- Which terrain types exist, and how are they distributed during the initialization (e.g., a river, lakes, or a grid of
  paths)?

## Maybe in the future

Not planned; possibly never.

- Seasons or dry periods: tree growth and lightning, which are constant during a run today, change over time (from
  #195).

## Discarded

- `WRAP_X` and `WRAP_Y` edge behavior: decided in #74; `BLOCK_XY` and `WRAP_XY` are enough.
- Continuing the run when no trees are left but trees could grow again: decided in #74; the termination condition
  stays, and the user can resume the paused run.

## Covered elsewhere

- Share of trees in all cells and size of the last fire: `ui-statistics-ideas.md` (Topics 2 and 11).
- Smooth color transitions of growing, burning, and burned-down trees: `ui-animated-and-spatial-rendering.md`.
- Non-uniform initial tree distributions (e.g., patches of forest): `engine-initial-distributions.md`.
