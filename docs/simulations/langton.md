# Langton's ant

Watch an ant turn simple rules into a highway

## Overview

Langton's ant models one or more ants that walk across a grid and recolor every cell they enter. Each ant turns
according to the color of the cell it steps on and then advances that cell to the next color of a configurable turn
rule. Complex patterns grow from these simple rules; with the default rule, the ant eventually builds a regular
"highway" that leads away from its start.

## Category and grid

- **Category:** Agent- and movement-based models
- **Cell shapes:** Square (default), Triangle, Hexagon
- **Edge behavior:** Wrap X and Y (default), Absorb X and Y
- **Neighborhood:** Edges only (fixed)

Langton's ant is a borderline case: it is often described as a cellular automaton (a Turing machine on a grid), but it
is listed here with the movement-based models because its ants move across the grid.

With triangle and hexagon cells, the grid does not fill the drawing area completely. At wrapping edges, the gaps show
the adjacent cells of the opposite side; these repeated cells cannot be selected.

## Rules and mechanics

- The run starts with a single ant in the middle of the grid, facing north, on a black cell; all other cells are
  unvisited.
- In each step, the ants move one after another, row by row from top to bottom and from left to right within a row.
- An ant moves one cell forward in its current direction. With wrapping edges, it reappears on the opposite side of
  the grid; with absorbing edges, an ant that would leave the grid is removed.
- If the target cell is already occupied by another ant, the moving ant is removed.
- On the cell it enters, the ant turns as the turn rule specifies for that cell's color; an unvisited cell counts as
  the first color of the rule. One turn step is 90 degrees on square cells and 60 degrees on hexagon and triangle
  cells.
- The ant then advances the cell to the next color of the rule; after the last color, the cell returns to the first
  one. The rule has one color per turn.
- The run ends on its own when no ant is left or when every cell of the grid has been visited.

## Entities

- **Ant:** an ant that walks across the grid, turns on each cell it enters, and recolors it; drawn as a black ant with
  red eyes on a red cell, facing its current direction. In smaller cells (below an edge length of 28 pixels for
  triangle, 16 for square, and 10 for hexagon cells), the ant is a red inner circle that does not show its direction;
  in very small cells, it fills the whole cell with red.
- **Unvisited terrain:** a cell that no ant has entered yet; drawn as the white background of the grid.
- **Terrain 0** to **Terrain 15:** visited cells, numbered by their position in the turn rule; only as many colors
  appear as the rule has turns. With **Shape**, they fill the whole cell; with **Bordered shape**, the cell also has a
  white border. Their colors in order are light gray, black, blue, yellow, dark green, pink, purple, cyan, brown,
  light green, navy blue, light blue, indigo, violet, dark slate gray, and gold.

An ant and a terrain color can share a cell; the ant is drawn on top of the terrain.

## Interactive editing

- **Remove ant:** removes the ant from the selected cell, if there is one.
- **Add ant:** adds an ant to the selected cell, only if the cell holds no ant. An unvisited cell becomes black, like
  the start cell of the first ant; a visited cell keeps its color. Its **Direction** option sets the direction of the
  new ant: North, East, South, and West for square cells, and North, Northeast, Southeast, South, Southwest, and
  Northwest for hexagon cells. For triangle cells, the option is hidden and the direction follows from the selected
  cell: north for a cell pointing down and south for a cell pointing up.

## Configuration

You can adjust the grid, its appearance, and the turn rule that drives the ants.

### Structure

**Cell shape** and **Grid edge behavior** offer the choices listed under "Category and grid". **Grid width** (100 to
2,000 cells in steps of 2, default 200) and **Grid height** (100 to 2,000 cells in steps of 2, default 100) set the
size of the grid.

### Layout

**Cell edge length** (1 to 50 pixels, default 4) sets the size of each cell on the screen. **Cell display** (Shape
(default), Bordered shape) sets how the visited cells are drawn; it does not change the ants.

### Rules

One preset list is shown for each cell shape, labeled **Triangle**, **Square**, or **Hexagon**; only the list for the
selected cell shape is visible, and each offers well-known turn rules that suit that shape. No preset is selected by
default. Selecting a preset fills in the turn rule; choosing the selected preset again restores its rule after a
manual change.

**Turn rule** (default RL) sets one turn per terrain color with L (left), R (right), L2 (left twice), R2 (right twice),
N (no turn), and U (U-turn), with 2 to 16 turns in total; triangle cells allow only L, R, and U. An empty rule or one
that is invalid for the selected cell shape shows a validation message.

## Screenshot

![Langton's ant screenshot](../../assets/screenshots/screenshot_langton_01.png)

## References

- https://en.wikipedia.org/wiki/Langton%27s_ant
