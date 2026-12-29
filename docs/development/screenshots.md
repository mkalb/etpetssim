# Screenshots

`ScreenshotRunner` (test sources, package `de.mkalb.etpetssim.simulations.core.view`) creates reproducible screenshots
of the grids of all simulations with the real views on the headless JavaFX platform. It needs no display.

## Running the Runner

Run it from the repository root (PowerShell on Windows; on Linux and macOS, use `./gradlew` instead of
`.\gradlew.bat`):

```powershell
.\gradlew.bat app:testUtility "-PutilityClass=de.mkalb.etpetssim.simulations.core.view.ScreenshotRunner"
```

The quotation marks are necessary in PowerShell, which otherwise splits the argument at the first period.

- The images are written to `.exchange/screenshots/` (ignored by Git), with the file names used in
  `assets/screenshots`; existing images are overwritten. The runner never changes `assets/screenshots`; copy selected
  images there by hand.
- Each image shows the top left 800x400 px of the grid, without the grid border and the overlay layer (e.g., the marker
  of the selected cell).
- The runner prints the file, seed, and step count of each image. It stops at the first image that it cannot create, and
  the Gradle task fails; the error message names the image. Images of an earlier run may then remain in the folder.
- Repeated runs create identical files on the same machine. Other fonts or another JavaFX version can change them.

## Changing or Adding a Screenshot

The list `SCREENSHOTS` in `ScreenshotRunner` is the only record of the parameters. It has one entry per image:

1. Set the file name (`screenshot_<package>_<NN>.png`), the simulation type, the seed, and the step count. With 0 steps,
   the image shows the initial state.
2. Set all `GridSettings` (cell shape, grid size, cell edge length, and cell display mode), also when they equal the
   defaults, so that a changed default does not change the image unnoticed. The grid must be at least 800x400 px.
3. Set only those other settings that differ from their defaults, with `settings(..)` and the config ViewModel of the
   simulation; use `DEFAULT_SETTINGS` if there are none.
4. Run the runner and check the image.

A changed random sequence of a simulation also changes its images; then choose a new seed or step count if needed.

## Other Manual Test Utilities

`app:testUtility` starts every manual test utility in the test sources; pass its fully qualified class name as
`utilityClass` (e.g., `de.mkalb.etpetssim.simulations.core.model.GoldenValueAnalyzer`). The utility runs in the
repository root. The option `--args` passes parameters to a utility that has some, e.g., to the
[`SimulationRunner`](simulation-runner.md), which runs one simulation with chosen parameters and writes an image of the
whole grid and the metrics.
