<p align="center">
  <img src="assets/icon/etpetssim.svg" width="128" height="128" alt="Extraterrestrial Pets Simulation icon">
</p>

<h1 align="center">Extraterrestrial Pets Simulation</h1>

<p align="center">
  Simple 2D grid simulations (agent- and movement-based models and cellular automata) built with Java and JavaFX.
  <br>
  <a href="#simulations">Simulations</a>
  ·
  <a href="https://github.com/mkalb/etpetssim/releases/latest">Download</a>
  ·
  <a href="#run-the-app">Run the App</a>
  ·
  <a href="docs/simulations">Docs</a>
  ·
  <a href="https://github.com/mkalb/etpetssim/issues">Report an issue</a>
</p>

<p align="center">
  <a href="https://github.com/mkalb/etpetssim/actions/workflows/ci.yml"><img src="https://github.com/mkalb/etpetssim/actions/workflows/ci.yml/badge.svg" alt="CI status"></a>
  <a href="https://github.com/mkalb/etpetssim/releases/latest"><img src="https://img.shields.io/github/v/release/mkalb/etpetssim" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/mkalb/etpetssim" alt="License: MIT"></a>
  <a href="https://openjdk.org/"><img src="https://img.shields.io/badge/Java-27-ED8B00?logo=openjdk&logoColor=white" alt="Java 27"></a>
  <a href="https://openjfx.io/"><img src="https://img.shields.io/badge/JavaFX-27-5382A1" alt="JavaFX 27"></a>
</p>

## Overview

Welcome to the **Extraterrestrial Pets Simulation** project (_etpetssim_)!
This open-source desktop application combines well-known models and new ideas in one place: agent- and movement-based
models and cellular automata, all shown from a top-down view.
The simulation engine organizes the grid into structured cells, each with coordinates and entities, enabling flexible
modeling and efficient computation.
Each cell is a regular polygon (triangle, square, or hexagon) with equal sides and angles, ensuring consistent geometry
and neighbor relationships throughout the grid.
The grid supports various edge behaviors (blocking, wrapping, or absorbing) and offers flexible modes for calculating
neighbors, either by shared edges or by both edges and vertices.

**Status:** This project is currently under development.

**Maintainer note:** This is a single-developer project maintained by me (Mathias Kalb).

## Simulations

Simulations are grouped by their predominant mechanics: agent- and movement-based models focus on moving agents or
entities; cellular automata update cell states by local rules. The categories are for navigation, not a strict
scientific classification.

