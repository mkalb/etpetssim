# Langton's ant - Roadmap

**Status:** idea (roadmap; turn a topic into an issue when it is planned)

**Related issues:** #73 (Langton's ant review, done), #51 (former research of extension ideas, closed as not planned),
#123 (polygon shapes for entities), #58 (observation values), #52 (non-uniform initialization), #124 (configuration
presets), #54 (rendering performance)

## Goal

Langton's ant shows how one or more ants that turn by the color of their cell and recolor it by a configurable turn
rule build complex patterns, and with the default rule a regular "highway".

The direction is to show more of the rule space on all three cell shapes: well-chosen presets, several ants with their
own rules and colors, and an ant that is easy to recognize.

## Current state

State after #73.

- Rules: 2 to 16 turns with `L`, `R`, `L2`, `R2`, `N`, and `U`; the input also accepts `C` and `F` (as `N`), `B` (as
  `U`), and `L1` and `R1` (as `L` and `R`). Triangle cells allow only `L`, `R`, and `U`. The default rule is `RL`.
- Presets: one preset list per cell shape (`LangtonRulePresetTriangle`, `LangtonRulePresetSquare`,
  `LangtonRulePresetHexagon`). The square presets contain the Wikipedia rules, mirrored to start with `R`, among them
  the convoluted highway `RRLLLRLRLRRL`; the hexagon and triangle presets have no source in the reference model.
- Ants: one ant starts in the middle of the grid, facing north, on a black cell; further ants are added in the edit
  mode. The ants move in row order; an ant that moves onto a cell occupied by another ant is removed.
- Edge behavior: `WRAP_XY` and `ABSORB_XY`.
- Termination: the run ends when no ant is left or all cells are visited.
- The ant is drawn as a red circle with a direction arrow (`CompassDirection.arrow()` in `LangtonMainView`), shown
  only for an inner radius above 5 px.
- A step only processes the ants; its duration does not depend on the grid size (measured in #73).

## Ideas

### 1. Research of variants

From #51.

- Review the sources, collect the variants and features they describe, compare each with the current state (covered,
  partially covered, or missing), and rate the missing ones by benefit, effort, and fit with the engine (cell shapes,
  edge behavior, MVVM structure). The results update the topics of this roadmap.
- Sources:
    - https://www.langtonant.com/
    - https://en.wikipedia.org/wiki/Langton%27s_ant
    - https://www.youtube.com/watch?v=H7HhZUeKppk
    - https://brtmr.de/2015/10/05/hexadecimal-langtons-ant-2.html
    - https://scipython.com/blog/langtons-ant-on-a-hexagonal-plane/
    - https://habr.com/en/articles/726288/
    - https://josephpetitti.com/ant (turn rules `C` and `U`)
    - https://langtons-ant-eng.netlify.app/ (Collatz conjecture, four-way mode)
    - https://lutfalla.fr/ant/gl_ant.html

### 2. Presets

From #51 and #73.

- Add further presets for all three cell shapes, e.g., from the sources of topic 1.

Open points:

- Do the hexagon and triangle presets without a source in the reference model show interesting behavior? Keep,
  replace, or remove them.

### 3. Several ants

From #51.

- A turn rule and a color per ant, set when the ant is added in the edit mode.
- Further collision rules as alternatives to removing the moving ant (e.g., the ant waits or turns).

Open points:

- Which collision rules are useful, and is the collision rule part of the configuration?
- Do ants with their own rules share the terrain colors, or does each rule get its own colors?

### 4. Ant symbol

From #51 and #73.

- Replace the direction arrow with an ant symbol rotated to the ant's direction: a custom graphic or the Unicode emoji
  U+1F41C. Consider all three cell shapes, the different base orientation of the emoji across fonts, and readability at
  small cell sizes. Polygon shapes for entities are planned in #123.

## Maybe in the future

Not planned; possibly never.

- Turmites: ants with an internal state, whose rule is a table (color and state to new color, turn, and new state). It
  needs a new rule input and its own presets (from #51).
- Highway detection, as an observation value or a termination condition. Simple for known rules (e.g., `RL` with
  period 104), but unreliable for rules in general (from #51).
- Reversibility: run the ants backward. One ant can be reversed without a history, because color, turn, and move can be
  undone; the engine has no backward step, and removed ants (collision, absorbing edges) break the reversal (from #51).
- Collatz conjecture mode and four-way mode of https://langtons-ant-eng.netlify.app/; their meaning is to be clarified
  by topic 1 (from #51).

## Discarded

- A fixed seed or an optional `seed()` in `SimulationConfig`: decided in #73; the seed stays unused, and its Javadoc
  says so.
- Removing the additional rule characters (`C`, `F`, `B`, `L1`, `R1`): decided in #73; the tooltip names them.

## Covered elsewhere

- Initial ground patterns or obstacles: #52 (non-uniform initialization).
- Cells per terrain state as an observation value: idea 11 in #58.
- Configuration presets that set several values: #124.
- Each step clears and redraws all non-default cells: #54.
