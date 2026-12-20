# Simulation lab - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #139 (Simulation lab review, done), #153 (skip drawing cells outside the canvas, done), #54
(rendering performance)

## Goal

The Simulation lab is a development tool and a visual test bench for the engine and the drawing toolkit of `ui`; it is
hidden from the start screen. Details are in `docs/development/simulation-lab.md`.

It is also the tool for performance measurements of the engine and the drawing on large grids, as in #139 and #153.

## Current state

State after #139 and #153. `docs/development/simulation-lab.md` describes the configuration, the grid models, the
distributions, the patterns, the base layers, the mouse, the large grids, and the methods used only by the lab.

- #139 handled all improvements of its review itself and created no follow-up issues except #153.
- `MainViewModel` logs the duration of the simulation manager construction (`managerDurationMillis`) for all
  simulations; the measurements of #139 and #153 used temporary measurement code that was removed afterwards.

## Ideas

### 1. Patterns

The first idea is from #139.

- Add further patterns to `LabPatterns` when a `GridPatterns` or `GridPattern` method needs a visual check; #139 left
  this to the maintainer, iteratively.
- Place the selected pattern at the selected cell with an edit action. Today, a pattern is always at the center of the
  grid, at an even column and row, and scaled so that it fits; the edit mode switches only single cells. The lab
  therefore cannot show that `GridInitializers.placePattern` skips cells outside the grid and does not continue a
  pattern across wrapping edges, and only the pattern "Parity" shows the effect of an odd column or row.

### 2. Agent proposals

Not from #139; proposed by the agent during the roadmap update.

- Measurement values in the UI: show the duration of the initialization (today only logged as
  `managerDurationMillis`) and of the last drawing in the observation view of the lab, so that a measurement needs no
  log reading and no temporary code. `ui-statistics-ideas.md` (Topic 6) covers the step durations of all simulations;
  a step of the lab changes no cells, so its duration shows only the overhead of a step.
- Repeatable measurement runs: a permanent way to repeat the measurement tables of #139 and #153 with fixed
  configurations (e.g., a test tagged like the skill tests and excluded from `app:test`), instead of temporary
  measurement code for each issue.

### 3. Neighborhood highlights

- Configurable radii, and a selection of the highlights that are drawn. Today, the rings 3 and 5 and the neighbor
  coordinates within radius 2 are fixed, and all highlights are always drawn together, so that they partly cover each
  other. The rings 1, 2, and 4 are not drawn, and the hover shows only `> 5` beyond radius 5, while the engine allows
  radii up to 100 (`CellNeighborhoods.MAX_RADIUS`). On the default grid (16 x 8 with wrapping edges), ring 5 is already
  incomplete: with square cells and the neighbors at edges and vertices, it has 16 instead of 40 cells.
- Make the edge behavior results `BLOCKED` and `ABSORBED` visible within the grid, e.g., as an arrow or a marked edge of
  the selected cell. Today, `BLOCKED` is drawn at the coordinate outside the grid, and `ABSORBED` is not drawn. With
  square cells, both are invisible, so that `BLOCK_XY` and `ABSORB_XY` look the same; with triangle and hexagon cells,
  only parts of the blocked cells appear in the gaps at the border of the grid.

Open points:

- Which maximum radius is useful? While a cell is selected, the hover computes all rings again for each mouse movement;
  radius 100 means up to 40,401 square cells. A larger radius needs a low limit or stored rings.

### 4. Painter test

- Add variants that draw an emoji. Today, none of the 34 variants does, and the lab does not offer the cell display mode
  `EMOJI`, so the size, the centering, and the font of emojis can be checked only in other simulations (e.g., Wa-Tor).
  This also helps to check the fonts on Linux (#160).

## Maybe in the future

Not planned; possibly never.

## Discarded

- Steps that change cells: decided in #139; the other simulations show how steps work.
- Disabling the cell display mode for the painter test: decided in #139; it would need an extension of
  `AbstractConfigView.createLayoutPane(..)`.
- Lab tests over triangle and hexagon cells: decided in #139; the initializers and the lab model do not use the cell
  shape, and the visual effects were checked in the running application.

## Covered elsewhere

- Further drawing optimizations that #153 left as possible later steps (iterating only over the visible coordinates, a
  virtual canvas for the visible viewport, cheaper shapes such as `fillRect` for squares): #54 (rendering performance).
