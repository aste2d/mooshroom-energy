package com.aste2d.mooshroom;

import com.google.common.collect.MapMaker;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Map;

/** Server-only temperature clocks, not status effects, so there are no particles or effect icons. */
public final class DrinkRuntime {
    // Minecraft Entity.equals compares numeric IDs, which are reused on respawn.
    // Guava weak keys use identity, preventing a new body from inheriting a dead body's timers.
    private static final Map<LivingEntity,Temperature> TEMPERATURES=new MapMaker().weakKeys().makeMap();
    private static final class Temperature {int cold,fire,warm,naturalFrozen;boolean frost;}
    private DrinkRuntime(){}
    public static boolean clear(LivingEntity user) {
        var state=TEMPERATURES.remove(user);
        if(state==null)return false;
        // Keep genuine environmental freezing; remove only the drink's contribution.
        if(state.frost)user.setTicksFrozen(Math.min(user.getTicksFrozen(),state.naturalFrozen));
        return true;
    }
    public static void register() {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer,newPlayer,alive)->{
            var state=TEMPERATURES.remove(oldPlayer);
            if(alive&&state!=null)TEMPERATURES.put(newPlayer,state);
        });
    }
    public static void onConsume(ServerLevel level,LivingEntity user,ItemStack stack){
        if(!DrinkData.drink(stack))return;
        int tier=DrinkData.ice(stack);
        var state=TEMPERATURES.computeIfAbsent(user,x->new Temperature());
        state.cold=Math.max(state.cold,DrinkData.coldTicks(tier));
        if(tier>0){user.clearFire();if(!state.frost)state.naturalFrozen=user.getTicksFrozen();state.frost=true;}
        if(DrinkData.frappe(stack)){state.fire=Math.max(state.fire,DrinkData.fireTicks(tier));user.clearFire();}
        if(DrinkData.hot(stack))state.warm=Math.max(state.warm,3600);
        float bonus=DrinkData.multiplier(tier);
        for(var raw:DrinkData.payloads(stack)) if(raw instanceof CompoundTag p){
            var contents=DrinkData.contents(p);
            if(DrinkData.flavor(stack)>=0) contents=hiddenContents(contents,DrinkData.flavor(stack));
            float scale=p.getFloatOr("scale",1f)*bonus;
            String delivery=p.getStringOr("delivery","drink");
            if(delivery.equals("drink")) contents.applyToLivingEntity(user,scale);
            else {
                var potion=new ItemStack(delivery.equals("lingering")?Items.LINGERING_POTION:Items.SPLASH_POTION);
                potion.set(DataComponents.POTION_CONTENTS,contents);
                potion.set(DataComponents.POTION_DURATION_SCALE,scale);
                var hit=new BlockHitResult(user.position(),Direction.UP,BlockPos.containing(user.position()).below(),false);
                if(delivery.equals("lingering"))new InstantLingering(level,user,potion).impact(hit);
                else new InstantSplash(level,user,potion).impact(hit);
            }
        }
    }
    private static net.minecraft.world.item.alchemy.PotionContents hiddenContents(net.minecraft.world.item.alchemy.PotionContents source,int flavor) {
        var effects=new java.util.ArrayList<net.minecraft.world.effect.MobEffectInstance>();
        for(var e:source.getAllEffects()) effects.add(new net.minecraft.world.effect.MobEffectInstance(e.getEffect(),e.getDuration(),e.getAmplifier(),e.isAmbient(),false,e.showIcon()));
        return new net.minecraft.world.item.alchemy.PotionContents(java.util.Optional.empty(),java.util.Optional.of(new int[]{0x69ba41,0x68c9e0,0xed84ad,0xe1e7d8}[flavor]),effects,source.customName());
    }
    private static final class InstantSplash extends ThrownSplashPotion {
        InstantSplash(ServerLevel level,LivingEntity owner,ItemStack stack){super(level,owner,stack);setPos(owner.position());}
        void impact(HitResult hit){super.onHit(hit);}
    }
    private static final class InstantLingering extends ThrownLingeringPotion {
        InstantLingering(ServerLevel level,LivingEntity owner,ItemStack stack){super(level,owner,stack);setPos(owner.position());}
        void impact(HitResult hit){super.onHit(hit);}
    }
    public static void beforeTick(LivingEntity user){
        if(user.level().isClientSide())return;
        var state=TEMPERATURES.get(user);if(state==null)return;
        if(!user.isAlive()){TEMPERATURES.remove(user);return;}
        if(state.fire>0)user.clearFire();
    }
    /** Called only at vanilla's outside-powder-snow thaw branch, after block contacts. */
    public static void applyThaw(LivingEntity user,int vanillaFrozen){
        var state=TEMPERATURES.get(user);
        if(state!=null)state.naturalFrozen=Math.min(state.naturalFrozen,user.getTicksFrozen());
        if(state!=null&&state.cold>0&&user.canFreeze())user.setTicksFrozen(Math.min(user.getTicksRequiredToFreeze(),user.getTicksFrozen()+1));
        else user.setTicksFrozen(vanillaFrozen);
    }
    public static void afterEnvironment(LivingEntity user){
        var state=TEMPERATURES.get(user);if(state==null||!state.frost)return;
        // Keep the genuine powder-snow contribution separate: drinking must not
        // erase its movement penalty, nor add a penalty of its own.
        state.naturalFrozen=user.isInPowderSnow&&user.canFreeze()
                ?Math.min(user.getTicksRequiredToFreeze(),state.naturalFrozen+1)
                :Math.max(0,state.naturalFrozen-2);
        state.naturalFrozen=Math.min(state.naturalFrozen,user.getTicksFrozen());
    }
    public static void afterTick(LivingEntity user){
        if(user.level().isClientSide())return;
        var state=TEMPERATURES.get(user);if(state==null)return;
        if(state.cold>0)state.cold--;if(state.fire>0)state.fire--;if(state.warm>0)state.warm--;
        if(state.cold==0&&user.getTicksFrozen()==0)state.frost=false;
        if(state.cold==0&&state.fire==0&&state.warm==0&&!state.frost)TEMPERATURES.remove(user);
    }
    public static boolean suppressColdSlowdown(LivingEntity user){var s=TEMPERATURES.get(user);return s!=null&&s.frost&&s.naturalFrozen==0;}
    public static float naturalFrostPercent(LivingEntity user){var s=TEMPERATURES.get(user);return s!=null&&s.frost?Math.min(1f,(float)s.naturalFrozen/user.getTicksRequiredToFreeze()):user.getPercentFrozen();}
    public static boolean preventsIgnition(Entity entity){return entity instanceof LivingEntity living&&TEMPERATURES.containsKey(living)&&TEMPERATURES.get(living).fire>0;}
    public static boolean preventsFreezing(LivingEntity entity){var s=TEMPERATURES.get(entity);return s!=null&&s.warm>0;}
    public static void save(LivingEntity entity,ValueOutput out){
        var s=TEMPERATURES.get(entity);if(s==null||!entity.isAlive())return;
        var tag=out.child("aste_temperature");tag.putInt("cold",s.cold);tag.putInt("fire",s.fire);tag.putInt("warm",s.warm);tag.putBoolean("frost",s.frost);tag.putInt("natural_frozen",s.naturalFrozen);
    }
    public static void load(LivingEntity entity,ValueInput input){
        var tag=input.childOrEmpty("aste_temperature");var s=new Temperature();
        s.cold=Math.clamp(tag.getIntOr("cold",0),0,540);s.fire=Math.clamp(tag.getIntOr("fire",0),0,540);s.warm=Math.clamp(tag.getIntOr("warm",0),0,3600);s.frost=tag.getBooleanOr("frost",false);
        s.naturalFrozen=Math.clamp(tag.getIntOr("natural_frozen",0),0,entity.getTicksRequiredToFreeze());
        if(entity.isAlive()&&(s.cold+s.fire+s.warm>0||s.frost))TEMPERATURES.put(entity,s);else TEMPERATURES.remove(entity);
    }
}
