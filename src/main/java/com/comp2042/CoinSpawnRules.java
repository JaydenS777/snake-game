package com.comp2042;

/**
 * Defines spawn delays, active-coin capacity and weighted coin types before and after blue-coin unlock.
 */
final class CoinSpawnRules {
    /** Configured max active coins. */
    static final int MAX_ACTIVE_COINS = 5;
    /** Configured min interval seconds. */
    static final double MIN_INTERVAL_SECONDS = 1.5;
    /** Configured max interval seconds. */
    static final double MAX_INTERVAL_SECONDS = 2.0;
    /** Gold selection probability before blue unlock. */
    static final double GOLD_PROBABILITY = 0.20;

    /** Blue selection probability after blue unlock. */
    private static final double BLUE_PROBABILITY = 0.41;
    /** Gold selection probability after blue unlock. */
    private static final double GOLD_PROBABILITY_WITH_BLUE = 0.13;

    /**
     * Coin types available to the weighted spawner.
     */
    enum Type {
        /** Red collectible. */
        RED,
        /** Gold collectible. */
        GOLD,
        /** Blue collectible. */
        BLUE
    }

    /**
     * Prevents instantiation of this utility class.
     */
    private CoinSpawnRules() {
    }

    /**
     * Maps a random roll to a spawn delay between 1.5 and 2 seconds.
     * @param roll finite random value in the half-open interval [0, 1)
     * @return the calculated or created numeric value
     * @throws IllegalArgumentException if roll is outside [0, 1) or is not finite
     */
    static double intervalForRoll(double roll) {
        validateRoll(roll);
        return MIN_INTERVAL_SECONDS + roll * (MAX_INTERVAL_SECONDS - MIN_INTERVAL_SECONDS);
    }

    /**
     * Selects a weighted coin type; without blue unlock the gold probability is 20 percent, and with unlock blue, gold and red are 41, 13 and 46 percent.
     * @param roll finite random value in the half-open interval [0, 1)
     * @return the calculated or created Type
     * @throws IllegalArgumentException if roll is outside [0, 1) or is not finite
     */
    static Type typeForRoll(double roll) {
        validateRoll(roll);
        return roll < GOLD_PROBABILITY ? Type.GOLD : Type.RED;
    }

    /**
     * Selects a weighted coin type; without blue unlock the gold probability is 20 percent, and with unlock blue, gold and red are 41, 13 and 46 percent.
     * @param roll finite random value in the half-open interval [0, 1)
     * @param blueUnlocked whether blue-coin generation has been unlocked
     * @return the calculated or created Type
     * @throws IllegalArgumentException if roll is outside [0, 1) or is not finite
     */
    static Type typeForRoll(double roll, boolean blueUnlocked) {
        if (!blueUnlocked) {
            return typeForRoll(roll);
        }
        validateRoll(roll);
        if (roll < BLUE_PROBABILITY) {
            return Type.BLUE;
        }
        double goldThreshold = BLUE_PROBABILITY + GOLD_PROBABILITY_WITH_BLUE;
        return roll < goldThreshold ? Type.GOLD : Type.RED;
    }

    /**
     * Tests whether fewer than five coins are active.
     * @param activeCoins current number of active collectibles
     * @return true when the active coin count is below five
     */
    static boolean hasRoom(int activeCoins) {
        return activeCoins < MAX_ACTIVE_COINS;
    }

    /**
     * Rejects non-finite rolls or values outside the half-open interval [0, 1).
     * @param roll finite random value in the half-open interval [0, 1)
     * @throws IllegalArgumentException if roll is outside [0, 1) or is not finite
     */
    private static void validateRoll(double roll) {
        if (!Double.isFinite(roll) || roll < 0.0 || roll >= 1.0) {
            throw new IllegalArgumentException("Roll must be in the range [0, 1).");
        }
    }
}
