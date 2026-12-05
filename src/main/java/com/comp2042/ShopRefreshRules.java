package com.comp2042;

/** Limits refresh spending for one shop visit. */
final class ShopRefreshRules {

    /** Creates the refresh counter for a new visit. */
    ShopRefreshRules() {
    }
    /** Configured cost. */
    static final int COST = 200;
    /** Configured max refreshes. */
    static final int MAX_REFRESHES = 3;

    /** Stores refreshes used for this component. */
    private int refreshesUsed;

    /**
     * Checks the three-refresh visit limit and the 200-coin balance requirement.
     * @param balance available coin balance before payment
     * @return true if a refresh remains and the balance covers its cost
     */
    boolean canRefresh(int balance) {
        return refreshesUsed < MAX_REFRESHES && balance >= COST;
    }

    /**
     * Records an allowed refresh using the pre-payment balance; does not deduct currency itself.
     * @param balance available coin balance before payment
     * @return true if the refresh count was increased; false if the limit or balance prevented it
     */
    boolean recordRefresh(int balance) {
        if (!canRefresh(balance)) {
            return false;
        }
        refreshesUsed++;
        return true;
    }

    /**
     * Returns the refresh count for this visit.
     * @return the refresh count for this visit
     */
    int refreshesUsed() {
        return refreshesUsed;
    }

    /**
     * Clears the refresh count for a new visit.
     */
    void reset() {
        refreshesUsed = 0;
    }
}
