package de.mkalb.etpetssim;

import de.mkalb.etpetssim.core.AppArgs;
import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalization.CountryLocale;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppRepository;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.core.AppSettings;
import de.mkalb.etpetssim.simulations.core.SimulationFactory;
import de.mkalb.etpetssim.simulations.core.SimulationScreen;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.SimulationType;
import de.mkalb.etpetssim.ui.AboutDialog;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import de.mkalb.etpetssim.ui.ImageResources;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import de.mkalb.etpetssim.ui.UnexpectedErrorDialog;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Main JavaFX {@link Application} implementation.
 *
 * <p>Creates the primary stage content, switches between the start screen and the simulations,
 * and coordinates startup and shutdown behavior. Command-line parsing, logging,
 * and localization are initialized by {@link EtpetssimLauncher} before launch.
 */
public final class EtpetssimApplication extends Application {

    /**
     * Resource paths of the application icons, which are set on the primary stage and the dialogs.
     *
     * <p>The sizes cover the small and large window icons for display scaling from 100% to 200% (16x16 to 64x64
     * pixels), plus 128x128 pixels.
     */
    private static final String[] APP_ICON_PATHS = {
            "etpetssim16.png",
            "etpetssim20.png",
            "etpetssim24.png",
            "etpetssim32.png",
            "etpetssim40.png",
            "etpetssim48.png",
            "etpetssim64.png",
            "etpetssim128.png"
    };
    private static final String SIMULATION_DOCS_PATH = "docs/simulations/";
    private static final double FALLBACK_WINDOW_DECORATION_WIDTH = 16.0d;
    private static final double FALLBACK_WINDOW_DECORATION_HEIGHT = 39.0d;
    private static final double DEFAULT_WINDOW_MARGIN = 8.0d;
    private static final double MIN_WINDOW_WIDTH = 960.0d;
    private static final double MIN_WINDOW_HEIGHT = 600.0d;
    /**
     * Change of the window size in pixels that is ignored, because display scaling may round the size of the stage.
     */
    private static final double WINDOW_SIZE_TOLERANCE = 1.0d;
    private static final long TERMINATION_TIMEOUT_SECONDS = 5L;

    private final List<SimulationShutdownHandle> pendingShutdownHandles = new ArrayList<>();
    private List<Image> appIcons = List.of();
    private @Nullable SimulationScreen currentSimulationScreen;
    private boolean terminationAwaited;

    /**
     * Resolves the URL of the manual of a simulation in the version of the running application.
     *
     * @param simulationType simulation type whose manual is linked
     * @return an {@link Optional} containing the URL, or empty if the simulation has no manual
     */
    static Optional<String> resolveManualUrl(SimulationType simulationType) {
        return simulationType.docFileName()
                .map(docFileName -> AppRepository.resolveFileUrl(SIMULATION_DOCS_PATH + docFileName));
    }

    /**
     * Computes the bounds of the window for new content.
     *
     * <p>The window never shrinks, except to fit into the visual bounds. If its size changes, it keeps its center and
     * is moved only as far as necessary to stay within the visual bounds; otherwise, the current bounds are returned
     * unchanged, even if they are partly outside the visual bounds. A change of at most
     * {@value #WINDOW_SIZE_TOLERANCE} pixels in width and height does not count as a change of the size.
     *
     * @param currentBounds  current bounds of the window including the decoration
     * @param requiredWidth  width required by the content including the decoration
     * @param requiredHeight height required by the content including the decoration
     * @param visualBounds   visual bounds of the screen that contains the window
     * @return new bounds of the window including the decoration
     */
    @SuppressWarnings("MathClampMigration")
    static Rectangle2D computeWindowBounds(Rectangle2D currentBounds, double requiredWidth, double requiredHeight,
                                           Rectangle2D visualBounds) {
        // Not Math.clamp, which rejects a lower limit above the upper one: the current or required size may exceed the
        // visual bounds, and rounding may put the upper limit of the position slightly below the lower one
        double width = Math.min(Math.max(currentBounds.getWidth(), requiredWidth), visualBounds.getWidth());
        double height = Math.min(Math.max(currentBounds.getHeight(), requiredHeight), visualBounds.getHeight());
        if ((Math.abs(width - currentBounds.getWidth()) <= WINDOW_SIZE_TOLERANCE)
                && (Math.abs(height - currentBounds.getHeight()) <= WINDOW_SIZE_TOLERANCE)) {
            return currentBounds;
        }

        double centeredX = currentBounds.getMinX() + ((currentBounds.getWidth() - width) / 2.0d);
        double centeredY = currentBounds.getMinY() + ((currentBounds.getHeight() - height) / 2.0d);
        return new Rectangle2D(
                Math.max(visualBounds.getMinX(), Math.min(centeredX, visualBounds.getMaxX() - width)),
                Math.max(visualBounds.getMinY(), Math.min(centeredY, visualBounds.getMaxY() - height)),
                width,
                height);
    }

