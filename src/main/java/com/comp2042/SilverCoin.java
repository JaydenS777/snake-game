package com.comp2042;

import javafx.scene.image.Image;

/**
 * Legacy silver collectible worth five points; not selected by the current coin spawner.
 */
public class SilverCoin extends Coin {
    /** Cached image artwork or sprite view. */
    private Image image = new Image("resources/views/res/silvercoin.png");

    /**
     * Creates a SilverCoin collectible.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake model whose cells and state are used
     * @param obstacle obstacle model for occupied-cell checks or drawing
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Returns the artwork for this coin type.
     * @return the artwork for this coin type
     */
    public Image getImage() {
        return image;
    }

    /**
     * Returns the base reward of 5 points before applicable inventory bonuses.
     * @return the base reward of 5 points before applicable inventory bonuses
     */
    public int getPoints() {
        int points = 5;
        return points;
    }
}
