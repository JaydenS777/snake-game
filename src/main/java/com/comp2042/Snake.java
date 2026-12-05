package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;

/**
 * Models the head and tail-to-head body path, movement, collisions, collection and shortening.
 */
public class Snake {
    /** Stores head color for this component. */
    private Color headColor = Color.web("2eb872");
    /** Stores body color for this component. */
    private Color bodyColor = Color.web("a3de83");
    /** Tracks dead. */
    private boolean dead = false;
    /** Tracks invincible. */
    private boolean invincible;
    /** Mutable head position in grid coordinates. */
    private final Point head = new Point();
    /** Body cells ordered from the tail towards the head; excludes the separate head. */
    private final ArrayList<Point> body = new ArrayList<>();
    /** Board width in cells. */
    private final int gx;
    /** Board height in cells. */
    private final int gy;
    /** Independent border-collision bypass, enabled initially. */
    private boolean ignoreBorders = true;
    /** Border-wrapping flag supplied by the difficulty configuration. */
    private boolean noBorder;
    /** Stores obstacle for this component. */
    private Obstacle obstacle;
    /** Cached image head artwork or sprite view. */
    private ImageView imageHead;
    /** Cached image body artwork or sprite view. */
    private ImageView imageBody;
    /** Cached image turn artwork or sprite view. */
    private ImageView imageTurn;
    /** Cached image tail artwork or sprite view. */
    private ImageView imageTail;
    /** Cached sprite sheet artwork or sprite view. */
    private Image spriteSheet;
    /** Current clockwise sprite rotation from up, in degrees. */
    private int snakeDir = 270;
    /** Current cardinal heading, initially left. */
    private char direction = 'L';

    /**
     * Creates a left-facing snake at the board centre with one body segment.
     * @param x board width in cells
     * @param y board height in cells
     * @param noBorder no border
     * @param obstacle obstacle model for occupied-cell checks or drawing
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Advances the head one cell along an allowed direction, wrapping edges and checking enabled collisions. Appends the former head to the body; coin collection subsequently advances the tail.
     * @param dir requested heading: U, D, L or R
     */
    public void move(char dir) {
        if (dead || !canMove(dir)) {
            return;
        }

        int nextX = head.x;
        int nextY = head.y;
        switch (dir) {
            case 'U':
                nextY--;
                break;
            case 'D':
                nextY++;
                break;
            case 'L':
                nextX--;
                break;
            case 'R':
                nextX++;
                break;
            default:
                return;
        }

        if (nextX < 0 || nextY < 0 || nextX >= gx || nextY >= gy) {
            if (!invincible && !ignoreBorders && !noBorder) {
                dead = true;
                return;
            }

            if (nextX < 0) nextX = gx - 1;
            else if (nextX >= gx) nextX = 0;
            if (nextY < 0) nextY = gy - 1;
            else if (nextY >= gy) nextY = 0;
        }

        Point nextHead = new Point(nextX, nextY);
        if (!invincible && obstacle.getObstacles().contains(nextHead)) {
            dead = true;
            return;
        }

        body.add(new Point(head));
        head.setLocation(nextHead);
        direction = dir;
        snakeDir = switch (dir) {
            case 'U' -> 0;
            case 'R' -> 90;
            case 'D' -> 180;
            default -> 270;
        };

        if (!invincible && body.size() > 4 && body.subList(1, body.size()).contains(head)) {
            dead = true;
            // The tail still advances on the fatal step, so a collision cannot
            // make the snake appear to gain an extra segment.
            body.remove(0);
        }
    }

    /**
     * Revives using the tail half of the path, retaining the ceiling of half the total length and choosing a forward direction along that path.
     * @return the restored movement direction: U, D, L or R
     */
    char reviveFromTailHalf() {
        int retainedLength = (body.size() + 2) / 2;
        if (!body.isEmpty()) {
            int retainedHeadIndex = retainedLength - 1;
            Point next = retainedHeadIndex + 1 < body.size()
                    ? body.get(retainedHeadIndex + 1) : new Point(head);
            head.setLocation(body.get(retainedHeadIndex));
            body.subList(retainedHeadIndex, body.size()).clear();
            int forward = SnakeGeometry.directionBetween(head, next, gx, gy);
            direction = switch (forward) {
                case SnakeGeometry.UP -> 'U';
                case SnakeGeometry.RIGHT -> 'R';
                case SnakeGeometry.DOWN -> 'D';
                default -> 'L';
            };
            snakeDir = forward;
        }
        dead = false;
        return direction;
    }

    /**
     * Enables temporary immunity to self, obstacle and border collisions.
     */
    void enterInvincibility() {
        invincible = true;
    }

    /**
     * Ends immunity and immediately checks the head against the body and obstacles.
     */
    void exitInvincibility() {
        invincible = false;
        dead = hitSelf() || obstacle.getObstacles().contains(head);
    }