| Simulation                                                                     | Category                         | Description                                                                                          | Docs                                            |
|--------------------------------------------------------------------------------|----------------------------------|------------------------------------------------------------------------------------------------------|-------------------------------------------------|
| Extraterrestrial pets                                                          | Agent- and movement-based models | Agents search for plants and insects, avoid obstacles, create trails, and reproduce with inheritance | [etpets.md](docs/simulations/etpets.md)         |
| [Wa-Tor](https://en.wikipedia.org/wiki/Wa-Tor)                                 | Agent- and movement-based models | Agents (fish and sharks) interact in a predator–prey system                                          | [wator.md](docs/simulations/wator.md)           |
| [Sugarscape](https://en.wikipedia.org/wiki/Sugarscape)                         | Agent- and movement-based models | Agents collect and consume sugar resources                                                           | [sugar.md](docs/simulations/sugar.md)           |
| [Langton's ant](https://en.wikipedia.org/wiki/Langton%27s_ant)                 | Agent- and movement-based models | A moving ant updates cell states using simple rules                                                  | [langton.md](docs/simulations/langton.md)       |
| [Snake](https://en.wikipedia.org/wiki/Snake_(video_game_genre))                | Agent- and movement-based models | Snakes move, grow, and avoid collisions while consuming food                                         | [snake.md](docs/simulations/snake.md)           |
| Rebound arena                                                                  | Agent- and movement-based models | Entities move directionally, bounce off boundaries, and destroy obstacles and other entities         | [rebounding.md](docs/simulations/rebounding.md) |
| [Conway's Game of Life](https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life) | Cellular automata                | Cells evolve based on simple local birth and survival rules                                          | [conway.md](docs/simulations/conway.md)         |
| [Forest-fire model](https://en.wikipedia.org/wiki/Forest-fire_model)           | Cellular automata                | Cells model tree growth and fire spread through local rules                                          | [forest.md](docs/simulations/forest.md)         |

### Simulation Gallery

#### Extraterrestrial pets

![Extraterrestrial pets](assets/screenshots/screenshot_etpets_01.png)

#### Wa-Tor

![Wa-Tor](assets/screenshots/screenshot_wator_01.png)

#### Sugarscape

![Sugarscape](assets/screenshots/screenshot_sugar_01.png)

#### Langton's ant

![Langton's ant](assets/screenshots/screenshot_langton_01.png)

#### Snake

![Snake](assets/screenshots/screenshot_snake_01.png)

#### Rebound arena

![Rebound arena](assets/screenshots/screenshot_rebounding_01.png)

#### Conway's Game of Life

![Conway's Game of Life](assets/screenshots/screenshot_conway_01.png)

#### Forest-fire model

![Forest-fire model](assets/screenshots/screenshot_forest_01.png)

## Run the App

### Platform Support

| Platform              | Status                                                        |
|-----------------------|---------------------------------------------------------------|
| Windows (x64)         | Supported (development and distribution)                      |
| Linux (x64)           | Supported (development and distribution)                      |
| macOS (Apple Silicon) | Experimental (development only, not verified, no release ZIP) |
| macOS (Intel)         | Not supported                                                 |

Linux support was verified on Ubuntu 26.04 LTS in WSL 2 on Windows 11.

Support for macOS on Apple Silicon is experimental: the build selects the matching JavaFX artifacts, but building,
testing, and running the application have not been verified on macOS, because the maintainer has no Mac.

JavaFX artifacts are platform-specific. `app/build.gradle.kts` resolves the Windows x64, Linux x64, or macOS aarch64
(Apple Silicon) variant and fails with a clear error message on any other operating system or architecture.

### Prerequisites

- Windows x64, Linux x64, or macOS on Apple Silicon (experimental)
- Java 17 to 27 to start the Gradle Wrapper, found via `JAVA_HOME` or on the `PATH`. The build compiles, tests, and
  runs the application with a Java 27 toolchain from any vendor, which Gradle detects among the installed JDKs or
  downloads automatically (internet access required on first use). On macOS, use only JDKs for aarch64 (Apple Silicon);
  the build fails if an x64 JDK starts Gradle under Rosetta.
- Git (building the JAR reads the revision and commit date from the Git working tree)

### Commands

Use the Gradle Wrapper from the repository root. No global Gradle installation is required. The examples use
PowerShell on Windows; on Linux and macOS, use `./gradlew` instead of `.\gradlew.bat` (e.g., `./gradlew :app:run`).

```powershell
# Run the application
.\gradlew.bat :app:run

# Run the application with command-line arguments (English UI, log output on the console)
.\gradlew.bat :app:run --args="--locale=en --log-console"

# Run the unit tests (excludes skill tests)
.\gradlew.bat :app:test

# Run the tests for the repository skills in .claude/skills
.\gradlew.bat :app:skillTest

# Build the ZIP with the self-contained app image (includes a Java runtime), as shipped in a release
.\gradlew.bat :app:appImageZip

# Build the distribution ZIP without a Java runtime
.\gradlew.bat :app:distZip
```

Both ZIPs are created in `app/build/distributions` for the platform the build runs on, so they are built on Windows x64
for Windows and on Linux x64 for Linux. Their names contain the platform:

- App image: `ExtraterrestrialPetsSimulation-<version>-windows-x64.zip` or `...-linux-x64.zip`. It contains the runtime
  of the JDK that the build uses. It is not available on macOS.
- Distribution without a Java runtime: `ExtraterrestrialPetsSimulation-<version>-windows-x64-no-runtime.zip` or
  `...-linux-x64-no-runtime.zip`. On macOS, the build creates a ZIP ending in `-macos-aarch64-no-runtime.zip`, which is
  not a supported distribution.

Supported application arguments:

| Argument              | Description                                                                                                                |
|-----------------------|----------------------------------------------------------------------------------------------------------------------------|
| `--help`              | Prints the list of arguments in English and exits                                                                          |
| `--version`           | Prints the application version and exits                                                                                   |
| `--locale=<locale>`   | Sets the UI language: `en`, `de`, `en_US`, or `de_DE` (case-sensitive); default: saved language, system locale, or `en_US` |
| `--log-console`       | Enables logging to the console                                                                                             |
| `--log-file`          | Enables logging to the file `ExtraterrestrialPetsSimulation.log` in the directory set by `--log-dir`                       |
| `--log-dir=<path>`    | Sets the directory of the log file for `--log-file`; default: the application's log directory                              |
| `--log-level=<level>` | Sets the log level: `debug`, `info`, `warn`, or `error` (case-insensitive); default: `info`                                |
| `--simulation=<name>` | Starts a simulation directly, e.g., `etpets`, `wator`, `sugar`, `langton`, `snake`, `rebounding`, `conway`, `forest`       |

Argument names are case-insensitive. Flags can also take a boolean value (`true`/`false`, `1`/`0`, `yes`/`no`, or
`on`/`off`), e.g., `--log-console=false`; any other value enables the flag. Several arguments are passed to Gradle as
one quoted string, separated by spaces.

`--log-dir` creates a missing directory and has no effect without `--log-file`. A relative path is resolved against the
working directory of the application; when started with `:app:run`, this is the directory `app/`, so that
`--log-dir=../logs` writes to `logs/` in the repository root. Each start overwrites the log file.

Argument values may contain spaces (e.g., file paths). Quote such an argument so that it reaches the application as one
argument; inside the Gradle `--args` string, use single quotes:

```powershell
.\ExtraterrestrialPetsSimulation-console.exe "--key=value with spaces"
.\gradlew.bat :app:run --args="--locale=en '--key=value with spaces'"
```

The UI language can also be changed on the start screen. The selected language is saved as `locale` in the file
`settings.properties` and used on the next start without `--locale`. `--locale` takes precedence for the current run
and does not change the saved setting. To reset the settings, delete the file. It is stored in the application data
directory:

- Windows: `%LOCALAPPDATA%\ExtraterrestrialPetsSimulation`
- macOS (experimental): `~/Library/Application Support/ExtraterrestrialPetsSimulation`
- Linux: `~/.config/ExtraterrestrialPetsSimulation`

### Run the Distribution

The ZIP of a release, or one built with `:app:appImageZip`, contains a self-contained app image: the application with
JavaFX, a Java runtime, and a native launcher. It requires neither Gradle nor an installed Java runtime.

1. Download the ZIP of your platform from the [latest release](https://github.com/mkalb/etpetssim/releases/latest), or
   use the one built with `:app:appImageZip`, and extract it completely.
2. Start the application from the extracted directory, optionally with the arguments listed above.

Windows x64 (`ExtraterrestrialPetsSimulation-<version>-windows-x64.zip`): double-click
`ExtraterrestrialPetsSimulation.exe`. It accepts all arguments, but shows no output in a terminal. Use
`ExtraterrestrialPetsSimulation-console.exe` to see the output (e.g., of `--help`, `--version`, or `--log-console`) in
PowerShell:

```powershell
.\ExtraterrestrialPetsSimulation-console.exe --locale=en --log-console
```

Linux x64 (`ExtraterrestrialPetsSimulation-<version>-linux-x64.zip`):

```shell
./bin/ExtraterrestrialPetsSimulation --locale=en --log-console
```

A ZIP ending in `-no-runtime.zip`, built with `:app:distZip`, requires a Java 27 runtime (JRE or JDK) from any vendor,
e.g., [Eclipse Temurin](https://adoptium.net/) or [Amazon Corretto](https://aws.amazon.com/corretto/), found via
`JAVA_HOME` or on the `PATH`. Start it with `bin\ExtraterrestrialPetsSimulation.bat` on Windows or
`bin/ExtraterrestrialPetsSimulation` on Linux.

On Linux, both ZIPs need a graphical desktop session and the GTK 3 system libraries, which JavaFX uses. A desktop
installation usually provides them; on a minimal Ubuntu 26.04 (e.g., in WSL 2), install the libraries with:

```shell
sudo apt install libgtk-3-0t64 libxtst6 libxxf86vm1 libgl1
```

The user interface uses the font Verdana, which Linux usually lacks; JavaFX then substitutes another font (e.g.,
DejaVu Sans). The **Emoji** cell display mode needs a monochrome emoji font such as Symbola (package `fonts-symbola`).
JavaFX does not draw color emoji fonts such as Noto Color Emoji, so the emojis stay invisible while such a font is
installed.

## Goals

- Explore and apply modern Java features in practice.
- Get to know the JavaFX library and gain some initial experience with it.
- Explore the capabilities of AI tools in software development and gain hands-on experience with them.
- Enjoy creativity in developing new simulations and adapting well-known models.

## Development Approach

Artificial intelligence (AI) tools are used during development to improve productivity and support code quality. In
particular, Microsoft Copilot, GitHub Copilot, and Claude Code are used for code generation, documentation support,
refactoring and optimization tasks, graphics such as the application icon, and as a practical aid while learning and
applying JavaFX and MVVM concepts. These tools also help accelerate exploration of implementation variants and
architecture options during day-to-day development.

All generated content is reviewed and adapted in the context of the project goals, codebase consistency, and long-term
maintainability. AI tools are treated as development assistance, not as licensors: the maintainer is responsible for all
adopted content, and recognizable reproductions of third-party work are not adopted without checking their license.
Final technical decisions remain project-driven and under maintainer control.

Graphics such as the application icon were created by the maintainer together with Claude Code. The SVG sources in
`assets` name Claude Code as AI-assisted contributor in their metadata; their PNG exports (e.g., in
`app/src/main/resources/images`) carry no metadata and are covered by this statement.

The simulations are based on well-known models and games, mostly as described on Wikipedia, or on original ideas. The
documentation of each simulation links its reference model and further sources, if any. AI tools also contributed
general knowledge that cannot be traced to individual sources. No third-party code or graphics were knowingly adopted
for the simulations.

## Feedback and Issues

Bug reports, ideas, and questions are welcome as [GitHub Issues](https://github.com/mkalb/etpetssim/issues). Before
opening an issue or a pull request, please read the
[contributing guidelines](https://github.com/mkalb/etpetssim/blob/main/CONTRIBUTING.md).

## Technologies Used

- **Java**: The primary programming language used throughout the project.
- **JavaFX**: Used to create the graphical user interface.
- **Gradle**: Build system used for the project, including a Gradle wrapper.
- **IntelliJ IDEA**: The development environment ("IDE") of choice, provided by JetBrains.

This project uses the latest stable versions of all technologies whenever possible.

| Technology     | Version            | URL                                                       |
|----------------|--------------------|-----------------------------------------------------------|
| Java (OpenJDK) | 27                 | [openjdk.org](https://openjdk.org/)                       |
| JavaFX         | 27.0.1.1           | [openjfx.io](https://openjfx.io/)                         |
| Gradle         | 9.9.4              | [gradle.org](https://gradle.org/)                         |
| IntelliJ IDEA  | 2026.x             | [www.jetbrains.com/idea](https://www.jetbrains.com/idea/) |

## License

This project is licensed under the [MIT License](LICENSE).

This project uses several third-party libraries and tools, each with its own license.
For the project's third-party list, see the [THIRD-PARTY-LICENSES](THIRD-PARTY-LICENSES) file.
The license texts of the third-party components shipped in the ZIPs are in the [licenses](licenses) folder. In
the app image, the `legal` folder of the Java runtime also contains the notices of the components of the runtime.

Both license files are also available in the application's About dialog.

## Author

- Name: Mathias Kalb
- GitHub: [mkalb](https://github.com/mkalb)
- Project: [Extraterrestrial Pets Simulation](https://github.com/mkalb/etpetssim)

Copyright (c) 2025-2026 Mathias Kalb
