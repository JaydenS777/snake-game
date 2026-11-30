package com.comp2042;

import javafx.scene.image.Image;

/**
 * Legacy rainbow collectible with a speed-bonus accessor; not selected by the current coin spawner.
 */
public class RainbowCoin extends Coin {
    /** Cached image artwork or sprite view. */
    private Image image = new Image("resources/views/res/rainbowcoin.png");

    /**
     * Creates a RainbowCoin collectible.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake model whose cells and state are used
     * @param obstacle obstacle model for occupied-cell checks or drawing
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Returns the base reward of 5 points before applicable inventory bonuses.
     * @return the base reward of 5 points before applicable inventory bonuses
     */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Returns the legacy speed bonus value of five; the current spawner does not create rainbow coins.
     * @return the legacy speed bonus value of five; the current spawner does not create rainbow coins
     */
    public double getSpeedBonus() {
        double speedBonus = 5;
        return speedBonus;
    }

    /**
     * Returns the artwork for this coin type.
     * @return the artwork for this coin type
     */
    public Image getImage() {
        return image;
    }
}
