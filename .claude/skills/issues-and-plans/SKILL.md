---
name: issues-and-plans
description: 'Create, edit, refine, link, implement, and review GitHub issues of this repository and planning documents in docs/planning: labels, issue body structure, needs-refinement workflow, starting an implementation (assignee, status, branch name) and documenting it, sub-issues and dependencies, gh commands, the periodic review of all open issues, and plan files. Use for any work on issues or plans, including the start and end of implementing an issue.'
---

# Issues and plans

Rules and procedures for GitHub issues and the planning documents in `docs/planning`. The skill is part of the
maintainer workflow. The sections "Issues and Plans", "External Contributions", and "Maintainer Workflow" in
`AGENTS.md` always apply and are not repeated here.

## Labels

Give each issue exactly one kind label and any number of area and process labels:

| Label              | Group        | Meaning                                                                     |
|--------------------|--------------|-----------------------------------------------------------------------------|
| `bug`              | kind         | Something does not work as intended.                                        |
| `enhancement`      | kind         | New functionality, including executable agent tools (skills, hooks).        |
| `refactoring`      | kind         | Code cleanup or restructuring without new functionality.                    |
| `documentation`    | kind         | Documentation, including agent instructions (`AGENTS.md`, rules).           |
| `area-build`       | area         | Gradle build, CI, packaging, and code checks.                               |
| `area-styling`     | area         | JavaFX CSS, layout, and visual design.                                      |
| `area-agents`      | area         | Agent instructions, rules, skills, and hooks.                               |
| `needs-refinement` | process      | Not ready for implementation; needs refinement with the maintainer.         |
| `release-1.0`      | process      | Required before the first 1.0 release.                                      |
| `dependencies`     | pull request | Dependabot pull request that updates a dependency; not used for issues.     |

- The GitHub default labels `question`, `duplicate`, `invalid`, `wontfix`, `good first issue`, and `help wanted` keep
  their default meaning. `question` is for questions from outside that expect an answer, not an implementation; if
  one turns into work, retitle it and add `needs-refinement`, or create a new issue.
- Do not use milestones or priority labels. Whether a sub-issue of a `release-1.0` parent also gets `release-1.0` is
  decided per case.

## Issue body

- Make each issue complete enough for another agent to implement it alone and successfully; otherwise, label it
  `needs-refinement`.
- Use these sections in this order and omit those that do not apply:
    - `## Problem`, or `## Background` for an implemented feature whose issue only collects ideas,
    - `## Goal`,
    - `## Scope` or `## Tasks`,
    - `## Acceptance criteria` (required unless the issue is labeled `needs-refinement`),
    - `## Dependencies` (reasons and non-issue prerequisites, on the blocked issue only),
    - `## Related` (loose links, on the issue being created or edited only).
- Open questions that may be decided during implementation go to `## Open questions (decide during implementation)`.
- Until implementation starts, the issue body is the source of truth (for the details of an issue with a working plan,
  see "Planning documents"): merge additions and decisions from comments into the body. Comments stay; never delete
  external comments. From the start of the implementation, "Implementation" applies.
- Do not add Reformat Code or Inspect Code in IntelliJ as a task or acceptance criterion; the maintainer runs both
  before a release (see "Creating a Release" in `docs/development/versioning-and-releases.md`).
- Do not repeat labels in the body (e.g., no "Status: Needs refinement" line).
- When the scope of an issue changes, update its title. When the title or labels of an issue you work on do not, or no
  longer, match its content, propose a change to the maintainer.

## Refinement

For an issue labeled `needs-refinement`, answer the agent questions and structure its open questions as follows:

```markdown
## Open questions

### Analysis (agent)

- [ ] ...

### Decisions (user)

- [ ] ...
```

When all questions are resolved, replace `## Open questions` with a `## Decisions` section that lists each answer and
decision, and remove the `needs-refinement` label.

## Implementation

Implementation of an issue has probably started when any of these applies; a commit of a working plan during
refinement, for example, does not start it:

- a commit subject ends with `(#<number>)` (see "Commits and Branches" in `AGENTS.md`):
  `git log --all --oneline -E --grep '\(#<number>\)$'`,
- a local or remote branch is named `<number>-<slug>`: `git branch -a --list '<number>-*' '*/<number>-*'`,
- its status is `In progress` or `In review`: `gh api 'repos/{owner}/{repo}/issues/<number>' --jq .status.name`.

