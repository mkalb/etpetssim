# Edit Mode of the Simulations

**Status:** idea (not planned; after the 1.0 release)

**Related issues:** none yet; related: #59 (former collection of these ideas, closed), #218 (keyboard shortcuts, done),
#246 (tooltip of the cell under the mouse pointer), #258 (button to leave the edit mode)

## Idea

This plan collects ideas for extending the edit mode, in which the user changes a paused simulation. It replaces the
issue #59, which collected them after the former design document `User_Action_Edit_Mode_Design.md` had been deleted in
#48. The topics keep the numbers of the ideas in #59.

Each topic is independent unless it names a dependency, and each has low priority. When a topic is planned, decide its
open points and turn it into an issue, and shorten it here to a reference; a discarded topic keeps a short reason.
Editing tools of a single simulation belong to its roadmap; see "Covered Elsewhere".

## Current State

- An edit toolbar above the canvas (`EditToolBarView`) offers the tools of a simulation. It is enabled only while the
  simulation is `PAUSED`; the button at its left end and `F2` switch the edit mode on and off (#218, #258).
- `SimulationUserActionDescriptor` describes a tool: its ID, its scope (`SELECTED_CELL` or `GLOBAL`), its label and
  tooltip, its context, and whether it is available for the current config. The toolbar hides an unavailable tool.
- A tool with the scope `SELECTED_CELL` is applied by a click on a cell, a `GLOBAL` tool by its button.
- The model-side `SimulationUserAction` of each simulation checks whether an action is valid and changes the model. It
  returns no result, so an action without effect is ignored silently, e.g., a Conway pattern that does not fit into
  the grid.
- After each applied action, `AbstractMainView` updates the observation view and redraws the whole dynamic canvas.

## Topics

### Topic 1: Result of an Action

Report whether an action changed the model, e.g., to skip the redraw or to show a notification.
`MainViewModel.applyUserAction(..)` returns `true` when the action was applied, not when the model changed; its callers
in `AbstractMainView` still name the result `changed`.

Effort: medium; `SimulationUserAction.apply(..)` and its implementations in all simulations need a result.

Open points:

- Is the result only "changed" or "unchanged", or also a reason (e.g., "the pattern does not fit into the grid")?
- Is an unchanged result shown to the user, and where?

### Topic 2: Applicability per Cell

Disable or hide tools that have no effect on the selected cell. Tools are already hidden by the config, but not by the
cell.

Effort: medium; it needs a query in the model of each simulation. The rule in `.claude/rules/simulations.md` that the
toolbar and the views do not check the applicability per cell would have to change.

Open point: whether the benefit justifies this, because a tool is chosen before the cell is clicked. Topic 1 or Topic 5
may be enough.

### Topic 3: Undo and Edit History

Undo user actions, possibly also redo them.

Effort: large; the engine has no backward step, and an action also changes the statistics.

Open points:

- Copies of the model or reversible changes, and their memory on large grids.
- How many actions can be undone, and whether the history ends with the next simulation step.
- The relation to the statistics history (Topic 13 of `ui-statistics-ideas.md`).

### Topic 4: Drag Painting

Apply the selected tool to all cells over which the mouse is dragged.

Effort: medium. Dragging already pans the grid (`canvasScrollPane` is pannable), and a click counts only if the mouse
has not moved since it was pressed. Each action redraws the whole dynamic canvas, which is slow on large grids (see
`ui-rendering-performance.md`).

Open points:

- How dragging to paint is distinguished from panning (e.g., only while a cell tool is selected, or with a modifier
  key).
- Which tools support it. Tools that toggle or cycle a cell must be applied only once per cell and drag.
- Whether skipped cells between two mouse positions are filled.

### Topic 5: Preview

Show the effect of a tool before it is applied, e.g., the cells of a Conway pattern around the mouse pointer and
whether the pattern fits into the grid.

Effort: medium; the preview is drawn on the overlay canvas and can use `AbstractMainView.findGridCoordinate(..)`, which
converts the mouse position to a cell.

Open points: which tools have a preview, and how it differs visually from the selection marker.

### Topic 6: Keyboard Shortcuts for the Tools

Select the edit tools by keyboard. #218 added only the shortcut of the edit mode itself.

Effort: small.

Open point: the keys. They must not interfere with text input and should not depend on the language; #218 lists the
reserved function keys. The number and order of the tools differ between the simulations.

### Topic 7: Icons

Icons for the edit tools instead of or in addition to the text labels.

Effort: small in code, but each tool needs a graphic.

Open points: whether icons are clearer than the texts, and their source and style. Tools without a visible text need an
accessible name.

## Covered Elsewhere

- ET Pets: placing an egg (`simulation-etpets-roadmap.md`, "Editing").
- Langton's ant: adding ants to visited cells and setting the color of a cell (`simulation-langton-roadmap.md`, "Edit
  mode").
- Simulation lab: placing a pattern at the selected cell (`simulation-lab-roadmap.md`).
