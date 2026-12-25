# Simulation lab

Test grid rendering, cell shapes, and neighborhoods (development tool)

## Overview

The Simulation lab is a development tool. It does not appear on the start screen; start the application with the
argument `--simulation=lab` to open it.

The lab shows how the application draws its grids and how the cells of a grid are connected. It fills a grid with test
drawings and highlighted cells, marks the neighborhood of a selected cell, and lets you compare cell shapes, edge
behaviors, start distributions, and patterns. Unlike in the other simulations, the steps change nothing on the grid.

## Category and grid

- **Cell shapes:** Hexagon (default), Triangle, Square
- **Edge behavior:** Wrap X and Y (default); Block X and Y; Absorb X and Y; Block X, wrap Y; Wrap X, block Y
- **Neighborhood:** Edges and vertices (default), Edges only

A colored border marks each side of the grid that does not wrap; a wrapping side has no border.

With triangle and hexagon cells, the grid does not fill the drawing area completely. At wrapping edges, the gaps show
the adjacent cells of the opposite side; these repeated cells cannot be selected.

## Rules and mechanics

- At the start, some cells are highlighted according to the chosen distribution; all other cells are normal. The same
  seed highlights the same cells.
- A step leaves all cells unchanged. The step duration is set to its minimum when the lab opens.
- The run ends on its own when any step is done: while **Pause at the end of the simulation** is checked, the lab
  pauses after every step.

## Entities

- **Normal:** a cell without highlighting; it is not drawn itself, so the base layer stays visible.
- **Highlighted:** a cell set by the distribution or by editing; drawn as a translucent red cell on top of the base
  layer.

## Interactive editing

- **Switch cell:** switches the selected cell between normal and highlighted.

## Base layers

The **Base layer** setting selects the test drawing below the highlighted cells. It is drawn once at the start and does
not depend on the distribution.

- **Checkerboard:** colors the cells by even and odd columns and rows in light blue, blue-gray, light green, and
  blue-green, or in white and three grays with the color mode Grayscale. Each cell shows its coordinate. The
  **Cell display** setting decides whether the cells are drawn as full shapes or as inner circles, with or without a
  border.
- **Painter test:** shows a numbered series of drawings, one per cell, row by row from the top left; after the last
  one, the series starts again. It contains frames and circles with different line positions, scaled and foreign cell
  shapes, single cell sides, texts, lines, pixels, color gradients, and emojis. The number of the drawing stands below
  the center of the cell. The color mode Grayscale switches the colors of the lines and fills to grays.
- **None:** draws no cells, so that the highlighted cells and the neighborhood highlights can be seen alone.

Coordinates, numbers, and emojis appear only if the cells are large enough for them. In the repeated cells at wrapping
edges, the painter test leaves out the numbers and a few of the drawings.

Behind the base layer lies the grid background, a horizontal gray gradient, or white with the color mode Grayscale.
Without it, the black canvas is visible in the gaps at edges that do not wrap, between inner circles, and in the base
layer None; dark texts and lines of the painter test are then hard or impossible to see.

## Mouse and highlights

After the start, the lab marks the position of the mouse pointer on the grid, except while the simulation runs with
**Fast forward** or **Jump ahead**:

- **Red outline:** the cell estimated by a fast, rough calculation; with triangle and hexagon cells, it may be a cell
  next to the one under the mouse pointer.
- **Dark blue rectangle:** encloses the cell that is exactly under the mouse pointer.
- **Green dot:** the position of the mouse pointer.

While the simulation is paused, canceled, or finished and the editing tools are hidden, a tooltip shows whether the cell
under the mouse pointer is normal or highlighted. If a cell is selected, the tooltip also shows the position relative to
it (e.g., `Ring: 2, dx/dy: [+1, -1]`):

- **Ring:** the number of steps from neighbor to neighbor, following the neighborhood mode and the edge behavior;
  above 5 steps, it shows `> 5`.
- **dx/dy:** the difference of the columns and rows; it is not a distance.

While the simulation is paused, canceled, or finished, a click selects a cell and highlights its neighborhood for the
configured neighborhood mode and edge behavior. Another click on the same cell keeps the selection; the buttons
**Start**, **Resume**, and **Cancel** clear it.