    /**
     * Resolves the initial simulation type from parsed arguments, restricted to implemented simulations.
     *
     * <p>An unknown simulation argument is ignored with a warning.
     *
     * @param arguments parsed application arguments
     * @return an {@link Optional} containing the matching simulation type, or empty if none matches
     */
    private static Optional<SimulationType> resolveSimulationType(AppArgs arguments) {
        Optional<String> simulationArgument = arguments.getValue(AppArgs.Key.SIMULATION);
        Optional<SimulationType> simulationType = simulationArgument.flatMap(SimulationType::fromCliArgument);
        if (simulationArgument.isPresent() && simulationType.isEmpty()) {
            AppLogger.warnf("EtpetssimApplication: Ignoring unsupported simulation argument: '%s'",
                    simulationArgument.get());
        }
        return simulationType;
    }

    /**
     * Resolves the screen containing the stage center point, with the primary screen as a fallback.
     *
     * @param stage stage to evaluate
     * @return matching screen, or the primary screen if none matches
     */
    private static Screen resolveScreenContainingStage(Stage stage) {
        double cx = stage.getX() + (stage.getWidth() / 2.0d);
        double cy = stage.getY() + (stage.getHeight() / 2.0d);

        for (Screen screen : Screen.getScreens()) {
            if (screen.getBounds().contains(cx, cy)) {
                return screen;
            }
        }
        return Screen.getPrimary();
    }

    /**
     * Creates the header shown above the main region of the start screen or a simulation.
     *
     * @param logo      logo to the left of the titles, or {@code null} for none
     * @param title     title of the header
     * @param subtitle  subtitle below the title, or {@code null} for none
     * @param linkNodes links and controls shown from top to bottom in the right column of the header
     * @return header node containing the logo, the titles, and the link column
     */
    private static Node createHeaderNode(@Nullable Node logo, String title, @Nullable String subtitle,
                                         List<Node> linkNodes) {
        VBox titleBox = new VBox(FXComponentFactory.createLabel(title, FXStyleClasses.HEADER_TITLE_LABEL));

        if (subtitle != null) {
            titleBox.getChildren().add(FXComponentFactory.createLabel(subtitle, FXStyleClasses.HEADER_SUBTITLE_LABEL));
        }

        Region titleRegion = titleBox;
        if (logo != null) {
            HBox logoBox = FXComponentFactory.createHBox(FXStyleClasses.HEADER_LOGO_HBOX);
            logoBox.getChildren().addAll(logo, titleBox);
            titleRegion = logoBox;
        }

        VBox linkBox = new VBox();
        linkBox.setAlignment(Pos.TOP_RIGHT);
        linkBox.getChildren().addAll(linkNodes);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerBox = new HBox(titleRegion, spacer, linkBox);
        headerBox.getStyleClass().add(FXStyleClasses.HEADER_HBOX);

        return headerBox;
    }

    private static Hyperlink createHeaderLink(String text, String tooltip, Runnable action) {
        Hyperlink link = new Hyperlink(text);
        link.setTooltip(new Tooltip(tooltip));
        link.getStyleClass().add(FXStyleClasses.HEADER_URL_HYPERLINK);
        link.setOnAction(_ -> action.run());
        return link;
    }

