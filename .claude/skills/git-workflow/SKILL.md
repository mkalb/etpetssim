---
name: git-workflow
description: 'Git and pull request procedures of the maintainer workflow: commit, push to main, short-lived branches (direct/<slug>), feature branches from start to finish, rounds of fixes with a staged baseline, pull requests including a main that advances meanwhile, and branch cleanup, all with several worktrees in parallel. Use before creating or deleting a branch, committing, rebasing, pushing, or opening, updating, or merging a pull request, and before changing files on a feature branch.'
---

# Git workflow

Procedures for commits, branches, and pull requests. The skill is part of the maintainer workflow. The section
"Maintainer Workflow" in `AGENTS.md` always applies; its "Commits and Branches" defines which steps need a request or
a confirmation by the maintainer, and its "Worktrees" defines the idle state.

If a step fails, stop and report it.

## Push to `main`

These steps apply to commits on `main` or a short-lived branch, and to a feature branch after the maintainer has
confirmed its direct push (see "Finish a feature branch"):

1. Run `git fetch`. If `git log --oneline HEAD..origin/main` lists commits, run `git rebase origin/main` and then the
   relevant checks again. If uncommitted changes prevent the rebase, ask the maintainer how to proceed; abort a
   conflicting rebase with `git rebase --abort`.
2. List the commits to be pushed in the chat (`git log --oneline origin/main..HEAD`) and collect the issues named in
   their subjects.
3. Push the current HEAD with `git push origin HEAD:main`, which also works in a worktree without `main`; never force
   it.
4. Propose the implementation notes for each finished issue and close it once the maintainer confirms (see the
   `issues-and-plans` skill).
5. If the work is finished, with or without an issue, and has a folder in `.exchange`, propose its deletion, together
   with the notes if there are any, unless it is already confirmed. Delete the folder only after the cleanup of the
   branch, as described in "Clean up" of the `work-status` skill.

## Short-lived branches

On a detached HEAD, create a short-lived branch with a descriptive kebab-case slug (`git switch -c direct/<slug>`)
before the first commit, so that no commit gets lost. After the push to `main`, return to the idle state and delete the
branch with `git branch -d direct/<slug>`; the request to push covers both.

## Start a feature branch

1. Run `git fetch`. If the local `main` has unpushed commits (`git log --oneline origin/main..main`), propose pushing
   them first when working in the main worktree; in any other worktree, only tell the maintainer about them.
2. Create the branch with `git switch --no-track -c <branch> origin/main`. For an issue, it is named `<number>-<slug>`
   (see the `issues-and-plans` skill); otherwise, agree on the name with the maintainer.

## Work on a feature branch

- Until the maintainer has tested or checked the change and agreed to the commit, the changed files stay uncommitted.
- After self-polish, stage the files of the change with `git add` as a baseline, report that it is ready for testing,
  and propose a review if "Review Tiers" in `AGENTS.md` calls for one.
- Before each round of fixes, stage the current state of the change, including the maintainer's edits, as the new
  baseline; leave the fixes unstaged, so that `git diff` and new files in `git status` show only the last round.
- Before the commit, read changes made since the last self-polish and run the relevant checks; then stage and commit
  the whole change, but leave out unrelated changes and mention them.
- For work that spans several commits, do this for each completed step. Do not push the branch before "Finish a feature
  branch".
- Keep the commits few and meaningful, because a pull request sums up the change in its title; usually do not split the
  pending changes within one file into several commits (e.g., by partial staging).

## Finish a feature branch

After self-polish, the agreed reviews, and the last commit (give a reviewer the scope of the branch explicitly, as
defined for self-polish in "Review Tiers" in `AGENTS.md`):

1. Run `git fetch` and read the branch's commits (`git log --oneline origin/main..HEAD`). If later commits only fix or
   polish earlier commits of the branch (e.g., review fixes, `@SuppressWarnings`, wording, or test corrections), plan
   to combine them into one commit, or a few meaningful ones.
2. Choose the way into `main` from the changes and the issue; if unsure which way applies, ask:
    - **Pull request:** always for user-visible changes, so that the pull request appears in the generated release
      notes; optionally for other changes (e.g., for the CI checks).
    - **Direct push:** for changes without user-visible effect.
3. Propose the way to the maintainer, together with the planned combination of commits and, for a pull request, its
   title (the user-visible change, not the review or implementation task), the kind label of its issue, and its
   description with the implementation notes. If the work is finished with this branch and has a folder in `.exchange`
   (see the `work-status` skill), the proposal also names its deletion. Wait for confirmation. It covers all following
   steps, including those of the sections named there.
4. Combine the commits, if agreed, with `git reset --soft $(git merge-base origin/main HEAD)` and a new commit whose
   message describes the whole change.
5. Follow "Pull request" or "Push to `main`", and then "Clean up a feature branch".

## Pull request

1. Rebase and run the checks again as in step 1 of "Push to `main`".
2. Push the branch with `git push -u origin <branch>`.
3. Open the pull request with the confirmed title, label, and description, and assign it to the current user
   (`--assignee "@me"`).
4. Wait until the CI checks pass: run `gh pr checks <number> --watch --fail-fast` in the background, because the checks
   may take up to 30 minutes. If it reports no checks yet, retry after a short wait.
5. CI does not run again when only `main` advances. Therefore, run `git fetch` directly before the merge and list the
   files changed on `main` since the branch was based on it (`git diff --name-only HEAD...origin/main`):
    - **Only Markdown files, or none:** continue with step 6.
    - **Any other file:** rebase and run the checks again as in step 1, update the branch with
      `git push --force-with-lease --force-if-includes`, and continue with step 4. The second option rejects the push
      if the branch on GitHub has commits that were never integrated locally; the first alone does not, because
      `git fetch` has just updated the reference it compares with.
6. Merge with `gh pr merge <number> --rebase`, which keeps the commits on a linear history; combine commits locally
   beforehand instead of squash-merging, unless the maintainer asks for a squash merge. Do not use `--delete-branch`,
   because it checks out `main` locally; GitHub deletes the remote branch automatically.

If a rebase or the merge reports a conflict, stop and report it.

Commit fixes for an open pull request as described in "Work on a feature branch"; the agreement to such a commit, or a
request to push, then covers pushing it to the branch of the pull request. Continue with step 4 afterwards.

## Clean up a feature branch

1. Return to the idle state.
2. Delete the local branch with `git branch -d <branch>`.
3. After a pull request, delete the remote-tracking reference with `git branch -d -r origin/<branch>`, but only after
   step 2: the rebase merge gives the commits new hashes, so `git branch -d` needs this reference. Do not use
   `git fetch --prune`, because it also removes references that other worktrees still need.
4. As the last step, delete the folder of the work in `.exchange`, if there is one and its deletion was confirmed. First
   do the check in "Clean up" of the `work-status` skill.

If `git branch -d` refuses because the reference is already gone (e.g., pruned by an IDE), check that the pull request
is merged and that its `headRefOid` (`gh pr view <number> --json state,headRefOid`) equals `git rev-parse <branch>`, and
ask the maintainer before using `git branch -D <branch>`.
