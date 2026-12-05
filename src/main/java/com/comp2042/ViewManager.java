package com.comp2042;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.geometry.Rectangle2D;
import javafx.stage.Stage;
import javafx.stage.Screen;

import java.io.IOException;

/**
 * Owns the application stage and scene, switching views while preserving the selected display mode.
 */
public class ViewManager {

    /** Stores primary stage for this component. */
    private final Stage primaryStage;
    /** Stores root for this component. */
    private Parent root;
    /** Stores main menu root for this component. */
    private Parent mainMenuRoot;
    /** Stores main menu scene for this component. */
    private Scene mainMenuScene;
    /** Tracks fullscreen mode. */
    private boolean fullscreenMode = true;

    /** Cached snake logo artwork or sprite view. */
    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Creates a new ViewManager instance.
     * @param primaryStage shared JavaFX application stage
     */
    public ViewManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * Loads the menu FXML, creates the shared scene and shows the stage in the selected display mode.
     */
    public void initalizeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        mainMenuRoot = root;
        mainMenuScene = new Scene(mainMenuRoot);
        primaryStage.setScene(mainMenuScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.setFullScreenExitHint("");
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        primaryStage.setFullScreen(fullscreenMode);
        primaryStage.show();
    }

    /**
     * Returns the shared application stage.
     * @return the shared application stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Leaves full screen and centres a window sized to eighty percent of the primary screen visual bounds.
     */
    public void setWindowedStageSize() {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        if (primaryStage.isFullScreen()) {
            primaryStage.setFullScreen(false);
        }
        primaryStage.setWidth(bounds.getWidth() * GameDimensions.WINDOWED_SCREEN_FRACTION);
        primaryStage.setHeight(bounds.getHeight() * GameDimensions.WINDOWED_SCREEN_FRACTION);
        primaryStage.centerOnScreen();
    }

    /**
     * Applies and remembers the requested full-screen or windowed mode.
     * @param fullScreen whether full-screen display is requested
     */
    public void applyDisplayMode(boolean fullScreen) {
        fullscreenMode = fullScreen;
        if (primaryStage.isFullScreen() != fullScreen) {
            primaryStage.setFullScreen(fullScreen);
        }
        if (!fullScreen) {
            setWindowedStageSize();
        }
    }

    /**
     * Returns the remembered display mode.
     * @return the remembered display mode
     */
    public boolean isFullscreenMode() {
        return fullscreenMode;
    }

    /**
     * Returns the shared scene used by both menu and game.
     * @return the shared scene used by both menu and game
     */
    public Scene getMainScene() {
        return mainMenuScene;
    }

    /**
     * Replaces the scene root with gameplay while preserving display mode.
     * @param gameRoot gameplay root to display in the shared scene
     */
    public void showGameView(Parent gameRoot) {
        mainMenuScene.setRoot(gameRoot);
        applyDisplayMode(fullscreenMode);
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    /**
     * Restores the menu root, clears scene key handlers and reapplies display mode.
     */
    public void showMainMenu() {
        if (mainMenuScene != null) {
            mainMenuScene.setRoot(mainMenuRoot);
            mainMenuScene.setOnKeyPressed(null);
            mainMenuScene.setOnKeyReleased(null);
            if (primaryStage.getScene() != mainMenuScene) {
                primaryStage.setScene(mainMenuScene);
            }
            applyDisplayMode(fullscreenMode);
        }
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }
}
