---
paths:
  - "**/src/main/resources/css/*.css"
---

# CSS Instructions

Rules for the JavaFX stylesheets in `css`; repository-wide instructions still apply. Apply them to the CSS rules you
add or change; do not clean up other CSS rules along the way.

## JavaFX CSS Basics

The [JavaFX 27 CSS Reference Guide][cssref] is the authoritative source; do not assume that a feature of web CSS
exists. The defaults come from the user agent stylesheet Modena (`modena.css` in the `javafx.controls` module).

[cssref]: https://openjfx.io/javadoc/27/javafx.graphics/javafx/scene/doc-files/cssref.html

### Properties and Values

- Property names start with `-fx-`; the few exceptions are `visibility` and the `transition` properties.
- Each node type supports only the properties listed for it and its superclasses in the reference; others have no
  effect and cause no warning. For example, `-fx-spacing` works on `HBox` and `VBox`, but not on `BorderPane`,
  `StackPane`, or `CheckBox`, and a `Canvas` has no background, border, or padding, because it is not a `Region`.
- Looked-up colors are the only variable mechanism, and only for colors; there is no `var()` and no `calc()`. A color
  defined on a node (usually `.root`) is available to the node and all its descendants, also inside gradients and
  effects (e.g., `dropshadow(..)`), but its opacity cannot be changed there.
- `-fx-background` is such a looked-up color, not a shorthand for the background properties. Modena paints the
  `.root` node, scroll panes and their viewports, and list cells with it and derives the default text color
  (`-fx-text-background-color`) from it. Set it only to change these colors, and use `-fx-background-color` to paint
  the background of a node.
- A length without a unit is in pixels; `em` is relative to the font size of the node.
- Only the cursor, the text alignment, and the font properties inherit by default; any other property inherits only
  with the value `inherit`.
- `-fx-font-family` takes a single family, not a comma-separated fallback list.
- `-fx-border-radius` rounds only the border and `-fx-background-radius` only the background. Set both when a node
  has a visible border and a background; a border radius without a border has no effect.
- Modena extends the background of buttons, combo boxes, and similar controls 1 pixel below the border
  (`-fx-background-insets: 0 0 -1 0, ...`) and changes the insets in the focused state. Set
  `-fx-background-insets: 0` when such a control has its own visible border and background.

### Cascade and Selectors

- A stylesheet overrides values set in Java code, and Java code overrides Modena. A property that Java code must
  control therefore must not be set in a stylesheet.
- The more specific selector wins; with equal specificity, the later rule wins, also across the stylesheets of a scene.
- Specificity compares the number of IDs, then of style classes, then of pseudo-classes; type selectors add nothing.
  Unlike in web CSS, a pseudo-class counts less than a style class: `.a:hover` loses to `.x .y` in any order.
- The pseudo-classes are `:focused` and `:pressed`, not `:focus` and `:active`; `:visited` exists only for
  `Hyperlink`. All nodes support `:hover`, `:focused`, `:focus-visible`, `:focus-within`, `:pressed`, `:disabled`, and
  structural ones (e.g., `:first-child`); others exist only for some controls (e.g., `:selected` for check boxes,
  toggle buttons, and cells, and `:collapsed` for `TitledPane`).
- Several states can apply at the same time. The order of the rules decides only between selectors of equal
  specificity (see "Order"); each further pseudo-class raises the specificity, so `.a:selected:hover` wins over a
  later `.a:pressed`. Combine pseudo-classes only when the combination needs its own style, and then also check the
  states that must win over it.
- The parts of a control have their own style classes, which the reference lists as the substructure of the control
  (e.g., `.arrow` and `.list-cell` of a combo box, `.track` and `.thumb` of a slider, `.viewport` of a scroll pane).
- Set the title color of a `TitledPane` on the pane itself (`.config-titledpane`); `-fx-text-fill` on its `.title` has
  no effect.

### Popups and Dialogs

- Tooltips, context menus, and combo box popups have their own scene, but take the stylesheets of the owner scene and
  of the parents of the owner node when they are shown.
