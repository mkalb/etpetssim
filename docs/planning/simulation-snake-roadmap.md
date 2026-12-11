# Snake - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #76 (Snake review, done), #58 (statistics history and charts), #155 (performance and stability in
the running application)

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

From #76.

- Let the user set the strategy weights instead of choosing among the 15 predefined strategies.

Open points:

- Where are the weights set (config, or edit toolbar for a selected snake), and how are user-defined strategies named
  in the observation view?

### 5. Strategy names and new strategies

From the maintainer during the roadmap update.

- Better names: the strategies are shown by codes of abbreviations (e.g., `F M C+`), which only the Javadoc of
  `SnakeMoveStrategies` explains; the docs describe the preferences, but not the codes. Give them clear names that say
  how the snake behaves.
- Clearly better and different strategies: the 15 strategies are variants of one scoring of the neighbors of the head
  and differ only in their weights, so they behave similarly. Add strategies that follow other approaches and survive
  and score clearly better; topic 6 lists examples.

Open points:

- Are the names localized in English and German, or language-neutral names? Do the codes stay as a short form?
- Do the new strategies replace some of the current ones, or are they added?

### 6. Agent proposals

Not from #76; proposed by the agent during the roadmap update.

- Strategies with a wider view: today, a strategy only sees the neighbors of the head. New strategies could move toward
  the nearest food within a radius, or avoid cells from which only few free cells can be reached (e.g., by a bounded
  flood fill), so that they get trapped less often. Examples for topic 5.
- Evolution of strategies: a respawned snake takes the weights of a successful snake with a small random change, so
  that good strategies spread over time. Builds on topic 4.

## Maybe in the future

Not planned; possibly never.

## Discarded

- Respawning a dead snake in the same step as its death: decided in #76; the dead snake would no longer be visible, and
  the random sequence would change.

## Covered elsewhere

- Longest snake, highest score, and the comparison of the strategies (e.g., points per strategy): #58 (idea 9).
- The agent selection of the shared step runner, which scans all non-default cells to find the snake heads and is the
  larger share of the step time on large grids (measured in #76): engine and step runner; performance in the running
  application: #155.
- Animated movement of the snakes and a cylinder or torus view for wrapping edges:
  `ui-animated-and-spatial-rendering.md`.
