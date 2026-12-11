# Rebound arena - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #77 (Rebound arena review, done), #123 (polygon shapes for entities), #155 (performance and
stability in the running application)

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

## Ideas

### 1. Wall patterns

From #77.

- Selectable wall patterns (e.g., horizontal walls or random blocks) instead of the fixed vertical wall columns.

### 2. Configuration

From #77.

- Further edge behaviors besides the fixed `BLOCK_XY`.
- A hint or a clamped value instead of silently placing no walls when they do not fit.
- A higher maximum share of rebounders than 10%.

Open points:

- How does a rebounder bounce at a wrapping edge, and does a wrapping edge change the termination (a run on a torus
  without walls may never end)?

### 3. Agent proposals

Not from #77; proposed by the agent during the roadmap update.

- Teams: rebounders in two or more teams with their own colors; only rebounders of different teams knock each other
  out, and the run ends when one team is left. This strengthens the arena character and the last one standing.
- Durable walls: a wall breaks only after a configurable number of hits and shows its damage by its color, so that the
  walls shape the run longer.

## Maybe in the future

Not planned; possibly never.

## Discarded

- A random direction change at bounces or collisions, so that rebounders leave their line and runs end: decided in
  #77; endless runs are accepted and documented.

## Covered elsewhere

- Shapes for drawing the rebounders instead of filled cells: #123.
- The agent selection of the shared step runner, mostly the sorting of the rebounders by position, which is the larger
  share of the step time on large grids (measured in #77): engine and step runner; performance in the running
  application: #155.
- Animated movement of the rebounders: `ui-animated-and-spatial-rendering.md`.
