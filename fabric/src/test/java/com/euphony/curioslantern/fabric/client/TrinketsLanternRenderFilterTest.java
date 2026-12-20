package com.euphony.curioslantern.fabric.client;

import eu.pb4.trinkets.api.DefaultTrinketSlots;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrinketsLanternRenderFilterTest {

    @Test
    void suppressesBuiltInTrinketsRenderingForAvatarBeltLanterns() {
        assertTrue(TrinketsLanternRenderFilter.shouldSuppress(true, DefaultTrinketSlots.LEGS_BELT, true));
    }

    @Test
    void preservesNonLanternTrinketsInBeltSlot() {
        assertFalse(TrinketsLanternRenderFilter.shouldSuppress(true, DefaultTrinketSlots.LEGS_BELT, false));
    }

    @Test
    void preservesLanternsInNonBeltSlotsAndOnNonAvatarEntities() {
        assertFalse(TrinketsLanternRenderFilter.shouldSuppress(true, DefaultTrinketSlots.HEAD_HAT, true));
        assertFalse(TrinketsLanternRenderFilter.shouldSuppress(true, DefaultTrinketSlots.CHEST_BACK, true));
        assertFalse(TrinketsLanternRenderFilter.shouldSuppress(false, DefaultTrinketSlots.LEGS_BELT, true));
        assertFalse(TrinketsLanternRenderFilter.shouldSuppress(true, null, true));
    }
}
