# Non-Uniform Initial Distributions

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #52 (former issue of this evaluation, closed), #229 (cell centers and distances
in `engine`, done), #124 (configuration presets), #282 (round sugar hills, done)

## Idea

Almost all simulations place their initial entities uniformly at random. Clustered or smoothly varying initial states,
e.g., patches of forest, clusters of fish, or organic terrain, are not possible. This plan evaluates which simulations
benefit from them and how to provide them. It replaces the issue #52.

The result is one issue for the shared basis with a first simulation, and one issue for each further simulation. The
roadmaps of the simulations refer to this plan for their distributions.

## Current State

- `GridInitializers` in `engine.support` provides the random placements: `fillWithPercent(..)` (an exact number of
  cells), `fillWithProbability(..)` (each cell independently), and `placeAtRandomCells(..)` (a list of entities on free
  cells). All of them treat every allowed cell equally.
- ET Pets shuffles the coordinates itself for its terrain, resources, and pets.
- The sugar landscape of Sugarscape is not uniform: bands of falling capacity around peaks at fixed positions
  (`SugarSimulationManager.initializeGridSugar(..)`). It uses no randomness and deliberately does not wrap around the
  grid edges.
- Langton's ant and the walls of the Rebound arena are placed without randomness.
- Each simulation except Langton's ant, which uses no randomness, creates one `java.util.Random` from the seed of its
  config.
- `GridGeometry` in `engine` computes the cell centers and their Euclidean distance for all cell shapes (#229). The
  distance ignores the edge behavior.

## Candidates per Simulation

| Simulation            | Possible use                                     | Distribution      |
|-----------------------|--------------------------------------------------|-------------------|
| Forest-fire model     | patches of forest                                | noise             |
| ET Pets               | clustered obstacles and organic terrain          | noise             |
| Wa-Tor                | clusters of fish                                 | noise or clusters |
| Snake                 | food in groups at the start                      | clusters          |
| Sugarscape            | peaks with random positions, heights, and widths | random peaks      |
| Sugarscape            | a start area for the agents                      | limited area      |
| Conway's Game of Life | a random start area in the center                | limited area      |
| Langton's ant         | ground patterns or obstacles                     | noise or patterns |

The details are in the roadmaps. The Rebound arena has no candidate yet. The Simulation lab could show each distribution
for all cell shapes.

## Distributions

- **Gradient noise** (e.g., Perlin or OpenSimplex noise): smooth, organic areas.
- **Clusters:** random centers, with a probability that falls with the distance (e.g., a normal distribution).
- **Limited area:** a uniform distribution only within a part of the grid.
- **Weighted, exponential, or logarithmic distributions:** no use found yet; they rather suit attributes of agents
  than positions.

`java.util.random.RandomGenerator`, which `Random` implements, already provides `nextGaussian()` and
`nextExponential()`.

## First Findings

- **Cell shapes:** a distribution that is evaluated at the cell centers of `GridGeometry` works for all three cell
  shapes. The column and row alone would distort it on triangle and hexagon cells.
- **Wrapping edges:** plain noise and distances have a visible seam at a wrapping edge. Noise has to be periodic there,
  and distances have to be measured across the edge. The period is a rectangle in the plane for all cell shapes, because
  `GridTopology` already requires an even width or height for wrapping edges where the cell shape needs it.
- **Lasting effect:** the terrain of ET Pets and the sugar landscape stay for the whole run. Patches of forest fade:
  with the default tree growth of 1%, a tree has grown on about 63% of the empty cells after 100 steps (calculated
  without fires).
- **Exact numbers:** noise can keep the exact share of cells of `fillWithPercent(..)`: sort the cells by their noise
  value and select the highest ones, instead of comparing the value with a fixed threshold.
- **Location:** the shared part fits next to `GridInitializers` in `engine.support`. The simulations only choose the
  distribution and its parameters.
- **Seed:** a distribution takes its random values from the `Random` of the simulation, so that a seed still produces
  identical runs. The uniform default must not change the existing random sequence.

## Library or Own Implementation

Tendency: an own implementation. Clusters and limited areas need only a few lines, and gradient noise is a short,
well-documented algorithm. The project prefers few dependencies.

Candidate libraries from #52, not checked yet:

- [JNoise](https://github.com/Articdive/JNoise)
- [PerlinNoiseJava](https://github.com/LefMarOli/PerlinNoiseJava)
- [Apache Commons Math](https://commons.apache.org/proper/commons-math/) and its successors (e.g., Commons RNG)
- [Spatial4j](https://github.com/locationtech/spatial4j)

A library needs a compatible license, active maintenance, support for Java modules (a module descriptor or a stable
automatic module name), and a real benefit over an own implementation. Its license text is added as in #45. An own
implementation that follows a published one names its source, so that its license can be checked.

## Open Points

- Own implementation or library.
- Which simulation comes first? Tendency for noise: ET Pets, because its terrain lasts and its edges never wrap
  (`BLOCK_XY` is fixed). With the default shares of 1% rock and 2% water, however, patches are hardly visible. The
  Forest-fire model is simpler, because it has only one initial value, but its patches fade. For a limited area,
  Conway's Game of Life is a small start without noise.
- How is a distribution offered in the config view, e.g., a selection in the initialization section with one parameter
  for the size of the areas?
- Which noise algorithm, and how is it made periodic with the rectangular period of wrapping edges?
- The time for large grids, and the cancellation of a long initialization.
