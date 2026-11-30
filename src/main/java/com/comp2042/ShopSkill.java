package com.comp2042;

/** The skills currently offered by the shop. */
enum ShopSkill {
    /** Stackable 300-coin upgrade adding two points per collected red coin. */
    RED_COIN_UPGRADE("Red Coin Upgrade", "Gain an extra +2 points for each Red Coin.",
            300, "red-coin-upgrade-card.png"),
    /** Stackable 300-coin upgrade adding five points per collected gold coin. */
    GOLD_COIN_UPGRADE("Gold Coin Upgrade", "Gain an extra +5 points for each Gold Coin.",
            300, "gold-coin-upgrade-card.png"),
    /** 300-coin immediate removal of up to five tail segments, preserving the head. */
    LENGTH_DECREASE("Length Decrease", "Decrease the snake's length by 5 segments.",
            300, "length-decrease-card.png"),
    /** One-time 150-coin unlock for blue collectibles that award ten points without growth. */
    BLUE_COIN("Blue Coin", "Unlock blue coins worth 10 coins without growing.", 150, "blue-coin-card.png"),
    /** 800-coin consumable restoring the tail half of the snake after death. */
    REVIVE("Revive", "Revive once after death.", 800, "revive-card.png");

    /** Stores title for this component. */
    private final String title;
    /** Stores description for this component. */
    private final String description;
    /** Stores cost for this component. */
    private final int cost;
    /** Stores image resource for this component. */
    private final String imageResource;

    /**
     * Creates a new ShopSkill instance.
     * @param title title
     * @param description description
     * @param cost cost
     * @param imageResource image resource
     */
    ShopSkill(String title, String description, int cost, String imageResource) {
        this.title = title;
        this.description = description;
        this.cost = cost;
        this.imageResource = imageResource;
    }

    /**
     * Returns the displayed card title.
     * @return the displayed card title
     */
    String title() {
        return title;
    }

    /**
     * Returns the skill effect description.
     * @return the skill effect description
     */
    String description() {
        return description;
    }

    /**
     * Returns the purchase price in coins.
     * @return the purchase price in coins
     */
    int cost() {
        return cost;
    }

    /**
     * Returns the card image filename relative to the artwork resource directory.
     * @return the card image filename relative to the artwork resource directory
     */
    String imageResource() {
        return imageResource;
    }

}
