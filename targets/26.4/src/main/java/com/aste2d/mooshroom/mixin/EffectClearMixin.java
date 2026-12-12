package com.aste2d.mooshroom.mixin;

import com.aste2d.mooshroom.DrinkRuntime;
import com.aste2d.mooshroom.FoodRuntime;
import net.minecraft.server.commands.EffectCommands;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Only an explicit clear-all command resets custom timers; clearing one effect does not. */
@Mixin(EffectCommands.class)
public abstract class EffectClearMixin {
    @Redirect(method="clearEffects",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
    private static boolean aste$clearAll(LivingEntity user) {
        boolean vanilla=user.removeAllEffects();
        boolean food=FoodRuntime.clear(user);
        boolean drink=DrinkRuntime.clear(user);
        return vanilla || food || drink;
    }
}
