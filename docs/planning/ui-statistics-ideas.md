# Observation Values, Statistics History, and Charts

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #58 (former collection of these ideas, closed), #70, #74, and #75 (simulation
reviews that added candidates, done), #43 and #44 (configuration files)

## Idea

This plan collects the ideas for further values in the observation view, new metrics, the statistics history, and
further chart types. It replaces the issue #58, which collected them after the former plan
`Statistics_History_And_Extrema_Plan.md` had been deleted in #48, and it adds the candidates of the simulation reviews.

`ui-statistics-window.md` covers the separate window that shows charts and statistics; this plan covers which values,
metrics, and chart types there are. Each topic is independent unless it names a dependency, and each has low priority.
When a topic is planned, decide its open points and turn it into an issue (or its own plan for Topic 11), and shorten
it here to a reference.

The topics are grouped by area and ordered by their dependencies within each group.

## Current State

- `StatisticsMetric` describes a metric by its key, its label key, an extractor that returns a `double`, the extrema
  mode, the chart group (`NONE` or `PRIMARY`), and the chart window size (default 100 samples). The metrics of a
  simulation are a static list (`<Simulation>Statistics.metrics()`), passed to `AbstractSimulationManager`.
- `StatisticsHistory` keeps the last 1000 samples; the extrema with their step index cover the whole run. A
  non-finite metric value is logged and stored as `NaN`.
- `AbstractObservationView` shows the current value and the extrema of each metric as generic rows, formatted as
  integers: it casts the current value to `int`, and `StatisticsExtremum.intValue()` does the same for the extrema.
  Values with decimals therefore need a workaround today, e.g., the Gini index of Sugarscape is stored as an integer
  percentage (`SugarCensus.computeGiniPercent`).
- `StatisticsHistoryChartView` draws one line chart per chart group with window-relative Y-axis scaling.
- The grid section shows only the total cell count; the status section shows only the step count.
- `TimedSimulationExecutor` records `StepTimingStatistics` (current, minimum, maximum, sum, and average in
  nanoseconds) in every step, and each `StatisticsSample` holds a snapshot of it. `MainViewModel` uses only the
  current value, for the timeout check.

## Origin in #58

The topics keep the content of the ideas of #58; closed issues and commits may still refer to these numbers.

| Idea in #58 | Topic                                           |
|-------------|-------------------------------------------------|
| 1           | Topic 10: Export of the statistics history      |
| 2           | Topic 1: Display format of metrics              |
| 3           | Topic 2: Derived metrics                        |
| 4           | Topic 7: Rolling averages                       |
| 5           | Topic 12: Stagnation detection                  |
| 6           | Topic 11: Per-step events and chart annotations |
| 7           | Topic 6: Step timing                            |
| 8           | Topic 13: History and edit mode                 |
| 9           | Topic 3: Entity aggregate metrics               |
| 10          | Topic 5: Grid structure                         |
| 11          | Topic 4: Configuration-dependent metrics        |
| 12          | Topic 9: Heatmap of the grid                    |
| 13          | Topic 8: Distribution chart                     |

## Metrics

### Topic 1: Display Format of Metrics

An optional display format in `StatisticsMetric` (e.g., integer, decimals, percentage), so that the observation rows
and the chart axes format a value consistently instead of casting it to `int`. Build only what Topics 2 and 3 need
when they are planned; units and durations are not needed yet (the step timing of Topic 6 is not a metric).

Open points:

- The formats and their names, and the default (integer, so that the existing metrics keep their display).
- Whether the Gini index of Sugarscape changes to a decimal value; this changes its display and possibly the golden
  values of the tests.

### Topic 2: Derived Metrics

Ratios and densities computed from other values, using the existing `NaN` guard for a division by zero. Depends on
Topic 1 for the formatting. Candidates:

- Wa-Tor: sharks per fish.
- Forest-fire model: the share of trees in all cells, in percent (from #74).
- Sugarscape: agents per resource cell.

### Topic 3: Entity Aggregate Metrics

Metrics that aggregate an attribute over all agents or resources of a simulation; they extend the per-cell counts of
the current metrics. A grouped variant compares the agents by a category, e.g., the points per move strategy in Snake
(from #76); the strategies present in a run depend on the configuration and the edit actions, as the metrics of
Topic 4. Non-integer values depend on Topic 1. Candidates:

- Wa-Tor: the mean shark energy.
- Sugarscape: the mean agent energy, and the mean vision and the mean metabolism of the living agents (from #75).
  With the death mode Permadeath, the last two show the selection of the basic model: mainly agents with a long vision
  and a low metabolism survive. All three need one or two decimals. #75 already added the total sugar and the Gini
  index of the agent energy.
- Snake: the longest snake, the highest score, and the points per move strategy.
- ET Pets: births, the resource cells or the total resource amount, the mean pet energy, and the mean of each of the
  four pet traits (max energy, movement cost factor, min reproduction energy, reproduction cooldown) (from #70, F7 in
  `simulation-etpets-roadmap.md`).

Open points: which metrics per simulation, and the cost of computing them in each step.

### Topic 4: Configuration-Dependent Metrics

Metrics whose number depends on the configuration, e.g., the number of cells per terrain state in Langton's Ant, one
metric per color of the turn rule (2 to 16; from #73). The metric lists are static per simulation today.

Open points: whether the metric list can be built from the config, the chart layout for up to 16 series, and whether
the series use the terrain colors.

## Values in the Observation View

### Topic 5: Grid Structure

Show the structure of the running simulation from `SimulationStatistics.gridStructure()` (width x height, cell shape,
edge behavior) next to the total cell count in the grid section. The config view shows the settings for the next start,
which may differ.

Open points: which values, and whether the neighborhood mode (part of the config rules, not of `GridStructure`) is
included.

### Topic 6: Step Timing

Show the step durations of `StepTimingStatistics` (at least current and average, possibly minimum and maximum) in the
status section, e.g., compared with the configured step duration, and plot `StatisticsSample.stepTimingStatistics()`
as an additional chart series. The timing is not a metric descriptor and needs explicit wiring. In the Simulation lab,
a step changes no cells, so its durations show only the overhead of a step.

Open points: which values, the unit and format (ms), and whether the values belong in the status section or a section
of their own.

## Chart Types

`ui-statistics-window.md` plans the window for further charts in stages; Topics 7 to 9 and the phase plot of Wa-Tor
(`simulation-wator-roadmap.md`) are listed there as stages 2 to 4.

### Topic 7: Rolling Averages

A moving-average series per charted metric.

Open points: overlay style and color, averaging window, and whether it can be toggled.

### Topic 8: Distribution Chart

A histogram or a Lorenz curve of a value over all agents in the current step, e.g., the agent energy in Sugarscape
(from #75), as in the NetLogo model Sugarscape 3 Wealth Distribution. The Gini index of #75 condenses this distribution
into one number per step. It needs a chart type besides the line charts of `StatisticsHistoryChartView`, which shows
the current step instead of the history. The fire size distribution of the Forest-fire model
(`simulation-forest-roadmap.md`) is a related chart over the whole run that needs the events of Topic 11.

### Topic 9: Heatmap of the Grid

Show how often each cell was changed or visited since the start, as a further kind of display besides the line charts,
e.g., changes in Conway's Game of Life and Langton's Ant, fires in the Forest-fire model, or visits by agents in Wa-Tor,
Snake, and ET Pets. The statistics hold only values of the whole grid today, so this needs a counter per cell.

Open points:

- What is counted per simulation, and whether user edit actions count.
- The memory and time per step on large grids, and whether counting runs only while the heatmap is shown.
- Whether the detection of changed cells is shared with the incremental drawing (Topic 2 of
  `ui-rendering-performance.md`).
- The display in the observation view (reduced to its size) or as an overlay on the grid, and the color scale (linear
  or logarithmic).

## Export

### Topic 10: Export of the Statistics History

An export of the statistics history for developers (offline analysis, e.g., a manual `*Analyzer`) and end users (GUI
action). The export includes the run configuration, so that the data is self-describing and reproducible.
`agents-app-interaction.md` writes metrics to a file as well and should use the same format; `ui-statistics-window.md`
plans the GUI action.

Open points: the format (CSV or JSON), and the relation to the configuration files of #43 and #44.

## Events and History

### Topic 11: Per-Step Events and Chart Annotations

Capture discrete events and show them in the observation view and as chart annotations at their step. The largest
topic: it touches every layer and needs its own plan when it is picked up. Candidates:

- ET Pets: hatching and death of a pet. #70 removed their `info` log calls from the step loop (F8), so these events
  need explicit wiring.
- Forest-fire model: the ignition of a fire and the size of the last fire (from #74). Several fires can burn at the
  same time and merge, so the size of one fire needs either a fire identity per burning cell or a cluster search in
  each step.
- Snake: the death of a snake; simulations with populations: an extinction (e.g., of the sharks in Wa-Tor).

Other plans build on these events: the sounds of `simulation-sound-ideas.md`, the disasters of
`simulation-etpets-roadmap.md`, and the fire size distribution of `simulation-forest-roadmap.md`.

### Topic 12: Stagnation Detection

Detect a stagnating simulation, e.g., unchanged metrics for K consecutive steps. It can be one event type of Topic 11.
Each simulation has a `SimulationTerminationCondition`, which the control panel can switch on and off; Conway's Game of
Life already ends when no cell is alive or no cell changed in the last step (`ConwayTerminationCondition`), but not
for oscillators.

Open points: a UI indicator only or an automatic stop through the termination conditions, the qualifying metrics per
simulation, and the threshold K.

### Topic 13: History and Edit Mode

User edit actions change the grid without a new step; samples may need a sequence number to record such changes in the
history. Relates to the undo and edit history in Topic 3 of `ui-edit-mode-ideas.md`.
