package com.euphony.curioslantern.platform;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;

public final class Platform {
    private static final CuriosLanternPlatform PLATFORM = ServiceLoader.load(CuriosLanternPlatform.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No Curios Lantern platform service found"));

    private Platform() {
    }

    public static Path getConfigDirectory() {
        return PLATFORM.getConfigDirectory();
    }

    public static List<ItemStack> getVisibleBeltItems(LivingEntity entity) {
        return PLATFORM.getVisibleBeltItems(entity);
    }
}
