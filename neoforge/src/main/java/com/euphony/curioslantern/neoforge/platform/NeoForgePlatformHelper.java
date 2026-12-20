package com.euphony.curioslantern.neoforge.platform;

import com.euphony.curioslantern.platform.CuriosLanternPlatform;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class NeoForgePlatformHelper implements CuriosLanternPlatform {
    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public List<ItemStack> getVisibleBeltItems(LivingEntity entity) {
        Optional<ICuriosItemHandler> optionalInventory = CuriosApi.getCuriosInventory(entity);
        if (optionalInventory.isEmpty()) {
            return List.of();
        }
        Optional<ICurioStacksHandler> optionalBelt = optionalInventory.get().getStacksHandler("belt");
        if (optionalBelt.isEmpty()) {
            return List.of();
        }
        ICurioStacksHandler beltHandler = optionalBelt.get();
        if (!beltHandler.isVisible()) {
            return List.of();
        }
        IDynamicStackHandler stacks = beltHandler.getStacks();
        IDynamicStackHandler cosmeticStacks = beltHandler.getCosmeticStacks();
        NonNullList<Boolean> renders = beltHandler.getRenders();

        int slotCount = stacks.getSlots();
        List<ItemStack> items = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            boolean visible = i >= renders.size() || Boolean.TRUE.equals(renders.get(i));
            if (!visible) {
                continue;
            }
            ItemStack cosmetic = (cosmeticStacks != null && i < cosmeticStacks.getSlots())
                    ? cosmeticStacks.getStackInSlot(i)
                    : ItemStack.EMPTY;
            ItemStack stack = !cosmetic.isEmpty() ? cosmetic : stacks.getStackInSlot(i);
            if (!stack.isEmpty()) {
                items.add(stack);
            }
        }
        return items;
    }
}
