# Candidates for New Simulations

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #3 (agent for creating new simulations; its candidate list moved to this plan)

## Idea

This plan collects candidates for new simulations. They are ideas only: which of them are implemented, in which order,
and whether they fit the engine at all is decided later. When a candidate is planned, it gets its own issue or its own
plan and is shortened here to a reference.

All candidates should work on a 2D grid with discrete steps. Two other plans contain further candidates:

- `simulation-triangle-ideas.md`: ideas for triangle cells; it extends the sandpile model, the falling sand simulation,
  and the autonomous maze exploration below.
- `simulation-etwilds-concept.md`: the concept of ET Wilds, a survival simulation.

## Cellular Automata and Scientific Models

- **[Brian's Brain](https://en.wikipedia.org/wiki/Brian%27s_Brain):** a cellular automaton with three states (on, dying,
  and off). The birth rule "exactly 2 neighbors on" is made for square cells with 8 neighbors; hexagon and triangle
  cells need an adapted rule.
- **[Wireworld](https://en.wikipedia.org/wiki/Wireworld):** a cellular automaton that simulates logic circuits.
- **[Belousov-Zhabotinsky reaction](https://en.wikipedia.org/wiki/Belousov%E2%80%93Zhabotinsky_reaction):** a
  reaction-diffusion model with cyclic chemical states; suits all cell shapes.
- **[Elementary cellular automata](https://en.wikipedia.org/wiki/Elementary_cellular_automaton)** (e.g., Rule 30 and
  Rule 110): one-dimensional automata whose successive states fill the rows of the grid.
- **[Diffusion-limited aggregation](https://en.wikipedia.org/wiki/Diffusion-limited_aggregation):** particles move
  randomly and stick to a growing cluster.
- **[Sandpile model](https://en.wikipedia.org/wiki/Abelian_sandpile_model)** (Bak-Tang-Wiesenfeld): grains topple in
  avalanches; the classic model of self-organized criticality.
- **[Traffic flow](https://en.wikipedia.org/wiki/Nagel%E2%80%93Schreckenberg_model)** (Nagel-Schreckenberg): cars
  accelerate, brake, and form traffic jams on one or more lanes.
- **[Schelling's model of segregation](https://en.wikipedia.org/wiki/Schelling%27s_model_of_segregation):** agents move
  when too few of their neighbors are similar to them.
- **[Epidemic spread](https://en.wikipedia.org/wiki/Compartmental_models_in_epidemiology)** (SIR model): agents change
  between susceptible, infected, and recovered.
- **[Rock-paper-scissors ecosystem](https://en.wikipedia.org/wiki/Rock_paper_scissors_in_ecology):** three species
  displace each other in a cycle.
- **[Falling sand simulation](https://en.wikipedia.org/wiki/Falling-sand_game):** particles such as sand, water, oil,
  and fire in a side view.

## Agents and Movement

- **[Predator-prey chase](https://en.wikipedia.org/wiki/Predator%E2%80%93prey_equations):** hunters and runners chase
  and evade each other with simple heuristics. It must differ clearly from Wa-Tor.
- **[Trail-following agents](https://en.wikipedia.org/wiki/Chemotaxis):** agents leave trails that spread and decay, and
  react to their intensity.
- **[Obstacle-avoiding swarm](https://en.wikipedia.org/wiki/Swarm_behaviour):** a swarm moves around obstacles with
  simple steering rules.
- **[Autonomous maze exploration](https://en.wikipedia.org/wiki/Maze_generation_algorithm):** agents explore a generated
  maze, mark visited cells, and search for goals.
- **[Territory expansion](https://en.wikipedia.org/wiki/Cellular_automaton):** several factions expand cell by cell and
  compete for space.

## Inspired by Games

The agents play by themselves, without a human player. The names, characters, and graphics of these games are
protected, so a simulation needs its own name and look and uses only the general idea.

- **[Pac-Man](https://en.wikipedia.org/wiki/Pac-Man):** agents chase and evade each other in a maze.
- **[Bomberman](https://en.wikipedia.org/wiki/Bomberman):** agents place bombs; explosions spread through the cells and
  destroy walls.
- **[Tron light cycles](https://en.wikipedia.org/wiki/Tron_(video_game)):** agents leave permanent trails and avoid
  collisions; similar to Snake.
- **[Lemmings](https://en.wikipedia.org/wiki/Lemmings_(video_game)):** many agents with simple roles (walk, fall, and
  climb) interact with the terrain in a side view.
- **[Space Invaders](https://en.wikipedia.org/wiki/Space_Invaders):** a formation moves step by step; projectiles hit
  its members.

## Probably Not

- **[Boids](https://en.wikipedia.org/wiki/Boids):** the classic model uses continuous space and velocity vectors and
  would have to be adapted to a grid.
- **[Cellular Potts model](https://en.wikipedia.org/wiki/Cellular_Potts_model):** simulates biological cells that each
  cover several grid cells.
- **[N in a row](https://en.wikipedia.org/wiki/M,n,k-game):** two or more agents take turns and occupy one free cell per
  step; the first agent with N cells in a row wins.
    - The row length is configurable, with a default per cell shape (e.g., 5 for square cells) that is found by testing.
    - A row is a straight line of cells: 4 axes for square cells (with diagonals) and 3 for hexagon cells. For triangle
      cells, it is a straight strip of cells connected by edges, also with 3 axes.
    - Variant with gravity: an agent chooses a column, and its piece falls to the lowest free cell.
    - The classic boards (3 x 3 and 7 x 6) are smaller than `GridSize.MIN_SIZE` (8). The minimum stays, because it
      ensures distinct neighbors on wrapped grids; a smaller board would need blocked cells around it.
    - Open: number and strategies of the agents, and the end of a run (first row or full grid). A human player is not
      planned, because user actions are available only while the simulation is paused.
