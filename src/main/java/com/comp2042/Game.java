package com.comp2042;

import javafx.scene.paint.Color;

/**
 * Stores board dimensions, movement speed, growth score and spendable coin balance for one run.
 */
public class Game {
    /** Stores color for this component. */
    private Color color = Color.web("feffe4");
    /** Stores width for this component. */
    private int width;
    /** Stores height for this component. */
    private int height;
    /** Growth score used by the win condition; separate from spendable points. */
    private int score;
    /** Growth-score threshold required to win. */
    private int maxScore;
    /** Logical pixel size of one square grid cell. */
    private double multiplier;
    /** Spendable coin balance used for shop purchases and refreshes. */
    private int scorePoints;
    /** Stores speed for this component. */
    private double speed;
    /** Tracks power up. */
    private boolean powerUp;
    /** Tracks no border. */
    private boolean noBorder;

    /**
     * Creates run settings using the requested board, power-up flag and difficulty.
     * @param x board width in cells
     * @param y board height in cells
     * @param powerUp stored power-up configuration
     * @param difficulty difficulty code: E, N or H
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, difficulty, y > 50 ? 10 : 20);
    }

    /**
     * Creates run settings using the requested board, power-up flag and difficulty.
     * @param x board width in cells
     * @param y board height in cells
     * @param powerUp stored power-up configuration
     * @param difficulty difficulty code: E, N or H
     * @param cellSize logical size of a square cell in pixels
     */
    public Game(int x, int y, boolean powerUp, char difficulty, int cellSize) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = x * y - 2;
        this.powerUp = powerUp;
        multiplier = cellSize;
    }

    /**
     * Tests whether the growth score equals the current win threshold.
     * @return true only when the growth score equals the win threshold
     */
    public boolean gameWon() {
        return score == maxScore;
    }

    /**
     * Increments the growth score by one; does not change spendable points.
     */
    public void incScore() {
        score++;
    }

    /**
     * Reduces the win threshold by the obstacle count minus one.
     * @param num obstacle count used to reduce the win threshold by num minus one
     */
    public void decMaxScore(int num) {
        this.maxScore -= (num - 1);
    }

    /**
     * Returns the board width in cells.
     * @return the board width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the board height in cells.
     * @return the board height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Clears both the growth score and spendable point balance.
     */
    public void resetScore() {
        score = 0;
        scorePoints = 0;
    }

    /**
     * Returns the model's default drawing colour.
     * @return the model's default drawing colour
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the logical pixel size of one board cell.
     * @return the logical pixel size of one board cell
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds the supplied amount to the spendable coin balance.
     * @param n points to add to the spendable balance
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Deducts a nonnegative amount only when sufficient points are available.
     * @param amount requested amount
     * @return true if payment succeeds; false for a negative amount or insufficient balance
     */
    public boolean spendPoints(int amount) {
        if (amount < 0 || scorePoints < amount) {
            return false;
        }
        scorePoints -= amount;
        return true;
    }

    /**
     * Returns the current spendable coin balance.
     * @return the current spendable coin balance
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Returns the power-up setting supplied when this run was created.
     * @return the power-up setting supplied when this run was created
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the movement timeline rate selected by difficulty.
     * @return the movement timeline rate selected by difficulty
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Returns the difficulty's border-wrapping setting.
     * @return the difficulty's border-wrapping setting
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
