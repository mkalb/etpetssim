# Animated and Spatial Rendering of the Simulations

**Status:** idea (not planned; after the 1.0 release, possibly never)

**Related issues:** none yet; related: #121 (seams at cell boundaries), #122 (connected-area display mode), #123
(polygon shapes for entities), #125 (PNG export), #193 (GIF recording), #218 (keyboard shortcuts), #277 (notification at
the end of a simulation)

## Idea

The simulations are drawn as a flat 2D grid seen from above, and each drawn step replaces the previous picture at
once. Six extensions could make the display livelier, more flexible, and closer to the topology of the grid:

1. animated movement: an entity that moves to another cell (e.g., a fish in Wa-Tor) is drawn in intermediate
   positions between the two cells,
2. smooth state transitions: a cell whose state changes fades from the old to the new color instead of switching at
   once (e.g., a burning tree in Forest-fire, a fading trail in ET Pets),
3. a 3D view of the grid on the surface that matches its edge behavior: a torus when both axes wrap (e.g., Wa-Tor), a
   cylinder when one axis wraps (e.g., Snake with wrap X and block Y), and a plane otherwise; or an isometric or side
   view of the flat grid with raised cells, possibly only as an image export,
4. zoom and pan of the view at runtime,
5. a short animation in the center of the canvas when a simulation starts or ends,
6. a modal dialog that shows the current step in alternative 2D and 3D views and color modes while the simulation is
   not running.

Topic 6 provides the window for the 3D views of Topic 3. Otherwise, the topics are independent of each other and can be
decided and implemented separately. Most of them are large or uncertain, so research and design come before any issue.

## Current State

- `DrawCallThrottler` skips intermediate draws when drawing is slow; timed mode draws at most once per step, and batch
  mode draws only selected steps.
- The views draw on three stacked canvases (`base`, `dynamic`, `overlay`); `drawSimulation(...)` redraws all
  non-default cells of a step and, except for Langton's ant, does not consider the previous step (see
  `ui-rendering-performance.md`).
- ET Pets already maps the trail intensity to a color gradient, so a trail fades step by step, but without a
  transition between the steps.
- The canvas lies in a pannable `ScrollPane` (`AbstractMainView`). The cell edge length is a layout value of the
  config and takes effect only when the simulation starts.

## Topic 1: Animated Movement

- Needs the movements of a step (from-to pairs per entity), not only the resulting grid. Candidates: record them in
  the step logic, or derive them from a diff of two steps, which is ambiguous for entities of the same type.
- Draws several frames per step with an `AnimationTimer` on the JavaFX Application Thread; the step driver
  (`SimulationTimer`) stays separate (`.claude/rules/simulations.md`, "Threading").
- Movements across a wrapped edge must be split or shortened, so that an entity does not cross the whole grid.
- Only useful when the step interval is long enough; fast runs and batch mode skip the animation.
- Shares the change tracking with the incremental drawing (Topic 2 of `ui-rendering-performance.md`); rotated
  shapes from #123 could also animate turns.

## Topic 2: Smooth State Transitions

- Interpolates the color of a cell between the drawn steps; needs the previous state of each changed cell.
- Candidates: Forest-fire (tree, burning, empty), the ET Pets trails, Conway's Game of Life (birth and death).
- Same frame driver and change tracking as Topic 1; the cost grows with the number of changed cells per step.

## Topic 3: 3D View on a Torus or Cylinder

- Possible approach with JavaFX 3D (in `javafx.graphics`, no new module): render the 2D grid as an image, use it as
  the diffuse map of a `PhongMaterial`, and map it onto a `MeshView` of a torus, a cylinder, or a plane in a `SubScene`
  with a `PerspectiveCamera`; check `Platform.isSupported(ConditionalFeature.SCENE3D)`.
- The texture works for all cell shapes, because it is the drawn 2D grid; the engine already enforces the grid sizes
  that wrapping needs.
- A torus distorts the grid (the inner ring is shorter than the outer ring); a rendering in the plane stays the main
  view.
- Probably a read-only view: selecting and editing cells in 3D needs picking through texture coordinates.
- The view is shown in the dialog of Topic 6, so the texture is created only once, from the snapshot of the current
  step. A live view would cost a snapshot of the canvas in every drawn step and is not planned.

### Variant: Isometric or Side View as an Export

- Shows the flat grid at an angle (isometric or from the side) and draws cells as raised prisms. The height could show a
  value of the cell (e.g., the sugar amount in Sugarscape or the trail intensity in ET Pets) or its entity type.
- As an export, it renders a single image of the current step: no update cost per step, no picking of cells, and no
  replacement of the 2D view. It could reuse the PNG writing of #125.
- Open: JavaFX 3D with a `ParallelCamera`, or prisms drawn as polygons on a 2D canvas from back to front; the number of
  prisms that is feasible for large grids; and which simulations have a meaningful height.
