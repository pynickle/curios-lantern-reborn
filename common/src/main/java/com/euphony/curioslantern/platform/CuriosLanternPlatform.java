package com.euphony.curioslantern.platform;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.List;

public interface CuriosLanternPlatform {
    Path getConfigDirectory();

    List<ItemStack> getVisibleBeltItems(LivingEntity entity);
}
