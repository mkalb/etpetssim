# Continuous Integration

The GitHub Actions workflow `.github/workflows/ci.yml` builds and tests the committed state of a branch on Windows x64
and Linux x64. It detects build and test failures independently of a local working tree, which may differ from the
committed state.

The release workflow `.github/workflows/release.yml` runs when a version tag is pushed and creates a draft release;
it is described in "Creating a Release" in [Versioning and Releases](versioning-and-releases.md#creating-a-release).
It uses the same setup steps as the CI workflow, except for the Gradle cache, which it disables (see step 2 of the
release workflow steps in that section).

## Trigger

The CI workflow runs on every pull request to `main` (`pull_request`), including each new push to its branch and the
pull requests of Dependabot; the result is shown as a check of the pull request. For a pull request, the checkout is the
test merge of the branch into `main` (`refs/pull/<number>/merge`), not the branch itself.

Pushes to `main` trigger the workflow only when they change a file from which the Gradle cache key is computed (see
"Caches") or the workflow itself, so that a change to the workflow (e.g., an action update) is also built on `main`
(`push` with `paths`). Only runs on `main` save the cache, so such a run provides a matching cache entry for the next
pull requests. Other pushes to `main` do not trigger the workflow, because small changes are often committed there
directly.

It can also be started manually for any branch (`workflow_dispatch`), usually `main`. GitHub lists the workflow only
while the file is on the default branch.

Workflows of pull requests from forks run with a read-only token and without secrets. Because they still execute
external code, the repository setting "Approval for running fork pull request workflows from contributors" (Settings,
Actions, General) is set to "Require approval for all external contributors".

## Jobs

The job `build` runs as a matrix on `windows-latest` and `ubuntu-latest`. A failure on one platform does not cancel the
other (`fail-fast: false`), and each job is stopped after 30 minutes.

Each job runs these steps:

1. Check out the full history with tags (`fetch-depth: 0`); the version is derived with `git describe` (see
   [Versioning and Releases](versioning-and-releases.md)). The token is not stored in the Git config
   (`persist-credentials: false`), because the build runs no authenticated Git commands.
2. Set up Amazon Corretto JDK 27 with `actions/setup-java`. It matches the Gradle toolchain (Java 27 from any vendor)
   and also runs the Gradle Wrapper. To use another distribution, change `distribution` in `ci.yml` and `release.yml`.
   The app images of a release contain the runtime of this JDK, so also update the notes on the Java runtime in
   `THIRD-PARTY-LICENSES` and the vendor in [Versioning and Releases](versioning-and-releases.md).
3. Set up Gradle with `gradle/actions/setup-gradle`: it validates the checksum of the Gradle Wrapper JAR and caches the
   Gradle User Home.
4. Run the Gradle Wrapper once with `-Porg.gradle.java.installations.auto-download=false`, so that Gradle uses the JDK
   from step 2 and fails instead of downloading a JDK:

   | Job              | Gradle tasks                                              |
   |------------------|-----------------------------------------------------------|
   | `windows-latest` | `app:test`, `app:skillTest`, `app:distZip`                |
   | `ubuntu-latest`  | `app:test`, `app:skillTest`, `app:javadoc`, `app:distZip` |

   A manually started run also builds the app image with `app:appImageZip`, so that a run before a release finds
   packaging errors before the tag is pushed. Runs for pull requests and pushes do not build it; `app:distZip` is their
   packaging check.

   Both ZIPs contain artifacts of the build platform, so each job builds the ZIPs of its platform. Javadoc is
   platform-independent and runs once, on Linux. The JavaFX tests run on the headless Glass platform
   (`-Dglass.platform=headless`, `-Dprism.order=sw`), without a virtual display.

   The Windows job runs Gradle with `--no-daemon`. A daemon that keeps running after the build holds lock files in
   the Gradle User Home, which `setup-gradle` cannot read on Windows when it saves the cache. On Linux, the daemon
   does not block saving the cache.
5. Print the names of the ZIPs in `app/build/distributions` and fail unless there is exactly the distribution ZIP
   ending in `-<platform>-no-runtime.zip` and, in a manually started run, the app image ZIP ending in
   `-<platform>.zip`; `<platform>` is `windows-x64` or `linux-x64` (set in the matrix). Also fail if a version contains
   `-dirty`, which means that the build modified tracked files.
6. Only in a manually started run: extract the app image ZIP, start its launcher with `--version` (on Windows, the
   console launcher), and fail unless it prints the version of the ZIP name. This checks the launcher, the Java
   runtime, and the executable permissions on Linux, but not whether JavaFX opens a window.
7. Only in a manually started run: upload the app image ZIP as an artifact (see "App Images").
8. Only if the job fails: upload the test reports as an artifact (see "Test Reports").

The workflow token has only the permission `contents: read`. The uploaded app images are only for testing; release
ZIPs are built from the tagged commit.

## Starting a Run and Reading the Result

Start a run in the GitHub web UI (tab "Actions", workflow "CI", "Run workflow", select the branch) or with the GitHub
CLI:

```shell
gh workflow run ci.yml --ref main
```

Wait for the run and read the result in the web UI or with the GitHub CLI:

```shell
gh run list --workflow ci.yml
gh run watch <run-id> --exit-status
gh run view <run-id>
gh run view <run-id> --log-failed
```

The summary of each job also lists the Gradle builds and their outcome.

## App Images

A manually started run uploads the app image ZIP of each platform as the artifact `app-image-<platform>` (e.g.,
`app-image-linux-x64`), kept for 7 days, so that the app images can be tested before a tag is pushed. Unlike locally
built app images, they contain the same Java runtime as a release (Amazon Corretto). Download an artifact from the run
page in the web UI or with `gh run download <run-id> --name app-image-<platform>`. The web UI wraps the app image ZIP in
another ZIP. The repository is public, so any signed-in GitHub user can download the artifacts.

## Test Reports

If a job fails, it uploads `app/build/reports/tests` (the HTML reports of `test` and `skillTest`) as the artifact
`test-reports-<os>` (e.g., `test-reports-ubuntu-latest`), kept for 7 days. Download it from the run page in the web UI
or with `gh run download <run-id> --name test-reports-<os>`.

## Caches

`setup-gradle` uses the open-source cache provider `basic` (`cache-provider: basic`), which stores the directories
`caches` and `wrapper` of the Gradle User Home with `actions/cache`. The default provider `enhanced` is not used,
because it is a proprietary component with separate terms of use.

- The cache key is a hash of the Gradle build files per operating system, with the file patterns of
  `actions/setup-java` for `cache: gradle` (e.g., `*.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`,
  and `gradle-wrapper.properties`); the `paths` of the `push` trigger repeat them. There are no restore keys: after a
  change to these files, the next run starts with an empty cache and downloads the Gradle distribution and all
  dependencies again. An existing cache entry is not overwritten, so it keeps the state of the first run that saved it.
- Runs on the default branch save the cache; runs on other branches only read it. A pull request that changes the
  build files itself therefore always starts with an empty cache.
- GitHub may remove cache entries that were not accessed for 7 days. A manual run on `main`
  (`gh workflow run ci.yml --ref main`) saves the entry again.
- The Gradle User Home contains the local build cache (`org.gradle.caching=true` in `gradle.properties`). A task whose
  inputs match a result in the restored cache is not run, but takes the result from the cache (`FROM-CACHE`); this
  applies to `test`, `skillTest`, and `javadoc` as well and is accepted, because the result is the same.
- The configuration cache is stored in the project directory and is not restored between runs.

The settings of `gradle.properties` are not changed for the workflow.

## Updating the Actions

Every action is pinned to the full-length commit SHA of a release, with the version as a comment, e.g.,
`uses: actions/checkout@<sha> # v7.0.1`. A tag can be moved to other code; a commit SHA cannot. Dependabot opens
monthly pull requests that update the SHAs (see "Dependabot" in [Dependency Updates](dependency-updates.md#dependabot)).
To update a SHA manually:

1. Determine the latest release of the action, e.g., `gh release view --repo actions/checkout --json tagName`, and read
   its release notes, especially for a new major version. `gradle/actions/setup-gradle` is released in the repository
   `gradle/actions`.
2. Read the commit SHA of the release tag, e.g., `gh api repos/actions/checkout/commits/v7.0.1 --jq .sha`.
3. Replace the SHA and the version comment in `.github/workflows/ci.yml` and `.github/workflows/release.yml`.
4. Start a CI run and check that both jobs pass. It also covers the SHAs in `release.yml`, except for
   `actions/download-artifact`, which only the release workflow uses. Errors in that action and in the release workflow
   itself only show up at the next tag, preferably a pre-release tag.

The repository settings (Settings, Actions, General, "Actions permissions") restrict the actions that workflows may
use: only actions owned by `mkalb` or created by GitHub, plus the explicitly allowed `gradle/actions/setup-gradle@*`,
and every action must be pinned to a full-length commit SHA. A run that uses any other action fails with a startup
failure before a job starts; allow a new action in these settings before using it. A new release of
`gradle/actions/setup-gradle` needs no change there, because the entry allows every version.
