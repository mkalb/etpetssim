# Interaction of Claude Code with the Application

**Status:** idea (idea 2 is done in #228; further parts should be implemented before the 1.0 release, see "Proposed
Order")

**Related issues:** #228 (idea 2, done); related: #43 and #44 (configuration files), #58 (export of the statistics
history), #81 (Claude Code mods and plugins), #125 (PNG export, done), #155 (performance and stability), #194
(`ScreenshotRunner`), #214 (JavaFX-free packages, done), #217 (canvas size with display scaling, done), #218 (keyboard
shortcuts, done), #231 (golden values of all tested simulations)

## Goal

Claude Code can interact better with the application during development and testing: it can read logs, run parts of the
application or a complete simulation by itself, and receive the current state from the maintainer without much effort.

This plan is a collection of ideas. Each idea without an issue needs refinement before it becomes one.

## Proposed Order

The maintainer wants to implement further parts of this plan before the 1.0 release (2026-12-20). Which parts these are
is still open; the proposed order follows the dependencies:

| Step | Work                                    | Reason                                                            |
|------|-----------------------------------------|-------------------------------------------------------------------|
| 1    | #194: `ScreenshotRunner`                | Already required for 1.0; idea 4 builds on it.                    |
| 2    | #43: configuration files in the UI      | Defines the text format that ideas 4 and 5 use.                   |
| 3    | Idea 5: copy the current state as text  | Small, and also useful for bug reports of users.                  |
| 4    | #44: configuration file as an argument  | Follows #43; idea 4 can use the same way to pass a configuration. |
| 5    | Idea 4: simulation run without a window | Greatest benefit for Claude Code, but needs the steps before it.  |
| 6    | Idea 1: request window                  | Uses the results of ideas 2 and 5.                                |

- #194 needs refinement first. The runner can be implemented before #121 and #196; only the final screenshots have to
  wait for them.
- Idea 3 needs no issue of its own, because the existing ways are sufficient.
- #231 is independent of this order.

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

Done in #228: the argument `--log-dir=<path>` sets the directory of the log file, and development runs write their
log to `.exchange/logs/`, where Claude Code can read it.

### Idea 3: Temporary Runs of Parts of the Application

Claude Code can start a single part of the application (e.g. one view, a dialog, or a part of the engine) in a
temporary run that ends by itself, to check its behavior or appearance during development and testing. Complete
simulation runs are covered by idea 4.

Current state: `--simulation=<name>` opens one simulation, but in a window that stays open. The tests run on the
headless platform of JavaFX and already create single views. The manual test utilities in the test sources (see
"Manual Test Utilities" in `.claude/rules/junit.md`) have a `main()` method, but `app/build.gradle.kts` defines no task
that starts them.

Available without further work:

- **Headless checks:** a temporary JUnit test, started with `app:test --tests <pattern>` and deleted afterwards. It can
  create views, run simulation steps, and take canvas snapshots. Its console output is in
  `app/build/test-results/test/`; images go to a folder in `.exchange/`.
