# Simulation lab

The Simulation lab (`de.mkalb.etpetssim.simulations.lab`) is a development tool and a visual test bench for grid
rendering, cell shapes, neighborhoods, edge behavior, the grid initializers and patterns of `engine.support`, and the
drawing toolkit of `ui`, including methods that no simulation uses yet. It is built like the other simulations, with
the same `simulations.core` classes, but its steps change no cells. It is hidden from the start screen and the README
and is started only with a command-line alias (PowerShell on Windows; on Linux and macOS, use `./gradlew`
instead of `.\gradlew.bat`):

```powershell
.\gradlew.bat :app:run --args="--simulation=lab"
```

The alias `simulationlab` works as well.

The manual [`lab.md`](../simulations/lab.md) describes the operation: the configuration with its values, the visible
effect of the choices, the mouse, and the meaning of the highlights. This document contains only the technical details.

## Configuration

- The bounds of the grid size are `GridSize.MIN_SIZE` and `GridSize.MAX_SIZE`; `LabConstraints` defines all other
  limits and defaults. `LabConfigViewModel` rejects a grid size that `GridStructure.isValid` does not allow for the
  cell shape and edge behavior.
- The test interval demonstrates the interval input of `ui` (`InputIntegerIntervalProperty` with
  `FXComponentFactory.createLabeledIntIntervalSpinners`).
- `AbstractConfigView.bindDisabledWhileUnused` disables the percentage and the pattern by the distribution
  (`LabDistribution.usesHighlightedPercent` and `usesPattern`), and the neighborhood mode while hexagon cells are
  selected, as in all simulations that offer it.

## Grid Models

The grid model selection (`LabGridModelType`) chooses the `WritableGridModel` implementation, so that both can be
compared for every distribution and grid size; the highlighted cells are the same for the same seed. "Sparse" is the
default.

| Grid model | Class             | Storage                             | Used by                                                                 |
|------------|-------------------|-------------------------------------|-------------------------------------------------------------------------|
| Sparse     | `SparseGridModel` | `HashMap` of the non-`NORMAL` cells | Conway, Extraterrestrial pets, Rebounding, Snake, Sugar, Langton's ants |
| Array      | `ArrayGridModel`  | one entity reference per cell       | Forest, Wa-Tor, Langton's terrain                                       |

## Distributions

Each distribution sets `LabEntity.HIGHLIGHTED` on `NORMAL` with one method of `GridInitializers`:

| Distribution           | `GridInitializers` method |
|------------------------|---------------------------|
| Random, exact share    | `fillWithPercent`         |
| Random per cell        | `fillWithProbability`     |
| Random cells (shuffle) | `placeAtRandomCells`      |
| Grid edge              | `placeBorder`             |
| Pattern                | `placePattern`            |

`fillWithPercent` and `placeAtRandomCells` place the same number of cells, the rounded percentage of all cells, with
different algorithms: `fillWithPercent` decides cell by cell, `placeAtRandomCells` (as in Wa-Tor, Snake, and Rebounding)
collects all normal cells in a list, shuffles it, and highlights its first cells.

`placeBorder` and `placePattern` have no cancellation check; the lab uses them deliberately without one
(`// Rule deviation (simulations.md)` in `LabSimulationManager`), so that it shows their behavior on large grids
before a simulation uses them.

## Patterns

`LabPatterns` builds the patterns with `GridPatterns` and the transformations of `GridPattern` and scales them to the
grid; `minSide` is the smaller of grid width and height.

- Cross: a `horizontalLine` and a `verticalLine` of the odd length `max(3, minSide / 2)`, moved with `shift` to cross
  at their centers and joined with `combine`.
- Diagonals: an X of two diagonal lines with the same length as the cross, created with `of` from an entity and the
  offsets (i, i) and (i, -i) around the origin and moved to the origin with `normalize`.
- Rectangle outline: a `rectangleOutline` of half the grid width and height.
- Nested rectangles: up to four `rectangleOutline`s, the outer one three quarters of the grid width and height, each
  further one 2 cells inside the previous one.
- Rotations: an L of a vertical arm (`max(2, minSide / 8)` cells) and a shorter foot, in four quadrants: unchanged
  (top left), `rotate90` (top right), `rotate180` (bottom right), and `rotate270` (bottom left).
- Mirrors: the same L, unchanged (top left), `flipX` (top right), `flipY` (bottom left), and `flipX` with `flipY`
  (bottom right).
