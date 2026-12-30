# Conway's Game of Life

Watch cells live and die by simple rules

## Overview

Conway's Game of Life is a grid of cells that are either alive or dead. In every step, each cell looks at how many of
its neighbors are alive and, following a survival and birth rule, stays alive, dies, or comes to life. From these
simple local rules, the grid shows stable shapes, blinking oscillators, moving gliders, and long chaotic phases until
the population settles down or dies out.

## Category and grid

- **Category:** Cellular automata
- **Cell shapes:** Square (default), Triangle, Hexagon
- **Edge behavior:** Wrap X and Y (default), Block X and Y
- **Neighborhood:** Edges and vertices (default), Edges only

With triangle and hexagon cells, the grid does not fill the drawing area completely. At wrapping edges, the gaps show
the adjacent cells of the opposite side; these repeated cells cannot be selected.

## Rules and mechanics

- At the start, randomly chosen cells are alive according to the share of living cells; all other cells are dead.
- In every step, all cells are updated at the same time from the state of the previous step.
- The neighbors of a cell are, depending on the neighborhood mode, all cells that share an edge or a corner with it or
  only those that share an edge; hexagon cells have only edge neighbors. With wrapping edges, the grid continues on
  the opposite side; with blocked edges, cells beyond the edge do not count.
- A living cell survives if its number of living neighbors is one of the survival counts of the transition rule;
  otherwise it dies.
- A dead cell comes to life if its number of living neighbors is one of the birth counts of the transition rule;
  otherwise it stays dead.
- The run ends on its own when no cell is alive anymore or when a step changes no cell.

## Entities

- **Dead:** a cell without life; it forms the light yellow background of the grid.
- **Alive:** a living cell, drawn in dark red. Depending on the **Cell display** setting, it fills the whole cell,
  either plain or with a light red border, or a plain inner circle.

## Interactive editing

- **Clear grid:** applies globally and makes all cells dead.
- **Toggle cell:** switches the selected cell between dead and alive.
- **Place pattern:** places the pattern chosen in the **Pattern** option at the selected cell, which becomes the
  top-left corner of the pattern. The pattern includes a border of dead cells and overwrites the cells it covers; it
  is placed only if it fits completely inside the grid.

The **Pattern** option offers classic still lifes, oscillators, methuselahs, a replicator, spaceships, and a glider
gun. Patterns are available only for square cells with the neighborhood mode Edges and vertices and only for the rules
they are made for: the replicator for the HighLife rule 23/36, all other patterns for Conway's rule 23/3. For other cell
shapes, neighborhood modes, or rules, the **Place pattern** button and the option are hidden. After a restart, the
chosen pattern stays selected if it is still available.

## Configuration

You can adjust the grid, the display, the starting population, the neighborhood, and the transition rule.

### Structure

**Cell shape** and **Grid edge behavior** offer the choices listed under "Category and grid". **Grid width** (8 to
1,000 cells in steps of 2, default 200) and **Grid height** (8 to 1,000 cells in steps of 2, default 100) set the
size of the grid.

### Layout

**Cell edge length** (1 to 50 pixels, default 4) sets the size of each cell on the screen. **Cell display**
(Bordered shape (default), Shape, Inner circle) sets how the cells are drawn.

### Initialization

**Seed** (empty by default) sets the start value of the random numbers: leave it empty for a random seed, or enter a
number or any text to repeat a run.

**Living cells** (0% to 100%, default 30%) sets the share of cells that are alive at the start.

### Rules

**Neighborhood mode** (Edges and vertices (default), Edges only) sets which cells count as neighbors; it is disabled for
hexagon cells, which have the same six neighbors in both modes.

Depending on the cell shape, one preset list is shown: the **Triangle**, **Square**, or **Hexagon** preset list. Each
offers rules for its cell shape; no preset is selected by default. For triangle and square cells, the list offers other
rules with Edges only than with Edges and vertices. Selecting a preset fills in the transition rule; choosing the
selected preset again restores its rule after a manual change.

The presets for triangle and square cells with Edges only grow a shape from a single living cell. To start with one,
pause the simulation, show the editing tools, use **Clear grid**, and then use **Toggle cell** on one cell.

**Rule input** (default 23/3) takes a rule in S/B notation, with single-digit survival counts, a slash, and
single-digit birth counts (e.g., 23/3), or in B/S notation (e.g., B3/S23). A valid entry updates the checkboxes of the
transition rule; invalid input leaves them unchanged. A rule with counts that the cell shape and neighborhood mode do
not allow stays in the field and is applied after a change to a selection that allows them. After a change of the
checkboxes, the field shows the current rule in S/B notation.

**Transition rule** (default 23/3) is a grid of checkboxes with a Survival row and a Birth row for 0 to 9 living
neighbors. Counts above the number of neighbors of a cell are disabled: above 8 for square cells and above 6 for hexagon
cells, and with Edges only above 4 for square cells and above 3 for triangle cells. Birth with 0 neighbors is not
possible. With Edges and vertices, triangle cells have up to 12 neighbors, but because the S/B notation uses single
digits, their rule is limited to 9.

## Screenshot

![Conway's Game of Life screenshot](../../assets/screenshots/screenshot_conway_01.png)

## References

- https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life
- LifeWiki, the wiki of the Conway's Game of Life community, where you can look up the patterns and the rule presets for
  square cells with Edges and vertices by name; a few rules have another main name there (e.g., "Move" is listed as
  "Morley"): https://conwaylife.com/wiki/
- Ulam-Warburton automaton, the model of the preset of the same name for square cells with Edges only:
  https://en.wikipedia.org/wiki/Ulam%E2%80%93Warburton_automaton
- OEIS A161644, the number of living cells per step for the rule of the preset "Tri Snowflake" for triangle cells with
  Edges only: https://oeis.org/A161644
