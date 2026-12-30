# Versioning and Releases

The Git tag is the single source of truth for the project version. Never edit the version in the build files.
Creating a release is part of the maintainer workflow (see "Maintainer Workflow" in `AGENTS.md`).

## Tags

- Format: `vMAJOR.MINOR.PATCH` with an optional pre-release suffix, following [SemVer](https://semver.org/)
  (e.g., `v0.1.0`, `v1.0.0-rc.1`).
- Tags are annotated and created on the latest commit in `main`.
- `v1.0.0` is reserved for the first official 1.0 release.

## Versions

The build derives the version with `git describe` from the latest reachable tag matching `v[0-9]*`:

| State                       | Version                    | Example                |
|-----------------------------|----------------------------|------------------------|
| Tagged commit               | Tag without `v`            | `0.1.0`, `1.0.0-rc.1`  |
| Commits after a tag         | Next patch + `-SNAPSHOT`   | `0.1.1-SNAPSHOT`       |
| Commits after a pre-release | Core version + `-SNAPSHOT` | `1.0.0-SNAPSHOT`       |
| Uncommitted tracked changes | Above + `-dirty`           | `0.1.1-SNAPSHOT-dirty` |

Only a version without `-SNAPSHOT` and `-dirty` is a release version.

The build fails with an error if Git is unavailable, no matching tag is reachable (shallow clones may lack tags: fetch
with `git fetch --tags`), or the latest matching tag is not valid SemVer. Only tasks that need the version
(e.g., `jar`, `distZip`, `appImageZip`) require Git.

## Pull Requests

Changes reach `main` by a direct push or through a pull request ("Commits and Branches" in `AGENTS.md` and the
`git-workflow` skill). Only merged pull requests appear in the generated release notes (see "Creating a Release"), so
user-visible changes of an issue go through a pull request.

The repository settings (Settings, General, "Pull Requests") keep the history of `main` linear:

- Merge commits are disabled.
- Rebase merging is allowed and is the usual way: it keeps the individual commits and their messages.
- Squash merging is allowed as an exception, for a pull request whose commits should not be kept individually.
- Head branches are deleted automatically after the merge.

## Creating a Release

Pushing a tag starts the GitHub Actions workflow `.github/workflows/release.yml`, which builds the release on Windows
x64 and Linux x64 and creates a draft GitHub release with the app image ZIPs of both platforms; the maintainer checks
the draft and publishes it. An app image contains the application, a Java runtime, and a native launcher. `jpackage` can
only create it for the platform it runs on, so each platform is built in its own job. The commands use PowerShell on
Windows.

1. Merge all changes into `main` and check out an up-to-date `main` with a clean working tree; with several
   worktrees, create the release in the main worktree (see "Worktrees" in `AGENTS.md`). Before the first tag of a
   version (e.g., `v1.0.0-rc.1`), check the code with IntelliJ IDEA in this order; repeat this before a later tag of
   the same version only if Java code has changed since the last check. The agent asks the maintainer for the
   IntelliJ runs and waits for the results:
    1. The maintainer runs Reformat Code on `app/src/main/java` and `app/src/test/java` with "Optimize imports",
       "Rearrange code", and "Code cleanup".
    2. The maintainer runs Inspect Code on the whole project with the profile "Project Default" and exports the results
       (see [Inspection Results](development-setup.md#inspection-results)).
    3. The agent goes through all findings with the maintainer and fixes them directly, without creating issues; the
       maintainer decides whether a finding is kept or suppressed instead.
    4. The agent reviews the complete `git diff`, including the changes by Reformat Code, because "Code cleanup" also
       applies quick fixes, and runs the relevant checks.
    5. After the maintainer has agreed, the agent commits everything in one commit on `main`.
2. Push `main` as described in the `git-workflow` skill: the CI run and the release workflow use `main` on GitHub.
3. Start a CI run on `main` (`gh workflow run ci.yml --ref main`) and wait until both jobs pass (see
   [Continuous Integration](continuous-integration.md)). A manually started run also builds the app images, so it finds
   packaging errors before the tag is pushed, and uploads them as artifacts for testing. The release workflow does not
   run `app:javadoc`.
4. Run `git fetch` and check that `git rev-parse HEAD origin/main` prints the same commit twice and that the CI run
   tested it (`gh run view <run-id> --json headSha,conclusion`), because `main` may have advanced during the CI run
   (e.g., from another worktree). If not, stop; the maintainer decides how to proceed, usually by updating `main` and
   repeating from step 3, or from step 1 if Java code has changed. Otherwise, create the annotated tag on this
   commit: `git tag -a v0.1.0 -m "Release 0.1.0"`.
5. Optional: run `.\gradlew.bat app:test` and check that `.\gradlew.bat app:appImageZip` produces
   `ExtraterrestrialPetsSimulation-0.1.0-windows-x64.zip`.
6. Publish the tag: `git push origin v0.1.0`.
7. Wait for the workflow run (`gh run list --workflow release.yml`). It fails without creating a release if the tagged
   commit is not on `main`, a test fails, a ZIP name does not match the tag and the platform, or an app image does not
   start. If it fails for a transient reason (e.g., a network error or a flaky test), rerun it with
   `gh run rerun <run-id>`, after deleting a draft release it may have created; if the tagged code is faulty, fix it
   and create a new tag with a higher version.
8. Open the draft release from the link in the summary of the workflow run, or from the tab "Releases" in the GitHub
   web UI, and check the notes, the ZIP names, and the version in the About dialog of the application from each ZIP.
   Add the highlights as a list under the heading `## Highlights` at the top of the notes, before the fixed note, and
   publish the release.

The release workflow has two jobs. The job `build` runs as a matrix on `windows-latest` and `ubuntu-latest`, stops
after 30 minutes, and cancels the other platform if one fails:

1. Check out the full history with tags, as in the CI workflow, and fail if the tagged commit is not an ancestor of
   `origin/main`.
2. Set up the JDK and Gradle as in the CI workflow, but without the Gradle cache (`cache-disabled: true`), so that the
   release is built and tested from the tagged commit only; no task result is taken from a build cache of earlier
   runs. The workflow downloads all dependencies on every run.
3. Run `app:test`, `app:skillTest`, and `app:appImageZip`. The app image contains the runtime of the JDK from step 2
   (Amazon Corretto). The distribution ZIP of `app:distZip`, which contains no Java runtime, is not a release asset.
4. Fail unless `app/build/distributions` contains exactly one ZIP named
   `ExtraterrestrialPetsSimulation-<version>-<platform>.zip`, where `<version>` is the tag without `v` and
   `<platform>` is `windows-x64` or `linux-x64`. This also rejects `-SNAPSHOT` and `-dirty` versions.
5. Extract the ZIP, start its launcher with `--version`, and fail unless it prints the version of the ZIP name, as in
   the CI workflow.
6. Upload the ZIP as the workflow artifact `distribution-<platform>`, kept for 7 days.
7. Only if the job fails: upload the test reports as the artifact `test-reports-<os>`, kept for 7 days (see "Test
   Reports" in [Continuous Integration](continuous-integration.md#test-reports)).

When both build jobs have passed, the job `release` runs on `ubuntu-latest` and stops after 10 minutes. It checks out
the full history with tags, downloads both ZIPs, fails if one is missing, and creates a draft release with the GitHub
CLI (`gh release create --draft --verify-tag`) that attaches both ZIPs. A tag with a pre-release suffix (containing
`-`, e.g., `v1.0.0-rc.1`) marks the draft as a pre-release. The link to the draft is written to the log and to the
summary of the run.

The workflow token has only the permission `contents: read`; the job `release` additionally gets `contents: write`,
which is required to create the release. A tag push runs the workflow file of the tagged commit, so tags created
before the workflow existed (`v0.1.0`, `v0.2.0`) have no release.

The release notes consist of two parts:

- The fixed note `.github/release-notes-header.md`: supported platforms and their ZIPs, the included Java runtime and
  the GTK 3 libraries on Linux, the SmartScreen warning, the SHA-256 digest of the ZIPs, and a link to the README at
  the tag. The workflow replaces the placeholder `{tag}` with the tag.
- The notes generated by GitHub, configured in `.github/release.yml`: they list the merged pull requests since the
  previous tag, grouped by their kind label (`enhancement`, `bug`, `refactoring`, `documentation`, and other changes),
  and the "Full Changelog" compare link. They exclude pull requests with the label `dependencies` and by Dependabot.
  Changes committed directly to `main` appear only in the compare link; pull request titles can serve as a basis for
  the highlights.

By default, GitHub generates the notes since the previous release, and the tags `v0.1.0` and `v0.2.0` have none. The
workflow therefore passes the previous tag with `--notes-start-tag`: for a release, the previous tag without a
pre-release suffix (e.g., `v0.3.0` starts at `v0.2.0`, not at `v0.3.0-rc.1`); for a pre-release, the previous tag of
any kind (e.g., `v0.3.0-rc.2` starts at `v0.3.0-rc.1`).

Never move or delete a pushed tag. If a release is faulty, fix it and create a new tag with a higher version. A faulty
draft can still be fixed or deleted before it is published.
