package com.comp2042;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Tracks purchased skills for the current game. */
final class SkillInventory {
    /** Configured max purchases per visit. */
    static final int MAX_PURCHASES_PER_VISIT = 3;
    /** Owned stack counts and unlocks for this run; starts with one revive. */
    private final EnumMap<ShopSkill, Integer> counts = new EnumMap<>(ShopSkill.class);
    /** Stores purchases this visit for this component. */
    private int purchasesThisVisit;

    /**
     * Creates an inventory with one starting revive card.
     */
    SkillInventory() {
        reset();
    }

    /**
     * Consumes one stored revive card when available.
     * @return true if one revive was consumed; false if none remain
     */
    boolean consumeRevive() {
        int remaining = count(ShopSkill.REVIVE);
        if (remaining == 0) {
            return false;
        }
        counts.put(ShopSkill.REVIVE, remaining - 1);
        return true;
    }

    /**
     * Resets the purchase counter for a new shop visit.
     */
    void startShopVisit() {
        purchasesThisVisit = 0;
    }

    /**
     * Returns the number of successful purchases during this visit.
     * @return the number of successful purchases during this visit
     */
    int purchasesThisVisit() {
        return purchasesThisVisit;
    }

    /**
     * Tests whether the one-time blue-coin unlock has been purchased.
     * @return true if the blue-coin unlock is owned
     */
    boolean isBlueCoinUnlocked() {
        return count(ShopSkill.BLUE_COIN) > 0;
    }

    /**
     * Checks balance, the three-purchase visit limit, blue unlock uniqueness and availability of body segments for shortening.
     * @param skill skill type to inspect or purchase
     * @param balance available coin balance before payment
     * @param snake snake model for this operation
     * @return true if currency, visit limit and skill-specific conditions allow purchase
     */
    boolean canPurchase(ShopSkill skill, int balance, Snake snake) {
        return purchasesThisVisit < MAX_PURCHASES_PER_VISIT && balance >= skill.cost()
                && (skill != ShopSkill.BLUE_COIN || !isBlueCoinUnlocked())
                && (skill != ShopSkill.LENGTH_DECREASE || !snake.getBody().isEmpty());
    }

    /**
     * Validates and pays for a skill, applies immediate shortening when appropriate, and records its count and the visit purchase.
     * @param skill skill type to inspect or purchase
     * @param game run model containing dimensions and currency
     * @param snake snake model for this operation
     * @return true if the skill was paid for and recorded; false if purchase was rejected
     */
    boolean purchase(ShopSkill skill, Game game, Snake snake) {
        if (!canPurchase(skill, game.getScorePoints(), snake) || !game.spendPoints(skill.cost())) {
            return false;
        }

        if (skill == ShopSkill.LENGTH_DECREASE) {
            snake.removeTailSegments(5);
        }

        counts.merge(skill, 1, Integer::sum);
        purchasesThisVisit++;
        return true;
    }

    /**
     * Returns the number recorded for a skill, or zero when absent.
     * @param skill skill type to inspect or purchase
     * @return the number recorded for a skill, or zero when absent
     */
    int count(ShopSkill skill) {
        return counts.getOrDefault(skill, 0);
    }

    /**
     * Calculates the stacked red or gold reward bonus; other coin types receive no bonus.
     * @param coin collectible to inspect
     * @return the calculated or created integer value
     */
    int bonusPointsFor(Coin coin) {
        if (coin instanceof GoldCoin) {
            return count(ShopSkill.GOLD_COIN_UPGRADE) * 5;
        }
        if (coin.getClass() == Coin.class) {
            return count(ShopSkill.RED_COIN_UPGRADE) * 2;
        }
        return 0;
    }

    /**
     * Returns an unmodifiable snapshot of the skill counts.
     * @return an unmodifiable snapshot of the skill counts
     */
    Map<ShopSkill, Integer> counts() {
        return Collections.unmodifiableMap(new EnumMap<>(counts));
    }

    /**
     * Clears purchases and unlocks, grants one starting revive card and resets the visit counter.
     */
    void reset() {
        counts.clear();
        counts.put(ShopSkill.REVIVE, 1);
        startShopVisit();
    }
}
