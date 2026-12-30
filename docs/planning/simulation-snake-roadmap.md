# Snake - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #76 (Snake review, done), #155 (performance and stability in the running application), #266 (shape
of the snake head), #274 (larger snake head and border of the segments), #293 (clear names for the move strategies,
done), #294 (outline of the whole snake, done)

## Goal

Snake shows many computer-controlled snakes on one grid, each with its own movement strategy, that hunt for food,
grow longer, and die when they run out of free cells.

## Current state

State after #76.

- Rules: a snake moves only to free cells, so it never crashes; it dies only when it is trapped. Eating food makes it
  grow by the configured growth per food. The death mode is "Respawn" (default) or "Permadeath".
- Strategies: 15 predefined move strategies (`SnakeMoveStrategies`); each scores the ground and food neighbors of the
  head with fixed weights (ground, food, momentum, vertical or horizontal moves, cells next to its own segments) and
  picks one of the top-scored moves at random. A strategy sees only the neighbors of the head.
- Food: one food type, `TerrainConstant.GROWTH_FOOD`.
- Grid: square and hexagon cells with edge neighbors, all four edge behaviors, and walls.
- Statistics: cell counts (snake heads, living snake heads, walls, food) and the cumulative metrics
  "Total snake deaths" and "Total food eaten".
