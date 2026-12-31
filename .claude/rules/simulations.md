---
paths:
  - "**/src/main/java/de/mkalb/etpetssim/simulations/**/*.java"
---

# Simulations Instructions

Rules for production code in `de.mkalb.etpetssim.simulations`; repository-wide, Java, and UI instructions still apply.

## Package Structure

Regular 2D simulations use:

- `model`: domain state, business rules, grid entities
- `view`: JavaFX scene graph, rendering, UI components
- `viewmodel`: JavaFX properties, bindings, UI state
- `shared`: optional layer-neutral types used by the model and by `view` or `viewmodel`
- Package-root `<SimulationName>Factory` exposing `createMainView()`

Both `<simulation>.model` and `simulations.core.model` belong to the MVVM model layer and hold the
simulation-specific part; `engine.model` is the generic grid model (`GridModel` and its implementations) they use.

Special case:

- `lab`: development tool with the regular structure, hidden from the start screen; its steps change no cells
  (`docs/development/simulation-lab.md`)

## Package Isolation

- Keep all simulation-specific code in `de.mkalb.etpetssim.simulations.<name>`.
- Production code outside a simulation must not access its types; only `simulations.core.SimulationFactory` may
  import the package-root `<SimulationName>Factory` classes.
- Simulations must not depend on each other; shared infrastructure belongs in `simulations.core`.

## Consistency and Registration

Before creating or changing a simulation, review relevant existing implementations, for example:

- Agent- and movement-based examples: `etpets`, `wator`, `langton`, `snake`, `rebounding`
- Cellular automata examples: `conway`, `forest`

Keep the cross-cutting files in sync, for example:

| Change                                                  | Update                                                                                          |
|---------------------------------------------------------|-------------------------------------------------------------------------------------------------|
| Enum metadata (category, title, manual, CSS, CLI alias) | `SimulationType.java`, `SimulationTypeTest.java`, localization, `docs/simulations/<package>.md` |
| Entity/display changes                                  | `docs/simulations/<package>.md`, section "Entities"                                             |
| Localization keys                                       | All `messages_*.properties` files (see `i18n.md`)                                               |
| Factory wiring                                          | `simulations/core/SimulationFactory.java`, `SimulationFactoryTest.java`                         |

Update `docs/simulations/<package>.md` with the update mode of the `per-simulation-docs` skill, not by hand. If the
skill does not cover a required change, propose the manual edit to the maintainer. New content in `lab.md` is written by
hand; the skill only checks and corrects its facts.

Add an entry for each new simulation to the `ScreenshotRunner` in the test sources (`docs/development/screenshots.md`).
After a fundamental change to a simulation (e.g., to its configuration or its display), check its entries and update
them if needed.

Lists of simulations (e.g., the README table and gallery and the simulation dropdowns of the issue forms in
`.github/ISSUE_TEMPLATE`) follow the declaration order of `SimulationType`.

Give every public type of a simulation a type Javadoc whose first sentence names its role and the simulation by its
title (`simulation.<name>.title`), without describing its content in detail (e.g., "Main view of Wa-Tor.",
"Simulation manager of the Simulation lab."); further sentences are for contracts, such as the condition of a
termination condition. Javadoc names a simulation by its title; compound adjectives and attributive short forms
(e.g., "Conway-specific", "Rebounding edit action") may stay.

## MVVM Dependencies

### Allowed Dependencies

The table lists the packages each part of a simulation may import; everything not listed is forbidden. `model` stands
for the `model` package with its sub-packages `model.entity` and `model.strategy`, which form one layer and may depend
on each other; "Factory" is the package-root `<SimulationName>Factory`. The content rules of the following
subsections (e.g., the view accesses non-rendering domain data through ViewModel accessors) still apply.

