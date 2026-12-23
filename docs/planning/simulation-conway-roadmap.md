# Conway's Game of Life - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #72 (Conway's Game of Life review, done), #158 (former rule ideas, closed; its comments hold the
prototype images and scripts), #184 (rule input: reapply presets and ignored input), #124 (configuration
presets), #155 (performance and stability in the running application)

## Goal

Conway's Game of Life shows how stable shapes, oscillators, gliders, and long chaotic phases grow from a simple
survival and birth rule for cells that are either alive or dead.

Triangle cells are its weakest cell shape today. The direction is to make them a strong cell shape with rules that
use their geometry: an edges-only neighborhood, weighted neighbor classes, and presets and patterns for them.

## Current state

State after #72.

- Rules: two states, synchronous update, neighbors across edges and vertices (the neighborhood mode is fixed), and
  the default rule 23/3. The rule input accepts S/B notation (`23/3`) and B/S notation (`B3/S23`); the displayed rule
  stays in S/B notation. Counts are single digits, so triangle rules are limited to counts up to 9, although triangle
  cells have 12 neighbors.
- Presets: one preset list per cell shape (`ConwayRulePresetTriangle`, `ConwayRulePresetSquare`,
  `ConwayRulePresetHexagon`); the triangle list includes "Sierpinski" (`/1`).
- Patterns: the pattern catalog (`ConwayPatterns`) offers patterns only for square cells, among them the Gosper glider
  gun; the replicator only for HighLife rules.
- Edge behavior: `BLOCK_XY` and `WRAP_XY`.
- Termination: the run ends when no cell is alive or no cell changed.

## Ideas

The measured values below come from a simplified copy of the rules, not from the application: the default configuration
(200 x 100 square cells, `WRAP_XY`, 30% living cells, rule 23/3) unless stated otherwise.

### 1. Neighborhood mode and growth presets for triangle cells

From #158 and #195.

- Add a selectable neighborhood mode (`NeighborhoodMode.EDGES_ONLY` and `EDGES_AND_VERTICES`, both already in
  `engine.neighborhood`) to the configuration. The maximum neighbor count of the rule input follows the cell shape
  and the mode.
- Add presets for triangle cells with the edges-only neighborhood, started from a single living cell (placed today
  with "Clear grid" and "Toggle cell" in the edit mode):
    - `B1/S` (no survival): a hexagonal fractal with triangular holes. Because the edge neighbors of a triangle always
      point in the other direction, only cells of one orientation are alive in each step, alternating between steps.
    - `B1/S0123` (living cells stay alive): a dense hexagonal "snowflake" with Sierpinski-like triangular holes,
      similar to the Ulam-Warburton automaton.

  A prototype outside the repository confirmed both shapes after 60 steps; the XOR rule `B13/S02` only produced
  concentric hexagonal rings. The images and the prototype scripts are in the comments of #158.

Open points:

- How can a single living cell in the center be offered as a start for the growth presets (e.g., an initialization
  option or a pattern)? Check whether it relates to #124.
- Should the initialization also offer a random start area in the center? Today, the living cells are always spread
  evenly over the whole grid, and the share is set in steps of 1%, so a run starts with at least 200 living cells (or
  none). Growth from a small center is interesting for several rules: with "Life Without Death", a random block of
  10 x 10 cells grows for about 520 steps (median), while a grid with 30% living cells stops changing after about 11.
  Non-uniform distributions in general: `engine-initial-distributions.md`.
- A true Sierpinski triangle needs directed growth (e.g., a start row at the edge instead of a single cell): add a
  preset or start pattern for it, or leave it out? Check whether the name of the existing preset "Sierpinski" (`/1`)
  still fits: a single living cell dies out after 2 steps with this rule, so it cannot produce a Sierpinski triangle.

### 2. Weighted triangle neighbors

From #158.

- For triangle cells with edges and vertices, count the 3 edge neighbors differently from the 9 vertex neighbors.
- Variants:
    - A: weighted sum (edge weight 2, vertex weight 1; sums 0 to 15), comma-separated notation (e.g., `S2,3,4/B4,5`)
      and checkbox rows 0 to 15.
    - B: rules over pairs (edge count 0 to 3, vertex count 0 to 9), a 4 x 10 checkbox matrix each for survival and
      birth, and a pair notation (e.g., `S1:2,2:1/B1:3`).
    - C: separate conditions (edge count in set E and vertex count in set V), two checkbox rows each for survival and
      birth.

Open points:

- Which weights or rules of the variants produce interesting behavior (stable shapes, oscillators, gliders) on
  triangle cells? Find them with a prototype as in topic 1.
- Should the vertex neighbors form two classes: 6 vertex neighbors with the same orientation and 3 vertex neighbors
  with the opposite orientation (across the tips)? This gives three neighbor classes (3 edge, 6 same-orientation
  vertex, 3 opposite-orientation vertex).
- Which variant is implemented?

### 3. Rule notation for counts above 9

From #158.

- Extend the rule input so that it can express counts above 9: neighbor counts 10 to 12 of triangle cells with edges
  and vertices, and the sums of weighted neighbors (topic 2). One notation should cover both.

Open points:

- Comma-separated counts, or another notation? The choice depends on the variant of topic 2.

### 4. Patterns

- Add further patterns for square cells, e.g., Diehard (from #158).
- Add patterns for hexagon and triangle cells. First find out which rules have gliders, oscillators, or stable shapes
  on these cell shapes; this overlaps with the analysis of topic 2.
- Offer a pattern for all rules with which it works: today, each pattern is available for exactly one rule, the
  replicator for 23/36 and the other 15 for 23/3. Ten of these 15 behave the same with HighLife (23/36), among them the
  glider and the lightweight spaceship, nine with "Coagulations", and the five still lifes also with "Maze",
  "Mazectric", and "Life Without Death".
- Rotate and mirror patterns before they are placed: today, their orientation is fixed, so a glider always flies to the
  lower right.
- Place patterns across wrapping edges, and show a hint when a pattern does not fit: today, a pattern that does not fit
  completely into the grid is not placed, without a hint, also with `WRAP_XY`. The Gosper glider gun cannot be placed at
  about 27% of the cells of the default grid.

Open points:

- Which patterns are added?
- Is the list of rules per pattern maintained by hand, or determined by running the pattern?

## Maybe in the future

Not planned; possibly never.

- Import patterns from files in a common pattern format (e.g., RLE or plaintext). Needs a mapping of the pattern format
  to the cell shapes; probably only for square cells.
- Cycle detection as a termination condition: end the run, or report it, when the grid repeats an earlier state with a
  short period (e.g., only oscillators are left). #72 kept the termination condition as it is; the user can pause the
  run. None of 200 runs ended by itself; all of them reached a repeating state, after about 2,650 steps (median) and at
  most 11,749 steps, with a period of 2 (197 runs) or 6 (3 runs).

## Discarded

- `WRAP_X` and `WRAP_Y` edge behavior: decided in #72; `BLOCK_XY` and `WRAP_XY` are enough.

## Covered elsewhere

- Configuration presets that set several values, e.g., a growth preset with its start cell: #124.
- Animated transitions of births and deaths: `ui-animated-and-spatial-rendering.md`.
- Simulations in which triangle cells are the only or the best cell shape: `simulation-triangle-ideas.md`.
- The remaining step time of #72 (neighbor objects per living cell and the `HashMap` of `SparseGridModel`) needs
  allocation-free neighbor lookups in the engine or another grid model; performance in the running application: #155.