    /**
     * Starts the JavaFX application.
     *
     * <p>Loads the application icons and installs uncaught-exception handling that logs the exception and shows it in
     * an {@link UnexpectedErrorDialog}. Resolves the requested simulation type and registers the shutdown of the
     * current simulation on a close request. Shows the primary stage with that simulation, or with the start screen if
     * no valid simulation argument is given.
     *
     * @param primaryStage primary stage created by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        updateStageIcons(primaryStage);
        UnexpectedErrorDialog unexpectedErrorDialog = new UnexpectedErrorDialog(appIcons);
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            AppLogger.errorf(throwable, "EtpetssimApplication: Uncaught exception in thread: %s", thread.getName());
            Platform.runLater(() -> unexpectedErrorDialog.handleUncaughtException(throwable));
        });

        AppArgs arguments = new AppArgs(getParameters().getRaw().toArray(String[]::new));
        Optional<SimulationType> type = resolveSimulationType(arguments);

        primaryStage.setOnCloseRequest(_ -> shutdownCurrentSimulation());
        if (type.isPresent()) {
            AppLogger.infof("EtpetssimApplication: Starting with simulation type: %s", type.get().name());
            switchToSimulation(primaryStage, type.get());
        } else {
            AppLogger.info("EtpetssimApplication: Starting with start screen");
            switchToStartScreen(primaryStage);
        }
        primaryStage.show();
        AppLogger.info("EtpetssimApplication: Started and showed primary stage");
    }

    /**
     * Stops the application.
     *
     * <p>Shuts down the current simulation, waits at most {@value #TERMINATION_TIMEOUT_SECONDS} seconds in total for
     * all pending simulation terminations, and shuts down logging.
     */
    @Override
    public void stop() {
        AppLogger.info("EtpetssimApplication: Shutting down");
        shutdownCurrentSimulation();
        awaitPendingTerminations();
        AppLogger.shutdown();
    }

    /**
     * Sets the active simulation screen without shutting down the previous one;
     * {@link #switchToSimulation(Stage, SimulationType)} shuts it down first.
     *
     * @param simulationScreen simulation screen shown on the primary stage
     */
    void setCurrentSimulationScreen(SimulationScreen simulationScreen) {
        currentSimulationScreen = simulationScreen;
    }

    /**
     * Shuts down the currently active simulation screen, if one exists.
     *
     * <p>The screen reference is cleared before invoking simulation shutdown so
     * repeated lifecycle paths, such as close request followed by {@link #stop()},
     * cannot shut down the same screen twice.
     */
    void shutdownCurrentSimulation() {
        SimulationScreen simulationScreen = currentSimulationScreen;
        if (simulationScreen == null) {
            return;
        }

        currentSimulationScreen = null;
        try {
            AppLogger.infof("EtpetssimApplication: Shutting down simulation: %s",
                    simulationScreen.simulationType());
            simulationScreen.region().setDisable(true);
            pendingShutdownHandles.add(simulationScreen.simulationMainView().shutdownSimulation());
        } catch (RuntimeException e) {
            AppLogger.errorf(e, "EtpetssimApplication: Failed to shut down simulation: %s",
                    simulationScreen.simulationType());
        }
    }

    /**
     * Creates the header row with the links to the manual and the Wikipedia article of a simulation.
     *
     * @param simulationType simulation type whose documents are linked
     * @return an {@link Optional} containing the row with the available links, or empty if there are none
     */
    Optional<HBox> createDocumentLinkRow(SimulationType simulationType) {
        HBox linkRow = FXComponentFactory.createHBox(FXStyleClasses.HEADER_LINK_HBOX);
        resolveManualUrl(simulationType)
                .ifPresent(url -> linkRow.getChildren().add(createDocumentLink(
                        AppLocalization.getText(AppLocalizationKeys.HEADER_MANUAL_LINK),
                        AppLocalization.getText(AppLocalizationKeys.HEADER_MANUAL_TOOLTIP),
                        url)));
        simulationType.uri()
                .ifPresent(uri -> linkRow.getChildren().add(createDocumentLink(
                        AppLocalization.getText(AppLocalizationKeys.HEADER_WIKIPEDIA_LINK),
                        uri.toString(),
                        uri.toString())));
        return linkRow.getChildren().isEmpty() ? Optional.empty() : Optional.of(linkRow);
    }

    /**
     * Loads the application icons, keeps them for the dialogs, and applies them to a stage.
     *
     * @param stage stage to update
     */
    private void updateStageIcons(Stage stage) {
        appIcons = ImageResources.getImages(APP_ICON_PATHS);
        if (appIcons.isEmpty()) {
            AppLogger.error("EtpetssimApplication: Failed to load application icons");
        } else {
            stage.getIcons().addAll(appIcons);
        }
    }

