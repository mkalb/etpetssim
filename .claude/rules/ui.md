---
paths:
  - "**/src/main/java/de/mkalb/etpetssim/ui/*.java"
---

# UI Package Instructions

Rules for production code in `de.mkalb.etpetssim.ui`: reusable UI infrastructure and application-level dialogs.

## Scope

- Add code here only when several UI or simulation components can reuse it; no simulation logic.
- Depend only on the JDK, JSpecify, JavaFX, `core`, and `engine`.
- Keep the complete public API of the drawing toolkit (`FXGridCanvasPainter`, `FXPaintFactory`, `GridCanvasGeometry`,
  and `CellDimension`), also members without a current caller (e.g., `CellDimension.boundingBoxDimension()` or
  `FXPaintFactory.createRadialGradient(..)`); all simulations draw with it.

## UI Factories and Styles

- Use the prefix `FX` (uppercase) for helper classes whose main purpose is to create, style, or paint JavaFX scene
  graph objects; value types and property wrappers carry no prefix.
- `FXComponentFactory` creates styled controls and returns `LabeledControl<R>` when a label/control pair is needed.
- Keep labels connected with `setLabelFor(...)`; share tooltips between labels and controls when the factory pattern
  does so.
- Use and extend the `FXStyleClasses` constants for CSS class names instead of literals; `css.md` describes the names.
- Provide or preserve cleanup registration for factory-created listeners and bindings that can outlive the control.
- `FXPaintFactory` is for reusable paint/color calculations; validate numeric ranges before creating colors or maps.

## Accessibility

These rules also apply to controls that views of `simulations` and the root package create. Read
`docs/development/accessibility.md` before changing accessible texts or roles; it describes the limits of JavaFX on
Windows and the check with a screen reader.

- Give every interactive control a localized name: through its visible text, a label with `setLabelFor(...)`, or
  `setAccessibleText(...)`. A symbol alone is not a name; use the tooltip text for buttons that show only a symbol.
- Give controls that share a label or a tooltip different names (e.g., "Birth 3", or the label text with "minimum"
  and "maximum").
- Create spinners and collapsible sections only through `FXComponentFactory` (`createLabeledInt*Spinner*(..)`,
  `createSectionPane(..)`), which sets their localized role descriptions; do not call `new Spinner<>(..)` or
  `new TitledPane(..)` elsewhere.
- Check accessible texts and role descriptions in the test of the class that sets them.

## Input Property Records

- `Input*Property` records wrap JavaFX properties plus constraints, valid choices, or display-name providers.
- Compact constructors validate structural constraints and the initial property value; copy valid-value lists
  defensively.
- The properties created by `of(..)` log invalid later values with `AppLogger.errorf(..)` but still set them, so
  controls stay responsive.
- Single-value numeric wrappers expose `asObjectProperty()`, `asStringBinding(..)`, and `adjustValue(..)`; interval
  wrappers (`InputIntegerIntervalProperty`) expose `asStringBinding(..)` and `adjustValue(..)`; choice wrappers expose
  `asStringBinding(..)`, `isValue(..)`, and `hasMultipleValidValues()`.

## Grid Geometry and Rendering

- Treat `GridCanvasGeometry` and `CellDimension` as the source of truth for cell sizes, canvas positions, polygons,
  bounds, and point-to-cell conversion.
- Do not duplicate triangle, square, or hexagon geometry in painters or component code.
- Drawing methods may accept a `@Nullable Paint` or `Color` only when `null` means "do not draw this layer".
- Preserve bounds checks for direct pixel drawing and positive-size checks for shapes.
- `CellShapeSide` represents UI frame sides only; extend it only when all shape-specific frame methods are updated.

## Timer

- `SimulationTimer.start(..)` rejects intervals that are not finite and positive, and stops the previous timeline
  first; `stop()` stops and clears the timeline, so `isRunning()` reflects the current state.
