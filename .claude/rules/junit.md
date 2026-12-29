---
paths:
  - "**/src/test/java/**/*.java"
---

# Test Source Instructions

Rules for test sources only; repository-wide and Java instructions still apply.

## Test Scope

- Write a test only if a rule requires it or if it would catch a plausible bug that no other test catches; the number
  of tests and the coverage are no goals. The coverage lists in "Common Contract Patterns" name candidates, not a
  checklist.
- Test logic thoroughly: algorithms, rules, validation, state transitions, concurrency, and fixed bugs.
- Test UI code sparingly: its own logic and wiring, not the behavior of JavaFX, CSS values, or design details (e.g.,
  colors, proportions, border widths), unless they caused a bug or a rule requires the test.
- Use pixel checks only for drawing logic (e.g., direction, draw order, visibility, repeated cells), with as few
  sample points as possible. Test shared drawing code in the test of its class, not again in each simulation view.
- Test shared code once, not again through each caller or variant.
- When a change affects existing tests, update them, and remove those that it makes redundant, but never to get rid
  of a failing test. Mention other redundant or brittle tests instead of removing them.

## Test Types

- Use JUnit 6 (Jupiter) on the JUnit Platform for automated tests.
- Do not add TestNG, Spock, AssertJ, Mockito, or other test frameworks without prior agreement.
- Name a JUnit test class `<ProductionType>Test`: it tests one top-level production type and lies in the package of
  that type. Do not split a type into several test classes and do not use `@Nested`.
- As an exception, name a test class `<Topic>Test` when it checks a contract across several production types (e.g., the
  statistics of all simulations); it lies in the package of the common abstraction. Tests that essentially check one
  type belong in `<Type>Test`. Skill tests follow "Repository Skill Tests" instead.
- Keep reusable package-local support classes as `*TestSupport`.
- Non-JUnit test-source utilities are allowed only for manual analysis/tuning/debugging; use suffix `Analyzer`,
  `Runner`, `Tuner`, or `Debugger`.

## JUnit Class Shape

- Prefer package-private `final` test classes; use `public` only when required by a tool or shared support API.
- Keep reused constants near the top and helpers before tests when they make test cases easier to scan.
- Use standard lifecycle method names: `setUpBeforeAll()`, `setUpBeforeEach()`, `tearDownAfterEach()`.
- Initialize `AppLogger` in `@BeforeAll` with `AppLogger.initializeForTesting()` when production code under test logs.
- Reset `AppLogger` in `@BeforeEach` with `AppLogger.resetForTesting()` only when a test mutates logger state.
- Add `@Execution(ExecutionMode.SAME_THREAD)` for `AppLogger.initializeForTesting()`, shared JavaFX state or platform
  ordering, mutable static state, or other required sequential execution.

## Test Method Style

- Test method names follow `test<Subject>[<Behavior>[<Condition>]]` in UpperCamelCase; no underscores and no
  `@DisplayName`.
    - `<Subject>` is the exact name of the tested production method, or `Constructor`, so that renames stay searchable.
    - When a production method has a single test method, `test<Subject>` is enough, even if it checks several aspects.
    - When a production method has several test methods, the test of the main case may stay `test<Subject>`; each other
      test adds a `<Behavior>`, a verb phrase such as `Returns...`, `Rejects...`, `Throws...`, `Records...`, or
      `Ignores...`, and, if needed, a `<Condition>` such as `For...`, `When...`, or `With...` (e.g.,
      `testConstructorRejectsNegativeWidth`).
    - `testRecord` is the fixed name for the basic test of a record: canonical constructor and accessors, and
      `toString()` when the record overrides it; "Common Contract Patterns" defines which records have one.
    - `testDeclarationOrder` is the fixed name of the declaration-order test of one enum. An `<Interface>Test` names
      order checks across the constants of its implementing enums freely (e.g., `testConstantsAreSortedByDisplayName`).
    - Tests of a nested type put its simple name before a fixed name (e.g., `testFixedActionDeclarationOrder`).
    - A test of a single constant is named `test<ConstantName>` in UpperCamelCase (e.g., `ORIGIN` -> `testOrigin`); a
      check across all constants of a type describes the contract freely (e.g., `testConstantsUseCssTokenFormat`).
    - When the tested behavior is triggered indirectly (e.g., through a listener), `<Subject>` is the private or
      package-private method that implements the reaction (e.g., `testHandleStartActionRetainsCapturedTimedSettings`).
- Name overload tests `test<Subject>[With<Parameter>][<Behavior>[<Condition>]]`. `With<Parameter>` follows `<Subject>`
  directly and names only the parameter that distinguishes the overload, by role or, if clearer, by type
  (`WithSupplier`, `WithThrowable`); no count such as `OneParameter`. The base overload (the simplest or most common
  signature) may stay unqualified, e.g., `testDebug` and `testDebugWithSupplier`.
