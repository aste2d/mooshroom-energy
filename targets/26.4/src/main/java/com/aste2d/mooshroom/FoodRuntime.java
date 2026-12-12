package com.aste2d.mooshroom;

import com.google.common.collect.MapMaker;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Map;

public final class FoodRuntime {
    private static final Map<LivingEntity, State> STATES = new MapMaker().weakKeys().makeMap();
    private static final Identifier IMMUNITY = Identifier.parse("aste:dragon_meal");
    private static final int[] COLORS = {0xff69ba41,0xff68c9e0,0xffed84ad,0xffe1e7d8};
    private static final class State { int knockback, pickles, macaron, flavor, color; }
    private FoodRuntime() {}
    /** Explicit /effect clear also cancels server-only food timers and color emission. */
    public static boolean clear(LivingEntity user) {
        boolean changed = STATES.remove(user) != null;
        applyKnockback(user,false);
        return changed;
    }
    public static void register() {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer,newPlayer,alive) -> {
            State state = STATES.remove(oldPlayer);
            if (alive && state != null) STATES.put(newPlayer,state);
        });
    }
    public static int dragonEggs(ItemStack stack) {
        String id = DrinkData.id(stack);
        if (id.equals("fried_dragon_egg") || id.equals("mooshroom_big_grand")) return 1;
        if (id.matches("sandwich_dragon_egg_[123]")) return id.charAt(id.length()-1)-'0';
        return 0;
    }
    public static float saturation(LivingEntity user) { return user instanceof Player p ? p.getFoodData().getSaturationLevel() : 0; }
    public static void afterConsume(LivingEntity user, ItemStack meal, float before) {
        if (!(user.level() instanceof ServerLevel)) return;
        State state = STATES.computeIfAbsent(user,k -> new State());
        // Buffs apply to subsequent consumption, including vanilla food, milk and plain water.
        if (state.pickles > 0) absorb(user,6000,0);
        else if (state.macaron > 0) absorb(user,800,0);
        String id = DrinkData.id(meal);
        if (id.equals("sauteed_kale")) state.pickles = 6000;
        if (id.equals("macaron")) state.macaron = 800;
        state.knockback = Math.max(state.knockback,dragonEggs(meal)*12000);
        applyKnockback(user,state.knockback > 0);
        if (!id.isEmpty() && before < 20 && saturation(user) >= 20) {
            int amplifier = 0;
            if (BurgerRecipes.BURGERS.contains(id)) {
                amplifier = switch (BurgerRecipes.filling(meal)) {
                    case "minecraft:golden_apple" -> 1;
                    case "minecraft:enchanted_golden_apple" -> 4;
                    default -> 0;
                };
            }
            absorb(user,12000*BurgerRecipes.multiplier(meal),amplifier);
        }
        int flavor = DrinkData.flavor(meal);
        if (flavor >= 0) {
            state.flavor = Math.round(6000*DrinkData.multiplier(DrinkData.ice(meal)));
            state.color = COLORS[flavor];
        }
    }
    private static void absorb(LivingEntity user,int ticks,int amplifier) {
        user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,ticks,amplifier,false,false,true));
        user.setAbsorptionAmount(Math.max(user.getAbsorptionAmount(),4f*(amplifier+1)));
    }
    private static void applyKnockback(LivingEntity user,boolean active) {
        for (var holder : java.util.List.of(Attributes.KNOCKBACK_RESISTANCE,Attributes.EXPLOSION_KNOCKBACK_RESISTANCE)) {
            var attribute = user.getAttribute(holder);
            if (attribute == null) continue;
            if (active && !attribute.hasModifier(IMMUNITY)) attribute.addTransientModifier(new AttributeModifier(IMMUNITY,3,AttributeModifier.Operation.ADD_VALUE));
            else if (!active) attribute.removeModifier(IMMUNITY);
        }
    }
    public static void tick(LivingEntity user) {
        if (!(user.level() instanceof ServerLevel level)) return;
        var state = STATES.get(user);
        if (state == null) return;
        if (!user.isAlive()) { applyKnockback(user,false); STATES.remove(user); return; }
        applyKnockback(user,state.knockback > 0);
        if (state.flavor > 0 && user.tickCount % 10 == 0) {
            level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,state.color),user.getX(),user.getY()+0.6,user.getZ(),2,0.3,0.45,0.3,0);
        }
        if (state.knockback > 0 && --state.knockback == 0) applyKnockback(user,false);
        if (state.pickles > 0) state.pickles--;
        if (state.macaron > 0) state.macaron--;
        if (state.flavor > 0) state.flavor--;
        if (state.knockback+state.pickles+state.macaron+state.flavor == 0) STATES.remove(user);
    }
    public static void save(LivingEntity user,ValueOutput out) {
        var s = STATES.get(user);
        if (s == null || !user.isAlive()) return;
        var tag = out.child("aste_food_timers");
        tag.putInt("knockback",s.knockback); tag.putInt("pickles",s.pickles); tag.putInt("macaron",s.macaron);
        tag.putInt("flavor",s.flavor); tag.putInt("color",s.color);
    }
    public static void load(LivingEntity user,ValueInput input) {
        var tag = input.childOrEmpty("aste_food_timers");
        var s = new State();
        s.knockback = Math.clamp(tag.getIntOr("knockback",0),0,36000);
        s.pickles = Math.clamp(tag.getIntOr("pickles",0),0,6000);
        s.macaron = Math.clamp(tag.getIntOr("macaron",0),0,800);
        s.flavor = Math.clamp(tag.getIntOr("flavor",0),0,7620); s.color = tag.getIntOr("color",COLORS[0]);
        if (user.isAlive() && s.knockback+s.pickles+s.macaron+s.flavor > 0) STATES.put(user,s);
        else STATES.remove(user);
        applyKnockback(user,s.knockback > 0);
    }
}
