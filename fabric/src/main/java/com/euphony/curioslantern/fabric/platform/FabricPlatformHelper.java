package com.euphony.curioslantern.fabric.platform;

import com.euphony.curioslantern.platform.CuriosLanternPlatform;
import eu.pb4.trinkets.api.DefaultTrinketSlots;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FabricPlatformHelper implements CuriosLanternPlatform {
    @Override
    public Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public List<ItemStack> getVisibleBeltItems(LivingEntity entity) {
        TrinketAttachment attachment = TrinketsApi.getAttachment(entity);
        if (attachment == null) {
            return List.of();
        }
        TrinketInventory beltInventory = attachment.getInventory(DefaultTrinketSlots.LEGS_BELT);
        if (beltInventory == null || beltInventory.getContainerSize() <= 0) {
            return List.of();
        }

        int slotCount = beltInventory.getContainerSize();
        boolean hasCosmetics = beltInventory.hasCosmeticItems();
        List<ItemStack> items = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            if (!beltInventory.isVisible(i)) {
                continue;
            }
            ItemStack cosmetic = hasCosmetics ? beltInventory.getCosmeticItem(i) : ItemStack.EMPTY;
            ItemStack stack = !cosmetic.isEmpty() ? cosmetic : beltInventory.getItem(i);
            if (!stack.isEmpty()) {
                items.add(stack);
            }
        }
        return items;
    }
}
