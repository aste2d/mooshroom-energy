package com.aste2d.mooshroom.mixin;
import com.aste2d.mooshroom.DrinkData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(SingleItemRecipe.class)
public abstract class DrinkHeatingMixin {
    @Inject(method="assemble(Lnet/minecraft/world/item/crafting/SingleRecipeInput;)Lnet/minecraft/world/item/ItemStack;",at=@At("RETURN"),cancellable=true)
    private void aste$heat(SingleRecipeInput input,CallbackInfoReturnable<ItemStack> cir){cir.setReturnValue(DrinkData.heated(input.item(),cir.getReturnValue()));}
}