| Part        | Same simulation                        | `simulations.core`                     | Other packages         |
|-------------|----------------------------------------|----------------------------------------|------------------------|
| Factory     | `model`, `viewmodel`, `view`, `shared` | `model`, `shared`, `viewmodel`, `view` | `core`, `engine`, `ui` |
| `model`     | `shared`                               | `model`, `shared`                      | `core`, `engine`       |
| `shared`    | `model.entity`, `model.strategy`       | `shared`                               | `core`, `engine`       |
| `viewmodel` | `model`, `shared`                      | `model`, `shared`, `viewmodel`         | `core`, `engine`, `ui` |
| `view`      | `model`, `shared`, `viewmodel`         | `model`, `shared`, `viewmodel`, `view` | `core`, `engine`, `ui` |

No part of a simulation depends on the package root of `simulations.core` (e.g., `SimulationFactory`,
`SimulationType`), because `SimulationFactory` imports the simulation factories. The `lab` simulation follows the same
table.

The sub-packages of `simulations.core` follow the same layers:

| Part        | `simulations.core`                                         | Other packages         |
|-------------|------------------------------------------------------------|------------------------|
| `shared`    | none                                                       | `core`, `engine`       |
| `model`     | `shared`                                                   | `core`, `engine`       |
| `viewmodel` | `model`, `shared`, `SimulationShutdownHandle`              | `core`, `engine`, `ui` |
| `view`      | `model`, `shared`, `viewmodel`, `SimulationShutdownHandle` | `core`, `engine`, `ui` |

`SimulationShutdownHandle` is the only type of the package root that `viewmodel` and `view` may use; otherwise, they
could reach all simulations through `SimulationFactory`.

`ArchitectureTest` checks "Package Isolation", both tables, and that `model` and `shared` use no JavaFX type.
[`docs/development/architecture.md`](../../docs/development/architecture.md) gives an overview of these dependencies;
update it and the test when these rules change.

### Model

- Contains domain state and business rules only.
- Must not use JavaFX types; define entity colors as `RgbaColor` (`engine.model.entity`).
- May depend on same-simulation `shared`; must not depend on `view`, `viewmodel`, or `ui`.
- Expose a catalog of predefined values (e.g., `ConwayPatterns`, `SnakeMoveStrategies`, or the metrics of a statistics
  class) through a noun-style accessor that returns a constant unmodifiable list (`choices()`, `strategies()`,
  `metrics()`); keep the constants and factories that only build the catalog private, also when tests used them, and
  test them through the accessor.
- Keep an early return that avoids a random draw (e.g., when there is no tie among the candidates) and explain it in
  a comment. Changing the random sequence of a seed (e.g., by removing such a return or reordering random draws) is
  allowed, but the same seed must still produce identical runs; update the affected golden values (e.g., in
  `SimulationManagerTest`) and name the change in the commit message.
- Before a random draw or shuffle from a collection whose order is unspecified (e.g., `nonDefaultCells()` of a
  `SparseGridModel`), or before random draws while iterating such a collection, sort the collection or build it in a
  defined order, so that the result of a seed does not depend on `hashCode()` or the JDK.

### View

- Contains JavaFX scene graph components and rendering only.
- Must not contain domain/business logic or mutate model rules directly.
- May read `model.entity` types directly for labels or display strings.
- Main views read entity colors only from `renderDescriptorRegistry` of `AbstractMainView`, which converts them once
  (`EntityRenderDescriptorRegistry`); do not convert `RgbaColor` values elsewhere.
- Define the fill and border color of an entity in its descriptor. Derive further colors of its drawing from them where
  possible (e.g., with `FXPaintFactory.adjustBrightness(..)`), or read them from the descriptor of another entity
  (e.g., the ground color for the eyes of a snake). Define the color of a detail that cannot be derived (e.g., the eye
  of a pet) as a constant in the main view; do not repeat a descriptor color there.
- Define colors that belong to no entity (e.g., the selection marker or the additional cell background below the food
  of ET Pets) as constants in the main view, or in `AbstractMainView` when all simulations share them. The Simulation
  lab defines all its drawing colors in its main view, including the color of its highlighted cells, because they only
  serve its test display.
