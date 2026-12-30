# Sugarscape

Watch agents gather sugar to survive

## Overview

Sugarscape follows the basic model of Epstein and Axtell's *Growing Artificial Societies* (1996): a population of
agents lives on a landscape of sugar hills, searches its surroundings for the richest sugar, eats it, and burns energy
with every step, while the sugar grows back over time. Without the replacement of dead agents, the population shrinks
to the number that the landscape can feed, and mainly agents with a long vision and a low metabolism survive; with
replacement, the population stays constant, and the energy becomes unequally distributed among the agents. You see
the agents move toward and gather on the sugar hills, and the hills fade where they are grazed and brighten again as
the sugar grows back.

## Category and grid

- **Category:** Agent- and movement-based models
- **Cell shapes:** Square (default), Hexagon
- **Edge behavior:** Wrap X and Y (default); Block X and Y; Block X, wrap Y; Wrap X, block Y
- **Neighborhood:** Edges only (fixed)

With hexagon cells, the grid does not fill the drawing area completely. At wrapping edges, the gaps show the adjacent
cells of the opposite side; these repeated cells cannot be selected.

## Rules and mechanics

- At the start, sugar hills form around peaks at fixed positions: in the center and at the quarter points of the
  grid. The sugar capacity is highest at each peak and falls by 1 per band of cells around it; the straight-line
  distance to the nearest peak counts, so the hills are round on square and hexagon cells. The cells beyond the last
  band remain bare terrain, and every sugar cell starts full.
- The landscape does not continue across the grid edges, even when they wrap, so it is the same for every edge
  behavior. Unlike the fixed landscape with two peaks of the reference model, its peaks, band width, and capacity can
  be changed.
- Agents are placed on random cells. Each agent draws its vision, metabolism, maximum age, and starting energy at
  random from the configured ranges and keeps them for its life. With the death mode Replacement, each agent placed at
  the start also begins with a random age below its own maximum age, so that deaths by old age are spread from the
  start instead of coming in waves. Replacement agents, and all agents with Permadeath, start with age 0.
- Each step follows the rules of the basic model in the order growback, movement, and replacement. First, the sugar
  on every sugar cell grows back by the regeneration amount, up to the capacity of that cell.
- Then the agents act one after another in a random order. An agent looks in each neighbor direction as far as its
  vision reaches: in four directions on square cells and in six on hexagon cells, which the reference model does not
  offer. Other agents do not block its view, but their cells are no targets. It picks the free cell with the most
  sugar, prefers a closer cell among equal ones, chooses at random among equally close ones, and stays where it is if
  its own cell is just as rich. It then moves directly to that cell.
- The agent eats all sugar of the cell it stands on, which adds to its energy, and then uses up energy for its
  metabolism. An agent dies when it runs out of energy.
- With the death mode Replacement, an agent also dies when it reaches its maximum age, and after all agents have
  acted, a new agent appears on a random free cell for every agent that died, so the population stays constant.
- With the death mode Permadeath, agents do not die of old age and dead agents are not replaced, so the population can
  settle at the number that the landscape can feed.
- The run ends on its own when no agent is left: with Permadeath when the last agent has starved, with Replacement
  only when the run starts without agents.

## Entities

- **Terrain:** bare ground without sugar; agents can stand on it but find nothing to eat. It is shown as the dark
  brown background of the grid.
- **Sugar:** a cell with sugar that agents harvest completely and that grows back every step up to the capacity of its
  cell; it fills the whole cell in golden yellow that is darker the less sugar the cell holds, so the hills darken
  toward their edges. It turns dark gold when it is harvested and brightens again as it grows back, so that a grazed
  cell differs from bare terrain.
- **Agent:** a gatherer that moves to the richest sugar within its vision and needs it to survive; it is drawn as a
  blue circle with a light gray border inside the cell that becomes brighter as its energy grows and darker as it
  falls. An agent that has just appeared as a replacement for a dead agent has a thicker border until the next step.

An agent can stand on a sugar cell or on bare terrain; it is drawn on top of the sugar.