Name a feature branch for an issue `<number>-<slug>`, with a short lowercase kebab-case slug derived from the title
(e.g., `73-grid-export`).

When asked to implement an issue, first check its assignees (`gh issue view <number> --json assignees`) against the
current user (`gh api user --jq .login`):

- assigned to anyone other than the current user, alone or together with the current user: stop, inform the
  maintainer, and ask how to proceed,
- assigned only to the current user: continue,
- not assigned: assign it to the current user with `gh issue edit <number> --add-assignee "@me"`.

Then set its status to `In progress` unless it already is `In progress` or `In review`:
`gh api -X PATCH 'repos/{owner}/{repo}/issues/<number>' -f status='In progress'`. After the maintainer has confirmed
the pull request or the direct push of the issue, set its status to `In review` in the same way
(`-f status='In review'`) before opening the pull request or pushing to `main`. Skip both when the repository has no
issue statuses (`gh api 'repos/{owner}/{repo}/planning-statuses'` returns 404). Closing the issue sets its status
automatically.

From then on, the body keeps the agreed requirement, and the implementation notes document how the work turned out.

- Do not rewrite `## Problem`, `## Goal`, `## Scope`, `## Tasks`, or `## Acceptance criteria` to match the
  implementation. Edit the body only to fix errors or check off checkboxes; propose title changes as in "Issue body".
- Write the implementation notes where the work is reviewed:
    - **With a pull request:** in its description, which starts with `Closes #<number>`. The issue gets no extra
      comment, because GitHub links the pull request and closes the issue on merge.
    - **Without a pull request** (direct push to `main`): as one comment on the issue when the work is done and
      pushed; then close the issue as completed.
- Implementation notes contain, omitting empty parts:
    - the commits (not for a pull request, which lists them),
    - a short summary of what was implemented,
    - deviations from the scope or the acceptance criteria, each with its reason,
    - the answers to `## Open questions (decide during implementation)`,
    - follow-up issues.
- For an issue with a working plan, the plan holds the details; the notes summarize the result and link the plan.
- Show the notes to the maintainer; post them, and close the issue, only after confirmation.
- Check off the acceptance criteria and tasks in the issue body before merging the pull request or, without one, before
  closing the issue. Check off only what is verified: by a check that you ran, or by the maintainer's confirmed test for
  visual or manual criteria. Leave the others open and name them to the maintainer before the merge or the closing.
- When the scope changes so much that the acceptance criteria no longer fit, stop and propose to the maintainer either
  to refine the issue again (update the body and link the comment that explains the change) or to move the new part
  into a follow-up issue.

## Links between issues

Native links ("blocked by" dependencies and sub-issues) are the source of truth for dependencies and hierarchy; the
body only explains them. GitHub shows them in the sidebar ("blocked by", "blocking", parent, sub-issues) and mentions in
the timeline, so do not add back-references by hand.

- **Dependency:** record every prerequisite that is an issue as "blocked by" on GitHub. `## Dependencies` only states
  the reason for a dependency and prerequisites that are not issues; write it on the blocked issue only. The blocking
  issue gets no back-reference, because GitHub shows "blocking" automatically.
- **Sub-issue:** for follow-up work planned by its parent, or for related issues bundled under a parent issue. Track
  it as a GitHub sub-issue instead of a hand-maintained list in the parent body; the parent body lists only planned
  follow-ups that are not created yet.
- **Related:** GitHub has no native "related" link. Loose links go to `## Related`, written only on the issue being
  created or edited; the other issue gets no back-reference, because the GitHub timeline shows the mention.
- **Parent issue:** issue types (e.g., "Epic") are only available for organization repositories, not for this user
  repository; a parent issue with sub-issues takes their place. When about three or more open issues share a common
  goal and have no parent, propose a parent issue that bundles them as sub-issues. It needs no extra label; its kind
  label follows its content, and it has its own acceptance criteria (usually: all sub-issues are done). Examples:
  #23, #24.

## Commands

Run `gh` from the repository root. The commands in this skill work in PowerShell and Bash; use them in the given form,
because the permission rules in `.claude/settings.json` match it. `gh api` fills in `{owner}/{repo}`; quote its paths in
single quotes, because PowerShell otherwise parses the braces.

- Read an issue with labels and comments:
  `gh issue view <number> --json number,title,state,labels,body,comments`. Skip comments with `isMinimized`.