    /**
     * Switches the primary stage to the start screen.
     *
     * <p>The current simulation is shut down and the stage content is replaced by the start screen; no simulation is
     * active afterward. The window title is the start screen title alone, because it already names the application.
     *
     * @param stage primary application stage
     */
    private void switchToStartScreen(Stage stage) {
        AppLogger.info("EtpetssimApplication: Switching to start screen");
        shutdownCurrentSimulation();

        String title = AppLocalization.getText(AppLocalizationKeys.START_TITLE);
        Node headerNode = createHeaderNode(FXComponentFactory.createLogoView(appIcons).orElse(null),
                title,
                AppLocalization.getOptionalText(AppLocalizationKeys.START_SUBTITLE).orElse(null),
                List.of(createLanguageSelectionNode(stage), createAboutLink()));
        Region mainRegion = StartScreen.createRegion(simulationType -> switchToSimulation(stage, simulationType));
        setStageContent(stage, headerNode, mainRegion, null, title);
    }

    /**
     * Switches the primary stage to a simulation.
     *
     * <p>The current simulation is shut down, a new simulation screen is created and becomes the active one, and the
     * stage content is replaced by the header and the region of the simulation.
     *
     * @param stage          primary application stage
     * @param simulationType simulation type to display
     */
    private void switchToSimulation(Stage stage, SimulationType simulationType) {
        AppLogger.infof("EtpetssimApplication: Switching to simulation: %s", simulationType);
        shutdownCurrentSimulation();

        var simulationScreen = SimulationFactory.createScreen(simulationType);
        setCurrentSimulationScreen(simulationScreen);

        List<Node> linkNodes = new ArrayList<>();
        linkNodes.add(createHeaderLink(AppLocalization.getText(AppLocalizationKeys.HEADER_STARTSCREEN_LINK),
                AppLocalization.getText(AppLocalizationKeys.HEADER_STARTSCREEN_TOOLTIP),
                () -> switchToStartScreen(stage)));
        linkNodes.add(createAboutLink());
        createDocumentLinkRow(simulationType).ifPresent(linkNodes::add);

        String title = simulationType.title();
        Node headerNode = createHeaderNode(null, title, simulationType.subtitle().orElse(null), linkNodes);
        setStageContent(stage, headerNode, simulationScreen.region(), simulationType.cssUrl().orElse(null),
                AppLocalization.getFormattedText(AppLocalizationKeys.WINDOW_TITLE, title));
    }

    /**
     * Activates the selected locale, saves it as application setting, and rebuilds the start screen in the new
     * language.
     *
     * @param stage         primary application stage
     * @param countryLocale the selected locale, which differs from the active one
     */
    private void handleLanguageSelection(Stage stage, CountryLocale countryLocale) {
        AppLocalization.setLocale(countryLocale);
        Locale.setDefault(AppLocalization.locale());
        AppSettings.writeLocale(countryLocale);
        switchToStartScreen(stage);
    }