- Parity: the same L, unchanged in all four quadrants and moved with `shift` by the step of the rotations plus one,
  an odd number: not moved (top left), by columns (top right), by rows (bottom left), and by both (bottom right).

The anchor places a pattern at the center of the grid, rounded down to an even column and row, so that the pattern
keeps the parity it is designed for (see the Javadoc of `GridInitializers.placePattern`); cells outside the grid are
skipped. Offsets, rotations, and mirrors work on coordinates, which distorts the shapes on triangle and hexagon grids;
the lab shows this and does not correct it. The pattern "Parity" shows the effect of the parity: on squares, all four
copies look the same. On triangles, the orientation of a cell depends on the parity of column plus row, so the copies
top right and bottom left differ, while the copy bottom right looks like the one top left. On hexagons, only the column
parity matters, so the copies on the right differ from those on the left.

## Base Layers

`LabMainView.initializeSimulation` draws the canvas background, the grid background (`fillGridBackground`), and the base
layer (`LabBaseLayer`) once at the start, independent of the model. The checkerboard uses `drawCell` or
`drawCellInnerCircle`, depending on the cell display mode.

In the painter test, cell *i* in row-major order shows the drawing variant *i* modulo 36 on a thin gray cell outline, so
that the test works for every grid size and cell shape:

| Number  | Variant                                                                                                 |
|---------|---------------------------------------------------------------------------------------------------------|
| 0 – 5   | `drawCellBoundingBox` with `StrokeType` `INSIDE`, `OUTSIDE`, and `CENTERED`, each without and with fill |
| 6 – 11  | `drawCellInnerCircle`, in the same order                                                                |
| 12 – 17 | `drawCellOuterCircle`, in the same order                                                                |
| 18      | `drawScaledCell` with the scale 0.6                                                                     |
| 19      | `drawTriangleMatchingCellWidth`                                                                         |
| 20      | `drawHexagonMatchingCellWidth`                                                                          |
| 21 – 24 | `drawCellFrameSegment` with `CellShapeSide` `TOP`, `BOTTOM`, `LEFT`, and `RIGHT`                        |
| 25      | `drawCenteredTextInCell` with "Aa"                                                                      |
| 26      | `drawCenteredTextAt` with "+" at the top-left quarter point of the cell bounds                          |
| 27      | `drawPolygon`: a diamond in the cell bounds                                                             |
| 28      | `drawPolyline`: a zigzag in the cell bounds                                                             |
| 29      | `drawPixelDirect`: pixels on the diagonal of the cell bounds from the top left                          |
| 30      | `drawPixelRect`: pixels on the diagonal of the cell bounds from the top right                           |
| 31 – 33 | `drawCell` filled with `createHorizontalGradient`, `createVerticalGradient`, and `createRadialGradient` |
| 34 – 35 | `drawCenteredTextInCell` with the emojis 🌲 and 🐟 in the emoji font                                     |

The texts and numbers need the cell font and the emojis the emoji font; both fonts exist only from a minimum cell size,
so the emojis also show from which edge length the cell display mode `EMOJI` of other simulations draws emojis. The
painter test is a visual check that complements `FXGridCanvasPainterTest`.

The checkbox "Cell text" (`LabCellText`) exists because text is the largest drawing cost on the FX thread. The variants
25, 26, 34, and 35, which test the text methods, and the texts of the dynamic layer stay without it.

The checkbox "Grid background" (`LabGridBackground`) applies to both color modes and all base layers.

With the base layer "None", the dynamic layer and the overlay can be tested alone, and the duration of a start contains
no drawing time.

## Simulation

- The dynamic layer shows the highlighted cells and the neighborhood highlights, the overlay the selected cell and the
  hover drawings.
- `LabStepLogic` copies the highlighted cells unchanged, and `LabTerminationCondition` is always fulfilled.
- `ControlViewModel.createWithMinStepDuration` sets the initial step duration.
- The observation panel shows the number of highlighted and normal cells with their extrema and a chart of the
  highlighted cells (`LabStatistics`).
- `LabUserAction` implements the edit action "Switch cell".

The colored border around the canvas comes from `lab.css`, which overrides the shared border of `scene.css` with one
color gradient per side.

