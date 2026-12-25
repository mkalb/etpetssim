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

## Configuration

- Structure: cell shape, edge behavior, grid width and height (8 to 16 384 each, `GridSize.MAX_SIZE`), and grid model
  (see "Grid Models").
- Layout: cell edge length (1 to 1000), cell display mode (shape or circle, each with or without border; used by the
  checkerboard), color mode (color or grayscale), base layer (see "Base Layers"), and cell text and grid background
  (two checkboxes, both checked by default).
- Initialization: seed, distribution of the highlighted cells (see "Distributions"), the percentage of highlighted
  cells (0 to 100 %, default 10 %), the pattern (see "Patterns"), and a test interval (1 to 1000, default 60 to 100).
  The test interval has no effect on the lab; it demonstrates the interval input of `ui`, two coupled spinners for a
  lower and an upper value that limit each other, so that the lower value cannot exceed the upper value.
- Rules: neighborhood mode.

As in the other simulations, the config controls are disabled while the simulation cannot start. The percentage is
disabled while the distribution is not random, the pattern while the distribution is not "Pattern". The neighborhood
mode is disabled while hexagon cells are selected, as in all simulations that offer it (`AbstractConfigView`).

## Grid Models

The grid model selection (`LabGridModelType`) chooses the `WritableGridModel` implementation, so that both can be
compared for every distribution and grid size; the highlighted cells are the same for the same seed. "Sparse" is the
default.

| Grid model | Class             | Storage                             | Used by                                                 |
|------------|-------------------|-------------------------------------|---------------------------------------------------------|
| Sparse     | `SparseGridModel` | `HashMap` of the non-`NORMAL` cells | Conway, Extraterrestrial pets, Rebounding, Snake, Sugar |
| Array      | `ArrayGridModel`  | one entity reference per cell       | Forest, Wa-Tor, Langton's terrain                       |

## Distributions

The distribution decides which cells are highlighted at the start (`LabEntity.HIGHLIGHTED` on `NORMAL`):

| Distribution           | `GridInitializers` method | Amount                                         |
|------------------------|---------------------------|------------------------------------------------|
| Random, exact share    | `fillWithPercent`         | exactly the percentage of all cells, rounded   |
| Random per cell        | `fillWithProbability`     | each cell independently, with the percentage   |
| Random cells (shuffle) | `placeAtRandomCells`      | exactly the percentage of all cells, rounded   |
| Grid edge              | `placeBorder`             | the outermost rows and columns                 |
| Pattern                | `placePattern`            | the selected pattern at the center of the grid |

The same seed gives the same cells. "Random, exact share" and "Random cells (shuffle)" place the same number of cells
with different algorithms: `fillWithPercent` decides cell by cell, `placeAtRandomCells` (as in Wa-Tor, Snake, and
Rebounding) collects all normal cells in a list, shuffles it, and highlights its first cells.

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
skipped. Offsets, rotations, and mirrors work on coordinates, so the shapes look distorted on triangle and hexagon
grids; the lab shows this and does not correct it. The pattern "Parity" shows the effect of the parity: on squares,
all four copies look the same. On triangles, the orientation of a cell depends on the parity of column plus row, so the
copies top right and bottom left differ, while the copy bottom right looks like the one top left. On hexagons, only
the column parity matters, so the copies on the right differ from those on the left.

## Base Layers

The base layer is drawn once at the start, on a black canvas and, by default, a grid background (a horizontal gray
gradient, white in grayscale). It does not depend on the distribution or the model.

- Checkerboard: four colors by column and row parity (four grays in grayscale), drawn as shapes or inner circles by
  the cell display mode, with the coordinate in each cell.
- Painter test: cell *i* in row-major order shows the drawing variant *i* modulo 36 on a thin gray cell outline, with
  the number of the variant below its center, so that the test works for every grid size and cell shape. The color
  mode switches the fill, stroke, and accent colors to grays.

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

The checkbox "Cell text" (`LabCellText`) switches off the coordinates of the checkerboard and the variant numbers of
the painter test, because text is the largest drawing cost on the FX thread. The variants 25, 26, 34, and 35, which test
the text methods, and the texts of the dynamic layer stay.

The checkbox "Grid background" (`LabGridBackground`) switches off the grid background in both color modes and for all
base layers. Then the black canvas is visible in the gaps at grid edges without wrapping (triangle and hexagon cells),
between the circles of the circle display modes, and in the base layer "None". The dark numbers, strokes, and texts that
the painter test draws directly on the background are hard or impossible to see on black.

The base layer "None" draws nothing on the canvas and grid background, so that the dynamic layer and the overlay can be
tested alone and the duration of a start contains no drawing time.

## Simulation

- Start creates the grid. The dynamic layer fills the highlighted cells in translucent red.
- Steps leave all cells unchanged. The termination condition is always fulfilled, so the simulation pauses after each
  step while the termination check of the control panel is active.