    /**
     * Replaces the scene root of the stage by the header and the main region, and updates the stylesheets, the window
     * title, and the stage layout.
     *
     * @param stage       primary application stage
     * @param headerNode  header shown above the main region
     * @param mainRegion  main region, which grows vertically
     * @param cssUrl      URL of the stylesheet added after the common one, or {@code null} for none
     * @param windowTitle title of the window
     */
    private void setStageContent(Stage stage, Node headerNode, Region mainRegion, @Nullable String cssUrl,
                                 String windowTitle) {
        VBox root = new VBox(headerNode, mainRegion);
        root.getStyleClass().add(FXStyleClasses.APP_VBOX);
        VBox.setVgrow(mainRegion, Priority.ALWAYS);
        root.setDisable(true); // Disable first until fully initialized later

        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root);
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }

        // Add the common stylesheet first and then the specific one
        List<String> styles = new ArrayList<>();
        AppResources.getCssUrl("scene.css").ifPresent(styles::add);
        if (cssUrl != null) {
            styles.add(cssUrl);
        }
        scene.getStylesheets().setAll(styles);

        stage.setTitle(windowTitle);

        // Adjust stage size and position to fit the screen. Run later to ensure layout is calculated.
        Platform.runLater(() -> adjustStageLayoutToScreen(stage, root));
    }

    /**
     * Waits for the pending simulation terminations, at most once per application.
     *
     * <p>All terminations share one timeout budget of {@value #TERMINATION_TIMEOUT_SECONDS} seconds; a termination
     * that does not complete in time is forced with {@link SimulationShutdownHandle#shutdownNow()}. If the waiting
     * thread is interrupted, all pending terminations are forced and the interrupted status is restored.
     */
    private void awaitPendingTerminations() {
        if (terminationAwaited) {
            return;
        }
        terminationAwaited = true;

        long deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(TERMINATION_TIMEOUT_SECONDS);
        boolean interrupted = false;
        for (SimulationShutdownHandle shutdownHandle : pendingShutdownHandles) {
            long remainingNanos = deadlineNanos - System.nanoTime();
            try {
                if ((remainingNanos <= 0L)
                        || !shutdownHandle.awaitTermination(remainingNanos, TimeUnit.NANOSECONDS)) {
                    AppLogger.warn("EtpetssimApplication: Simulation did not terminate within shutdown timeout");
                    shutdownHandle.shutdownNow();
                }
            } catch (InterruptedException e) {
                AppLogger.warn("EtpetssimApplication: Interrupted while waiting for simulation terminations");
                interrupted = true;
                pendingShutdownHandles.forEach(SimulationShutdownHandle::shutdownNow);
                break;
            }
        }
        pendingShutdownHandles.clear();
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Adjusts stage size and position to its content and the current screen's visual bounds.
     *
     * <p>Iconified stages are left unchanged, full-screen stages adopt the visual bounds, and maximized stages are
     * maximized again. A normal stage keeps its size and position if its content fits; otherwise, it grows around its
     * center and is moved only as far as necessary to stay within the visual bounds. It shrinks only if it exceeds the
     * visual bounds. The minimum size of a stage that is not iconified is set to 960x600 pixels including the
     * decoration, or to the visual bounds where these are smaller.
     *
     * <p>Intended to run from {@link Platform#runLater(Runnable)} after
     * JavaFX has completed the initial layout pass.
     *
     * @param stage stage to adjust
     * @param root  scene root associated with the stage
     */
    private void adjustStageLayoutToScreen(Stage stage, Region root) {
        if (stage.isIconified()) {
            root.setDisable(false); // Enable now. No adjustments needed.

            AppLogger.info("EtpetssimApplication: Stage is minimized, layout not adjusted");
            return;
        }

        // Read the bounds and the decoration first, because setting the minimum size may already resize the stage
        Rectangle2D currentBounds = new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
        double decoWidth = Math.max(0, stage.getWidth() - stage.getScene().getWidth());
        double decoHeight = Math.max(0, stage.getHeight() - stage.getScene().getHeight());

        Screen screen = resolveScreenContainingStage(stage);
        Rectangle2D visualBounds = screen.getVisualBounds();
        AppLogger.infof("EtpetssimApplication: Using visual bounds of screen: %s", visualBounds);

        stage.setMinWidth(Math.min(MIN_WINDOW_WIDTH, visualBounds.getWidth()));
        stage.setMinHeight(Math.min(MIN_WINDOW_HEIGHT, visualBounds.getHeight()));

        if (stage.isFullScreen()) {
            root.setMaxWidth(visualBounds.getWidth());
            root.setMaxHeight(visualBounds.getHeight());

            // Stabilize layout calculations
            root.applyCss();
            root.layout();

            root.setDisable(false); // Enable now after all adjustments are done

            AppLogger.info("EtpetssimApplication: Stage is full screen, root size limited to visual bounds");
            return;
        }

        // Stabilize layout calculations
        root.applyCss();
        root.layout();

        if (stage.isMaximized()) {
            // First un-maximize the stage, so we can resize/relocate it
            stage.setMaximized(false);

            stage.setX(visualBounds.getMinX());
            stage.setY(visualBounds.getMinY());
            stage.setWidth(visualBounds.getWidth());
            stage.setHeight(visualBounds.getHeight());

            // Stabilize layout calculations another time after changing size/position
            root.applyCss();
            root.layout();

            // Re-maximize the stage one step later to ensure proper maximized state
            Platform.runLater(() -> {
                // Important: Set only maximized, do NOT set size/position again here!
                stage.setMaximized(true);
                root.setDisable(false); // Enable now after all adjustments are done

                AppLogger.info("EtpetssimApplication: Stage maximized to visual bounds");
            });
        } else {
            double prefWidth = Math.max(0, root.prefWidth(-1));
            double prefHeight = Math.max(0, root.prefHeight(-1));

            if ((decoWidth == 0) || (decoHeight == 0)) {
                decoWidth = FALLBACK_WINDOW_DECORATION_WIDTH;
                decoHeight = FALLBACK_WINDOW_DECORATION_HEIGHT;
            }

            // Limit root max size to visual bounds minus decoration and margin
            root.setMaxWidth(visualBounds.getWidth() - decoWidth - DEFAULT_WINDOW_MARGIN);
            root.setMaxHeight(visualBounds.getHeight() - decoHeight - DEFAULT_WINDOW_MARGIN);

            // Stabilize layout calculations another time after changing max sizes
            root.applyCss();
            root.layout();

            stage.setMaxWidth(visualBounds.getWidth());
            stage.setMaxHeight(visualBounds.getHeight());

            Rectangle2D newBounds = computeWindowBounds(currentBounds,
                    Math.max(prefWidth + decoWidth + DEFAULT_WINDOW_MARGIN, stage.getMinWidth()),
                    Math.max(prefHeight + decoHeight + DEFAULT_WINDOW_MARGIN, stage.getMinHeight()),
                    visualBounds);
            if (!newBounds.equals(currentBounds)) {
                stage.setWidth(newBounds.getWidth());
                stage.setHeight(newBounds.getHeight());
                stage.setX(newBounds.getMinX());
                stage.setY(newBounds.getMinY());
            }

            root.setDisable(false); // Enable now after all adjustments are done

            AppLogger.infof(
                    "EtpetssimApplication: Stage adjusted to size: %.1fx%.1f at position: (%.1f, %.1f)",
                    stage.getWidth(),
                    stage.getHeight(),
                    stage.getX(),
                    stage.getY());
        }
    }

    private Hyperlink createDocumentLink(String text, String tooltip, String url) {
        return createHeaderLink(text, tooltip, () -> getHostServices().showDocument(url));
    }

    private Hyperlink createAboutLink() {
        return createHeaderLink(AppLocalization.getText(AppLocalizationKeys.HEADER_ABOUT_LINK),
                AppLocalization.getText(AppLocalizationKeys.HEADER_ABOUT_TOOLTIP),
                () -> new AboutDialog(appIcons, getHostServices()).show());
    }

    /**
     * Creates the language selection of the start screen header.
     *
     * <p>Selecting another language than the active one activates and saves it and rebuilds the start screen.
     *
     * @param stage primary application stage
     * @return node containing the label and the combo box of the language selection
     */
    private Node createLanguageSelectionNode(Stage stage) {
        var languageControl = FXComponentFactory.createLabeledChoiceComboBox(
                createLanguageChoiceProperty(stage),
                AppLocalization.getText(AppLocalizationKeys.START_LANGUAGE_LABEL),
                AppLocalization.getText(AppLocalizationKeys.START_LANGUAGE_TOOLTIP),
                FXStyleClasses.HEADER_LANGUAGE_COMBOBOX);
        HBox languageBox = new HBox(languageControl.label(), languageControl.controlRegion());
        languageBox.getStyleClass().add(FXStyleClasses.HEADER_LANGUAGE_HBOX);
        return languageBox;
    }

    private InputChoiceProperty<CountryLocale> createLanguageChoiceProperty(Stage stage) {
        Locale activeLocale = AppLocalization.locale();
        CountryLocale activeCountryLocale = AppLocalization.supportedLocales().stream()
                .filter(countryLocale -> countryLocale.countryLocale().equals(activeLocale))
                .findFirst()
                .orElseThrow();
        InputChoiceProperty<CountryLocale> languageProperty = InputChoiceProperty.ofList(activeCountryLocale,
                AppLocalization.supportedLocales(),
                countryLocale -> countryLocale.displayName() + " [" + countryLocale.localeCode() + "]");
        languageProperty.property().addListener((_, _, newLocale) -> handleLanguageSelection(stage, newLocale));
        return languageProperty;
    }

}
