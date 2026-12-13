# Cell Geometry in the Engine Idea

**Status:** idea (not planned; priority: later, when a simulation needs round shapes)

**Related issues:** none; create one only when a concrete simulation needs this feature.

## Idea

Simulation models can place entities in geometrically correct circles and compute Euclidean distances between cells, for
all three cell shapes. The calculations work without pixels and JavaFX, so that the model layer may use them.

## Current State

- `CellNeighborhoods` (`neighborCoordinatesWithinRadius(..)`, `cellsByRadiusRings(..)`) measures a radius in steps from
  cell to cell. The resulting areas are diamonds or squares on square cells and hexagons on hexagon cells, not circles.
- `GridOffset.euclideanLength()` is only meaningful for square cells, because the columns and rows of the other shapes
  are not equally spaced and their cell centers are shifted.
- `GridGeometry` in `ui` computes the correct cell centers for all shapes, but in canvas pixels and with types of
  `javafx.geometry`. The model layer must not depend on `ui`, and `engine` must not use these types. Splitting
  `GridGeometry` within `ui` would therefore not help.

## Possible Uses

- Sugarscape: round sugar hills on hexagon cells without distortion (topic 1 in `simulation-sugar-roadmap.md`).
- ET Wilds: the start formation of the agents in a circle (`simulation-etwilds-concept.md`).

## Concept

- Proposed name and package: a utility class `CellGeometry` in `de.mkalb.etpetssim.engine`, next to `GridTopology`.
    - It does not belong in `CellNeighborhoods`, which describes the connections between cells (topology), not their
      position in the plane (geometry).
    - A separate package `engine.geometry` is only worthwhile if several types are needed.
- All values use the cell edge length as the unit (edge length `1`).
- Possible operations:
    - the center of a cell,
    - the Euclidean distance between the centers of two cells,
    - all cells whose center lies within a circle (disk) or between two radii (ring),
    - the cells closest to evenly spaced points on a circle.

The cell centers, derived from `GridGeometry.computeCellCenter(..)` for the edge length `1`:

| Cell shape | Center x      | Center y                                                                    |
|------------|---------------|-----------------------------------------------------------------------------|
| Triangle   | `(x + 1) / 2` | `(y + 1/3) * sqrt(3) / 2` (pointing down), `(y + 2/3) * sqrt(3) / 2` (up)   |
| Square     | `x + 1/2`     | `y + 1/2`                                                                   |
| Hexagon    | `1.5 * x + 1` | `(y + 1/2) * sqrt(3)`, plus `sqrt(3) / 2` with `hasHexagonCellYOffset()`    |

## Open Points

- Name: is `CellGeometry` distinct enough from `GridGeometry` in `ui`? An alternative is `UnitGridGeometry`, which names
  the unit and the relation to `GridGeometry`.
- Unit of the radius: the edge length is simple to compute, but neighboring cell centers have a different distance per
  shape (about 0.58 for triangles, 1 for squares, and about 1.73 for hexagons). Would a radius in multiples of this
  distance be easier to configure?
- Duplicate formulas: should `GridGeometry` scale the results of the engine class, or do tests only compare both?
- Grid edges: is the distance measured across the edge with `EdgeBehavior.WRAP`, and are circles cut off at the other
  edges?
- Center of a circle: only the center of a cell, or any point (e.g., the middle of a grid with an even size)? Any point
  needs a small type for a position without JavaFX.
