# ET Wilds - Concept for a new simulation

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #122 (connected-area display mode), #123 (polygon shapes for entities), #196
(agent overview in the observation view), #289 (polygon shapes of ET Pets)

This plan is deliberately vague and will be refined over several months. Nothing in it is final, and nothing is ruled
out; "Current direction" only records the preferred choices so far.

## Idea

A new simulation about survival in the wilderness of a fictional extraterrestrial world. In ET Pets, the pets live and
reproduce in a protected environment; in ET Wilds, they have to survive in the wild. A fixed number of agents (e.g., 18)
starts in a circle on the grid. They face obstacles and dangers, and they can weaken or eliminate each other.

- It borrows parts of ET Pets but is a simulation of its own, not a mode of ET Pets.
- ET Pets is about a growing population and inheritance. Here, the population is fixed, only shrinks, and has a clear
  end. The last encounters in the center are easy to watch.
- The fictional world keeps the simulation independent of earthly things.

## Current direction

### Grid

- All three cell shapes (triangle, square, and hexagon) are tested. The tests may show that some of them are not
  suitable. The preferred default is the hexagon, as in ET Pets.
- The neighborhood mode is fixed to `EDGES_ONLY` for everything: movement, sight (radius), attacks, and the consumption
  of resources. "Neighbor" in this plan always means an edge neighbor.
- The edge behavior is fixed to `BLOCK_XY`, as in ET Pets, because the habitat shrinks from the edge inward.

### Habitat and dangers

- Dangers come from the environment first; the agents are the only moving kind of entity.
- The habitat shrinks without a change of the grid size: from the edge inward, cells become a deadly danger in a rhythm
  (every N steps), so that the usable rectangle gets smaller. The center is the last refuge, where the remaining agents
  meet; this is intended.
- A terrain type of its own warns of cells that become dangerous one to three steps later.
- An agent whose cell becomes dangerous dies at once, regardless of its energy. No agent can enter a dangerous cell; the
  warned cells can still be entered.
- Proposal: the danger is a crystal that overgrows the habitat. A shimmer warns of the next cells, and dead agents turn
  into crystal.
- The rhythm is configured before the start and has a sensible default.
- There is only one impassable terrain type at first, based on rock or water of ET Pets. It does not block the sight.
- There are no trails as in ET Pets: they overload the display and do not help the path finding.
- The run ends when at most one agent is alive. If the last agents die in the same step, it ends without a survivor.

### Agents

- The number of agents is configurable, with a default such as 18 and a maximum of 26.
- The agents differ in two traits, so that the simulation does not get boring. Each trait is a `double` from 0.0 to 1.0,
  drawn at random by the seed at the start. The traits control the behavior and are shown in the observation view. The
  names are provisional:
    - Aggression: whether an agent rather avoids fights (0.0) or attacks other agents (1.0).
    - Curiosity: whether an agent rather hides and waits (0.0) or explores and searches the grid (1.0).
- The sight is a pure radius, as the rings of the Simulation lab, and not a spread across passable edges, which would
  let agents look around obstacles. Real lines of sight would be much more complex.
- For their decisions, the agents know how many agents are alive, how many there were at the start, and when or in
  which rhythm the next danger appears.
- Dead agents stay on the agent layer permanently, visible with their letter and selectable, so that their last state
  can be inspected. They are obstacles for the others. In the danger zone, they also stay visible and selectable, but
  other agents can no longer reach them.

### Actions

- An agent performs exactly one action per step, like a pet in ET Pets:
    - attack a neighbor,
    - consume a resource of a neighboring cell,
    - move to a neighboring cell,
    - wait.
- The action is stored as the last action and shown in the observation view, as in ET Pets. Before its first action, an
  agent has no last action and is visible.

### Attack

- The active agent attacks exactly one living neighbor (across an edge) and drains energy from it. The attacker gains a
  part of this energy. Proposal: clearly less than all of it (e.g., half), so that each fight reduces the total energy
  and the run comes to an end more reliably.
- There is no defense. The attacked agent can attack back with its own action instead.
- The grid shows an attack, e.g., by a symbol on the edge between both cells. It also shows the direction, because two
  agents can attack each other in the same step. Proposal: a small arrow or wedge that points to the attacked agent, in
  one signal color for all attacks that nothing else on the grid uses.

### Energy

- The config view sets the minimum and maximum of the initial energy. Each agent draws its value from this range at
  random by the seed, as in Sugarscape.
- An agent dies when its energy reaches 0.
- Every action costs energy, but not the same amount; waiting costs the least.
- Proposal: energy is an integer from 0 to 100 for all agents, so that it reads as a percentage. The maximum keeps an
  agent from collecting so much energy that it becomes too powerful; any gain above it is lost.
