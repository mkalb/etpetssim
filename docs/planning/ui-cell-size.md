# Cell Size Independent of the Cell Shape

**Status:** idea (not planned; trial and possible implementation after the 1.0 release; may be discarded in favor of the
fallback)

**Related issues:** none yet; affects #43 (configuration files) and #124 (presets)

## Idea

The user sets a cell size that gives all cell shapes the same area, instead of the cell edge length. The value is the
edge length of a square with the same area, in pixels. The edge length of the actual shape is computed from it.

## Problem

The same edge length results in very different cell sizes: a hexagon has six times the area of a triangle. After a
change of the cell shape, the user has to adjust the edge length to get a similar display.

## Current State

- `cellEdgeLength` is a `double` in the `*Config` records, in `GridCanvasGeometry`, and in `FXGridCanvasPainter`. Only
  the slider rounds it to whole numbers (`InputDoubleIntRangeProperty.adjustValue(..)`).
- `GridCanvasGeometry` accepts edge lengths from 1 to 1024.
- The slider ranges from 1 to 50 in most simulations, from 10 to 50 in ET Pets, and from 1 to 1000 in the Simulation
  lab.

## Comparison

Areas relative to a square, when the named dimension is the same for all shapes:

| Same dimension      | Triangle | Hexagon | Largest to smallest area |
|---------------------|----------|---------|--------------------------|
| Edge length (today) | 0.43     | 2.60    | 6.0                      |
| Width               | 0.43     | 0.65    | 2.3                      |
| Height              | 0.58     | 0.87    | 1.7                      |
| Inner radius        | 1.30     | 0.87    | 1.5                      |
| Area                | 1        | 1       | 1                        |

The area is preferred: only with it, cells and grid keep about the same size when the shape changes. Width, height, and
inner radius are not pursued as the configured value.

## Concept

- Edge length for the cell size `s`: triangle about `1.52 * s`, square `s`, hexagon about `0.62 * s`.
- The computed edge length is not rounded. Rounding would distort small cells: a hexagon with the size 4 needs an edge
  length of 2.48, and rounding it to 2 would reduce its area by about 35 percent.
- The config stores the cell size; the view converts it with a method of `GridCanvasGeometry` when it creates the
  painters. The model does not need the edge length.
- Nothing changes for square cells.

## Known Disadvantages

- The value is no longer a length that can be seen in triangle and hexagon cells, and needs an explanation in the
  tooltip.
- Limits: the size 1 results in a hexagon edge length of 0.62, below the minimum of `GridCanvasGeometry`. Triangles
  exceed its maximum from a size of about 674, which affects only the Simulation lab.
- Simulations with hexagon as the default shape need new defaults for a similar display:

  | Simulation        | Edge length today | Cell size |
  |-------------------|-------------------|-----------|
  | ET Pets           | 12                | 19        |
  | Forest-fire model | 6                 | 10        |
  | Snake             | 6                 | 10        |
  | Rebound arena     | 8                 | 13        |
  | Simulation lab    | 40                | 64        |

- Without a higher maximum, the largest hexagons become smaller: the size 50 is an edge length of about 31.
- Localization, tests, and the simulation docs of all simulations change.

## Trial and Decision

The implementation starts with a trial; the result decides whether the idea is kept or discarded.

- [ ] Compare all three shapes in the running application with small, default, and large sizes.
- [ ] Check fractional edge lengths for seams, uneven cells, and blurred borders.
- [ ] Check the thresholds that depend on the inner radius (circles, borders, emojis, and texts) for each shape.
- [ ] Check whether the value is understandable without reading the tooltip.
- [ ] Weigh the disadvantages against the benefit, and decide with the maintainer.

## Fallback

If the idea is discarded, the edge length stays the configured value, and its slider additionally shows the area or the
inner radius of the cell as information, e.g., "Cell edge length: 12 pixels (inner radius: 10.4)". The information
changes with the edge length and the cell shape. This changes neither the config nor the defaults, but the user still
has to adjust the edge length after a change of the shape.

## Open Points

- Minimum: raise it to 2, or allow smaller edge lengths in `GridCanvasGeometry`?
- Maximum per simulation, and the limits of the Simulation lab.
- Fallback: area or inner radius? The area makes shapes comparable; the inner radius matches the display as circles.
- Time: after the 1.0 release, but before #43, so that the format of the configuration files does not change afterwards.
  New defaults may require new screenshots.
