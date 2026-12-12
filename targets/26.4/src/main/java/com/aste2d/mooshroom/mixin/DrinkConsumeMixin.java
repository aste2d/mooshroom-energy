package com.aste2d.mooshroom.mixin;
import com.aste2d.mooshroom.DrinkRuntime;
import com.aste2d.mooshroom.FoodRuntime;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(Consumable.class)
public abstract class DrinkConsumeMixin {
    @WrapMethod(method="onConsume")
    private ItemStack aste$consume(Level level, LivingEntity user, ItemStack stack, Operation<ItemStack> original) {
        if (!(level instanceof ServerLevel server)) return original.call(level,user,stack);
        com.aste2d.mooshroom.CatalogUpgrade.apply(stack);
        var meal = stack.copyWithCount(1);
        float before = FoodRuntime.saturation(user);
        DrinkRuntime.onConsume(server,user,meal);
        var result = original.call(level,user,stack);
        FoodRuntime.afterConsume(user,meal,before);
        return result;
    }
}
