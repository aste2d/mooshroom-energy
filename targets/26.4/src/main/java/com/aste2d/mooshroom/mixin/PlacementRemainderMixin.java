package com.aste2d.mooshroom.mixin;

import com.aste2d.mooshroom.MooshroomItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemStack.class)
public abstract class PlacementRemainderMixin {
    // Vanilla captured this copy before placement. Drink completion takes a separate path.
    @ModifyArg(method = "useOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;transformAfterSuccessfulInteraction(Lnet/minecraft/world/InteractionResult$Success;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult$Success;"), index = 2)
    private ItemStack mooshroom$keepContainerInPlacedServing(ItemStack beforeUse) {
        if (beforeUse.getItem() instanceof MooshroomItem) beforeUse.remove(DataComponents.USE_REMAINDER);
        return beforeUse;
    }
}
