package com.euphony.curioslantern.fabric.mixin.client;

import com.euphony.curioslantern.fabric.client.TrinketsLanternRenderFilter;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.impl.client.render.TrinketRenderLayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.BiConsumer;

@Mixin(TrinketRenderLayer.class)
public abstract class TrinketRenderLayerMixin {
    @ModifyArg(
            method = "extract",
            at = @At(
                    value = "INVOKE",
                    target = "Leu/pb4/trinkets/impl/LivingEntityTrinketAttachment;forEachVisible(Ljava/util/function/BiConsumer;)V"
            ),
            index = 0
    )
    private BiConsumer<TrinketSlotAccess, ItemStack> curiosLantern$skipHandledBeltLanterns(
            BiConsumer<TrinketSlotAccess, ItemStack> original
    ) {
        return (access, stack) -> {
            if (TrinketsLanternRenderFilter.shouldSuppress(access, stack)) {
                return;
            }
            original.accept(access, stack);
        };
    }
}