- Must access non-rendering domain data through ViewModel accessors.

### ViewModel

- Contains UI state, formatting, and interaction logic only; delegate domain computation to `model`.
- Expose state as JavaFX `Property`/`ObservableValue` or repository input wrappers.
- Expose plain values through `getX()` accessors; model and engine types use noun-style accessors.

### Shared

- Exists because the model must not depend on `view` or `viewmodel`; `simulations.core` uses the same sub-packages.
- Put a `<Simulation>UserActionContext` and its parameter types in `shared`.
- Put types used only by `view` and `viewmodel` in `viewmodel`; rule preset families (`*RulePreset*`) stay in
  `shared` next to the rule type they describe.
- May depend on the same simulation's `model.entity` and `model.strategy`; must not depend on the `model` package
  itself, `view`, or `viewmodel`.
- Must not use JavaFX types, like `model`.

## Entity Design

### Naming

- Entity names are local to a simulation.
- Use one simulation-specific root entity contract (e.g., `WatorEntity`, `SugarEntity`).
- For single-entity-enum simulations, use that enum as the primary entity type (e.g., `ConwayEntity`).
- Prefer role-focused names instead of repeating the simulation prefix.
- Prefer established names where applicable, including `NoAgent`, `NoResource`, `TerrainConstant`, and
  `EntityDescriptors`.
- Use one term per concept within a simulation for a grid layer and for the components, accessors, and variables
  that refer to it, following the established type names (e.g., `terrainModel` and `terrainEntity` for
  `TerrainConstant` layers); descriptor IDs and resource keys that refer to a layer use the same term.
- Use suffix `Base` for abstract entity base classes (e.g., `CreatureBase`, `ResourceBase`).
- Use concise domain names for value records (e.g., `PetGenome`, `PetTraits`).
- Prefer domain-specific factories (e.g., `CreatureFactory`) over generic `EntityFactory`.

### Structure

- Keep entity types in `model.entity`, even when views read them for rendering.
- Use sealed interfaces/classes for closed entity sets.
- Implement `GridEntity` or `ConstantGridEntity` as appropriate.
- Declare the `DESCRIPTOR_ID_*` constants of a simulation in its root entity contract (e.g., `SnakeEntity`), not in
  sub-interfaces or implementations.
- Use records for immutable value carriers; use classes for stateful agents/resources.

## Reusable Infrastructure

Check `simulations.core` before adding simulation-local infrastructure. Relevant examples include:

- Views: `AbstractMainView`, `AbstractObservationView`, `AbstractConfigView`, `ControlView`
- ViewModels: `AbstractConfigViewModel`, `MainViewModel`, `ControlViewModel`, `ObservationViewModel`
- View helpers: `CellDrawer`, `CoordinateDrawer`, `DrawCallThrottler`
- ViewModel/model helpers: `SeedProperty`, `SimulationConfig`

Use the engine helpers instead of own logic: `EdgeBehaviorAction.isWithinGrid()` instead of comparisons with `VALID`
and `WRAPPED`, `CellNeighborhoods.directionRing(..)` for the direction ring of a cell shape and neighborhood mode,
`GridStructure.coordinatesList()` for all coordinates in row-major order, and `Collections.shuffle(list, random)`
without cancellation checks instead of an own shuffle. A simulation whose directions do not follow the neighborhood
mode may use the ring constants of `CellNeighborhoods` directly (e.g., Langton's ant turns on the hexagon ring also
for triangle cells).

Use prefix `Abstract` only for classes that must be abstract; use prefix `Base` for complete base implementations that
are meant to be extended (e.g., `BaseSimulationStatistics`). These classes are not `sealed`: their subclasses lie in the
simulation packages, and a `permits` clause would break the package isolation; `sealed` is for closed families inside
one simulation (see "Entity Design").

## JavaFX UI Patterns

### UI Construction