While the simulation is paused or has ended, a tooltip shows a few important values of the agent under the mouse
pointer. It is hidden in the edit mode.

## Interactive editing

- **Remove sugar:** removes the sugar from the selected cell and turns it into bare terrain; nothing happens on a
  cell without sugar. An agent on the cell stays.
- **Add sugar:** puts sugar on the selected cell, also on bare terrain, and replaces any sugar there. The
  **Sugar level** option sets the capacity of the cell as a share of the configured **Sugar capacity**: Low (a
  quarter), Medium (half), or High (all of it). The cell starts full and grows back up to this capacity.

## Configuration

You can adjust the grid, the cell size, the starting sugar landscape and agents, and the rules for the death of the
agents, sugar regrowth, and the attributes of the agents.

### Structure

**Cell shape** and **Grid edge behavior** offer the choices listed under "Category and grid". **Grid width** (10 to
500 cells in steps of 2, default 50) and **Grid height** (10 to 500 cells in steps of 2, default 50) set the size of
the grid.

### Layout

**Cell edge length** (1 to 50 pixels, default 8) sets the size of each cell on the screen.

### Initialization

**Seed** (empty by default) sets the start value of the random numbers: leave it empty for a random seed, or enter a
number or any text to repeat a run.

**Agents** (0% to 100%, default 10%) sets the share of cells that start with an agent. **Agent initial energy** (1 to
50, default 5 to 25) sets the range from which every new agent, at the start and as a replacement, draws its starting
energy.

**Sugar peaks** (1 to 5, default 2) sets the number of sugar hills. **Sugar band width** (1 to 50 cells, default 6)
sets after how many cells of distance from a peak the sugar capacity falls by 1. **Sugar capacity** (1 to 20,
default 4) sets the most sugar a cell at a peak can hold.

### Rules

**Death mode** (Replacement (default), Permadeath) sets whether agents die of old age and whether dead agents are
replaced.

**Sugar regeneration** (1 to 10, default 1) sets how much sugar grows back on each sugar cell per step.

Every new agent draws its attributes at random from the ranges of the following controls. **Agent metabolism** (1 to
10, default 1 to 4) sets the energy an agent uses per step. **Agent vision** (1 to 20 cells, default 1 to 6) sets how
far an agent can see in each direction. **Agent max age** (1 to 1,000 steps, default 60 to 100) sets the age at which
an agent dies; it applies only with the death mode Replacement and is disabled otherwise.

## Screenshot

![Sugarscape screenshot](../../assets/screenshots/screenshot_sugar_01.png)

## References

- https://en.wikipedia.org/wiki/Sugarscape
- Epstein, J. M. and Axtell, R. (1996): *Growing Artificial Societies: Social Science from the Bottom Up*. Brookings
  Institution Press and MIT Press; chapter II describes the basic model with its rules of growback, movement, and
  replacement.
- Izquierdo, L. R. et al. (2009): a summary of the rules and parameters of the basic model in appendix B of JASSS
  12(1) 6: https://jasss.soc.surrey.ac.uk/12/1/6/appendixB/EpsteinAxtell1996.html
- Li, J. and Wilensky, U. (2009): the NetLogo model Sugarscape 2 Constant Growback, which shows the carrying capacity
  without aging and replacement: https://ccl.northwestern.edu/netlogo/models/Sugarscape2ConstantGrowback
- Li, J. and Wilensky, U. (2009): the NetLogo model Sugarscape 3 Wealth Distribution, which shows the wealth
  distribution with a Lorenz curve and the Gini index:
  https://ccl.northwestern.edu/netlogo/models/Sugarscape3WealthDistribution
- The Sugarscape example of Agents.jl, on which the shape of the sugar landscape is based; its agents move
  differently from the basic model: https://juliadynamics.github.io/Agents.jl/v4.1/examples/sugarscape/
- Further reading: Kehoe, J. (2016): "The Specification of Sugarscape": https://arxiv.org/abs/1505.06012