- Can also be shown in the dialog of Topic 6, as its last stage.

## Topic 4: Zoom and Pan

- Panning already works through the `ScrollPane`; open is whether the mouse drag conflicts with the edit and select
  modes on the `overlay` canvas.
- Variant A, scaling the canvases: simple and also possible while the simulation is running, but blurry when enlarged.
- Variant B, redrawing with a new cell edge length while the simulation is paused: sharp, and preferred. The cell edge
  length is part of the config, but the simulation logic does not use it; the view reads it only when it creates the
  painters (`AbstractMainView.handleSimulationInitialized()`). The zoom can therefore be a value of the view that leaves
  the config of the run unchanged. It recreates the painters as on start and draws the current step again.
- Both variants must keep the visible center (`computeVisibleCanvasCenter()`).
- Limits of variant B: the canvas size is limited (`AbstractMainView.computeCanvasSize(..)`), more strictly with display
  scaling above 100 percent, so a large grid is cut off when enlarged unless only the visible area is drawn (Topic 4
  of `ui-rendering-performance.md`); with small cells, texts and emojis are not drawn.
- Open: where the zoom control is placed; whether the mouse wheel zooms or scrolls; whether the config view shows the
  zoomed cell edge length or keeps the value for the next start; and whether a restart resets the zoom.
- Smallest and most concrete topic; a candidate for the first separate issue.

## Topic 5: Start and End Animation

- A short highlight in the center of the visible area when a run starts or ends, e.g., a symbol or a text that appears
  and fades out.
- The end is the more useful case: when a run ends by itself, the state changes only to `PAUSED`, as after a pause by
  the user. #277 shows the end in the notification line; the highlight would show it on the canvas as well. It could
  also name the reason (e.g., all sharks died out), which the termination conditions do not report today.
- The start must not cover or delay the first steps, so its animation is very short or runs before the first step.
- Possible approach: a JavaFX node above the `ScrollPane` with a `FadeTransition` or `ScaleTransition`, so that it stays
  centered while scrolling, can be styled with CSS, and does not change the canvases. The hint for skipped draws
  (`AbstractMainView.showSkipOverlay(...)`) is a simpler model that draws on the `overlay` canvas.
- Independent of Topics 1 and 2: it needs no change tracking and no frames per step.
- Open: whether it also appears after a cancellation, an error, and a batch run; whether it can be switched off; whether
  all simulations share one animation; and whether a sound belongs to it (`simulation-sound-ideas.md`).

## Topic 6: Dialog for Alternative Views

- A modal dialog shows the current step in other graphical views, which the user can rotate, and in other color modes.
  It works for all simulations and is more flexible than the main view, which stays unchanged.
- Available while a simulation is drawn and its state is `PAUSED`, `FINISHED`, or `CANCELED`. The dialog is modal, so
  neither steps nor edit actions change the grid while it is open; it needs no copy of the grid model and no updates.
- Opened with a button in the control view, next to the button of the PNG export (#125), because the control view is
  visible in every simulation. The shortcut `F7` is reserved for this button in #218.
- The PNG export in the control view stays, because it also works while a simulation is running. The dialog gets its own
  save action for the selected view and reuses the PNG writing of #125.
- Most views need only the snapshot of the canvas (`AbstractMainView.createCanvasSnapshot()`), so they work for all
  simulations and cell shapes without code per simulation. Views with raised cells need the grid model and a height per
  cell from each simulation.
- Color modes are filters on the finished image, e.g., grayscale, black and white, and inverted. Different colors of the
  same brightness look the same in grayscale. Separate color palettes per entity are a possible later extension. The
  color modes of the Simulation lab (`LabColorMode`) are not a model, because `LabMainView` hard-codes two separate
  color schemes.
- Possible stages:
    1. the dialog with a 2D view that can be rotated by 90 degrees, the color modes, and the save action,
    2. the 3D views of Topic 3 (plane, cylinder, and torus) with free rotation,
    3. raised cells (variant of Topic 3).
- Open: the final list of views and color modes; the threshold for black and white; whether a 2D view can also be
  rotated freely or mirrored; the size of the preview for large canvases (e.g., 6400 x 4800 pixels) and whether such
  an image works as a 3D texture; the size of a saved 3D view; and whether the dialog shares infrastructure with a
  dialog for charts and statistics.
- These points are design proposals. An issue created from this topic needs further refinement first.

## Open Questions

- Which topic, if any, is worth implementing, and in which order?
- Does animation fit the purpose of the simulations, or does it hide the discrete steps that the user observes?
- Are animation and transitions switchable per simulation or globally (e.g., as a layout option of the config)?
- Does a GIF recording (#193) capture the intermediate frames or only one frame per step?
