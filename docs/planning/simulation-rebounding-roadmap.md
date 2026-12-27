# Rebound arena - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #77 (Rebound arena review, done), #123 (polygon shapes for entities), #266 (shape of the
rebounders), #155 (performance and stability in the running application)

## Goal

The Rebound arena shows rebounders that move in straight lines, bounce off the grid edges and break the walls they
bounce off, and knock each other out until only a few remain.

## Current state

State after #77.

- Rules: a rebounder moves one cell per step in its direction. A straight rebounder reverses at a wall or the grid
  edge; a diagonal one is mirrored by one rule for walls and the grid edge. A wall in the target cell breaks.
  Rebounders keep their kind of direction (straight or diagonal), so a run may never end.
- Grid: square and hexagon cells, the fixed edge behavior `BLOCK_XY`, and both neighborhood modes (default
  `EDGES_AND_VERTICES`).
- Initialization: 0 to 100 vertical wall columns and at most 10% rebounders. When the walls do not fit (grid narrower
  than the number of walls, or walls and rebounders together larger than the grid), no walls are placed, without a
  hint.
- Statistics: wall and rebounder cells and the cumulative metrics "Total broken walls" and "Total knocked-out
  rebounders", all without extrema.
- Termination: the run ends when at most one rebounder is left.
- Display: a rebounder is a ball with a chevron that points in its direction (#266); for an inner radius below 4 px, the
  ball has no chevron, and below 1 px, the rebounder fills the whole cell. There is no choice of the cell display.

## Ideas

The measured values below come from a simplified copy of the rules, not from the application: the default configuration
(70 x 30 hexagon cells, 2 walls, 42 rebounders) unless stated otherwise, 200 runs with at most 10,000 steps each.

### 1. Wall patterns

From #77 and #195.

- Selectable wall patterns (e.g., horizontal walls or random blocks) instead of the fixed vertical wall columns.
- Configurable length and gaps: today, only the number of walls is configurable; every wall has the full height of the
  grid.
- Even spacing for every number of walls: the distance is rounded down to whole cells. With the default width of 70,
  35 walls fill every second column, but 36 walls form one solid block in the middle, with the rebounders starting only
  to the left and right of it.
- Walls that all rebounders can reach: on square cells with `EDGES_ONLY`, rebounders moving north or south never hit a
  vertical wall, and 36 of the 60 wall cells remain forever on average.

Open points:

- Which wall patterns are useful, and do they share code with the wall patterns of Snake
  (`simulation-snake-roadmap.md`)?

### 2. Configuration

From #77 and #195.

- Further edge behaviors besides the fixed `BLOCK_XY`.
- A hint or a clamped value instead of silently placing no walls when they do not fit. With the default grid and share
  of rebounders, 68 walls are placed, but 69 or more result in no wall at all, although the maximum is 100.
- A higher maximum share of rebounders than 10%. It changes mainly the start of a run: after 100 steps, about 17
  rebounders are left with a share of 2%, 25 with 10%, and 28 with 30%.

Open points:

- How does a run end with wrapping edges, where no rebounder bounces off the edge? On a torus without walls, none of the
  200 runs ended, with about 11 rebounders left; with 2 walls, one run ended, with about 6 left on average.

### 3. Agent proposals

Not from #77; proposed by the agent during the roadmap update.

- Teams: rebounders in two or more teams with their own colors; only rebounders of different teams knock each other
  out, and the run ends when one team is left. This strengthens the arena character and the last one standing.
- Durable walls: a wall breaks only after a configurable number of hits and shows its damage by its color, so that the
  walls shape the run longer; unbreakable walls as a further option. Today, every wall breaks at the first hit. After
  100 steps, 27 of the 60 wall cells are left; with three hits per wall, it would be 57. The number of rebounders hardly
  changes.

### 4. Start directions

From #195.

- Selectable start directions, e.g., all, only straight, or only diagonal: today, each rebounder gets a random one of
  all available directions. Because rebounders keep their kind of direction, the selection decides whether a run ends:

| Cells and start directions | Ended runs | Rebounders left (mean) |
|----------------------------|------------|------------------------|
| Hexagon, all (default)     | 121 of 200 | 2.3                    |
| Hexagon, only diagonal     | 200 of 200 | 1.0                    |
| Hexagon, only straight     | 0 of 200   | 31.9                   |
| Square, all                | 43 of 200  | 3.2                    |
| Square, only diagonal      | 0 of 200   | 2.0                    |
| Square, only straight      | 0 of 200   | 8.7                    |

On square cells, a diagonal rebounder stays on one color of the checkerboard, so one rebounder per color is left and the
two never meet.

Open points:

- Does the selection replace the neighborhood mode, which only limits the directions on square cells?

### 5. Collisions and supply

From #195. The effects of these ideas are not measured.

- Selectable collision rule: today, the moving rebounder always knocks out the other one and continues unchanged.
  Alternatives are that both bounce off, that both are knocked out, or that a rebounder has several lives.
- Supply of new rebounders, e.g., one per configurable number of steps: today, their number only falls unless the user
  adds some in the edit mode. Of the 42 rebounders, about 17 are left after 100 steps and 4 after 1,000 steps, so little
  happens on the grid afterward.

Open points:

- When does a run with a supply of new rebounders, or with rebounders that only bounce off each other, end?

## Maybe in the future

Not planned; possibly never.

## Discarded

- A random direction change at bounces or collisions, so that rebounders leave their line and runs end: decided in
  #77; endless runs are accepted and documented.

## Covered elsewhere

- The agent selection of the shared step runner, mostly the sorting of the rebounders by position, which is the larger
  share of the step time on large grids (measured in #77): engine and step runner; performance in the running
  application: #155.
- Animated movement of the rebounders: `ui-animated-and-spatial-rendering.md`.
