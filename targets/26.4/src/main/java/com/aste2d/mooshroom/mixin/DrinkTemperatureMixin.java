package com.aste2d.mooshroom.mixin;
import com.aste2d.mooshroom.DrinkRuntime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class DrinkTemperatureMixin {
    @Inject(method="aiStep",at=@At("HEAD"))private void aste$cool(CallbackInfo ci){DrinkRuntime.beforeTick((LivingEntity)(Object)this);}
    @Inject(method="aiStep",at=@At("TAIL"))private void aste$clocks(CallbackInfo ci){DrinkRuntime.afterTick((LivingEntity)(Object)this);com.aste2d.mooshroom.FoodRuntime.tick((LivingEntity)(Object)this);}
    @Redirect(method="aiStep",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;setTicksFrozen(I)V"))
    private void aste$replaceThaw(LivingEntity entity,int frozen){DrinkRuntime.applyThaw(entity,frozen);}
    @Inject(method="aiStep",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;updateFrozenEffectMovementSpeedPenalty()V"))
    private void aste$naturalFrost(CallbackInfo ci){DrinkRuntime.afterEnvironment((LivingEntity)(Object)this);}
    @Redirect(method="updateFrozenEffectMovementSpeedPenalty",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getPercentFrozen()F"))
    private float aste$naturalFrostAmount(LivingEntity entity){return DrinkRuntime.suppressColdSlowdown(entity) ? 0f : DrinkRuntime.naturalFrostPercent(entity);}
    @Inject(method="hurtServer",at=@At("HEAD"),cancellable=true)
    private void aste$warm(ServerLevel level,DamageSource source,float amount,CallbackInfoReturnable<Boolean> cir){if(source.is(DamageTypes.FREEZE)&&DrinkRuntime.preventsFreezing((LivingEntity)(Object)this))cir.setReturnValue(false);}
}
