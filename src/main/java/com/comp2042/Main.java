package com.comp2042;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application entry point; creates the shared window and main menu.
 */
public class Main extends Application {

    /** Creates the JavaFX application instance. */
    public Main() {
    }

    /** Stores view manager for this component. */
    private static ViewManager viewManager;

    /**
     * Creates the view manager and displays the main menu on the JavaFX application thread.
     * @param primaryStage shared JavaFX application stage
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager(primaryStage);
        viewManager.initalizeMainMenu();
    }

    /**
     * Launches the JavaFX application.
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Returns the shared view manager after application startup.
     * @return the shared view manager after application startup
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