    /**
     * Tests whether a direction is valid and does not reverse the current heading.
     * @param dir requested heading: U, D, L or R
     * @return true for a cardinal direction that does not reverse the current heading
     */
    boolean canMove(char dir) {
        if (dir != 'U' && dir != 'D' && dir != 'L' && dir != 'R') {
            return false;
        }

        return !((direction == 'U' && dir == 'D')
                || (direction == 'D' && dir == 'U')
                || (direction == 'L' && dir == 'R')
                || (direction == 'R' && dir == 'L'));
    }

    /**
     * Returns a legacy straight-body rotation based on the preceding body cell.
     * @param bodyCount body-list index to inspect
     * @return a legacy straight-body rotation based on the preceding body cell
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Checks one coin by delegating to collection handling, including its tail-advance side effects.
     * @param coin collectible to inspect
     * @return true if the head collects the supplied coin; false otherwise
     */
    public boolean ateCoin(Coin coin) {
        Coin eatenCoin = ateAnyCoin(java.util.List.of(coin));
        return eatenCoin != null;
    }

    /**
     * Finds a coin at the head and advances the tail unless that coin grows the snake. When no coin is collected, advances the tail to maintain length.
     * @param coins current collectible list
     * @return the collected coin, or null when the head occupies no coin
     */
    public Coin ateAnyCoin(java.util.List<Coin> coins) {
        for (Coin coin : coins) {
            if (head.equals(coin.getPos())) {
                if (!coin.growsSnake() && !body.isEmpty()) {
                    body.remove(0);
                }
                return coin;
            }
        }
        if (!body.isEmpty()) {
            body.remove(0);
        }
        return null;
    }

    /**
     * Tests whether the head currently overlaps any body cell.
     * @return true if a body cell currently overlaps the head
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Returns a new list of body points ordered from tail towards head; point objects are shared.
     * @return a new list of body points ordered from tail towards head; point objects are shared
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Removes the floor of half the total length from the tail, retaining the head and at least one total segment.
     */
    void halveLengthForShop() {
        int totalLength = body.size() + 1;
        removeTailSegments(totalLength / 2);
    }

    /**
     * Removes up to the requested number of tail segments without removing the head.
     * @param segments nonnegative number of tail segments to remove
     * @return the number of body segments actually removed
     * @throws IllegalArgumentException if segments is negative
     */
    int removeTailSegments(int segments) {
        if (segments < 0) {
            throw new IllegalArgumentException("Segment count cannot be negative.");
        }
        int removed = Math.min(segments, body.size());
        for (int i = 0; i < removed; i++) {
            body.remove(0);
        }
        return removed;
    }

    /**
     * Returns a defensive copy of the head's grid position.
     * @return a defensive copy of the head's grid position
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Returns the fallback head colour.
     * @return the fallback head colour
     */
    public Color getHeadColor() {
        return headColor;
    }

    /**
     * Returns the fallback body colour.
     * @return the fallback body colour
     */
    public Color getBodyColor() {
        return bodyColor;
    }

    /**
     * Returns whether the snake is marked dead.
     * @return whether the snake is marked dead
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Sets whether border collisions are bypassed independently of difficulty.
     * @param ign whether to bypass border collisions
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Lazily loads and returns the head sprite view.
     * @return the calculated or created ImageView
     */
    public ImageView getImageViewHead() {
        loadImages();
        return imageHead;
    }

    /**
     * Lazily loads and returns the straight-body sprite view.
     * @return the calculated or created ImageView
     */
    public ImageView getImageViewBody() {
        loadImages();
        return imageBody;
    }

    /**
     * Lazily loads and returns the corner sprite view.
     * @return the calculated or created ImageView
     */
    public ImageView getImageViewTurn() {
        loadImages();
        return imageTurn;
    }

    /**
     * Returns the head rotation in clockwise degrees from up.
     * @return the head rotation in clockwise degrees from up
     */
    public int getSnakeDir() {
        return snakeDir;
    }

    /**
     * Lazily loads and returns the tail sprite view.
     * @return the calculated or created ImageView
     */
    public ImageView getImageViewTail() {
        loadImages();
        return imageTail;
    }

    /**
     * Lazily loads and returns the source sprite sheet.
     * @return the calculated or created image
     */
    Image getSpriteSheet() {
        loadImages();
        return spriteSheet;
    }

    /**
     * Loads the sprite sheet and creates each cached sprite view once.
     */
    private void loadImages() {
        if (imageHead != null) {
            return;
        }

        spriteSheet = SnakeSpriteSheet.load();
        imageHead = SnakeSpriteSheet.createView(spriteSheet, SnakeSpriteSheet.HEAD);
        imageBody = SnakeSpriteSheet.createView(spriteSheet, SnakeSpriteSheet.BODY);
        imageTurn = SnakeSpriteSheet.createView(spriteSheet, SnakeSpriteSheet.TURN);
        imageTail = SnakeSpriteSheet.createView(spriteSheet, SnakeSpriteSheet.TAIL);
    }
}
