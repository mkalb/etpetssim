# Forest-fire model - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #74 (Forest-fire model review, done), #58 (statistics history and charts), #117 (references and
inspirations), #52 (non-uniform initial distributions)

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

### 1. Percolation variant

From #74.

- No tree growth and no lightning; the fire starts from a line of burning trees. The references (Agents.jl and
  krABMaga) use the first column; alternatives are a selectable edge or the center, vertical or horizontal.
- New state "burned" for a tree that has burned down and does not grow again, distinct from an empty cell.
- Statistic: share of burned trees.

Open points:

- Where does the start line lie, and how does it work for triangle, square, and hexagon cells?
- Is the variant an option of the Forest-fire model (e.g., p = 0 and f = 0 with a start line), or a mode with its own
  rules and states?
- Is the "burned" state used only in the percolation variant, or also in the regular model?

### 2. References

From #74.

- Add the further references to the docs, e.g., in a knowledge file `docs/development/simulation-docs/forest.md`
  under `## References`: the Agents.jl forest fire example
  (https://juliadynamics.github.io/Agents.jl/v4.1/examples/forest_fire/) and the krABMaga forest fire example
  (https://github.com/krABMaga/examples, directory `forestfire`). #117 checks the references and licenses of all
  simulations.

### 3. Agent proposals

Not from #74; proposed by the agent during the roadmap update.

- Fire size distribution: record the size of each fire and show its distribution (e.g., a histogram on logarithmic
  axes). The power law of the fire sizes is the hallmark of self-organized criticality in this model. Builds on the
  per-step events of #58 (idea 6).
- Wind: a configurable wind direction in which the fire spreads with a higher probability, so that the fires form
  elongated shapes instead of round fronts.
- Immunity: a probability that a tree does not catch fire from a burning neighbor, a known extension of the
  Drossel-Schwabl model; it changes the size and shape of the fires.

## Maybe in the future

Not planned; possibly never.

## Discarded

- `WRAP_X` and `WRAP_Y` edge behavior: decided in #74; `BLOCK_XY` and `WRAP_XY` are enough.
- Continuing the run when no trees are left but trees could grow again: decided in #74; the termination condition
  stays, and the user can resume the paused run.

## Covered elsewhere

- Share of trees in all cells and size of the last fire: #58 (ideas 3 and 6).
- Smooth color transitions of growing, burning, and burned-down trees: `ui-animated-and-spatial-rendering.md`.
- Non-uniform initial tree distributions (e.g., patches of forest): #52.
