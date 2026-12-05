package com.comp2042;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Picks three offers and reserves one slot for the unpurchased blue coin unlock. */
final class ShopOfferRules {
    /** Configured slot count. */
    static final int SLOT_COUNT = 3;
    /** Configured standard skills. */
    private static final List<ShopSkill> STANDARD_SKILLS = List.of(
            ShopSkill.RED_COIN_UPGRADE, ShopSkill.GOLD_COIN_UPGRADE, ShopSkill.LENGTH_DECREASE, ShopSkill.REVIVE);

    /**
     * Prevents instantiation of this utility class.
     */
    private ShopOfferRules() {
    }

    /**
     * Selects three distinct offers, reserving the last slot for blue unlock until it is owned.
     * @param random random source used to choose positions or offers
     * @param blueUnlocked whether blue-coin generation has been unlocked
     * @return the calculated or created offer list
     */
    static List<ShopSkill> reroll(Random random, boolean blueUnlocked) {
        var available = new ArrayList<>(STANDARD_SKILLS);
        var offers = new ArrayList<ShopSkill>(SLOT_COUNT);
        int randomSlots = blueUnlocked ? SLOT_COUNT : SLOT_COUNT - 1;
        for (int i = 0; i < randomSlots; i++) {
            offers.add(available.remove(random.nextInt(available.size())));
        }
        if (!blueUnlocked) {
            offers.add(ShopSkill.BLUE_COIN);
        }
        return List.copyOf(offers);
    }

    /**
     * Replaces the final blue-unlock slot with a standard skill absent from the other offers.
     * @param offers current three-slot offer list
     * @param random random source used to choose positions or offers
     * @return the calculated or created offer list
     */
    static List<ShopSkill> replaceBlueOffer(List<ShopSkill> offers, Random random) {
        var available = new ArrayList<>(STANDARD_SKILLS);
        available.removeAll(offers);
        var updated = new ArrayList<>(offers);
        updated.set(SLOT_COUNT - 1, available.get(random.nextInt(available.size())));
        return List.copyOf(updated);
    }
}
