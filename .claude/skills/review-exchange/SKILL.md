---
name: review-exchange
description: 'Exchange code reviews between agents of different tools on the same machine (e.g., Claude Code and GitHub Copilot) through .exchange/review.md: append a review block to the file, or process the file by assessing all findings, asking the maintainer, and then fixing or rejecting each finding. Use when asked to write a review to the review file or to process, work through, or apply the review file.'
---

# Review exchange

Agents of different tools on the same machine (e.g., Claude Code and GitHub Copilot) exchange reviews through
`.exchange/review.md`. The skill is part of the maintainer workflow; reviews within one tool (e.g., the reviewer
subagent or `/code-review` in Claude Code) use the other tiers in "Review Tiers" of `AGENTS.md` instead. The
`.exchange/` folder is ignored by Git; create the folder and file if they are missing. The sections "Reviews" and
"Maintainer Workflow" in `AGENTS.md` always apply; "Reviews" defines the severities.

## Write a review to the file

- Determine the scope from the request. Every scope includes new, changed, and deleted files:
    - **Uncommitted changes** (default on `main` or a detached HEAD): staged and unstaged changes (`git diff HEAD`)
      and untracked files (`git status --untracked-files=all`), which no diff shows; read them completely. Review only
      the staged (`git diff --cached`) or only the unstaged changes (`git diff` and untracked files) when asked to.
    - **Feature branch** (default on any other branch): all commits of the branch and its uncommitted changes, i.e.,
      `git diff <base>` with the commit that `git merge-base origin/main HEAD` prints, and untracked files. List the
      commits with `git log --oneline origin/main..HEAD`.
    - **Commits or files:** a commit (`git show <commit>`), a range (`git diff <from>..<to>`), or specific files.
- Before reviewing, identify every rule in `.claude/rules` whose `paths` match files in the review scope. Read each
  applicable rule file completely, even if a reference or a summary is already in context. If a tool truncates a
  file, read the remaining sections until the entire file has been read.
- Check the changes against those rules as well as `AGENTS.md`. If an applicable rule file could not be read
  completely, state this limitation in the review block; do not present the review as complete.
- Only append one block at the end. Never change or remove existing blocks.
- Do not modify source files or run `git add`, `git commit`, or `git stash`.
- Start the block with the header `## Review YYYY-MM-DD - <agent and model> - <scope>`, where the scope names what was
  reviewed (e.g., `uncommitted changes`, `staged changes`, `branch 73-grid-export with uncommitted changes`, or a
  commit or range).
- List findings by severity, highest first, each with its severity, file, symbol or quoted line, problem, and
  suggested fix; line numbers may become outdated.

## Process the review file

1. Verify every finding of all blocks against the code before changing anything, and assess it as valid, partly
   valid, or rejected, with a short reason.
2. Report the assessment in the chat, together with questions about unclear findings and the decisions the maintainer
   has to make (e.g., between several fixes, or for findings that change public APIs or behavior).
3. Fix the findings only after the maintainer has answered; fix those confirmed as valid, as decided.
4. Report the outcome in the chat: fixed findings and rejected findings with their reasons.
5. Delete a block once all its findings are resolved or rejected; the file may become empty.
