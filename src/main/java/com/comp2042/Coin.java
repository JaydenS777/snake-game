package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.canvas.GraphicsContext;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Represents a red collectible worth five points that normally grows the snake by one segment.
 */
public class Coin {
    /** Coin grid position, copied on construction and access. */
    private final Point pos;
    /** Cached image artwork or sprite view. */
    private Image image;

    /**
     * Creates a Coin collectible.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake model whose cells and state are used
     * @param obstacle obstacle model for occupied-cell checks or drawing
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(requirePosition(randomFreePosition(x, y, snek, obstacle, List.of(), new Random())));
    }

    /**
     * Creates a Coin collectible.
     * @param position grid position copied into the coin
     */
    Coin(Point position) {
        this.pos = new Point(position);
    }

    /**
     * Chooses uniformly among cells unoccupied by obstacles, the snake and existing coins; returns null when none remain.
     * @param width board width in cells
     * @param height board height in cells
     * @param snek snake model whose cells and state are used
     * @param obstacle obstacle model for occupied-cell checks or drawing
     * @param existingCoins coins whose cells must remain occupied
     * @param random random source used to choose positions or offers
     * @return a free cell, or null if no cell is available
     */
    static Point randomFreePosition(int width, int height, Snake snek, Obstacle obstacle,
                                   List<Coin> existingCoins, Random random) {
        Set<Point> occupied = new HashSet<>(obstacle.getObstacles());
        occupied.add(snek.getHead());
        occupied.addAll(snek.getBody());
        for (Coin coin : existingCoins) {
            occupied.add(coin.getPos());
        }

        List<Point> freePositions = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Point candidate = new Point(x, y);
                if (!occupied.contains(candidate)) {
                    freePositions.add(candidate);
                }
            }
        }

        if (freePositions.isEmpty()) {
            return null;
        }
        return new Point(freePositions.get(random.nextInt(freePositions.size())));
    }

    /**
     * Rejects a missing free position before constructing a coin.
     * @param position grid position copied into the coin
     * @return the calculated or created position
     * @throws IllegalStateException if no free position exists
     */
    private static Point requirePosition(Point position) {
        if (position == null) {
            throw new IllegalStateException("No free cell is available for a coin.");
        }
        return position;
    }

    /**
     * Returns a defensive copy of the coin's grid position.
     * @return a defensive copy of the coin's grid position
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Returns the base red-coin reward of five points, before inventory bonuses.
     * @return the base red-coin reward of five points, before inventory bonuses
     */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Reports that collecting a red coin retains the newly appended body segment.
     * @return true; red coins increase snake length
     */
    boolean growsSnake() {
        return true;
    }

    /**
     * Draws the coin image into the supplied pixel square.
     * @param graphics drawing context receiving the image
     * @param x left destination coordinate in canvas pixels
     * @param y top destination coordinate in canvas pixels
     * @param size drawing or icon square size in pixels
     */
    void draw(GraphicsContext graphics, double x, double y, double size) {
        graphics.drawImage(getImage(), x, y, size, size);
    }

    /**
     * Lazily loads and returns the red-coin artwork.
     * @return the calculated or created image
     */
    public Image getImage() {
        if (image == null) {
            image = new Image("resources/views/res/redcoin-v4.png");
        }
        return image;
    }
}
