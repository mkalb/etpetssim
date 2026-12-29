# Simulation Runner

`SimulationRunner` (test sources, package `de.mkalb.etpetssim.simulations.core.view`) runs one simulation without a
window for a given number of steps and writes an image of the grid and the metrics to files. It uses the real views on
the headless JavaFX platform and needs no display. It is a development tool, e.g., for agents that check how a
simulation behaves and looks before and after a code change.

## Running the Runner

Run it from the repository root (PowerShell on Windows; on Linux and macOS, use `./gradlew` instead of
`.\gradlew.bat`):

```powershell
.\gradlew.bat app:testUtility "-PutilityClass=de.mkalb.etpetssim.simulations.core.view.SimulationRunner" --args="--simulation=wator --seed=1 --steps=300"
```

The quotation marks around `-PutilityClass` are necessary in PowerShell, which otherwise splits the argument at the
first period.

## Parameters

Each parameter has the form `--key=value`:

| Key                  | Required | Value                                                                   |
|----------------------|----------|-------------------------------------------------------------------------|
| `simulation`         | yes      | Alias of the simulation, as for the application argument `--simulation` |
| `seed`               | yes      | Whole number (`long`)                                                   |
| `steps`              | yes      | Maximum number of steps; 0 for the initial state                        |
| `cell-shape`         | no       | Constant of `CellShape` (e.g., `HEXAGON`)                               |
| `grid-edge-behavior` | no       | Constant of `GridEdgeBehavior` (e.g., `WRAP_XY`)                        |
| `grid-width`         | no       | Number of cells                                                         |
| `grid-height`        | no       | Number of cells                                                         |
| `cell-edge-length`   | no       | Whole number of pixels                                                  |
| `cell-display-mode`  | no       | Constant of `CellDisplayMode` (e.g., `SHAPE_BORDERED`)                  |

- The names of constants are not case-sensitive. The defaults of the simulation apply to missing optional parameters.
- Settings that only one simulation has (e.g., the number of pets) always keep their defaults.
- The runner rejects unknown, duplicate, missing, and invalid parameters, and values that the simulation does not allow
  or that its controls would adjust. It also rejects a grid that exceeds the size limit of the canvas; then choose a
  smaller grid or cell edge length.

## Run and Results

The run stops early when the simulation ends by itself, as in the application with the termination check. This is not an
error. The Simulation lab ends after its first step, because its termination condition is always met.

Each successful run writes its files to a new folder `.exchange/runs/<yyyyMMdd-HHmmss>-<simulation>/` (ignored by Git)
and prints the summary and the path of the folder:

- `image.png`: the whole grid after the last executed step, without the grid border and the overlay layer.
- `metrics.csv`: one row per step, including step 0, with the technical keys of the metrics as header. The separator
  is a comma, the decimal separator is a period, and `NaN` stands for a missing value.
- `summary.txt`: the simulation, its complete configuration, the requested and the executed step count, whether the
  simulation ended by itself, and the last value of each metric with the tracked minimum and maximum and their steps.

If a run is rejected or fails, the error message names the reason, the Gradle task fails, and no folder is created,
unless writing the files itself fails.

Runs with the same parameters create identical files on the same machine, so the folders of two runs can be compared
directly. Other fonts or another JavaFX version can change the image. The runner never deletes old folders; delete them
by hand when they are no longer needed.

The start and each batch of 100 steps must finish within 120 seconds; otherwise, the run fails. Large grids can take
minutes.