- **Checks in a real window:** a temporary program outside the repository, as in "Experience: Checks in a Real Window
  (#217)". The headless platform cannot show rendering problems of the graphics card.
- **Manual test utilities:** started directly with `java`; see "Analysis: Ways to Run Tests and Utilities".

Decision (2026-12-19): no separate issue for a Gradle task that starts the manual test utilities.

- The existing utilities are rarely needed, and temporary tests already cover headless checks.
- The task would have to repeat and maintain the module arguments of the test tasks.
- The only concrete need is the `ScreenshotRunner`, and #194 decides how it is started. If it needs a Gradle task, build
  the task there so that it can start any manual test utility. Its name should not start with `run`, because
  `.claude/settings.json` asks for confirmation of every `app:run*` command.

Do not restructure the application for temporary runs; change production code only where a concrete part cannot be
started alone.

Open question:

- Which parts does Claude Code need to start alone that the ways above do not cover?

#### Analysis: Ways to Run Tests and Utilities

Measured on 2026-12-20 on the Windows computer of the maintainer, with compiled classes:

| Type                | Size                     | Purpose                             | Start              | Time  |
|---------------------|--------------------------|-------------------------------------|--------------------|-------|
| Unit tests          | 262 classes, 2,452 tests | Application, partly headless JavaFX | `app:test`         | 11 s  |
| One unit test class | 1 class                  | Check during development            | `app:test --tests` | 2 s   |
| Skill tests         | 2 classes, 28 tests      | Scripts in `.claude/skills`         | `app:skillTest`    | 33 s  |
| Manual utilities    | 3 classes with `main()`  | Tables for analysis, no checks      | IDE or `java`      | 0.4 s |

The time of the manual utilities is that of `ExtremaGoldenValueAnalyzer`.

Gradle Wrapper compared with `java` from the PATH:

| Aspect             | Gradle Wrapper                                | `java` from the PATH                          |
|--------------------|-----------------------------------------------|-----------------------------------------------|
| Java version       | Toolchain of the build (Adoptium 27)          | Version on the PATH, possibly a wrong one     |
| Compilation        | Automatic, when needed                        | None; compiled classes can be outdated        |
| JUnit tests        | Configured (modules, headless platform, tags) | Everything has to be set up by hand           |
| `main()` utilities | No task                                       | Simple                                        |
| Single source file | Not intended                                  | Can be started directly (e.g., skill scripts) |
| Modules            | Tests run patched into the application module | No module checks on the class path            |
| Permission         | Allowed in `.claude/settings.json`            | Not in the allow list; it runs any code       |

Results:

- Use the Gradle Wrapper for all JUnit tests, and `java` only for the manual utilities and the skill scripts.
- The three manual utilities `ExtremaGoldenValueAnalyzer`, `EtpetsScoreTuningRunner`, and `CellDimensionAnalyzer` run
  without module arguments and without JavaFX on the class path. Run `app:compileTestJava` first, then, for example (on
  Windows; other systems separate the class path with `:`):

  ```text
  java -cp "app/build/classes/java/main;app/build/classes/java/test;app/build/resources/main" de.mkalb.etpetssim.ui.CellDimensionAnalyzer
  ```

- This supports the decision against a Gradle task for the existing utilities. The `ScreenshotRunner` also needs the
  jar files of JavaFX, so its start stays open in #194.
- `ExtremaGoldenValueAnalyzer` covers only three of the six simulations with golden values in `SimulationManagerTest`;
  #231 adds the others.

#### Experience: Checks in a Real Window (#217)

While fixing #217 (frozen window for very large canvases with display scaling), Claude Code checked the rendering with
a temporary program, `ScaleCheck.java`, in its scratchpad outside the repository. No production code was changed for it,
and the program was not kept.

Why it was valuable:

- All tests passed with the first fix, which followed the issue exactly, but the real window still failed. The tests use
  the headless platform with software rendering and have no texture memory of a graphics card.
- Reading the internal state of JavaFX showed the cause: the textures were enlarged by 2 at 125 percent, not by 1.25.
- It confirmed a review finding: a restart with another aspect ratio failed, but only at 100 percent in a maximized
  window.

How it worked:

- **Start:** after `app:compileJava`, the program ran as a single source file (`java -cp <classpath> ScaleCheck.java`)
  with the JDK of the project. The class path contained `app/build/classes/java/main`, `app/build/resources/main`, and
  the jar files of JavaFX and JSpecify from the Gradle cache, in the versions of the build. On the class path, the
  program can use all public types of the application and of JavaFX, including internal packages; JavaFX only logs the
  warning "Unsupported JavaFX configuration".
- **Setup:** initialize `AppLogger` and `AppLocalization`, call `Platform.startup(..)`, and create the ViewModels and
  the main view as in `ConwayFactory.createMainView()`. The program creates them itself, because the factory returns
  only the view, but the program needs the ViewModels to control the simulation.
- **Control:** set the grid size and the cell edge length in the config ViewModel, show the view in a `Stage`, and call
  `ControlViewModel.requestActionButton()`. For a restart, call `requestCancelButton()`, change the configuration, and
  call `requestActionButton()` again.
- **Result:** a `Timeline` printed the state, the step count, the notification, and the canvas sizes after a few seconds
  and ended the program with `System.exit(0)`. Each run took less than 10 seconds.
- **Variations:** a script started one process per case. `-Dglass.win.uiScale=125%` simulates the display scaling on
  Windows, and `Stage.setMaximized(true)` shows problems that depend on the window size. `-Dprism.verbose=true` and
  `-Dprism.poolstats=true` print the graphics card and the use of the texture memory, and `-Dprism.maxvram=2g` raises
  the memory limit, so that the sizes can be read without the failure.
- **Internal state:** `NodeHelper.getPeer(canvas)` and reflection read the texture size and the scale of `NGCanvas`;
  `javap -p -c` showed the matching JavaFX code without its sources.

Lessons for further checks:

- Count exceptions in the console output. Exceptions of the JavaFX render thread are only printed there; the simulation
  continues, and its state looks normal.
- Add a control run that must fail (here: canvases forced to 6400x4800 px at 125 percent). Otherwise, a run without an
  exception does not prove that the check can detect the problem.
- Check transitions (e.g., a restart with another configuration), not only the first start.
- Test the values just inside and outside a limit, and measure assumptions from an issue again: the statement that
  4000x3000 px works at 125 percent was wrong.

Limits:

- The windows open on the screen of the maintainer, and the results depend on the operating system and the graphics
  card. Simulated scaling does not replace a test with several real screens.
- The program printed values but took no screenshot, so it did not check the appearance. The maintainer tested the
  application before the merge.
- Internal JavaFX types can change with each version, so they are suitable for temporary checks only.

### Idea 4: Simulation Run without a Window

A command runs one simulation with a fixed seed for a given number of steps, without a window. At the end, it writes an
image of the grid and the metrics to files and exits. Claude Code can check by itself whether something looks wrong,
without a screenshot from the maintainer.

Current state: the simulation managers run steps and collect statistics without the UI
(`AbstractSimulationManager.executeSteps(..)`), and the same seed produces identical runs. The grid is drawn by the
JavaFX views; `ImageExport` provides the snapshot and the PNG writing (#125). Runs that only need metrics already work
without JavaFX: `ExtremaGoldenValueAnalyzer` runs Conway, Forest, and Wator without it on the class path (see idea 3).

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
- #214 (done): only needed for a run without JavaFX.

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
- #218 (done): keyboard shortcuts; a new shortcut must not conflict with them.

Open questions:

- Button, keyboard shortcut, or both?
- Does the text also contain the application version, the operating system, and the extrema of the metrics?
- Does it contain the selected cell and its entities?

## Shared Decisions

- Files for Claude Code (requests, logs, and results of runs) go to `.exchange/`, which Git already ignores.

## Open Questions

- Which steps of "Proposed Order" are implemented before the 1.0 release? Their issues then get the label
  `release-1.0`.
