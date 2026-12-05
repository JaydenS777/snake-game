package com.comp2042;

/**
 * Counts sixty active-play seconds between shop visits, stopping at zero.
 */
final class ShopCountdown {

    /** Creates the full sixty-second shop countdown. */
    ShopCountdown() {
    }
    /** Configured duration seconds. */
    static final int DURATION_SECONDS = 60;

    /** Stores remaining seconds for this component. */
    private int remainingSeconds = DURATION_SECONDS;

    /**
     * Returns the remaining active-play seconds before the shop.
     * @return the remaining active-play seconds before the shop
     */
    int getRemainingSeconds() {
        return remainingSeconds;
    }

    /**
     * Consumes one second without going below zero.
     * @return remaining seconds after the tick, never below zero
     */
    int tick() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
        }
        return remainingSeconds;
    }

    /**
     * Tests whether the countdown has reached zero.
     * @return true when no seconds remain
     */
    boolean isFinished() {
        return remainingSeconds == 0;
    }

    /**
     * Restores the full sixty-second countdown.
     */
    void reset() {
        remainingSeconds = DURATION_SECONDS;
    }
}
