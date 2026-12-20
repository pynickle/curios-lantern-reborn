package com.euphony.curioslantern.model;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LanternBlock;

import java.util.Optional;

public final class SizeTierResolver {
    private SizeTierResolver() {
    }

    public static Optional<SizeTier> resolve(
            boolean isLargeTag,
            boolean isMediumTag,
            boolean isStandardTag,
            boolean isLanternBlock
    ) {
        if (isLargeTag) {
            return Optional.of(SizeTier.LARGE);
        }
        if (isMediumTag) {
            return Optional.of(SizeTier.MEDIUM);
        }
        if (isStandardTag || isLanternBlock) {
            return Optional.of(SizeTier.STANDARD);
        }
        return Optional.empty();
    }

    public static Optional<SizeTier> resolve(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        boolean isLarge = stack.is(WearableLanternTags.LARGE_LANTERNS);
        boolean isMedium = stack.is(WearableLanternTags.MEDIUM_LANTERNS);
        boolean isStandard = stack.is(WearableLanternTags.LANTERNS);
        boolean isLanternBlock = stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof LanternBlock;
        return resolve(isLarge, isMedium, isStandard, isLanternBlock);
    }
}
