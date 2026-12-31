---
name: work-status
description: 'Save the state of unfinished work to STATUS.md in the folder of the work in .exchange, continue from it after a /clear or in a later session, and delete the folder when the work is finished. Use when asked to save the status (e.g., "Speichere den Workstatus", "Speichere Status", "Save the work status") or to continue from it (e.g., "Mach mit dem Workstatus weiter", "Mach mit dem Workstatus von #312 weiter", "Continue with the work status"). Without a request, only propose saving, in one line, when both apply: you recommend a /clear or the work in the session is recognizably ending; and the work is unfinished and there is knowledge that is not in the issue, the plan, the commits, or the diff. Save only after the maintainer agrees. Never search for or load a status without a request.'
---

# Work status

A work status gives the next agent, after a `/clear` or in a later session, the information it needs to continue
unfinished work and that the issue, the plan, the commits, and the diff do not contain. The skill is part of the
maintainer workflow; the "Maintainer Workflow" section in `AGENTS.md` always applies.

The status is the file `STATUS.md` in the folder of the work: `.exchange/<issue number>-<slug>/`, or
`.exchange/<slug>/` without an issue. `.exchange` is ignored by Git and exists separately in each worktree.

## Save

Save on request, or after the maintainer has agreed to your proposal (the description of this skill defines when to
propose it). When you propose saving and the session has already loaded or saved a status, propose to update it instead.

1. Determine the folder: use the existing folder of the work if there is one. Otherwise, create it:
    - **Slug:** the slug of the feature branch or, without one, a short lowercase kebab-case slug of the issue title or
      the topic.
    - **With an issue:** the name always starts with the issue number, also without a feature branch.
    - **Without an issue:** the name must not be that of a fixed subfolder of `.exchange` (e.g., `screenshots`; see
      "Project Structure" in `AGENTS.md`).
2. If `STATUS.md` exists, read it first and keep what still applies.
3. Collect the current state from Git (`git status`, `git log -1`) and from the session.
4. Copy files that are still needed from the scratchpad, which belongs to the session, to the folder of the work.
5. Replace the whole file with the current state as described in "Content of `STATUS.md`"; do not append a history.
6. In the chat, name the path and a sentence with which the maintainer can continue in the next session, e.g.,
   "Mach mit dem Workstatus von #312 weiter".

## Content of `STATUS.md`

Write it in English and keep it short. Refer to the issue, the plan, and the diff instead of copying them. Write for an
agent that knows nothing about the session. Omit parts that do not apply:

- **Issue:** number and title, e.g., `#312 (Fine-tune the colors ...)`.
- **Saved:** date and time with UTC offset, branch (or detached HEAD), and last commit (hash and subject).
- **Next step:** what to do first.
- **State:**
    - what is done and what is open,
    - which changes are committed, staged as a baseline, or unstaged,
    - which checks ran, with which result,
    - what the maintainer has tested or confirmed.
- **Decisions:** decisions of the session, and rejected approaches with their reason.
- **Deviations from the issue:** each with its reason, for the implementation notes.
- **Open questions:** questions to the maintainer.
- **Files:** other files that belong to the work, e.g., in `.exchange` or a working plan, each with its purpose.
- **Notes:** everything else that the next agent needs to know.

## Continue

Continue from a status only on request.

1. Find the status with `.exchange/*/STATUS.md`; the search must include files that Git ignores:
    - **None, or none for the named work:** say so, and point out that it may be in another worktree
      (`git worktree list`).
    - **Several, and the request does not name one:** list them with their issue and date, and ask.
2. Read the status and the files, the issue, and the plan that it names.
3. Run `git fetch`, and compare the status with the current state:
    - **Working tree:** the branch and `git status`.
    - **Commits since the saved one:** `git log --oneline --left-right <commit>...HEAD`. Lines with `<` are commits that
      HEAD no longer contains (e.g., after a reset or a rebase); if the saved commit no longer exists, compare the
      subjects in `git log` instead.
    - **New commits on `main`:** `git log --oneline HEAD..origin/main`, e.g., pushed from another worktree.
    - **Issue:** `gh issue view <number> --json state,labels,assignees,updatedAt`. If `updatedAt` (in UTC) is later than
      the saved time, check whether the body or the comments changed. If the issue is closed, has the label
      `needs-refinement`, or is assigned to anyone other than the current user, stop after step 4 and ask how to
      proceed.
4. Report the differences, or that there are none. The current state takes precedence over the status.
5. Continue with the next step. Ask first if a difference makes it unclear or outdated, or if an open question blocks
   it. A status may record that the maintainer agreed to a step, but it does not replace a confirmation that `AGENTS.md`
   requires: ask again before a commit, a push, a merge, or a deletion.

## Clean up

When the work is completely finished (e.g., the pull request is merged, or the changes are pushed and the issue is
closed), its folder in `.exchange` is no longer needed.

1. Include the deletion of the folder in the proposal for the final steps (e.g., the merge and the deletion of the
   feature branch, or the closing of the issue after a direct push).
2. Before deleting it, check that all lasting information is in the pull request, the issue, or the documentation. If
   something is missing, propose where to add it, and keep the folder until this is resolved.
3. After confirmation, delete the folder as the last step.
