package com.comp2042;

/**
 * Defines the fixed 2560 by 1440 design layout and derives whole-cell board dimensions.
 */
final class GameDimensions {
    /** Fixed logical layout width in pixels. */
    static final double DESIGN_WIDTH = 2560;
    /** Fixed logical layout height in pixels. */
    static final double DESIGN_HEIGHT = 1440;
    /** Logical square-cell size in pixels. */
    static final int CELL_SIZE = 50;
    /** Fraction of primary-screen visual bounds used for windowed mode. */
    static final double WINDOWED_SCREEN_FRACTION = 0.8;
    /** Design-width fraction used to calculate playable grid columns. */
    static final double SIDEBAR_GAME_WIDTH_FRACTION = 0.65;
    /** Design-height fraction used to calculate playable grid rows. */
    static final double SIDEBAR_GAME_HEIGHT_FRACTION = 0.88;

    /**
     * Prevents instantiation of this utility class.
     */
    private GameDimensions() {
    }

    /**
     * Returns the fixed logical sidebar-layout grid used by gameplay in both display modes.
     * @return the fixed logical sidebar-layout grid used by gameplay in both display modes
     */
    static Grid gameGrid() {
        return forSidebarLayout(DESIGN_WIDTH, DESIGN_HEIGHT);
    }

    /**
     * Calculates a whole-cell grid fitting the supplied full-screen dimensions.
     * @param screenWidth available screen width in pixels
     * @param screenHeight available screen height in pixels
     * @return the calculated or created grid
     */
    static Grid forFullscreen(double screenWidth, double screenHeight) {
        return fit(screenWidth, screenHeight);
    }

    /**
     * Calculates a grid fitting eighty percent of the supplied screen dimensions.
     * @param screenWidth available screen width in pixels
     * @param screenHeight available screen height in pixels
     * @return the calculated or created grid
     */
    static Grid forWindowed(double screenWidth, double screenHeight) {
        return fit(screenWidth * WINDOWED_SCREEN_FRACTION,
                screenHeight * WINDOWED_SCREEN_FRACTION);
    }

    /**
     * Calculates a grid fitting the configured right-hand playfield fractions.
     * @param viewportWidth available viewport width in pixels
     * @param viewportHeight available viewport height in pixels
     * @return the calculated or created grid
     */
    static Grid forSidebarLayout(double viewportWidth, double viewportHeight) {
        return fit(viewportWidth * SIDEBAR_GAME_WIDTH_FRACTION,
                viewportHeight * SIDEBAR_GAME_HEIGHT_FRACTION);
    }

    /**
     * Converts positive finite pixel dimensions into at least one row and column.
     * @param width available width in pixels
     * @param height available height in pixels
     * @return the calculated or created grid
     * @throws IllegalArgumentException if a dimension or scale is not positive and finite
     */
    private static Grid fit(double width, double height) {
        if (!Double.isFinite(width) || !Double.isFinite(height) || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Viewport dimensions must be positive and finite.");
        }

        int columns = Math.max(1, (int) Math.floor(width / CELL_SIZE));
        int rows = Math.max(1, (int) Math.floor(height / CELL_SIZE));
        return new Grid(columns, rows, CELL_SIZE);
    }

    /**
     * Immutable positive grid dimensions in cells and the logical pixel size of each cell.
     * @param columns positive number of grid columns
     * @param rows positive number of grid rows
     * @param cellSize logical size of a square cell in pixels
     */
    record Grid(int columns, int rows, int cellSize) {
        /**
         * Validates positive grid dimensions and cell size.
         * @param columns positive column count
         * @param rows positive row count
         * @param cellSize positive logical cell size in pixels
         * @throws IllegalArgumentException if any component is not positive
         */
        Grid {
            if (columns <= 0 || rows <= 0 || cellSize <= 0) {
                throw new IllegalArgumentException("Grid dimensions and cell size must be positive.");
            }
        }

        /**
         * Returns the grid width in logical pixels.
         * @return the grid width in logical pixels
         */
        double canvasWidth() {
            return (double) columns * cellSize;
        }

        /**
         * Returns the grid height in logical pixels.
         * @return the grid height in logical pixels
         */
        double canvasHeight() {
            return (double) rows * cellSize;
        }
    }
}
