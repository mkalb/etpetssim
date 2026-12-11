# Simulation Lab - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #139 (Simulation Lab review, done), #153 (skip drawing cells outside the canvas, done), #54
(rendering performance), #58 (statistics history and charts)

## Goal

The Simulation Lab is a development tool and a visual test bench for the engine and the drawing toolkit of `ui`; it is
hidden from the start screen. Details are in `docs/development/simulation-lab.md`.

It is also the tool for performance measurements of the engine and the drawing on large grids, as in #139 and #153.

## Current state

State after #139 and #153. `docs/development/simulation-lab.md` describes the configuration, the grid models, the
distributions, the patterns, the base layers, the mouse, the large grids, and the methods used only by the lab.

- #139 handled all improvements of its review itself and created no follow-up issues except #153.
- `MainViewModel` logs the duration of the simulation manager construction (`managerDurationMillis`) for all
  simulations; the measurements of #139 and #153 used temporary measurement code that was removed afterwards.

## Ideas

### 1. Further patterns

From #139.

- Add further patterns to `LabPatterns` when a `GridPatterns` or `GridPattern` method needs a visual check; #139 left
  this to the maintainer, iteratively.

### 2. Agent proposals

Not from #139; proposed by the agent during the roadmap update.

- Measurement values in the UI: show the duration of the initialization (today only logged as
  `managerDurationMillis`) and of the last drawing in the observation view of the lab, so that a measurement needs no
  log reading and no temporary code. #58 (idea 7) covers the step durations of the other simulations; the lab records
  no step timing.
- Repeatable measurement runs: a permanent way to repeat the measurement tables of #139 and #153 with fixed
  configurations (e.g., a test tagged like the skill tests and excluded from `app:test`), instead of temporary
  measurement code for each issue.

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