- The owner node is the CSS parent of such a popup. Descendant selectors therefore also match inside it (e.g.,
  `.config-vbox .label` matches the labels of the context menu of a text field), and a popup inherits the font.
- The root node of a popup has the style classes `root` and `popup`, so the `.root` rule also applies to it and
  overrides the transparent background of Modena; `.root.popup` resets it, so that the area behind rounded corners
  stays transparent.
- The list of a combo box lies below `.combo-box-popup`, but the cell that shows the value in the closed combo box is
  a `.list-cell` directly below the combo box. Style them separately (`.combo-box-popup .list-cell` and
  `.config-combobox > .list-cell`).
- A dialog takes the stylesheets of its owner window only when `initOwner(..)` is called. The dialogs of the
  application have no owner; `FXDialogStyler` adds `scene.css`, but no simulation stylesheet, to the dialog pane.

## Project Conventions

### Stylesheets

- `scene.css` contains the styles shared by the application and all simulations. A simulation has its own
  `<simulation>.css` only when it needs additional styles; `SimulationType` names it, and it is loaded after
  `scene.css`. Do not keep empty stylesheets.
- A simulation stylesheet styles its own classes with the prefix of its simulation (`conway-`). It may override a
  shared class to change the look of this simulation on purpose (e.g., the border around the grid in `lab.css`); repeat
  the selector of `scene.css` and declare only the properties that differ. Changes meant for all simulations belong in
  `scene.css`. Name a shared class as an ancestor (`.config-vbox .conway-density-hint-label`) only when a more
  specific shared rule (e.g., for the labels in `.config-vbox`) would win otherwise.

### Colors

The palette consists of looked-up colors on `.root` in `scene.css`. The prefix `-app-` separates them from the colors
of Modena. Choose a color by its use, not by its value; some colors share a value on purpose.

| Color                       | Use                                                                                  |
|-----------------------------|--------------------------------------------------------------------------------------|
| `-app-background`           | window, edit toolbar, notifications, chart plot, text fields, text area              |
| `-app-surface`              | panels, dialogs, popups, combo boxes                                                 |
| `-app-surface-raised`       | gradient ends, buttons at input fields, titles, menu focus, hover of choice controls |
| `-app-text`                 | titles, observation labels, dialog text, options, combo boxes, text in text fields   |
| `-app-text-secondary`       | subtitle, labels above inputs, axis values, step display                             |
| `-app-text-muted`           | prompt text, disabled menu items                                                     |
| `-app-text-on-accent`       | text and symbols on `-app-accent` and `-app-accent-hover`                            |
| `-app-value`                | measured values in the observation region only                                       |
| `-app-warning`              | validation messages                                                                  |
| `-app-accent`               | borders, links, arrows, selected and pressed elements                                |
| `-app-accent-hover`         | hover, slider thumb, gradient end of the control buttons                             |
| `-app-accent-muted`         | scroll bars, border line at the grid, decoration; not as a background of text        |
| `-app-accent-dark`          | dark band of the border around the grid                                              |
| `-app-focus`                | focus only                                                                           |
| `-app-line`                 | lines of grids and tables, slider track, borders of unselected tabs, hover of titles |
| `-app-chart-series0` to `3` | lines and legend symbols of the chart series                                         |

- Write color literals only in the palette on `.root`; the demonstration colors in `lab.css` are the only exception.
- Use the color whose use fits. Add a color only for a use that none covers, not for a slightly different shade: define
  it on `.root` as lowercase hex, name it after its use, and add it to the table.
- `FXPaintFactory.BACKGROUND_COLOR` and `BORDER_COLOR` repeat the values of `-app-background` and `-app-accent` for
  drawing on the canvas; change them together with these colors.
- Text and symbols on `-app-accent` and `-app-accent-hover` always use `-app-text-on-accent`, also in the hover,
  selected, and pressed states.
- Text has a contrast of at least 4.5:1 to its background (WCAG 2.1 AA), on a gradient to both ends; disabled controls
  are exempt. Compute the contrast for each new pair of text and background colors.

### Type Scale

JavaFX has no variables for sizes, so this table is the only place that defines the scale:

| Size | Weight  | Use                                                                                   |
|------|---------|---------------------------------------------------------------------------------------|
| 24   | bold    | title in the header and in the About dialog                                           |
| 18   | bold    | categories of the start screen                                                        |
| 16   | bold    | titles of the start cards, header of dialogs, control buttons                         |
| 14   | bold    | titles of the observation panels and of all titled panes, dialog buttons              |
| 14   | regular | base size: configuration, control, observation names and values, tabs, notifications  |
| 14   | regular | running text: subtitle in the header, dialog text                                     |
| 12   | bold    | edit toolbar buttons, table headers                                                   |
| 12   | regular | small controls: links, tooltips, language selection, rest of the edit toolbar         |
| 12   | regular | small text: subtitles of the start cards, author and version, text area, density hint |
| 12   | regular | scales and tables: chart legend, values below sliders, rule table, agent table        |
| 10   | regular | axes of the charts                                                                    |

- Use only these sizes and weights, and choose a size by its use. Only titles, text buttons, and table headers are
  bold; labels and values stay regular.
- Write font sizes in pixels without a unit, not in `em`, which multiplies in nested nodes.
- `.root` sets the base size of 14, and all nodes inherit it; repeat it only to reset a rule of Modena or the project.
- The values at the tick marks of an axis, also those of a slider, do not follow the `-fx-font-size` of the axis; set
  `-fx-tick-label-font-size` in addition.
- A tooltip inherits the font weight of the node under the mouse; `.tooltip` resets it, so that the tooltips of bold
  buttons and table headers stay regular.
- After changing a size, check in `en_US` and `de_DE` that no text is cut off, in particular in the observation region,
  in the edit toolbar with its fixed height of 24, and on the start cards.

### Interaction States

All interactive controls show their states in the same way:

| State    | General rule                                           | Exceptions                                        |
|----------|--------------------------------------------------------|---------------------------------------------------|
| Hover    | `-app-accent-hover` with `-app-text-on-accent`         | see the list below                                |
| Focused  | border of 2 in `-app-focus`                            | links, menu items, and the grid, see below        |
| Selected | `-app-accent` with `-app-text-on-accent`               | check boxes and radio buttons keep their mark     |
| Pressed  | `-app-accent` with `-app-text-on-accent`, only buttons | control buttons: `-app-accent-hover`              |
| Disabled | translucent as in Modena                               | menu items: text in `-app-text-muted`             |

- Exceptions for hover: combo boxes, their list items, check boxes, and radio buttons use `-app-surface-raised`,
  titles of titled panes and column headers of tables `-app-line`, slider thumbs and control buttons `-app-accent`,
  and links text in `-app-accent-hover`; text fields and table rows do not change.
- Exceptions for the focus: links use text in `-app-focus`, and menu items, which get the focus under the mouse, the
  background `-app-surface-raised` with text in `-app-accent`.
- The arrow buttons of a spinner and of a scroll bar count as buttons. The focus border of a slider is on its thumb,
  that of a titled pane on its title.
- Use `:focused`, not `:focus-visible`, so that the control that reacts to the space key is also visible after a mouse
  click. An editable spinner passes the focus to its text field; use `:focus-within` for it. The only exception is the
  scroll pane of the grid (`.simulation-scrollpane`), which uses `:focus-visible`: each click on a cell focuses it, so
  the border would otherwise be visible all the time while cells are selected and edited. It is accepted that the grid
  also shows no border when JavaFX moves the focus to it because the focused control was disabled or hidden (e.g.,
  after F5 or F2 in the edit toolbar).
- The focus must not move or resize a control. Add a control with a border of 1 to the shared focus rule, which
  combines `-fx-border-width: 2` with `-fx-border-insets: -1`; a part without a border uses `-fx-border-insets: -2`.
  Where the parent clips a border outside the control (e.g., in a tab pane), reduce the padding in the focused state
  or give the control a transparent border of 2 instead.
- Modena changes further properties in the focused state (e.g., the arrow of a titled pane); check its `:focused` rules
  and reset them.