- Display: the head is a polygon shape that faces its direction (#266) and is about as wide as the body (#274); without
  a direction, it is a circle, and for an inner radius below 5 px, it fills the whole cell. The head has no border, the
  border of the segments lies inside their cells, and all heads are drawn above all segments (#274). Selecting the head
  or a segment outlines the whole snake (#294).
- The measured values below come from the former default grid of 80 x 40; since #239, the default is 100 x 40.

## Ideas

### 1. Further food types

From #76.

- Food that shrinks or harms a snake; the name `GROWTH_FOOD` already allows for further types.

Open points:

- Which food types, and how do the strategies score them?

### 2. Triangle cells

From #76.

- Offer triangle cells. With three edge neighbors and alternating orientation, the momentum weights (straight on and
  small turn) are not defined yet.

### 3. Classic collision rules

From #76.

- An option in which a snake dies when it crashes into a wall or a snake body, as in the classic game, instead of only
  when it is trapped.

### 4. Strategy weights set by the user

From #76 and #195.

- Let the user set the strategy weights instead of choosing among the 15 predefined strategies.
- Show what the weights cause, because their effect is hard to predict. Examples of today:
    - `M` never turns toward food while the way straight on is free: a turn to food scores 1 + 1, straight on scores 3.
    - `F M C+` eats much less than `F M` (see topic 5). It probably often circles around its own body: a small turn next
      to its own segments scores 1 + 2, straight on without contact to them only 2.
    - `H` prefers all four slanted directions on hexagon cells, because they have no horizontal edge neighbors.

Open points:

- Where are the weights set (config, or edit toolbar for a selected snake), and how are user-defined strategies named
  in the observation view?

### 5. Strategy names and new strategies

From the maintainer during the roadmap update, and from #195.

- Clear names for the strategies instead of codes of abbreviations: done in #293.
- Clearly better and different strategies: the 15 strategies are variants of one scoring of the neighbors of the head
  and differ only in their weights, so they behave similarly. Add strategies that follow other approaches and survive
  and score clearly better; topic 6 lists examples.
- Check the weak strategies of today. In a simplified copy of the rules (default configuration, mean of 20 runs with
  10,000 steps), a snake with `F H C-` eats about 456 times, with `F M` 413 times, with `F M C+` only 66 times, and with
  `G` or `G M` about once.

Open points:

- Do the new strategies replace some of the current ones, or are they added?

### 6. Agent proposals

Not from #76; proposed by the agent during the roadmap update.

- Strategies with a wider view: today, a strategy only sees the neighbors of the head. New strategies could move toward
  the nearest food within a radius, or avoid cells from which only few free cells can be reached (e.g., by a bounded
  flood fill), so that they get trapped less often. Examples for topic 5.
- Evolution of strategies: a respawned snake takes the weights of a successful snake with a small random change, so
  that good strategies spread over time. Builds on topic 4.

### 7. Initialization

From #195.

- Arrangement of the walls: today, only the number of walls is configurable. They are always vertical and evenly
  spaced, with a random start row and a random length. Offer the length and further patterns, e.g., horizontal walls,
  blocks, rooms, or a frame. On a grid with a height of 40, a wall is only about 11 cells long on average, and the upper
  rows rarely get walls. The 6 default walls cover about 2% of the grid and have almost no effect: in a simplified copy
  of the rules (mean of 20 runs with 10,000 steps), 313 snakes die per run with them and 312 without walls.
- A hint or a clamped value instead of silently placing no walls when they do not fit. At most (width - 2) / 3 walls
  fit: with the default width of 100, 32 walls are placed, but 33 or more result in no wall at all. The maximum of 100
  walls needs a width of 302.
- Selection of the strategies: today, the 15 strategies are assigned to the initial snakes in turn, so a single snake
  always gets `M`, and with 10 snakes, the last five strategies are missing. Let the user select them, e.g., all, a
  single one, or two for a comparison. Other mixtures are possible today only by adding snakes one by one in the edit
  mode.

Open points:

- Which wall patterns are useful, and do they share code with the wall patterns of the Rebound arena
  (`simulation-rebounding-roadmap.md`)?
- How are the strategies selected in the config view (see the names in topic 5)?

### 8. Life and death

From #195.

- Hunger: a snake never has to eat and never becomes shorter. With "Permadeath", the last snake can therefore survive
  for a very long time: in a simplified copy of the rules (default configuration), 12 of 20 runs were still running
  after 100,000 steps, each with exactly one snake. Let a snake shrink or die after a configurable number of steps
  without food.
- Remains of a dead snake: today, its body disappears in its next turn. Optionally turn it into food or walls.
- Number of lives: today, a snake has either one life or an unlimited number, and a run with "Respawn" never ends on its
  own unless the user removes all snakes. Offer a configurable number of lives.
- Configurable delay before a dead snake respawns; today, it always respawns in its next turn.

Open points:

- Does a hungry snake shrink, die, or shrink first and then die?
- Is the number of lives a further death mode, or does it replace the two modes of today?

### 9. Food supply

From #195.

- Configurable supply: today, eaten food reappears immediately on a random free cell, so the amount of food stays
  constant. Only when no cell is free is the food lost for the rest of the run. Offer a delay or a rate.
- Food that appears in groups, so that snakes compete for the same area. A non-uniform distribution at the start belongs
  to `engine-initial-distributions.md`.

### 10. Distinguishable snakes

From the maintainer during #239.

- Give each snake its own color and pattern. Today, all living snakes have the same colors, so snakes next to each other
  are hard to tell apart.
- Outline the whole snake when one of its segments is selected: done in #294.

Open points:

- How many colors and patterns stay distinguishable, also in small cells, and from food, walls, and dead snakes?
- Do the color and the pattern identify the single snake or its strategy?

## Maybe in the future

Not planned; possibly never.

- Mistakes: with a configurable probability, a snake ignores its strategy and moves to a random neighboring cell, which
  may be occupied, as a human player might do by mistake. What happens on an occupied cell depends on topic 3.

## Discarded

- Respawning a dead snake in the same step as its death: decided in #76; the dead snake would no longer be visible, and
  the random sequence would change.

## Covered elsewhere

- Longest snake, highest score, and the comparison of the strategies (e.g., points per strategy):
  `ui-statistics-ideas.md` (Topic 3).
- The agent selection of the shared step runner, which scans all non-default cells to find the snake heads and is the
  larger share of the step time on large grids (measured in #76): engine and step runner; performance in the running
  application: #155.
- Animated movement of the snakes and a cylinder or torus view for wrapping edges:
  `ui-animated-and-spatial-rendering.md`.
