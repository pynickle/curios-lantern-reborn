package com.euphony.curioslantern.fabric.platform;

import com.euphony.curioslantern.platform.CuriosLanternPlatform;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class FabricPlatformHelper implements CuriosLanternPlatform {
    @Override
    public Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public List<ItemStack> getVisibleBeltItems(LivingEntity entity) {
        Optional<TrinketComponent> optionalComponent = TrinketsApi.getTrinketComponent(entity);
        if (optionalComponent.isEmpty()) {
            return List.of();
        }
        Map<String, TrinketInventory> legsGroup = optionalComponent.get().getInventory().get("legs");
        if (legsGroup == null) {
            return List.of();
        }
        TrinketInventory beltInventory = legsGroup.get("belt");
        if (beltInventory == null || beltInventory.getContainerSize() <= 0) {
            return List.of();
        }

        List<ItemStack> items = new ArrayList<>(beltInventory.getContainerSize());
        for (int i = 0; i < beltInventory.getContainerSize(); i++) {
            ItemStack stack = beltInventory.getItem(i);
            if (!stack.isEmpty()) {
                items.add(stack);
            }
        }
        return items;
    }
}