- Build scene graphs programmatically; do not use FXML.
- Use `FXComponentFactory` for standard styled controls; direct instantiation is fine for one-off layouts.
- Follow `ui.md` ("Accessibility") for the names and role descriptions that screen readers announce.
- Set the tooltip of a label and its control through `FXComponentFactory` with one shared `Tooltip`
  (`createLabeled*(..)`, or `createLabeledControl(..)` for a custom control). Buttons without a label control get
  their own `Tooltip`, e.g., the edit toolbar buttons in `EditToolBarView` (action buttons with the tooltip key of
  their `SimulationUserActionDescriptor`, the edit and select buttons with the fixed keys of
  `SimulationLocalizationKeys`). Create other `Tooltip` instances directly only for column headers without a control
  (e.g., "min" and "max" in `AbstractObservationView`), for computed texts without a fixed key (e.g., the min and
  max values there), and for the shared tooltip of the cell under the mouse pointer (`CellTooltip`).
- Provide the content of the cell tooltip by overriding `AbstractObservationView.formatCellTooltip(..)`: a few important
  values per entity, built with `formatCellTooltipText(..)` and `formatCellTooltipLine(..)`, with the name keys of the
  observation view and with formatting methods that its labels share. Without an override, there is no tooltip.
- Give a name in the observation view a tooltip through an optional key: the key of the name with the suffix
  `.tooltip`, which `AbstractObservationView` looks up. Add one only when the name needs an explanation, and add its
  name key to `AbstractObservationViewTest`, because a missing key is not reported at runtime.
- Keep `Scene`, `Stage`, and root wiring in entry-point/View classes.

### Properties and Bindings

- Prefer JavaFX Property/Binding APIs over manual listeners for derived UI state.
- Expose ViewModel state with `xProperty()` accessors; also provide `getX()`/`setX(...)` for plain JavaFX properties.
- Keep property field types compatible with public accessor return types.
- Do not mutate a bound property directly; update its source.
- Offer a fixed catalog of choices in an edit toolbar ViewModel (e.g., the constants of an enum) as an
  `InputChoiceProperty` that selects the first choice at its field declaration, without an explicit constructor, and
  show it with `AbstractMainView.createChoiceOptionBox(..)`. Use a `ConfigDependentChoices` field only for choices
  that depend on the config (e.g., the patterns of `ConwayEditToolBarViewModel`), and show it with
  `AbstractMainView.createConfigDependentChoiceOptionBox(..)`. Lay out the option panel of the edit toolbar with
  `AbstractMainView.createOptionPanel(..)` and the style sheet only.

### Threading

- Mutate scene graph and `Property` values only on the JavaFX Application Thread; pass model and background updates
  through `Platform.runLater(...)` and re-check relevant state inside the runnable.
- Do not block the JavaFX Application Thread with long computation or I/O.
- Drive periodic simulation steps through an encapsulated driver (e.g., `SimulationTimer`), not through a `Timeline`
  in a View; use `Timeline`/`AnimationTimer` only for UI ticks and frame rendering.

### CSS and Styling

- Style with CSS classes, not in Java code or with inline `setStyle(...)`; Canvas rendering and other APIs that CSS
  cannot style are exempt.
- Reference style classes via the constants in `FXStyleClasses` or `<Simulation>StyleClasses` (e.g.,
  `ConwayStyleClasses`), not as literals.
- Read `css.md` before adding a style class or a stylesheet; it describes the stylesheets and the style class names.

### Resources and Internationalization

- Load images through `ImageResources` (`ui`), and CSS (`AppResources.getCssUrl(..)`) and other UI resources through
  `AppResources`.
- Access bundles through `AppLocalization`; `i18n.md` describes the bundles and the localization key constants.

## Factory Pattern

Each simulation package root must provide a factory:

- Name it `<SimulationName>Factory` and make it a `public` utility class (`java.md`).
- Provide `public static SimulationMainView createMainView()`.
- Let `simulations.core.SimulationFactory` wrap the returned view in `SimulationScreen`.
- Wire model, ViewModel, and view components; delegate complex construction to layer-specific `create...` methods.