The base and dynamic layers repeat the cells of the opposite side in the gaps at wrapping edges
(`GridCanvasGeometry.computeRepeatedCoordinates`); the overlay is not repeated. In the painter test, the variants 26 to
30 and the variant numbers are missing in the repeated cells, because they are drawn at canvas positions.

## Mouse

The hover drawings compare two methods of `GridCanvasGeometry`: the red outline shows the result of
`estimateGridCoordinate`, the dark slate blue bounding box the result of `fromCanvasPosition`.

The tooltip is the one shared by all simulations (`CellTooltip`). Its ring distance comes from the radius rings of
`LabNeighborhoodHighlights` (`findRingRadius`) up to `RING_MAX_RADIUS`. The coordinate difference is
`GridCoordinate.offsetTo`; `GridOffset.manhattanLength()` and `euclideanLength()` are not shown, because they are
meaningful only for squares.

`LabNeighborhoodHighlights` also provides the data of the highlights of a selected cell:

| Highlight                       | Source                                                                                           |
|---------------------------------|--------------------------------------------------------------------------------------------------|
| Gold / tomato inner circle      | `CellNeighborhoods.cellsByRadiusRings`; stroke width by `RadiusRingCell.reachedFromPreviousRing` |
| Orange outline                  | `CellNeighborhoods.neighborCoordinatesWithinRadius`, without edge behavior                       |
| Yellow / smaller goldenrod fill | `CellNeighborWithEdgeBehavior.isEdgeConnection` / `isVertexConnection`                           |
| Arrows                          | `CellNeighborWithEdgeBehavior.direction`                                                         |
| Dark orange / dark red outline  | `EdgeBehaviorResult` with the action `VALID` / `WRAPPED`                                         |
| Dark red fill                   | `EdgeBehaviorResult` with the action `BLOCKED`; `ABSORBED` is not drawn                          |

## Large Grids

The grid size reaches `GridSize.MAX_SIZE` so that the lab exposes the limits of the engine and the drawing toolkit
before a simulation meets them. Expected limits are findings, not bugs:

- Memory: the step runner keeps two grid models of up to about 268 million cells, because `SynchronousStepRunner`
  creates the second one with `copyWithDefaultEntity()`. With "Array", each model holds one reference per cell, i.e.,
  about 1 GiB with compressed references at 16 384 x 16 384, independent of the distribution; with "Sparse", the
  memory grows with the number of highlighted cells. "Random cells (shuffle)" also holds a list of all normal cells
  during the initialization, with one coordinate object per cell.
- Drawing time: `FXGridCanvasPainter` skips the cells outside the canvas limit of `AbstractMainView`, so the drawing
  cost grows with the canvas size; the base layer and the dynamic layer still iterate over all cells or all
  highlighted cells, which costs time on very large grids. The checkbox "Cell text" removes the largest cost of the
  visible cells, the texts.
- Initialization time: "Grid edge", "Pattern", the shuffle of "Random cells (shuffle)", and the allocation of the grid
  models have no cancellation check; after Cancel, they run to their end in the background, and a new start waits
  for them.

## Methods Used Only by the Lab

Outside their own class, main code uses these methods only in the lab. They are not dead code; when the corresponding
lab feature is removed, remove only those that their own class does not use either.

- `GridStructure.coordinatesStream`
- `GridCoordinate.offsetTo`
- `CellNeighborWithEdgeBehavior.isEdgeConnection` and `isVertexConnection`
- `CellNeighborhoods.neighborCoordinatesWithinRadius`
- `GridInitializers.fillWithProbability`, `placeBorder`, and `placePattern`
- `GridPatterns.empty`, `of` with an entity and offsets, `combine`, `horizontalLine`, `verticalLine`, and
  `rectangleOutline`
- `GridPattern.width`, `height`, `shift`, `rotate90`, `rotate180`, `rotate270`, `flipX`, and `flipY`
- `GridCanvasGeometry.estimateGridCoordinate`
- `FXGridCanvasPainter`: `fillGridBackground`, `drawCellBoundingBox`, `drawScaledCell`,
  `drawTriangleMatchingCellWidth`, `drawHexagonMatchingCellWidth`, `drawCellFrameSegment`, `drawCenteredTextAt`,
  `drawPolygon`, `drawPolyline`, `drawPixelDirect`, `drawPixelRect`, and `drawCircle`
- `FXPaintFactory.createHorizontalGradient`, `createVerticalGradient`, and `createRadialGradient`
