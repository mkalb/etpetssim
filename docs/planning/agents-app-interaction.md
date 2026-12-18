# Interaction of Claude Code with the Application

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #43 and #44 (configuration files), #58 (export of the statistics history), #81
(Claude Code mods and plugins), #125 (PNG export, done), #155 (performance and stability), #194 (`ScreenshotRunner`),
#214 (JavaFX-free packages), #218 (keyboard shortcuts)

## Goal

Claude Code can interact better with the application during development and testing: it can read logs, run parts of the
application or a complete simulation by itself, and receive the current state from the maintainer without much effort.

This plan is a collection of ideas. Each idea needs refinement before it becomes an issue.

## Ideas

### Idea 1: Request Window for Claude Code

A development-only window in the application sends a request to Claude Code, e.g. when something goes wrong or to
show a specific part of the UI. It writes the text of the request to `.exchange/app-requests/`, together with a canvas
snapshot (#125), pasted screenshots, the current state as text (idea 5), and the recent log entries (idea 2). Claude
Code reads the request in the terminal session and answers there; the application shows no answer.

The window is enabled only by a development argument (e.g. `--dev-tools`), which is not documented for users.

Open questions:

- How does Claude Code learn about a new request: does the maintainer mention it in the terminal, or is there a
  command or skill that reads the latest request?
- Is a development argument enough, or should the distribution not contain the code at all?

### Idea 2: Log File in the Repository

Claude Code can read the application logs directly from a file in the repository that Git ignores.

Current state: `--log-file` already writes a log file, but always to the log directory in the user profile
(`AppStorage.getLogFile(..)`), and it is a flag without a path. The run configurations log only to the console. Each
start overwrites the file; a second running instance writes to a file with a numeric suffix.

Proposed direction:

- Add an argument for the log directory (e.g. `--log-dir=<path>`); `--log-file` stays a flag.
- Write the logs of development runs to `.exchange/logs/`, in addition to the console, and set the arguments in `.run`
  and `.vscode/tasks.json`.

Open questions:

- Is one file that each start overwrites enough, or does each run get its own file (e.g. with a timestamp)?
- Which log level do development runs use: `INFO` as today, or `DEBUG`?
- Against which directory is a relative path resolved, as `app:run` may not start in the repository root?

### Idea 3: Temporary Runs of Parts of the Application

Claude Code can start a single part of the application (e.g. one view, a dialog, or a part of the engine) in a
temporary run that ends by itself, to check its behavior or appearance during development and testing. Complete
simulation runs are covered by idea 4.

Current state: `--simulation=<name>` opens one simulation, but in a window that stays open. The tests run on the
headless platform of JavaFX and already create single views. The manual test utilities in the test sources (see
"Manual Test Utilities" in `.claude/rules/junit.md`) have a `main()` method, but `app/build.gradle.kts` defines no task
that starts them.

Proposed direction:

- Add a Gradle task that starts a manual test utility from the test sources on the headless platform; the
  `ScreenshotRunner` of #194 could use the same task.
- Do not restructure the application for this; change production code only where a concrete part cannot be started
  alone.
- Write the results (e.g. images, text) to a folder in `.exchange/`.

Open questions:

- Which parts does Claude Code need to start alone?
- Are temporary runs written for one check and then deleted, or is there a set of permanent runners?
- Does #194 already introduce a suitable way to start the runner?

### Idea 4: Simulation Run without a Window

A command runs one simulation with a fixed seed for a given number of steps, without a window. At the end, it writes an
image of the grid and the metrics to files and exits. Claude Code can check by itself whether something looks wrong,
without a screenshot from the maintainer.

Current state: the simulation managers run steps and collect statistics without the UI
(`AbstractSimulationManager.executeSteps(..)`), and the same seed produces identical runs. The grid is drawn by the
JavaFX views; `ImageExport` provides the snapshot and the PNG writing (#125).

Proposed direction:

- Run JavaFX on the headless platform, so that the image comes from the same views as in the application. The
  JavaFX-free command-line application in `app-javafx-independent-variants.md` is a separate, larger idea and no
  prerequisite.
- Build on the `ScreenshotRunner` of #194, which already plans runs with a fixed configuration, seed, and step count,
  and add the metrics.
- Read the configuration, including the seed, from a configuration file (#43, #44) instead of adding an argument per
  setting.
- Write the results to a folder in `.exchange/`.

Related issues:

- #43 and #44: configuration files and loading them from the command line.
- #58 (idea 1): export of the statistics history; both should use the same format.
- #125 (done): snapshot and PNG writing.
- #155: checks of performance and stability could use these runs.
- #194: `ScreenshotRunner`.
- #214: only needed for a run without JavaFX.

Open questions:

- Is the run a development tool in the test sources (as in #194) or a feature of the application with its own
  arguments?
- Which metrics are written (last step, history, extrema), and in which format (text, CSV, or JSON)?
- Is one image at the end enough, or are images of intermediate steps needed?

### Idea 5: Copy the Current State as Text

A button or a keyboard shortcut copies the current state of the simulation to the clipboard as text: simulation, seed,
step, configuration, and metrics. The text can be pasted into Claude Code as an alternative to a screenshot, and the
request window of idea 1 attaches the same text. The function is available to all users, not only during development,
because it also helps in bug reports.

Current state: `MainViewModel` already logs the configuration and the statistics, e.g. when a simulation is started or
paused, but not on request. Each `StatisticsMetric` has a technical key and an extractor, so shared code can create
the text for all simulations. The application does not use the clipboard yet.

Proposed direction:

- Use a locale-independent text with technical keys; write the configuration in the format of the configuration files
  (#43), so that it can be loaded again.
- State in the text whether the user has edited the grid, because the configuration, the seed, and the step then no
  longer reproduce the state.

Related issues:

- #43: format of the configuration files.
- #58 (idea 1): export of the statistics history.
- #218: keyboard shortcuts; a new shortcut must not conflict with them.

Open questions:

- Button, keyboard shortcut, or both?
- Does the text also contain the application version, the operating system, and the extrema of the metrics?
- Does it contain the selected cell and its entities?

## Shared Decisions

- Files for Claude Code (requests, logs, and results of runs) go to `.exchange/`, which Git already ignores.

## Open Questions

- In which order are the ideas implemented? This is decided when the plan is refined. Known relations: idea 1 uses the
  results of ideas 2 and 5, and ideas 3 and 4 can share the way to start the `ScreenshotRunner` of #194.
