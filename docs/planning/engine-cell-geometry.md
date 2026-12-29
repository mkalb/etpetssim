# Cell Geometry in the Engine Idea

**Status:** idea (circles and rings are not planned; after the 1.0 release, when a simulation needs them)

**Related issues:** #229 (done; the basis: cell centers and distances in `engine`, and the renaming in `ui`), #282
(done; round sugar hills, which need only the distance); create an issue for circles and rings only when a concrete
simulation needs them.

## Idea

Simulation models can place entities in geometrically correct circles and rings, for all three cell shapes. The
calculations build on the cell centers and distances of `GridGeometry` in `engine` (#229), which work without pixels and
JavaFX, so that the model layer may use them.

## Current State

- `CellNeighborhoods` (`neighborCoordinatesWithinRadius(..)`, `cellsByRadiusRings(..)`) measures a radius in steps from
  cell to cell. The resulting areas are diamonds or squares on square cells and hexagons on hexagon cells, not circles.
- `GridOffset.euclideanLength()` is only meaningful for square cells, because the columns and rows of the other shapes
  are not equally spaced and their cell centers are shifted.
- `GridGeometry` in `engine` computes the cell centers and the Euclidean distance between them for all shapes (#229),
  and the distance between two edge neighbors with `computeEdgeNeighborDistance(..)` (#282). Circles and rings do not
  exist yet.
- `GridCanvasGeometry` in `ui` computes canvas pixels with types of `javafx.geometry`; the model layer must not use it.

## Possible Uses

- ET Wilds: the start formation of the agents in a circle (`simulation-etwilds-concept.md`).

The round sugar hills of Sugarscape (#282) need only the distance between cell centers, no circle operation.

## Concept

Decided and implemented in #229:

- The utility class `GridGeometry` in `de.mkalb.etpetssim.engine`, next to `GridTopology`, computes the geometry of the
  grid in the plane. The former `GridGeometry` in `ui` was renamed to `GridCanvasGeometry`, because it computes canvas
  pixels.
    - The new class does not belong in `CellNeighborhoods`, which describes the connections between cells (topology),
      not their position in the plane (geometry).
    - A separate package `engine.geometry` is not worthwhile for two types.
- All values use the cell edge length as the unit (edge length `1`).
- The record `PlanePoint` represents a point in the plane without JavaFX. Its components are `double` values, because
  the cell centers do not lie on whole numbers.
- The first operations are the center of a cell and the Euclidean distance between the centers of two cells. The
  distance ignores the edge behavior.
- Both classes keep their own calculation of the cell centers, and a test compares them. Scaling the results of the
  engine class would save little, because `GridCanvasGeometry` still needs the column width, the row height, and the
  hexagon offset for the polygons.

Possible later operations, not part of #229:

- all cells whose center lies within a circle (disk) or between two radii (ring),
- the cells closest to evenly spaced points on a circle.

The cell centers, derived from `computeCellCenter(..)` of the class in `ui` for the edge length `1`:

| Cell shape | Center x      | Center y                                                                    |
|------------|---------------|-----------------------------------------------------------------------------|
| Triangle   | `(x + 1) / 2` | `(y + 1/3) * sqrt(3) / 2` (pointing down), `(y + 2/3) * sqrt(3) / 2` (up)   |
| Square     | `x + 1/2`     | `y + 1/2`                                                                   |
| Hexagon    | `1.5 * x + 1` | `(y + 1/2) * sqrt(3)`, plus `sqrt(3) / 2` with `hasHexagonCellYOffset()`    |

## Open Points

These points concern the later operations:

- Unit of the radius: the edge length is simple to compute, but neighboring cell centers have a different distance per
  shape (about 0.58 for triangles, 1 for squares, and about 1.73 for hexagons). Would a radius in multiples of this
  distance be easier to configure? The band width of Sugarscape uses such multiples (#282, with
  `computeEdgeNeighborDistance(..)`); prefer the same unit here.
- Grid edges: is the distance measured across the edge with `EdgeBehavior.WRAP`, and are circles cut off at the other
  edges?
- Center of a circle: only the center of a cell, or any point (e.g., the middle of a grid with an even size)? Any point
  could be a `PlanePoint`.
