package com.aste2d.mooshroom.mixin;
import com.aste2d.mooshroom.DrinkRuntime;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Entity.class)
public abstract class DrinkEntityMixin {
    @Inject(method={"igniteForTicks","setRemainingFireTicks"},at=@At("HEAD"),cancellable=true)
    private void aste$preventIgnition(int ticks,CallbackInfo ci){if(ticks>0&&DrinkRuntime.preventsIgnition((Entity)(Object)this))ci.cancel();}
    @Inject(method="saveWithoutId",at=@At("TAIL"))private void aste$save(ValueOutput out,CallbackInfo ci){if((Object)this instanceof LivingEntity living){DrinkRuntime.save(living,out);com.aste2d.mooshroom.FoodRuntime.save(living,out);}}
    @Inject(method="load",at=@At("TAIL"))private void aste$load(ValueInput input,CallbackInfo ci){if((Object)this instanceof LivingEntity living){DrinkRuntime.load(living,input);com.aste2d.mooshroom.FoodRuntime.load(living,input);}}
}
