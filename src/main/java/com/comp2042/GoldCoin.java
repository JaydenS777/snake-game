package com.comp2042;

import javafx.scene.image.Image;

/**
 * Represents a gold collectible worth fifteen points before purchased bonuses.
 */
public class GoldCoin extends Coin {
    /** Cached image artwork or sprite view. */
    private Image image;

    /**
     * Creates a GoldCoin collectible.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake model whose cells and state are used
     * @param obstacle obstacle model for occupied-cell checks or drawing
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Creates a GoldCoin collectible.
     * @param position grid position copied into the coin
     */
    GoldCoin(java.awt.Point position) {
        super(position);
    }

    /**
     * Returns the artwork for this coin type.
     * @return the artwork for this coin type
     */
    public Image getImage() {
        if (image == null) {
            image = new Image("resources/views/res/goldcoin-v4.png");
        }
        return image;
    }

    /**
     * Returns the base reward of 15 points before applicable inventory bonuses.
     * @return the base reward of 15 points before applicable inventory bonuses
     */
    public int getPoints() {
        int points = 15;
        return points;
    }
}
