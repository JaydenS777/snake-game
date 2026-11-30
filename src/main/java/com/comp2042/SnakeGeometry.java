package com.comp2042;

import java.awt.Point;

/** Geometry helpers for snake segments on a board where opposite edges touch. */
final class SnakeGeometry {
    /** Configured up. */
    static final int UP = 0;
    /** Configured right. */
    static final int RIGHT = 90;
    /** Configured down. */
    static final int DOWN = 180;
    /** Configured left. */
    static final int LEFT = 270;

    /**
     * Prevents instantiation of this utility class.
     */
    private SnakeGeometry() {
    }

    /**
     * Returns the cardinal direction between neighbouring grid cells, including opposite-edge neighbours.
     * @param from starting grid cell
     * @param to neighbouring grid cell
     * @param width board width in cells
     * @param height board height in cells
     * @return the cardinal direction between neighbouring grid cells, including opposite-edge neighbours
     * @throws IllegalArgumentException if cells are not neighbours
     */
    static int directionBetween(Point from, Point to, int width, int height) {
        if (from.y == to.y) {
            if (to.x == from.x + 1 || (from.x == width - 1 && to.x == 0)) {
                return RIGHT;
            }
            if (to.x == from.x - 1 || (from.x == 0 && to.x == width - 1)) {
                return LEFT;
            }
        }
        if (from.x == to.x) {
            if (to.y == from.y + 1 || (from.y == height - 1 && to.y == 0)) {
                return DOWN;
            }
            if (to.y == from.y - 1 || (from.y == 0 && to.y == height - 1)) {
                return UP;
            }
        }
        throw new IllegalArgumentException("Snake segments must occupy neighboring board cells.");
    }

    /**
     * Returns the rotation for the base corner sprite (top-to-left), or -1 for a straight segment.
     * @param incomingDirection heading into the corner in clockwise degrees from up
     * @param outgoingDirection heading out of the corner in clockwise degrees from up
     * @return corner rotation in degrees, or -1 for an unsupported turn
     */
    static int turnRotation(int incomingDirection, int outgoingDirection) {
        if (incomingDirection == DOWN && outgoingDirection == LEFT
                || incomingDirection == RIGHT && outgoingDirection == UP) return 0;
        if (incomingDirection == DOWN && outgoingDirection == RIGHT
                || incomingDirection == LEFT && outgoingDirection == UP) return 90;
        if (incomingDirection == UP && outgoingDirection == RIGHT
                || incomingDirection == LEFT && outgoingDirection == DOWN) return 180;
        if (incomingDirection == UP && outgoingDirection == LEFT
                || incomingDirection == RIGHT && outgoingDirection == DOWN) return 270;
        return -1;
    }

    /**
     * Rotation offset for a tail sprite whose unrotated tip points down.
     * @param directionFromTailToHead path direction in clockwise degrees from up
     * @return clockwise rotation of the base tail sprite
     */
    static int tailRotation(int directionFromTailToHead) {
        int tailDirection = (directionFromTailToHead + 180) % 360;
        return (tailDirection - DOWN + 360) % 360;
    }

    /**
     * Rotation for a body tile whose unrotated path runs downward from tail to head.
     * @param directionFromTailToHead path direction in clockwise degrees from up
     * @return clockwise rotation of the base body sprite
     * @throws IllegalArgumentException if the direction is not cardinal
     */
    static int bodyRotation(int directionFromTailToHead) {
        return switch (directionFromTailToHead) {
            case DOWN -> 0;
            case LEFT -> 90;
            case UP -> 180;
            case RIGHT -> 270;
            default -> throw new IllegalArgumentException("Unknown snake body direction.");
        };
    }
}
