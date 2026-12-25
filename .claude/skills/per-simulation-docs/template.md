<!--
  Per-simulation documentation generated/maintained by the `per-simulation-docs` skill.
  Audience: end users of the application (not developers).
  Replace every <...> placeholder. Remove all HTML comments, including this
  one, from the final file — they are authoring guidance only.
  Keep the top-level section headings and their order. Do not add a "Controls",
  "Tips", "Observation", or "Statistics" section unless requested; this
  template intentionally omits them.
  Conditionally included sections (delete the whole section if not applicable):
    - "Interactive editing" — only if the MainView declares run-time edit tools.
    - "Screenshot"          — only if a screenshot_<package>_<NN>.png exists.
    - "References"          — only if simulation.<name>.url is set.
  Conditionally included paragraphs:
    - Category note         — only for a borderline category case (see SKILL.md).
    - Display paragraph     — only if the shapes of several entities depend on
                              the Cell display setting.
    - Layer paragraph       — only for simulations with several grid layers.
-->

# <Display title: the en_US title verbatim, e.g. Wa-Tor>

<One-line summary: the en_US subtitle verbatim, without an added period,
e.g. "Simulate the Wa-Tor world">

## Overview

<Two to four sentences in plain language: what this simulation models, the core
idea, and what a user sees happening on the grid. Avoid implementation detail.>

## Category and grid

- **Category:** <One of the two fixed categories, see "Category" in SKILL.md>
- **Cell shapes:** <e.g. Square (default), Triangle, Hexagon>
- **Edge behavior:** <e.g. Wrap X and Y (default), Block X and Y>
- **Neighborhood:** <e.g. Edges only (fixed)>

<Optional category note: include it only for a borderline case as described
under "Category note" in SKILL.md, with the wording from the knowledge file;
otherwise delete this paragraph.>

<!--
  Follow "Conventions" in SKILL.md: list the default value of a configuration
  choice first and mark it "(default)"; write a value that is fixed for this
  simulation followed by "(fixed)".
-->

## Rules and mechanics

<Summarize the simulation in plain language as a concise list of 5-10 bullet
points: the starting conditions first, then the per-step rules in their order,
and the termination condition last. Derive this from the SimulationManager
(starting conditions such as seeding and initial placement), the step logic or
step runner with its per-phase `*Logic` classes, and the termination
condition, but phrase it for a user, not a developer.>

- <Rule 1>
- <Rule 2>
- <Rule 3>

## Entities

<One entry per entity (or numbered entity family) the user can see, described
in plain language: what it represents, how it behaves, and how it looks on the
grid.>

- **<Short entity name>:** <what it is and how it behaves; how it looks>
- **<Short entity name>:** <what it is and how it behaves; how it looks>

<Display paragraph: include it only if the shapes of several entities depend
on the **Cell display** setting. One sentence on the shape of each display
mode, shared by these entities; otherwise delete this paragraph.>

<Layer paragraph: include it only for a simulation with several grid layers
(e.g. resources and agents). One or two sentences on which entities can share a
cell and which one is drawn on top; otherwise delete this paragraph.>

<!--
  Describe the appearance from the entity descriptors in model/entity and the
  drawing code of the MainView as described under "Conventions" in SKILL.md:
  color, emoji, shape, and dynamic visual cues, one short sentence per cue.
-->

## Interactive editing

<!--
  Include this section only if the simulation's MainView declares user actions
  in createUserActionDescriptors() (i.e. the run-time edit toolbar is not
  empty). Otherwise delete the whole section including its heading. Derive the
  precise per-tool behavior from the simulation's `*UserAction` class. Trace
  each visible option control to its actual catalog, enum, choice type, or
  provider regardless of package.
-->

<A bullet list directly below the heading, without an introductory sentence,
with one entry per tool in the form "**<Tool name>:** <description>": what the
tool does in plain language and, if relevant, when it applies (e.g. "applies
globally" for tools with no cell selection). List the tools in the toolbar
order, i.e. the declaration order in createUserActionDescriptors(). Name tool
option values as described under "Conventions" in SKILL.md; do not enumerate
option lists with more than eight values.>

- **<Tool name>:** <what it does, when it applies, and its options>

## Configuration

<One sentence, starting with "You can adjust", summarizing what the user can
adjust. Cover every control exposed by the simulation's ConfigView, but group
related UI panes into the semantic
documentation categories below rather than mirroring every pane as a separate
subsection. In particular, combine all rule-oriented panes under Rules while
preserving their conceptual groups in prose. Omit a subsection without
controls, without a note. Add another subsection only for a genuinely distinct
concern that would be misleading under every standard category. In each
subsection, name every control with all its values as described under
"Conventions" in SKILL.md, e.g. "**Sugar peaks** (1 to 5, default 4) sets the
number of sugar hills."; write prose, not a table.>

### Structure

<Grid-related settings, e.g. cell shape, grid size, edge behavior.>

### Layout

<Rendering/display settings, e.g. cell edge length, cell display mode.>

### Initialization

<Starting conditions, e.g. random seed and initial populations.>

### Rules

<Parameters that govern behavior over time, e.g. life-cycle and interaction
settings.>

## Screenshot

<!--
  Include every existing assets/screenshots/screenshot_<package>_<NN>.png
  (relative to the repository root), sorted by number. Use the ../../assets/...
  path below from docs/simulations/. For several screenshots, name the section
  "Screenshots" and number the alt texts: "<Display title> screenshot 1", ...
  If there is no screenshot, delete this entire section including its heading.
-->

![<Display title> screenshot](../../assets/screenshots/screenshot_<package>_<NN>.png)

## References

<!--
  Include this section only if simulation.<name>.url in messages_en_US.properties
  is set to a non-empty value. Otherwise delete the whole section including its
  heading.
-->

- <Bare URL from the en_US `simulation.<name>.url` key, e.g.
  https://en.wikipedia.org/wiki/Wa-Tor>
