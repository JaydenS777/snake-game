package com.comp2042;

/**
 * Tracks the three-second countdown displayed before gameplay resumes.
 */
final class ResumeCountdown {

    /** Creates the initially inactive resume countdown. */
    ResumeCountdown() {
    }
    /** Configured starting number. */
    private static final int STARTING_NUMBER = 3;
    /** Stores remaining for this component. */
    private int remaining;

    /**
     * Starts or restarts the countdown at three.
     */
    void start() {
        remaining = STARTING_NUMBER;
    }

    /**
     * Returns the current number, or an empty string when inactive.
     * @return the positive countdown number as text, or an empty string when inactive
     */
    String currentNumber() {
        return remaining > 0 ? Integer.toString(remaining) : "";
    }

    /**
     * Consumes one countdown step and returns the next display text.
     * @return the next countdown number as text, or an empty string when finished
     */
    String advance() {
        if (remaining > 0) {
            remaining--;
        }
        return currentNumber();
    }

    /**
     * Tests whether a positive countdown number remains.
     * @return true when the remaining countdown number is positive
     */
    boolean isActive() {
        return remaining > 0;
    }
}