| Highlight                 | Meaning                                                                              |
|---------------------------|--------------------------------------------------------------------------------------|
| Light brown outer circle  | The selected cell                                                                    |
| Gold inner circle         | Cell of ring 5; a thicker line means that more cells of the previous ring lead to it |
| Red-orange inner circle   | Cell of ring 3, with the same line widths                                            |
| Thin orange outline       | Cell within 2 steps, without continuing across wrapping edges                        |
| Yellow fill               | Direct neighbor that shares an edge with the selected cell                           |
| Smaller dark yellow fill  | Direct neighbor that shares only a corner                                            |
| Arrows                    | The direction to the direct neighbor; only in large enough cells                     |
| Thick dark orange outline | Direct neighbor reached inside the grid                                              |
| Thick dark red outline    | Direct neighbor reached across a wrapping edge                                       |
| Dark red fill             | Neighbor position beyond a blocked edge                                              |

Neighbor positions beyond a blocked edge lie outside the grid, so they are visible only in part, in the gaps of triangle
and hexagon grids. Neighbor positions beyond an absorbing edge are not marked.

## Configuration

You can adjust the grid, the test drawings, the highlighted cells, and the neighborhood.

### Structure

**Cell shape** and **Grid edge behavior** offer the choices listed under "Category and grid". **Grid width** (8 to
16,384 cells, default 24) and **Grid height** (8 to 16,384 cells, default 16) set the size of the grid. With wrapping
edges, some cell shapes need an even width or height; an invalid combination shows a validation message.

**Grid model** (Sparse (default), Array) sets how the cells are stored in memory; the highlighted cells are the same
with both. Very large grids need a lot of memory and time, and only a part of them may be drawn.

### Layout

**Cell edge length** (1 to 1,000 pixels, default 40) sets the size of each cell on the screen. **Cell display**
(Bordered shape (default), Shape, Inner circle, Bordered inner circle) sets how the cells are drawn; it affects only the
checkerboard.

**Color mode** (Color (default), Grayscale) sets the colors of the base layer and the grid background. **Base layer**
(Checkerboard (default), Painter test, None) selects the test drawing described under "Base layers".

**Cell text** (checked by default) shows the coordinates of the checkerboard and the numbers of the painter test;
without them, large grids are drawn faster. **Grid background** (checked by default) shows the background behind the
base layer.

### Initialization

**Seed** (empty by default) sets the start value of the random numbers: leave it empty for a random seed, or enter a
number or any text to repeat a run.

**Distribution** (Random, exact share (default); Random per cell; Random cells (shuffle); Grid edge; Pattern) sets which
cells are highlighted at the start. Random, exact share and Random cells (shuffle) highlight exactly the chosen share of
the cells, but select them in different ways; Random per cell decides for each cell independently, so that the number
varies. Grid edge highlights the outermost rows and columns, and Pattern places a pattern at the center of the grid.

**Highlighted cells** (0% to 100%, default 10%) sets the share of highlighted cells; it is disabled for the
distributions Grid edge and Pattern.

**Pattern** (Cross (default), Diagonals, Rectangle outline, Nested rectangles, Rotations, Mirrors, Parity) sets the
pattern, which is scaled to the grid; it is disabled for all other distributions. Rotations and Mirrors show an L shape
four times, rotated or mirrored. Parity shows four equal L shapes, moved by an odd number of columns, rows, or both. The
patterns are made for square cells and look distorted with triangle and hexagon cells; there, some copies of Parity
differ from the others.

**Test interval** (1 to 1,000, default 60 to 100) has no effect on the grid; it demonstrates a pair of input fields
whose lower value cannot exceed the upper value.

### Rules

**Neighborhood mode** (Edges and vertices (default), Edges only) sets which cells count as neighbors for the highlights
and the ring distance; it is disabled for hexagon cells, which have the same six neighbors in both modes.

## Screenshots

![Simulation lab screenshot 1](../../assets/screenshots/screenshot_lab_01.png)

![Simulation lab screenshot 2](../../assets/screenshots/screenshot_lab_02.png)

![Simulation lab screenshot 3](../../assets/screenshots/screenshot_lab_03.png)
