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
  defined on a node (usually `.root`) is available to the node and all its descendants.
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

### Popups and Dialogs

- Tooltips, context menus, and combo box popups have their own scene, but take the stylesheets of the owner scene and
  of the parents of the owner node when they are shown.
- The owner node is the CSS parent of such a popup. Descendant selectors therefore also match inside it (e.g.,
  `.config-vbox .label` matches the labels of the context menu of a text field), and a popup inherits the font.
- The root node of a popup also has the style class `root`, so the `.root` rule applies to it and overrides the
  transparent background of Modena.
- A dialog takes the stylesheets of its owner window only when `initOwner(..)` is called. The dialogs of the
  application have no owner; `FXDialogStyler` adds `scene.css`, but no simulation stylesheet, to the dialog pane.

## Project Conventions

### Stylesheets

- `scene.css` contains the styles shared by the application and all simulations. A simulation has its own
  `<simulation>.css` only when it needs additional styles; `SimulationType` names it, and it is loaded after
  `scene.css`. Do not keep empty stylesheets.
- A simulation stylesheet styles its own classes with the prefix of its simulation (`conway-`). It may override a
  shared class to change the look of this simulation on purpose (e.g., the border regions in `lab.css`); repeat the
  selector of `scene.css` and declare only the properties that differ. Changes meant for all simulations belong in
  `scene.css`. Name a shared class as an ancestor (`.config-vbox .conway-density-hint-label`) only when a more
  specific shared rule (e.g., for the labels in `.config-vbox`) would win otherwise.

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
- Use looked-up colors defined on `.root` for shared colors. For a color without one, reuse a color that `scene.css`
  already uses instead of adding a similar one, and write it as lowercase hex or `rgba(..)`.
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
