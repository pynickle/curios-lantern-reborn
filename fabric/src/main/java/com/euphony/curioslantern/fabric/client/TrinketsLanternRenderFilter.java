package com.euphony.curioslantern.fabric.client;

import com.euphony.curioslantern.model.SizeTierResolver;
import eu.pb4.trinkets.api.DefaultTrinketSlots;
import eu.pb4.trinkets.api.SlotType;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;

public final class TrinketsLanternRenderFilter {
    private TrinketsLanternRenderFilter() {
    }

    public static boolean shouldSuppress(boolean isAvatar, String slotId, boolean isWearableLantern) {
        return isAvatar && DefaultTrinketSlots.LEGS_BELT.equals(slotId) && isWearableLantern;
    }

    public static boolean shouldSuppress(TrinketSlotAccess access, ItemStack stack) {
        if (access == null || stack == null || stack.isEmpty()) {
            return false;
        }
        TrinketInventory inventory = access.inventory();
        if (inventory == null) {
            return false;
        }
        TrinketAttachment attachment = inventory.getAttachment();
        boolean isAvatar = attachment != null && attachment.getEntity() instanceof Avatar;
        SlotType slotType = access.slotType();
        String slotId = slotType != null ? slotType.getId() : null;
        return shouldSuppress(isAvatar, slotId, SizeTierResolver.resolve(stack).isPresent());
    }
}