- Edit a body: save the current body to a file in the scratchpad (`gh issue view <number> --json body --jq .body`),
  change only the affected parts with a script, preserve unrelated content, check the diff, then run
  `gh issue edit <number> --body-file <file>`.
- Add or remove sub-issues: `gh issue edit <parent> --add-sub-issue <numbers>` or `--remove-sub-issue <numbers>`.
- Add or remove a "blocked by" dependency: `gh issue edit <blocked> --add-blocked-by <blocking>` or
  `--remove-blocked-by <blocking>`.
- List the dependencies and sub-issues of an issue:

  ```text
  gh issue view <number> --json blockedBy,blocking,subIssues --jq '{blockedBy: [.blockedBy.nodes[].number], blocking: [.blocking.nodes[].number], subIssues: [.subIssues.nodes[].number]}'
  ```

- Post implementation notes and close: `gh issue comment <number> --body-file <file>`, then
  `gh issue close <number> --reason completed`.

## Review of all open issues

On request, review all open issues (`gh issue list --state open --limit 1000`) and report the findings per issue in the
chat before changing anything:

- labels: exactly one kind label; area and process labels match the content,
- titles: match the current scope,
- body structure: sections as in "Issue body"; acceptance criteria unless `needs-refinement`; no status lines; no
  decisions left only in comments, unless the implementation has started,
- readiness: an issue without `needs-refinement` is complete enough to implement,
- sub-issues and dependencies: used as in "Links between issues"; every issue number in `## Dependencies` has a
  matching native "blocked by" link; text links that the native links replace are removed,
- parent issues: groups of about three or more open issues with a common goal and no parent that could be bundled
  under a parent issue,
- overlaps: issues with overlapping scope are merged, split, or linked.

## Planning documents

- A plan has one of three purposes:
    - **Preliminary plan:** research, design, or collected ideas before issues exist; it leads to one or more issues.
    - **Working plan:** a working document for one existing issue whose work is too large for the issue body, e.g.,
      an inventory, a workflow, per-item findings, and decisions collected over several sessions. Agents edit the
      local file faster and more reliably than an issue body, and the maintainer reviews changes as Git diffs.
    - **Roadmap:** a long-lived plan per simulation, `simulation-<package>-roadmap.md`, that collects the ideas and
      the direction of one simulation; see "Roadmaps".
- A working plan is the source of truth for the details of its issue while the work is in progress; the issue links
  the plan.
- A plan may contain exceptions to `AGENTS.md` or the rules only if the maintainer wrote or approved them.
- Name a plan in lowercase kebab-case with an area prefix and its topic, not its status (e.g.,
  `simulation-triangle-ideas.md`, `engine-grid-cell-aggregation.md`).
- Start each plan with a `**Status:**` line (`idea`, `planned`, `in progress`, or `done`) and a `**Related issues:**`
  line.
- Keep vague ideas for the distant future, which may never be implemented, as plans with status `idea` and a short
  note on priority (e.g. `idea (not planned; possibly never)`), not as issues. Vague ideas for
  one simulation go into its roadmap.
- A preliminary plan is completed when all its open work is tracked in issues; a working plan when the work of
  its issue is done; a roadmap is never completed. Before setting a completed plan to `done`, document its important
  information, results, and decisions where they last, e.g., in the issue, Javadoc, `docs/`, or `.claude/rules`.
  Commit the plan in this final state before deleting it in a separate commit, so that Git history keeps its
  decisions and rationale, also for issues and other plans that refer to it.

### Roadmaps

- Each simulation, including the Simulation lab, has one roadmap with the status
  `idea (roadmap; turn a topic into an issue when it is planned)`.
- Its minimal structure is a title `# <Simulation name> - Roadmap`, the `**Status:**` and `**Related issues:**`
  lines, and the sections `## Goal` (one or two sentences on what makes the simulation special and, once known, where
  it should go), `## Ideas`, `## Maybe in the future` (not planned; possibly never), and `## Discarded` (with a short
  reason per idea). Add further sections only when a topic needs them, e.g., the current state, numbered topics with
  open points, or ideas covered elsewhere; `simulation-etpets-roadmap.md` is an example of a grown roadmap.
- Ideas already tracked in an issue or in another plan are listed with a short sentence and a reference to the issue
  (`#<number>`) or the plan, not copied. When a topic becomes an issue, shorten it to such a reference; ideas that
  concern several simulations, the engine, or the UI belong to their own plans or issues.
