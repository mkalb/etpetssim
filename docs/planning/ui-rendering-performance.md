# Rendering Performance

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #54 (former issue of this evaluation, closed), #153 (skip drawing cells outside
the canvas, done), #217 (canvas size with display scaling, done), #155 (performance and stability in the running
application), #122 (connected-area display mode), #234 (wrong shapes of single cells)

## Idea

Most simulations redraw all non-default cells in every drawn step, even if only a few cells have changed. This plan
collects measurements and possible optimizations. It replaces the issue #54.

Measure first (Topic 1): an optimization is worthwhile only where drawing is a real bottleneck. When a topic is planned,
turn it into an issue and shorten it here to a reference; a discarded topic keeps a short reason.

## Current State

- The views draw on three stacked canvases (`base`, `dynamic`, and `overlay`). `drawSimulation(..)` clears the dynamic
  canvas and draws the cells of the current step.
- Only Langton's ant draws incrementally: it keeps the terrain on the base canvas and, when no step was skipped since
  the last draw (`lastDrawnStepCount`), draws only the cells of the ants. After skipped draws, it draws all visited
  cells again. The other simulations do not use `lastDrawnStepCount`.
- ET Pets draws rock and water on the dynamic canvas in every drawn step, although they change only through edit
  actions.
- `FXGridCanvasPainter.drawCell(..)` draws a polygon for all cell shapes. `drawPixelDirect(..)` uses the `PixelWriter`,
  but only the Simulation lab calls it.
- Cells outside the canvas are not drawn (#153), but the loops still visit them.
- The canvas size is limited (`AbstractMainView.computeCanvasSize(..)`), more strictly with display scaling above 100
  percent (#217), because JavaFX rounds the scaling up to a whole number for the canvas textures.
- In timed mode, `SimulationTimer` computes and draws each step on the JavaFX Application Thread. Batch mode computes
  the steps on a background thread and draws on the JavaFX Application Thread.
- `DrawCallThrottler` skips up to four draws in a row when the average drawing time exceeds a threshold; final steps are
  always drawn. This adaptive approach is preferred over a fixed rate such as every third step.

## Measurements

- #153, 200 x 200 hexagon cells in the Simulation lab, without text: drawing the base layer took 7 ms on the JavaFX
  Application Thread, but the rendering that follows, which includes the dynamic layer, took 381 ms.
- #153: visiting a cell outside the canvas costs about 40 ns, i.e., about 10 s for 16,384 x 16,384 cells.
- #121: one path for all cells of the same color was faster than single polygons and left no seams between them.

## Topics

### Topic 1: Measurements per Simulation

Measure the duration of the drawing, the rendering, and the steps of each simulation on typical and large grids, to
find the real bottlenecks. The Simulation lab is the tool for measurements of the drawing (`simulation-lab-roadmap.md`).

Open points:

- Coordinate the grid sizes and the procedure with #155.
- Is a minimum speedup required before an optimization adds complexity?

### Topic 2: Draw Only Changed Cells

Draw only the cells that have changed since the last drawn step. It suits simulations in which few cells change per
step.

Open points:

- Where the changes are tracked: in the model, in the step runner, or by comparing two steps.
- How the changes of skipped draws are collected.
- Whether the tracking is shared with the heatmap (Topic 9 of `ui-statistics-ideas.md`) and with animated movement
  (Topic 1 of `ui-animated-and-spatial-rendering.md`).

### Topic 3: Draw Static Content Once

Draw content that rarely changes on the base canvas and redraw it only after a change, first rock and water in ET Pets.
#122 plans the same for connected areas; do both together.

### Topic 4: Draw Only the Visible Area

Two stages:

1. The loops visit only the coordinates of the canvas area, as a range computed from the geometry, instead of all
   coordinates or all non-default cells. This changes the drawing loops of the main views.
2. The canvas has only the size of the visible part of the `ScrollPane`. This removes the limit of the canvas size and
   saves most of the texture memory, but scrolling then has to redraw the canvas.

### Topic 5: Cheaper Drawing of a Cell

- `fillRect` instead of a polygon for square cells. This concerns only the speed; square cells have no seams (#121).
- One path for all cells of the same color. It also avoids the wrong shapes of #234, but does not suit cells with many
  different colors.
- A `WritableImage` or the `PixelWriter` for small cells.

Open point: whether an image also works for triangle and hexagon cells and for cells with a border, or only for small
square cells.

### Topic 6: Throttling by the Rendering Time

`DrawCallThrottler` and the view timeout of `MainViewModel` measure only the time on the JavaFX Application Thread, in
which the drawing commands are buffered, not the rendering that follows. On large grids, the UI may therefore stutter
although neither takes effect (not verified in the running application).

Open point: how the rendering time can be measured, e.g., by the gap between two pulses.

### Topic 7: Steps in Timed Mode on a Background Thread

Compute the steps of the timed mode on a background thread, as in batch mode, if they block the UI on large grids.
Decide this only after the measurements of Topic 1.
