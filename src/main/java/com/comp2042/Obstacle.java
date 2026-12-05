package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * Stores obstacle cells and can add random obstacles while excluding the snake and a supplied coin.
 */
public class Obstacle {
    /** Configured max obstacles. */
    private static final int MAX_OBSTACLES = 50;

    /** Stores color for this component. */
    private Color color = Color.BLACK;
    /** Stores obstacles for this component. */
    private ArrayList<Point> obstacles = new ArrayList<>();
    /** Stores x for this component. */
    private int x;
    /** Stores y for this component. */
    private int y;

    /**
     * Creates a new Obstacle instance.
     * @param x board width in cells
     * @param y board height in cells
     */
    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    /**
     * Adds random unoccupied cells up to the requested amount, available space and fifty-obstacle cap.
     * @param snek snake model whose cells and state are used
     * @param coin collectible to inspect
     * @param amount requested amount
     */
    public void newObstacles(Snake snek, Coin coin, int amount) {
        int remainingCapacity = MAX_OBSTACLES - obstacles.size();
        if (amount <= 0 || remainingCapacity <= 0) {
            return;
        }

        ArrayList<Point> availableCells = new ArrayList<>();
        Point coinPosition = coin.getPos();
        for (int cellX = 0; cellX < x; cellX++) {
            for (int cellY = 0; cellY < y; cellY++) {
                Point candidate = new Point(cellX, cellY);
                if (!candidate.equals(coinPosition)
                        && !candidate.equals(snek.getHead())
                        && !snek.getBody().contains(candidate)
                        && !obstacles.contains(candidate)) {
                    availableCells.add(candidate);
                }
            }
        }

        Collections.shuffle(availableCells, new Random());
        int cellsToAdd = Math.min(amount, Math.min(availableCells.size(), remainingCapacity));
        obstacles.addAll(availableCells.subList(0, cellsToAdd));
    }

    /**
     * Returns the obstacle drawing colour.
     * @return the obstacle drawing colour
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the live mutable list of obstacle grid positions.
     * @return the live mutable list of obstacle grid positions
     */
    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    /**
     * Removes every obstacle.
     */
    public void reset() {
        obstacles.clear();
    }
}
