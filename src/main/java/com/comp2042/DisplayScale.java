package com.comp2042;

/**
 * Calculates validated display and menu scale factors without changing logical board coordinates.
 */
final class DisplayScale {
    /** Configured windowed scale. */
    static final double WINDOWED_SCALE = 1.0;

    /**
     * Prevents instantiation of this utility class.
     * @throws IllegalArgumentException if a dimension or scale is not positive and finite
     */
    private DisplayScale() {
    }

    /**
     * Returns an aspect-preserving fit scale with a minimum of one.
     * @param screenWidth available screen width in pixels
     * @param screenHeight available screen height in pixels
     * @param canvasWidth logical canvas width in pixels
     * @param canvasHeight logical canvas height in pixels
     * @return an aspect-preserving fit scale with a minimum of one
     * @throws IllegalArgumentException if a dimension or scale is not positive and finite
     */
    static double fullscreenScale(double screenWidth, double screenHeight,
                                 double canvasWidth, double canvasHeight) {
        if (!positiveFinite(screenWidth) || !positiveFinite(screenHeight)
                || !positiveFinite(canvasWidth) || !positiveFinite(canvasHeight)) {
            throw new IllegalArgumentException("Display and canvas dimensions must be positive and finite.");
        }
        return Math.max(1.0, Math.min(screenWidth / canvasWidth, screenHeight / canvasHeight));
    }

    /**
     * Returns a fit scale for eighty percent of the screen, capped at one.
     * @param screenWidth available screen width in pixels
     * @param screenHeight available screen height in pixels
     * @param canvasWidth logical canvas width in pixels
     * @param canvasHeight logical canvas height in pixels
     * @return a fit scale for eighty percent of the screen, capped at one
     * @throws IllegalArgumentException if a dimension or scale is not positive and finite
     */
    static double windowedScale(double screenWidth, double screenHeight,
                                double canvasWidth, double canvasHeight) {
        if (!positiveFinite(screenWidth) || !positiveFinite(screenHeight)
                || !positiveFinite(canvasWidth) || !positiveFinite(canvasHeight)) {
            throw new IllegalArgumentException("Display and canvas dimensions must be positive and finite.");
        }
        double targetWidth = screenWidth * GameDimensions.WINDOWED_SCREEN_FRACTION;
        double targetHeight = screenHeight * GameDimensions.WINDOWED_SCREEN_FRACTION;
        return Math.min(1.0, Math.min(targetWidth / canvasWidth, targetHeight / canvasHeight));
    }

    /**
     * Returns the rounded menu scale, clamped between one and three.
     * @param viewportWidth available viewport width in pixels
     * @param viewportHeight available viewport height in pixels
     * @return the rounded menu scale, clamped between one and three
     * @throws IllegalArgumentException if a dimension or scale is not positive and finite
     */
    static double mainMenuScale(double viewportWidth, double viewportHeight) {
        if (!positiveFinite(viewportWidth) || !positiveFinite(viewportHeight)) {
            throw new IllegalArgumentException("Viewport dimensions must be positive and finite.");
        }
        double fitScale = Math.min(viewportWidth / 1000.0, viewportHeight / 600.0);
        return Math.max(1.0, Math.min(3.0, Math.round(fitScale)));
    }

    /**
     * Caps a positive display scale at three.
     * @param displayScale positive finite display scale
     * @return the calculated or created numeric value
     * @throws IllegalArgumentException if a dimension or scale is not positive and finite
     */
    static double uiScale(double displayScale) {
        if (!positiveFinite(displayScale)) {
            throw new IllegalArgumentException("Display scale must be positive and finite.");
        }
        return Math.min(displayScale, 3.0);
    }

    /**
     * Tests whether a value is finite and strictly positive.
     * @param value numeric value to validate
     * @return true if the supplied value is finite and greater than zero
     */
    private static boolean positiveFinite(double value) {
        return Double.isFinite(value) && value > 0.0;
    }
}