- In a topic test, `<Subject>` does not apply: the method name describes the checked contract freely, with the prefix
  `test`.
- Aim for at most about 70 characters per test method name; do not repeat the test class name in the method name and do
  not use historical terms such as `Legacy`.
- Test sources contain no block comments and no line comments. Exceptions: inside a test method body, a line comment
  may precede one or more assertions when it explains something important that is not immediately evident, and a line
  comment may mark a deliberate rule deviation (`java.md`, "Code Style"). Do not comment helpers, fixtures, constants,
  or fields; a better name carries the intent.
- Write one test per behavior, and check related aspects with the same setup in it, grouped with `assertAll(...)`;
  prefer extending an existing test over adding one for a further aspect of the same behavior.
- Write variations of one behavior (inputs, boundaries) as one `@ParameterizedTest` instead of copied test methods.
- Do not write tests that only check what the compiler or `@NullMarked` guarantees (e.g., `assertInstanceOf` on a
  statically typed value, or the implicit `NullPointerException` for `null` passed to a non-null parameter).
- Use plain `assertThrows(...)` for exception contracts, without an `assertNotNull(...)` wrapper and without checks
  of the exception message unless the message is part of the contract (e.g., `FXTestSupport`); use
  `assertDoesNotThrow(...)` only for meaningful valid-operation checks.
- Prefer specific assertions; add assertion messages only when the failure would otherwise be ambiguous.
- Pass the expected value first: `assertEquals(expected, actual)`.
- Use a delta for floating-point comparisons.
- Use `@Disabled("reason")` with a concrete reason.
- Never delete, comment out, disable, or weaken a failing test (looser assertion, larger delta, caught exception) to
  get a green build; find the cause. Ask before a fix changes the behavior of production code.

## Javadoc

- Test classes and test methods normally have no Javadoc; package-local `*TestSupport` classes and private helpers
  have none.
- Shared support classes such as `FXTestSupport` document the class and its public API; manual test utilities follow
  "Manual Test Utilities". This Javadoc follows the tag and style rules of `java.md`.

## Test Data and Helpers

- Create focused helpers for verbose setup, e.g., `createConfig(...)` or `coordinate(...)`.
- Keep helper names aligned with production naming (`create...`, `compute...`, `is...`); never start a
  helper name with `test`.
- Name fixture types `Test<Type>` for a minimal implementation of a production type; `Stub<Type>`, `Counting<Type>`,
  or `Recording<Type>` when the behavior of the test double matters; otherwise a meaningful domain name. Fixture names
  that contain a production type name follow its renames.
- Access members of main classes that are not public through package-private access as `java.md` ("Test Access")
  describes; do not use reflection on private members. Reflection on public members, such as the constants that
  `ConstantTestSupport` checks, is allowed.
- Prefer immutable test data; verify defensive copies and unmodifiable views where they are part of the contract.
- Keep tests deterministic: create `Random` with a fixed seed, do not use `Thread.sleep`, and do not depend on the
  default locale, time zone, or the current time.
- Put test-only nested enums, records, and small fixture types at the bottom of the class.
- Use method-level `@SuppressWarnings("DataFlowIssue")` for intentional null-passing tests and for tests that modify
  an unmodifiable collection on purpose (e.g., `assertThrows(UnsupportedOperationException.class, ...)`), but only
  where IntelliJ reports the inspection; it does not, for example, for `FXCollections.unmodifiableObservableList(..)`.
- Prefix test resources with `test_` (e.g., `css/test_style.css`, `i18n/test_messages_en_US.properties`) so they
  never shadow main resources inside the patched module; prefer main resources when a test does not need special
  content.

## Common Contract Patterns

- Enum tests cover the enum's own contract, in this order: `testDeclarationOrder` only when the type Javadoc
  documents declaration-order semantics, resource-key methods, then enum-specific behavior such as
  `testVertexCount()`. Do not test what the JDK generates for every enum (`values()`, `valueOf(...)`, the number
  of constants).
- Resource-key tests check that each returned key exists in all main resource bundles, not the literal key value;
  use `de.mkalb.etpetssim.testsupport.LocalizationTestSupport.assertKeysInAllBundles(...)`, or
  `assertDescriptorKeysInAllBundles(...)` for the keys of entity descriptor providers.
- Record tests depend on what the record adds to the generated code:
    - A record with a constructor body (compact or explicit canonical) or an override of `toString()`, `equals(Object)`,
      or `hashCode()` has a `testRecord`: the positive constructor case with the stored values, including normalization,
      defensive copies, and accepted boundary values. Rejected arguments are tested in `testConstructorRejects...`, an
      overridden `equals(Object)` or `hashCode()` in its own tests; its own methods are tested as usual.
    - A record with own methods (including static factories and additional constructors) but without a constructor body
      or such an override tests these methods and has no `testRecord`.
    - A pure data carrier without a constructor body, own methods, or overrides has no test of its own; its accessors
      and `toString()` are generated.
    - A private nested record is tested through its enclosing type.
