# Window for Charts and Statistics

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #125 (PNG export, done), #155 (performance and stability), #196 (agent overview
in the observation view), #218 (keyboard shortcuts)

## Idea

The observation view is already crowded, and planned extensions (e.g., the agent overview of #196) need more of its
limited space. A separate window shows many different charts and statistics of the current simulation and can export
them as files.

`ui-statistics-ideas.md` collects the ideas for values, metrics, and chart types. This plan covers the window that
shows them.

## Current State

- `AbstractObservationView` shows the current values with minimum and maximum, the collapsible chart section, and the
  selected cell.
- `StatisticsHistoryChartView` draws one line chart per chart group. It listens to
  `ObservationViewModel.statisticsHistoryProperty()` and is therefore already live: the history is updated after each
  step in timed mode and after each batch in batch mode.
- `StatisticsHistory` keeps only the last 1000 samples. The extrema cover the whole run.
- `ImageExport` provides the snapshot and the PNG writing of #125.

## Design Proposals

### Window

- A separate window that is not modal, so that the user can still pause, resume, and cancel the simulation. This differs
  from the modal dialog for alternative views (Topic 6 in `ui-animated-and-spatial-rendering.md`), which shows only the
  current step.
- Opened with a button in the observation view, next to the charts. The shortcut `F8` is reserved for this button
  in #218.
- The shortcuts `F5` (start, pause, and resume) and `F6` (cancel) of #218 also work while this window has the focus.
- Works for all simulations, including the Simulation lab, with shared infrastructure in `simulations.core`.
- Closes when the user leaves the simulation or exits the application, and releases its listeners. On a restart, it
  stays open and is cleared.

### Observation View

- Keeps the current values and the existing charts. New charts are added only to the window.
- The agent overview of #196 stays in the observation view as specified there.

### Live Updates

- Charts of the statistics history are live from the start. A first version only for a paused simulation would save
  little, because the history property already exists.
- In timed mode, the steps and the charts run on the JavaFX Application Thread, and each update replaces up to 1000
  points per series. The window therefore updates its charts only while it is open and at most a few times per second,
  and it always shows the last state when the simulation pauses or ends.
- Charts that read the grid model (e.g., a distribution over all agents) are first updated only while the simulation is
  not running: in batch mode, a background thread changes the model, so the window must not read it.

### Export

- Each chart can be saved as a PNG image; the PNG writing of #125 is reused.
- The statistics history can be saved as a data file. The format and the included run configuration are decided with
  Topic 10 of `ui-statistics-ideas.md`.

## Possible Stages

1. The window with large, live charts of the statistics history and the PNG export.
2. The data export and rolling averages (Topics 10 and 7 of `ui-statistics-ideas.md`).
3. A phase plot (e.g., sharks over fish, see `simulation-wator-roadmap.md`) and a distribution chart (Topic 8 of
   `ui-statistics-ideas.md`).
4. The heatmap of the grid (Topic 9 of `ui-statistics-ideas.md`), which needs a counter per cell.

## Open Questions

- Do the existing charts move from the observation view to the window later?
- Does the window also show a table of the current values and the extrema?
- How are the charts arranged (e.g., tabs, a grid, or a selection by the user)?
- Is a longer history needed for charts and exports of the whole run: a higher capacity, or samples condensed over time?
  What does it cost in memory and time?
- Which update rate is fast enough without slowing down the simulation (measure it together with #155)?
- Does the window remember its position and size?

These points are design proposals. An issue created from this plan needs further refinement first.
