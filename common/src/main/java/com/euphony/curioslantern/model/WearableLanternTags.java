package com.euphony.curioslantern.model;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class WearableLanternTags {
    public static final String MOD_ID = "curios_lantern";

    public static final TagKey<Item> LANTERNS = itemTag("lanterns");
    public static final TagKey<Item> MEDIUM_LANTERNS = itemTag("medium_lanterns");
    public static final TagKey<Item> LARGE_LANTERNS = itemTag("large_lanterns");

    private WearableLanternTags() {
    }

    private static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, path));
    }
}
