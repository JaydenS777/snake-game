package com.comp2042;

import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;

/** Fits a fixed game layout inside the current window without relaying out the board or HUD. */
final class GameViewport extends Pane {
    /** Stores game layout for this component. */
    private final Region gameLayout;
    /** Stores scaled layout for this component. */
    private final Group scaledLayout;
    /** Stores scale for this component. */
    private final Scale scale = new Scale();
    /** Stores fullscreen width for this component. */
    private final double fullscreenWidth = GameDimensions.DESIGN_WIDTH;
    /** Stores fullscreen height for this component. */
    private final double fullscreenHeight = GameDimensions.DESIGN_HEIGHT;

    /**
     * Creates a new GameViewport instance.
     * @param gameLayout fixed logical layout to scale
     */
    GameViewport(Region gameLayout) {
        this.gameLayout = gameLayout;
        setMinSize(0, 0);
        setPrefSize(fullscreenWidth, fullscreenHeight);
        setStyle("-fx-background-color: " + GameView.GAME_BACKGROUND_COLOR + ";");

        scaledLayout = new Group(gameLayout);
        scaledLayout.setAutoSizeChildren(false);
        scaledLayout.setManaged(false);
        scaledLayout.getTransforms().add(scale);
        getChildren().add(scaledLayout);
    }

    /**
     * Resizes the logical layout to the design dimensions, scales uniformly to fit and centres it in the window.
     */
    @Override
    protected void layoutChildren() {
        gameLayout.resize(fullscreenWidth, fullscreenHeight);
        double factor = Math.min(getWidth() / fullscreenWidth, getHeight() / fullscreenHeight);
        scale.setX(factor);
        scale.setY(factor);
        scaledLayout.setLayoutX((getWidth() - fullscreenWidth * factor) / 2);
        scaledLayout.setLayoutY((getHeight() - fullscreenHeight * factor) / 2);
    }
}