- Proposal for the costs, in the ratio 1 : 2 : 3 : 5, with example gains:

| Action  | Cost | Gain                                   | Balance |
|---------|------|----------------------------------------|---------|
| Wait    | 1    | -                                      | -1      |
| Consume | 2    | 15                                     | +13     |
| Move    | 3    | -                                      | -3      |
| Attack  | 5    | 10 (half of the 20 the neighbor loses) | +5      |

- With these values, consuming pays off more than attacking, so that fights become more likely when food is scarce. A
  neighbor with full energy dies from the fifth attack, and two agents that attack each other both lose energy.
- An attack drains at most the energy that the neighbor still has. The cost and the gain of an action are settled
  together.

### Order of the agents in a step

- The agents act one after another. The order is configurable:
    - Random (preferred default): drawn anew in each step by the seed, as Sugarscape does. An agent can then act twice
      in a row, when it is the last one in a step and the first one in the next step. This is accepted, because it
      affects all agents equally often; a single attack should therefore not be too strong.
    - Fixed: always the same order by letter (A, B, C, ...). It makes a run easier to follow step by step, but gives the
      first agents a permanent advantage, e.g., in the race for a resource.
- Dead agents are skipped.
- The danger grows after the actions of the agents, so that each agent has one more action to flee after the last
  warning.

### Hiding

- A special terrain type provides cover. An agent is hidden only if it stands on cover and its last action was waiting.
- Moving (also into cover or from cover to cover), consuming a resource of a neighboring cell, and attacking make an
  agent visible. Only the last action counts.
- Other agents do not see a hidden agent within their sight radius, except for its direct neighbors. These always see
  it, so no agent tries to move to an occupied cover cell.
- Proposals for the cover cells:
    - They form small groups, and their share of the grid is configurable.
    - There is no cover on the center, the start cells, and their neighbors, so that no agent can hide right at the
      start or in the last refuge.
    - Resources are never placed on cover, neither at the start nor later, so that they lure the agents out of hiding.
    - The danger also overgrows cover, so that every hidden agent is driven out at some point.
    - In the fictional world, cover is an alien fern.

### Resources

- Energy resources are distributed at random by the seed, but not directly next to the start cells.
- Resources do not regenerate as in Sugarscape or ET Pets. Consuming a resource once uses it up, and it disappears.
- A consumed resource appears again on another random free cell, similar to the food in Snake. Proposal: it appears with
  a configurable probability per step; 100% means at once, and lower values make the food scarce for a while.
- New resources appear only outside the danger zone and its warning zone.
- Proposal: a resource overgrown by the danger is lost and does not appear again, so that the supply shrinks with the
  habitat. Otherwise, the food per agent would grow toward the end.

### Initialization

1. The simulation manager remembers reserved cells (the center, the start cells on the circle, and their neighbors) as
   a temporary mark, not as a terrain type.
2. Obstacles are distributed over the remaining cells at random by the seed.
3. A flood fill from the center finds cut-off pockets and fills them with obstacles, so that closed blocks without
   unreachable free cells result. The higher share of obstacles is accepted. An enclosed start cell is connected by
   removing obstacles instead.
4. Cover is placed in small groups on the remaining free cells at random by the seed, but not on the reserved cells.
   Agents can enter it, so it does not cut off any cells.
5. Agents and resources are placed last.

### User actions while paused

- No actions for agents (neither adding nor removing) and none for obstacles.
- Energy resources can be added to a free cell and removed.

### Display

- Terrain and agents have separate layers. Whether resources share the terrain layer or get a third layer, as in
  ET Pets, is decided later. The main view defines for each terrain type whether it is drawn below or above the agents.
- Each agent shows a capital letter (A to Z), which limits the number of agents to 26. A single character can be drawn
  larger than a number with two digits. The cell edge length needs a lower limit that keeps it readable.
- The selected agent is marked as in Snake.
- Each agent has two colors, for the fill and the border of its inner circle. They differ slightly and only help to tell
  the agents apart. Unlike in ET Pets, where the hue shows the genome quality, they show neither the energy nor the
  traits (aggression and curiosity); these values appear only in the observation view.
- The colors follow ET Pets and the application icon (rose, pink, and purple tones). Proposals:
    - The fills are hue variants of the pet color of ET Pets (`#EC62D2`). Nine hues, as in ET Pets, and three border
      colors result in 27 combinations, enough for 26 agents.
    - Each letter always has the same colors, independent of the seed.
    - Successive letters start next to each other on the circle and therefore get hues that lie far apart within the
      nine.
- Cover must stay recognizable when an agent stands on it, although the circle of the agent hides most of the cell. It
  is therefore drawn in two parts:
    - The fill of the cell is drawn below the agent.
    - A thick border is drawn after the agent, i.e., on top of it. It leaves the letter free, may extend beyond the
      cell, and may be partly transparent.
