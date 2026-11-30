package com.comp2042;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles menu actions, display options and creation of a new game with a fixed logical grid.
 */
public class MainMenuController {

    /** Creates the FXML menu controller. */
    public MainMenuController() {
    }

    /** Configured power up. */
    private static final boolean POWER_UP = true;
    /** Configured difficulty. */
    private static final char DIFFICULTY = 'N';
    /** Configured windowed mode. */
    private static final String WINDOWED_MODE = "Windowed";
    /** Configured fullscreen mode. */
    private static final String FULLSCREEN_MODE = "Fullscreen";

    /** Stores game scene for this component. */
    private Scene gameScene;
    /** Stores display mode choice for this component. */
    @FXML
    private ComboBox<String> displayModeChoice;
    /** Stores main menu panel for this component. */
    @FXML
    private VBox mainMenuPanel;
    /** Stores options panel for this component. */
    @FXML
    private VBox optionsPanel;
    /** Text control for display mode status. */
    @FXML
    private Label displayModeStatus;

    /** Tracks applied fullscreen. */
    private boolean appliedFullscreen = true;

    /** Stores snek for this component. */
    private Snake snek;
    /** Stores obstacle for this component. */
    private Obstacle obstacle;
    /** Stores coins for this component. */
    private List<Coin> coins;
    /** Stores game view for this component. */
    private GameView gameView;

    /** Stores view manager for this component. */
    private ViewManager viewManager = Main.getViewManager();

    /**
     * Initializes the FXML display choice, menu scale and applied-mode label.
     */
    @FXML
    private void initialize() {
        displayModeChoice.getItems().setAll(WINDOWED_MODE, FULLSCREEN_MODE);
        appliedFullscreen = viewManager.isFullscreenMode();
        displayModeChoice.setValue(appliedFullscreen ? FULLSCREEN_MODE : WINDOWED_MODE);
        updateMenuScale();
        updateDisplayModeStatus();
    }

    /**
     * Shows options with the currently applied display mode selected.
     */
    @FXML
    private void handleOpenOptions() {
        appliedFullscreen = viewManager.isFullscreenMode();
        updateMenuScale();
        updateDisplayModeStatus();
        mainMenuPanel.setVisible(false);
        mainMenuPanel.setManaged(false);
        optionsPanel.setVisible(true);
        optionsPanel.setManaged(true);
        displayModeChoice.setValue(appliedFullscreen ? FULLSCREEN_MODE : WINDOWED_MODE);
    }

    /**
     * Returns from options to the main menu panel.
     */
    @FXML
    private void handleBackToMenu() {
        showMainMenu();
    }

    /**
     * Applies the selected display mode and updates menu scaling and status.
     */
    @FXML
    private void handleApplyOptions() {
        appliedFullscreen = FULLSCREEN_MODE.equals(displayModeChoice.getValue());
        viewManager.applyDisplayMode(appliedFullscreen);
        updateMenuScale();
        updateDisplayModeStatus();
    }

    /**
     * Scales both menu panels to the active display dimensions.
     */
    private void updateMenuScale() {
        Rectangle2D screen = appliedFullscreen
                ? Screen.getPrimary().getBounds()
                : Screen.getPrimary().getVisualBounds();
        double viewportFraction = appliedFullscreen ? 1.0 : GameDimensions.WINDOWED_SCREEN_FRACTION;
        double scale = DisplayScale.mainMenuScale(
                screen.getWidth() * viewportFraction,
                screen.getHeight() * viewportFraction);
        mainMenuPanel.setScaleX(scale);
        mainMenuPanel.setScaleY(scale);
        optionsPanel.setScaleX(scale);
        optionsPanel.setScaleY(scale);
    }

    /**
     * Updates the label describing the applied display mode.
     */
    private void updateDisplayModeStatus() {
        if (displayModeStatus != null) {
            displayModeStatus.setText(appliedFullscreen
                    ? "Applied: Fullscreen"
                    : "Applied: Windowed (large screen-scaled window)");
        }
    }

    /**
     * Shows the main menu panel and hides options.
     */
    private void showMainMenu() {
        optionsPanel.setVisible(false);
        optionsPanel.setManaged(false);
        mainMenuPanel.setVisible(true);
        mainMenuPanel.setManaged(true);
    }

    /**
     * Requests JavaFX application shutdown.
     */
    @FXML
    private void handleExitGame() {
        Platform.exit();
    }

    /**
     * Creates a new run and applies the remembered display mode.
     */
    public void handleStart() {
        Stage gameStage = viewManager.getPrimaryStage();
        appliedFullscreen = viewManager.isFullscreenMode();
        showMainMenu();
        launchSnake(gameStage);
        gameView.scaleToFullscreen(appliedFullscreen,
                gameStage, obstacle, snek, coins);
    }

    /**
     * Builds the models, controller, view and fixed logical viewport, then connects input and button handlers.
     * @param gameStage game stage
     */
    private void launchSnake(Stage gameStage) {
        GameDimensions.Grid grid = GameDimensions.gameGrid();
        Game game = new Game(grid.columns(), grid.rows(), POWER_UP, DIFFICULTY, grid.cellSize());
        obstacle = new Obstacle(game.getWidth(), game.getHeight());
        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        gameView = new GameView(game);
        GameController controller = new GameController(snek, coins, game, gameView, obstacle, gameStage);

        gameScene = viewManager.getMainScene();

        gameScene.setOnKeyPressed(controller::handle);
        gameScene.setOnKeyReleased(controller::handleKeyReleased);

        gameView.makeScene(snek, coins);
        gameView.restartButton.setOnAction(event -> controller.restart());
        gameView.resumeButton.setOnAction(event -> controller.resumeGame());
        gameView.pauseRestartButton.setOnAction(event -> controller.restart());
        gameView.exitToMenuButton.setOnAction(event -> controller.exitToMenu());
        gameView.gameOverRestartButton.setOnAction(event -> controller.restart());
        gameView.gameOverExitButton.setOnAction(event -> controller.exitToMenu());
        gameView.shopContinueButton.setOnAction(event -> controller.continueFromShop());
        gameView.shopBackButton.setOnAction(event -> controller.continueFromShop());
        gameView.shopRefreshButton.setOnAction(event -> controller.refreshShop());
        gameView.setShopSkillPurchaseHandler(controller::purchaseShopSkill);
        var gameLayout = gameView.createGameLayout();
        var viewport = new GameViewport(gameLayout);
        viewport.addEventFilter(KeyEvent.KEY_PRESSED, controller::filterMovementKey);
        controller.initializeOwnedSkills();
        viewManager.showGameView(viewport);
    }

    /**
     * Returns this menu controller's shared view manager.
     * @return this menu controller's shared view manager
     */
    public ViewManager getViewManager() {
        return viewManager;
    }

    /**
     * Returns the legacy full-screen grid column estimate; gameplay uses the fixed design grid instead.
     * @return the legacy full-screen grid column estimate; gameplay uses the fixed design grid instead
     */
    public static int getxValue() {
        return GameDimensions.forFullscreen(Screen.getPrimary().getBounds().getWidth(),
                Screen.getPrimary().getBounds().getHeight()).columns();
    }

    /**
     * Returns the legacy full-screen grid row estimate; gameplay uses the fixed design grid instead.
     * @return the legacy full-screen grid row estimate; gameplay uses the fixed design grid instead
     */
    public static int getyValue() {
        return GameDimensions.forFullscreen(Screen.getPrimary().getBounds().getWidth(),
                Screen.getPrimary().getBounds().getHeight()).rows();
    }
}