- Modena makes a disabled control and also some of its parts translucent (the cell of a combo box and the text field
  of a spinner); reset the opacity of these parts, so that their text stays readable.

### Style Classes and Selectors

- Name style classes in lower kebab case as `<region>-<purpose>-<node type>` (`config-validation-label`), with the
  purpose omitted when the region and node type are unique (`config-vbox`). The region is the area of the user
  interface (e.g., `header`, `config`, `observation`) or the simulation (`conway`).
- Each own style class has a constant in `ui.FXStyleClasses` or in the `<Simulation>StyleClasses` class of its
  simulation; add, rename, and remove both together. Classes that JavaFX assigns itself have no constant.
- `StylesheetsTest` checks that all stylesheets parse without errors and that constants and selectors match. When a
  selector uses a further JavaFX class or the last use of one is removed, update `JAVAFX_STYLE_CLASSES` in the test.
- Select by style class, not by node type (`.scroll-pane`, not `ScrollPane`) and not by ID.
- Use the child combinator (`>`) for a direct child in the own layout (`.config-vbox > .label`), so that the rule does
  not reach into nested containers and popups. Select the parts of a control with a descendant selector
  (`.config-slider .thumb`), because JavaFX defines their nesting; use `>` there only to exclude nested parts.
- Keep selectors as short as the intended match allows, and do not use `!important`.

### Declarations

- Declare only what differs from Modena and from the inherited values; do not restate defaults (e.g.,
  `-fx-effect: null` or `-fx-border-width: 0` on an `HBox`) or the font of `.root`. A declaration that resets a rule
  of Modena or of the project is not a restated default (e.g., `-fx-border-width: 0` on a `Hyperlink`, which has a
  border in Modena); check both before removing a declaration.
- Before removing a declaration, also check in Java which nodes carry the style class: `FXComponentFactory` adds
  `config-text-hbox` to both the `HBox` and its `TextField`.
- Group selectors with the same declarations into one rule instead of copying the declarations, but only when the
  result stays the same: moving a rule can change which rule of equal specificity comes last.
- Write lengths without a unit instead of with `px`.
- Use the Java API instead of CSS tricks for behavior, visibility, and sizes that do not depend on the design (e.g.,
  `ScrollBarPolicy.NEVER` instead of a scroll bar with `-fx-opacity: 0`).

### Order

- Order the sections of `scene.css` from general to specific and then as in the user interface: root and popups,
  shared controls, application and header, dialogs, start screen, main region, configuration, simulation, control,
  and observation.
- Within a section, put a container before its content, and the rules of one style class together: the class itself,
  its pseudo-classes, then its substructure.
- Put a rule grouped for style classes of one section before the individual rules of these classes, and a rule
  grouped for several sections into the section of the shared controls.
- Order the pseudo-class rules of a selector as `:focus-within`, `:focused`, `:focus-visible`, `:hover`, `:selected`,
  `:pressed`, `:disabled`, so that the later state wins; put other pseudo-classes (e.g., `:collapsed`) before them.
- Order the declarations of a rule in these groups, without blank lines between them:
    1. looked-up colors (e.g., `-fx-background`),
    2. layout: alignment, minimum, preferred, and maximum width, then the same for the height, gaps and spacing,
       padding,
    3. background: color, insets, radius,
    4. border: color, width, insets, radius,
    5. text: font family, size, weight, and style, text color, other text properties,
    6. shape and chart properties (e.g., `-fx-stroke`),
    7. effect, opacity, visibility, cursor, and transition.

### Formatting and Comments

- `.editorconfig` defines the indentation, line length, and final newline.
- Put each selector of a list and each declaration on its own line, the opening brace on the line of the last
  selector, and one blank line between rules. End every declaration with a semicolon, and write one space after the
  colon and around `>`.
- `scene.css` starts with a comment that links the CSS reference; keep its JavaFX version current.
- Start each section of `scene.css` with a one-line comment that names it (`/* Start screen */`).
- Add other comments only to explain a reason that the CSS does not show (e.g., a size computed from other sizes), on
  their own line directly above the rule or declaration.
