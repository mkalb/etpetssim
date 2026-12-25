# Accessibility

How the application supports screen readers, what JavaFX passes on to Windows, and how to check the result with
Narrator, the screen reader of Windows 11. The coding rules are in `.claude/rules/ui.md` ("Accessibility"). Only
Windows has been checked; the behavior of screen readers on Linux and macOS is unknown.

## What a Screen Reader Announces

| Part  | JavaFX source                                                             | Example (en_US)      |
|-------|---------------------------------------------------------------------------|----------------------|
| Name  | `accessibleText`, otherwise the text or the label set with `setLabelFor`  | `Birth 3`            |
| Role  | `accessibleRoleDescription`, otherwise a name from JavaFX or Windows      | `section`, `spinner` |
| Value | the value of the control                                                  | `40`                 |
| Help  | `accessibleHelp`, otherwise the tooltip                                   | subtitle of a card   |

A button that shows only a symbol uses its tooltip text as name, so the same text is also its help and may be
announced twice. This is accepted.

## JavaFX on Windows

JavaFX reports its controls to Windows (UI Automation) in the internal class `com.sun.glass.ui.win.WinAccessible`. These
findings come from the sources of JavaFX 27.0.1.1; check them again after a JavaFX update when a workaround seems to be
unnecessary or no longer works.

- **Titled panes:** without a role description, JavaFX reports the fixed English text "title pane" in every language.
  `FXComponentFactory.createSectionPane(..)` sets a localized one (`simulation.section.role`).
- **Spinners:** JavaFX reports only the control type, and Windows supplies its name. German Windows 11 calls it "Netz"
  (web), a wrong translation in `UIAutomationCore.dll`. `FXComponentFactory` sets a localized role description
  (`config.spinner.role`).
- **Text fields, text areas, and combo boxes:** `accessibleText` is ignored as name; only the label set with
  `setLabelFor(...)` counts.
- **Editable spinners:** the editor passes the accessibility focus on to the spinner. Set the accessible text on the
  spinner, not on its editor.
- **Sliders:** JavaFX reports only a number with its minimum and maximum, without a unit or a text. Narrator announces
  the position of the number between the minimum and the maximum as a percentage, not the number itself (e.g., 0.5 in
  the range from 0 to 5 as "10%"). Scaling all three numbers, e.g., by 100 for percentage sliders, therefore changes
  nothing.

## Known Limitations

- The percentage that Narrator announces for a slider matches its value only for a range from 0% to 100% (e.g., the tree
  density of the forest simulation). For other ranges and units, it differs from the value (e.g., "20%" for a tree
  growth of 1.0% in the range from 0% to 5%). The label, which is the name of the slider, contains the correct value
  and unit, but Narrator announces it only when the slider receives the focus, not while the slider is moved.
- The adopt and clear buttons of text fields are not reachable with Tab. Narrator can reach and activate them (see
  below); without it, a text field can be cleared with Ctrl+A and Delete, but the adopt button needs the mouse.
- The simulation grid can be reached with Tab and scrolled with the arrow keys, but selecting and editing single cells
  needs the mouse, and a screen reader announces only the name of the grid, not its cells.

## Check with Narrator

Automated tests check the accessible texts, but not what is announced. Check new or changed controls once with
Narrator, preferably in German, because wrong role names stand out there.

1. Start Narrator with Ctrl+Win+Enter; the same keys stop it.
2. Start the application, e.g., with the run configuration `gradle_run_de`.
3. Move through the changed controls and check that name, role, and value are announced, in the language of the
   application, and that no two controls next to each other sound the same.

The Narrator key is Caps Lock or Insert:

| Keys                          | Effect                                                             |
|-------------------------------|--------------------------------------------------------------------|
| Tab, Shift+Tab                | Next or previous control                                           |
| Narrator+Right, Narrator+Left | Next or previous element, also elements that Tab does not reach    |
| Narrator+Tab                  | Repeat the current element                                         |
| Narrator+Enter                | Activate the current element, e.g., a button without Tab focus     |
| Narrator+V                    | Change the level of detail                                         |
| Narrator+Alt+X                | Show the spoken text in a window (only in newer Windows versions)  |
| Ctrl                          | Stop the current announcement; Narrator keeps running              |