- Test `toDisplayString()` against the exact expected string with `assertEquals`, not with `contains` checks.
- Test constants only for relations between them that the code relies on (e.g., `min < max`, a default within its
  range, a positive random bound), in a test that checks the relation across the constants of the type (e.g.,
  `testRangesAreOrdered`); no test per constant. Relations that other tests already cover (e.g., the defaults of
  a `*Constraints` class through `testIsValidAcceptsDefaultConstraints` of its config) need no test of their own.
- Configuration and factory tests cover the valid defaults and, as parameterized tests, the options and range
  boundaries that the code itself checks.
- When a test class needs many variants of a record with many components (e.g., the `*Config` records), build them
  through a private mutable fixture class `ConfigValues` at the bottom of the class (one field per component,
  initialized with the defaults, and `toConfig()`) and a helper that takes a `Consumer` of it (e.g.,
  `isValidWith(v -> v.fishPercent = FISH_PERCENT_MAX)`), not through helpers with one parameter per component.
- Collection and model tests cover the behavior that the type itself adds (e.g., mutation rejection, defensive copies,
  or empty and sparse cases).
- Test an interface contract shared by several implementations in `<Interface>Test` with `@ParameterizedTest` and
  `@EnumSource` over a package-private fixture enum that creates the implementations; keep implementation-specific
  behavior in `<Implementation>Test`.
- Test the default and static methods of an interface in `<Interface>Test`, using a minimal `Test<Type>` fixture or a
  real implementer, or in the contract test of a sub-interface that covers the whole hierarchy (e.g.,
  `WritableGridModelTest`); interfaces without default or static methods (markers, pure contracts) need no test of
  their own.
- CLI, localization, and resource tests cover accepted variants and the handling of invalid input and missing keys,
  without relying on unrelated full text.

## JavaFX Tests

- Use `de.mkalb.etpetssim.testsupport.FXTestSupport` and call `FXTestSupport.ensureStarted()` once in `@BeforeAll`.
- Create and mutate JavaFX components via `FXTestSupport.runAndWait(...)`; use the timeout overload only when needed.
- Use `FXTestSupport.supplyAndWait(...)` to create a JavaFX object on the FX thread and return it for assertions on the
  calling thread.
- Throwables (including `AssertionError`) thrown inside `runAndWait`/`supplyAndWait` propagate to the calling thread, so
  assertions may be placed inside the runnable or made on returned values.

## Repository Skill Tests

- Put all automated tests for repository skills under
  `app/src/test/java/de/mkalb/etpetssim/skills` in the `de.mkalb.etpetssim.skills` package and annotate each test class
  with `@Tag("skill")`.
- `app:skillTest` discovers every test class tagged `skill`; adding tests for another skill must not require changes to
  the Gradle configuration.
- Run skills that read or modify repository-shaped files against fixtures under `@TempDir`; never use production files
  as mutable test input.
- For command-style skills, assert the exit code and stable output fragments or exact output. For modifying modes,
  also assert exact resulting bytes, unchanged input on failure, and idempotence where applicable.
- Give spawned processes a bounded timeout and ensure they and their descendants are terminated during cleanup.

## Manual Test Utilities

- Make non-JUnit utility classes `public final` only when they are intended for IDE/manual launch; otherwise
  package-private is enough.
- Start a utility with `app:testUtility "-PutilityClass=<fully qualified class name>"`. It runs in the repository root
  with the modules and the headless JavaFX platform of `app:test`.
- Use a private constructor and `static void main()` without `String[] args`. Only a utility with parameters uses
  `static void main(String[] args)`; pass them in the form `--key=value` with the option `--args` of
  `app:testUtility` (e.g., `--args="--simulation=wator --seed=1 --steps=300"`).
- End a utility that uses JavaFX with `Platform.exit()`, and with a non-zero exit code after an error, because the
  JavaFX thread otherwise keeps the process running.
- Do not add JUnit annotations.
- Set `Locale.setDefault(Locale.ROOT)` at the start of `main()`.
- Prefer `System.out.printf(Locale.ROOT, ...)` for formatted output and stable columns.
- Document purpose and manual usage in class Javadoc and document `main()`; keep computation helpers private and
  deterministic.

## Organization

- Preserve nearby test ordering and naming conventions when editing existing tests.
- Recommended order of test methods: constructor tests (including `testRecord`) first, then the tests of the
  production methods in their declaration order (see `java.md`, "Code Style"), with all tests of a method next to each
  other. Enum tests keep the order given in "Common Contract Patterns"; topic tests are free in their order.