## Canvas Rendering

Use `CellDrawer` from `simulations.core.view`:

- In `CellDrawer.draw(...)`, call `painter.drawCell(...)` for supported shapes and
  `painter.drawCenteredTextInCell(...)` for text or emoji overlays.
- Keep custom rendering in simulation-specific View classes.
- Use `DrawCallThrottler` to avoid excessive redraws; prefer batch updates for many cell changes.

## Configuration and Input

- Use `AbstractConfigViewModel` or a simulation-specific config ViewModel.
- Expose config as JavaFX properties or repository input wrappers (`InputDoubleProperty`, `InputIntegerProperty`,
  `InputChoiceProperty`).
- Provide sensible defaults and validate before passing config to the Model layer.
- Keep the defaults, limits, and allowed values of a config in `<Simulation>Constraints` in the `model` package:
  per component `<COMPONENT>_DEFAULT` and either `_MIN`, `_MAX`, and, for integer spinners, `_STEP`, or `_VALUES`
  for selections; a fixed value has only `_DEFAULT`. Name the constants after the config component, group them
  with the line comments and in the order of the `*Config` components, and name the inclusive upper limit of
  combined percentages `COMBINED_PERCENT_MAX`. Order the constants of a component `_DEFAULT`, `_MIN`, `_MAX`, `_STEP`
  or `_DEFAULT`, `_VALUES`, unless the default refers to a bound.
- Keep fixed tuning values of the simulation logic that are not part of the config in `<Simulation>Balance` in the
  `model` package; use the suffixes `_DEFAULT`, `_MIN`, and `_MAX` and their order for value ranges as in
  `*Constraints`.
- `*Config` records are created from unvalidated input and have no validating constructor; check them with `isValid()`
  (which calls `isBaseValid()` first) before passing them to the Model layer.
- Order `*Config` components in four groups, each introduced by a line comment: `// Structure` (cell shape, edge
  behavior, width, height, then optional choices of how the grid is stored, e.g., the grid model type of the lab),
  `// Layout` (cell edge length, display mode, other rendering options), `// Initialization` (`seed` first, then the
  initial values), and `// Rules` (`neighborhoodMode` first, then the rule parameters). Config ViewModels and config
  views introduce the sections of their properties and controls with the same four line comments, without sub-sections
  such as `// Rules - NeighborhoodMode`.
- In `isValid()`, check in this order: `isBaseValid()`, `hasAllowedCoreSelections(..)`, fixed values
  (`hasExpectedSelection(..)`), selection lists (`isAllowedSelection(..)`), the private `hasValidRanges()` and
  `hasValidCombinedRanges()`, then rule objects (e.g., `hasValidTransitionRules()`).

## Model Initialization

- A simulation manager constructor calls `SimulationInitializationCancellation.checkCanceled()` directly before and
  after the grid initialization; loops do not call it directly.
- A loop gets a cancellation checkpoint (`WorkCheckpoints.isCancellationCheckpoint(..)`) when its total iteration
  count can exceed `CANCELLATION_CHECK_INTERVAL` within the limits of the `*Constraints` of its simulation (e.g.,
  loops over all cells or a share of them). Nested loops count their iterations with one running index across all
  levels. Loops with a lower maximum (e.g., over walls, peaks, or a fixed number of agents) get no checkpoint.
- Use the `GridInitializers` methods with a `cancellationCheck` parameter for loops that reach this criterion. When a
  simulation needs such an initializer without one, add an overload with a `cancellationCheck` instead of calling
  the variant without it.

## Lifecycle

- Implement `initializeSimulation(...)` for view-specific setup in `AbstractMainView` subclasses.
- In `shutdownSimulation()`, unbind explicit bindings, remove explicit listeners (scene-graph-lifetime listeners are
  exempt), stop timers and animations, and clear references to large data structures; do not shut down global
  resources such as `AppLogger`.