- The step duration starts at its minimum.
- The observation panel shows the number of highlighted and normal cells with their extrema and a chart of the
  highlighted cells.
- In edit mode, the action "Switch cell" switches the selected cell between normal and highlighted.

The colored border around the canvas comes from `lab.css`, which overrides the shared border of `scene.css`. It shows
one color gradient per blocked side; a wrapped side has no border.

With triangle and hexagon cells, the base and dynamic layers repeat the cells of the opposite side in the gaps at
wrapping edges (`GridCanvasGeometry.computeRepeatedCoordinates`). The overlay is not repeated. In the painter test, the
variants 26 to 30 and the variant numbers are missing in the repeated cells, because they are drawn at canvas positions.

## Mouse

On hover, after the start and except during batch runs:

- red outline: the estimated cell (`GridCanvasGeometry.estimateGridCoordinate`),
- dark slate blue bounding box: the exact cell (`GridCanvasGeometry.fromCanvasPosition`),
- green dot: the mouse position.

While the simulation is paused, canceled, or finished and the edit mode is inactive, the tooltip shared by all
simulations (`CellTooltip`) shows for each cell:

- the name of the entity,
- while a cell is selected, the ring distance from the selected cell and the coordinate difference (for example,
  `Ring: 2, dx/dy: [+1, -1]`). The ring distance comes from the radius rings of `LabNeighborhoodHighlights`
  (`findRingRadius`) and follows the neighborhood mode and edge behavior; beyond the largest ring (radius 5), it shows
  `> 5`. The coordinate difference is `GridCoordinate.offsetTo` and is no distance; `GridOffset.manhattanLength()` and
  `euclideanLength()` are not shown, because they are meaningful only for squares.

A click selects a cell as in the other simulations, while the simulation is paused, canceled, or finished. The
observation panel shows the cell, and the canvas shows the neighborhood of the cell for the configured neighborhood
mode and edge behavior. A second click on the same cell keeps the selection; the control buttons clear it.

| Highlight                  | Meaning                                                                                                                  |
|----------------------------|--------------------------------------------------------------------------------------------------------------------------|
| Rosy brown outer circle    | Selected cell                                                                                                            |
| Gold / tomato inner circle | Cells of the radius ring 5 / 3; the stroke width grows with the number of cells of the previous ring that reach the cell |
| Orange outline             | Valid neighbor coordinates within radius 2, without edge behavior                                                        |
| Yellow fill                | Direct neighbor connected by an edge (`CellNeighborWithEdgeBehavior.isEdgeConnection()`)                                 |
| Smaller goldenrod fill     | Direct neighbor connected by a vertex (`isVertexConnection()`); with wrapping on small grids, a cell may show both       |
| Arrows                     | The directions of the direct neighbors from the selected cell                                                            |
| Dark orange outline        | Edge behavior result `VALID`                                                                                             |
| Dark red outline           | Edge behavior result `WRAPPED`                                                                                           |
| Dark red fill              | Edge behavior result `BLOCKED`                                                                                           |

`ABSORBED` results are not drawn.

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

In main code, these methods are used only by the lab. They are not dead code; remove them only together with the
corresponding lab feature.

- `GridStructure.coordinatesStream`
- `GridCoordinate.offsetTo`
- `CellNeighborWithEdgeBehavior.isEdgeConnection` and `isVertexConnection`
- `CellNeighborhoods.neighborCoordinatesWithinRadius`
- `GridInitializers.fillWithProbability` and `placeBorder`
- `GridPatterns.empty`, `of` with an entity and offsets, `combine`, `horizontalLine`, `verticalLine`, and
  `rectangleOutline`
- `GridPattern.shift`, `rotate90`, `rotate180`, `rotate270`, `flipX`, and `flipY`
- `GridCanvasGeometry.estimateGridCoordinate`
- `FXGridCanvasPainter`: `fillGridBackground`, `drawCellBoundingBox`, `drawScaledCell`,
  `drawTriangleMatchingCellWidth`, `drawHexagonMatchingCellWidth`, `drawCellFrameSegment`, `drawCenteredTextAt`,
  `drawPolygon`, `drawPolyline`, `drawPixelDirect`, `drawPixelRect`, and `drawCircle`
- `FXPaintFactory.createHorizontalGradient`, `createVerticalGradient`, and `createRadialGradient`
- `FXComponentFactory.createHBox` and `createLabeledIntIntervalSpinners`

## Screenshots

![Simulation lab - Hexagon](../../assets/screenshots/screenshot_lab_01.png)
![Simulation lab - Triangle](../../assets/screenshots/screenshot_lab_02.png)
![Simulation lab - Square](../../assets/screenshots/screenshot_lab_03.png)