- Proposal: the border is opaque when the agent on the cover is hidden, and partly transparent when it is not, so that
  viewers understand why the others ignore it.
- The border of cover differs clearly from the border of an agent and from the mark of the selected cell, not only by
  its hue but also by its brightness.

### Classification

- ET Wilds directly follows ET Pets everywhere (`SimulationType`, README, start screen).

## Options and possible extensions

- An attack item that strengthens the attacks of its owner:
    - It is found in the wild.
    - While paused, the user can add an item, e.g., when the previous one lies with a dead agent out of reach in the
      danger zone. Items cannot be removed, neither from the ground nor from a dead agent.
    - A lost item could be placed in the free area again automatically.
- Predators as a second kind of moving entity.
- Random local disturbances (impacts, storms, moving zones) that break up the predictable shrinking.
- The sight radius: drawn per agent between a configurable minimum and maximum, so that the agents see differently far
  (Sugarscape draws its vision range in this way), or one fixed value for all agents.
- Sneaking within cover.
- Computing the rhythm of the shrinking from the grid size and the desired total duration.
- Freer border colors (e.g., cyan and green tones of the user interface), with fills in the pink and purple family that
  vary in brightness and saturation.
- Global values (living agents, next danger) as metrics in the observation view.
- Cover drawn only within its own cell, or connected cover cells drawn as one shape (#122).
- A smaller circle for an agent in cover, instead of or in addition to the border: `FXGridCanvasPainter.drawCircle(..)`
  accepts any radius.
- An agent overview in the observation view, as #196 plans it for Snake and ET Pets.
- The polygon shapes of ET Pets (#289) for the agents and the resources instead of circles. The body of the pet covers
  the center of the cell, so that the letter of an agent can replace the eye or, for a dead agent, the X.

## Open points

### Concept

- Name: "ET Wilds" is the working title and contrasts with ET Pets; the argument for `--simulation` could be `etwilds`.
  Check before the publication whether the name is already used elsewhere.
- Shrinking: does the danger finally reach the center as well, so that every run ends?

### Rules

- Traits: what are their final names, and do they stay fixed for the whole run?
- Effect of the traits: do they weight the scores of the possible actions, as the actions of a pet in ET Pets are
  scored, or do they set the probability of an action? How strongly do low energy and an approaching danger override
  them?
- Energy: do tests confirm the scale, the maximum, the costs, and the gains? Are the costs and the drained energy fixed,
  configurable, or dependent on a trait? Which default range has the initial energy (e.g., 60 to 90)?
- Resources: how many are there at the start, and which default has the probability that a consumed one appears again?
  Can an agent enter a cell with a resource? In ET Pets, it cannot.
- Cover: which default share of the grid, and how large are the groups?
- Order of the agents: do tests confirm the random order as the default, and is acting twice in a row acceptable?
- Target: with several neighbors, does an agent attack a random one or the weakest one?
- Attack item, if it is added: its effect, whether the damage depends on it, how it is picked up, and whether it can be
  taken from a dead agent.
- Danger: crystal as proposed, or another one (e.g., lava or poison), and how is it drawn? Water must not be both an
  obstacle and a danger.
- Obstacle: rock or water?
- Start formation: how exactly are the agents placed in a circle? `GridGeometry` in `engine` computes the cell centers
  and their distances (#229); `engine-cell-geometry.md` collects the ideas for correct circles on all cell shapes.
- Dead agents can block narrow passages and lock in others, especially in a shrinking habitat. Is this accepted?

### Model and display

- Layers: do resources and terrain share one layer or use two? Both are still possible.
- Dead agents: how are they drawn (e.g., grayed out or as a crystal)?
- Fog and similar terrain that covers living agents is not interesting to watch: find a solution or leave it out. An
  agent that dies in a danger should stay visible at least for a short time.
- Grid size and cell size: the agents must not get too small, but the whole habitat should be visible; 30 x 30 cells
  would be too small. Test this during development.
- Cover border: is the difference between opaque and partly transparent easy to see in small cells? Test it also for
  neighboring cover cells, whose borders overlap and add up their alpha values.
- Attack symbol: which shape and color? The attacked agent can move away later in the same step, so that the symbol
  would point to an empty cell. Steps that are not drawn (fast runs, batch mode) also hide their attacks.
- Triangle cells: is the inner circle large enough for a readable letter, and are three neighbors enough? With so few
  neighbors, obstacles and dead agents block the way more easily.
- Letters: are similar ones (I and J, O and Q) easy to tell apart in small cells, or are some left out?
- A thin border is hardly visible in small cells, and the letter needs a good contrast to the fill color. Within one
  color family, a dozen or more agents are harder to tell apart.