- Keep reset behavior in the existing main ViewModel and control workflow; there is no shared `reset()` contract.

## Common Patterns

### Observation and Statistics

- Use `ObservationViewModel` with the statistics type of the simulation, a subclass of `BaseSimulationStatistics`, and
  extend `AbstractObservationView` for simulation-specific sections.
- Format statistics in the ViewModel and localize labels with `AppLocalization`.
- Show the agents of a simulation with `AbstractObservationView.createAgentOverviewSection(..)`. Create the rows and the
  keys of the value columns in a utility class `<Simulation>AgentOverview` in the `model` package and pass its
  `createRows(..)` to `MainViewModel`, which also identifies and follows the selected agent by these rows. It reads the
  model only while the section is expanded or an agent is selected, when a cell is selected, and never during a batch
  run or after an error.
- Format agent IDs with `formatAgentId(..)` and number agents from 1.
- Name a statistics class `<Simulation>Statistics`, make it `final`, and extend `BaseSimulationStatistics`. Make
  only the constructor, the noun-style getters, `metrics()`, and the `KEY_*` constants `public`; the mutators are
  package-private, because only the `model` package of the simulation changes the statistics.
- Use these mutators: `initializeStartupCellCounts(...)` for the startup counts set by the simulation manager;
  `setCellCounts(...)` only for a full recount in the step logic, with all values of the step, including
  per-step counters; `adjust<Kind>Cells(int delta)` per cell kind for each single change, including user actions,
  which also updates the complementary counter (e.g., dead, empty, or normal cells) if the class has one;
  `adjust<Quantity>(int delta)` for a summed quantity that a single change alters (e.g., `adjustTotalSugar`); and
  `adjustCumulative<Kind>Count(int delta)` for cumulative counters. Do not add `increment...`/`decrement...` or
  combined delta methods.
- Name the localization keys of cell counts `<simulation>.observation.cells.<kind>`, with the cell kind in the
  singular.

### Control Panel

- Use `ControlView` with `ControlViewModel` for the simulation controls; `MainViewModel` handles their requests.

### Main View Composition

- Extend `AbstractMainView` for the standard observation/canvas/config layout; it supplies the simulation canvas
  region.
- Implement `buildObservationRegion()` and `buildConfigRegion()` in the corresponding Observation and Config Views.
- Use `buildMainRegion()` as the UI composition entry point.

### User Action Context

- Use a plain enum implementing `SimulationUserActionContext` when no action has parameters (e.g.,
  `WatorUserActionContext`).
- Otherwise, use a sealed interface with records for parameterized actions and, only if actions without parameters
  exist, a nested `FixedAction` enum for them (e.g., `ConwayUserActionContext`).
- Keep the validity check of a user action in the model-side `SimulationUserAction`; the toolbar and views do not
  check per-cell applicability.
- Add user actions that support experiments on the current simulation state; do not add actions that only repeat a
  restart with the same or an adjusted configuration.

## Naming

- Name user-triggered redraw requests `requestDraw...` (for example, `requestDraw()`); their handlers follow
  `handle...`.
- Name implementations of `SynchronousStepLogic` and `AgentStepLogic` with the suffix `StepLogic` (for example,
  `ConwayStepLogic`, `WatorStepLogic`); name implementations of `SimulationStepRunner` with the suffix `StepRunner`
  (for example, `SugarStepRunner`).
- Static `<SimulationName><Layer>Logic` helper classes called from a step runner expose `apply(...)` with the
  parameters grid model, config, further inputs (e.g., `Random`), step index, and statistics, in this order;
  `perform...` is reserved for implementations of the step contracts.
- Constructors of step runners take the grid model, the config, and further inputs (e.g., `Random`), in this order;
  constructors of step logic take the `GridStructure`, the config, and further inputs.
- Model, entity, and strategy types may use domain verbs of their simulation (e.g., `move`, `die`, `reproduce`,
  `consume`, `decideMove`) for state changes and decisions.
