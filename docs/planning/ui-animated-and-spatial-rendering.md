# Animated and Spatial Rendering of the Simulations

**Status:** idea (not planned; after the 1.0 release, possibly never)

**Related issues:** none yet; related: #54 (rendering performance), #121 (seams at cell boundaries), #122
(connected-area display mode), #123 (polygon shapes for entities), #125 (PNG and GIF export)

## Idea

The simulations are drawn as a flat 2D grid seen from above, and each drawn step replaces the previous picture at
once. Four extensions could make the display livelier and closer to the topology of the grid:

1. animated movement: an entity that moves to another cell (e.g., a fish in Wa-Tor) is drawn in intermediate
   positions between the two cells,
2. smooth state transitions: a cell whose state changes fades from the old to the new color instead of switching at
   once (e.g., a burning tree in Forest-fire, a fading trail in ET Pets),
3. a 3D view of the grid on the surface that matches its edge behavior: a torus when both axes wrap (e.g., Wa-Tor), a
   cylinder when one axis wraps (e.g., Snake with wrap X and block Y), and a plane otherwise,
4. zoom and pan of the view at runtime.

The topics are independent of each other and can be decided and implemented separately. All of them are large or
uncertain, so research and design come before any issue.

## Current State

- `DrawCallThrottler` skips intermediate draws when drawing is slow; timed mode draws at most once per step, and batch
  mode draws only selected steps.
- The views draw on three stacked canvases (`base`, `dynamic`, `overlay`); `drawSimulation(...)` redraws all
  non-default cells of a step and knows nothing about the previous step (see #54).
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
- Shares the change tracking with the incremental drawing of #54; rotated shapes from #123 could also animate turns.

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
- Updating the texture in every drawn step costs a snapshot of the canvas; measure it together with #54.

## Topic 4: Zoom and Pan

- Panning already works through the `ScrollPane`; open is whether the mouse drag conflicts with the edit and select
  modes on the `overlay` canvas.
- Zoom at runtime either scales the canvases (blurry when enlarged) or redraws them with a new cell edge length (sharp,
  but recreates the painters as on start); the visible center must be kept (`computeVisibleCanvasCenter()`).
- Smallest and most concrete topic; a candidate for the first separate issue.

## Open Questions

- Which topic, if any, is worth implementing, and in which order?
- Does animation fit the purpose of the simulations, or does it hide the discrete steps that the user observes?
- Are animation and transitions switchable per simulation or globally (e.g., as a layout option of the config)?
- Is the 3D view a separate window, a tab, or a replacement of the 2D canvas?
- Does a GIF recording (#125) capture the intermediate frames or only one frame per step?
