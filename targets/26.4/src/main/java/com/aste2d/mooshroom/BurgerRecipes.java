package com.aste2d.mooshroom;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.*;

/** Ingredient identity and nutrition survive crafting and placed-food pickup. */
public final class BurgerRecipes extends CustomRecipe {
    public static final List<String> EGGS = List.of("fried_egg","fried_blue_egg","fried_brown_egg","fried_turtle_egg","fried_sniffer_egg","fried_dragon_egg");
    public static final List<String> BURGERS = List.of("mooshroom_big","mooshroom_big_blue_egg","mooshroom_big_brown_egg","mooshroom_big_turtle_egg","mooshroom_big_sniffer_egg","mooshroom_big_grand");
    public static final RecipeSerializer<BurgerRecipes> SERIALIZER = new RecipeSerializer<>(
        Codec.STRING.fieldOf("egg").xmap(BurgerRecipes::new, r -> r.egg),
        ByteBufCodecs.STRING_UTF8.<net.minecraft.network.RegistryFriendlyByteBuf>cast().map(BurgerRecipes::new, r -> r.egg));
    private final String egg;
    public BurgerRecipes(String egg) { this.egg = egg; }
    public static void register() { Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,Identifier.parse("aste:burger_mixing"),SERIALIZER); }
    @Override public RecipeSerializer<BurgerRecipes> getSerializer() { return SERIALIZER; }
    @Override public boolean matches(CraftingInput input, Level level) { return !assemble(input).isEmpty(); }
    @Override public ItemStack assemble(CraftingInput input) {
        if (input.ingredientCount() != 4 || !EGGS.contains(egg)) return ItemStack.EMPTY;
        int breads = 0, eggs = 0;
        ItemStack filling = ItemStack.EMPTY;
        for (ItemStack slot : input.items()) {
            if (slot.isEmpty()) continue;
            if (slot.is(Items.BREAD)) breads++;
            else if (DrinkData.id(slot).equals(egg)) eggs++;
            else if (isFilling(slot) && filling.isEmpty()) filling = slot;
            else return ItemStack.EMPTY;
        }
        if (breads != 2 || eggs != 1 || filling.isEmpty()) return ItemStack.EMPTY;
        var result = new ItemStack(MooshroomItems.all().get(BURGERS.get(EGGS.indexOf(egg))));
        configure(result, filling.getItem());
        return result;
    }
    public static boolean isFilling(ItemStack stack) {
        return List.of(Items.COOKED_BEEF,Items.COOKED_PORKCHOP,Items.COOKED_MUTTON,Items.COOKED_CHICKEN,
            Items.COOKED_RABBIT,Items.COOKED_COD,Items.COOKED_SALMON,Items.GOLDEN_CARROT,Items.GOLDEN_APPLE,Items.ENCHANTED_GOLDEN_APPLE).contains(stack.getItem());
    }
    public static int multiplier(ItemStack stack) { return BURGERS.indexOf(DrinkData.id(stack)) >= 3 ? 2 : 1; }
    public static String filling(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag()
            .getCompoundOrEmpty("aste_burger").getStringOr("filling","minecraft:cooked_beef");
    }
    public static List<MobEffectInstance> effects(Item item) {
        if (item == Items.COOKED_BEEF) return List.of(new MobEffectInstance(MobEffects.STRENGTH,220,1));
        if (item == Items.COOKED_PORKCHOP) return List.of(new MobEffectInstance(MobEffects.STRENGTH,440));
        if (item == Items.COOKED_MUTTON) return List.of(new MobEffectInstance(MobEffects.STRENGTH,300,1));
        if (item == Items.COOKED_CHICKEN) return List.of(new MobEffectInstance(MobEffects.SLOW_FALLING,200),new MobEffectInstance(MobEffects.LEVITATION,100));
        if (item == Items.COOKED_RABBIT) return List.of(new MobEffectInstance(MobEffects.JUMP_BOOST,1200,1));
        if (item == Items.COOKED_COD) return List.of(new MobEffectInstance(MobEffects.REGENERATION,20,2));
        if (item == Items.COOKED_SALMON) return List.of(new MobEffectInstance(MobEffects.REGENERATION,40,1));
        if (item == Items.GOLDEN_CARROT) return List.of(new MobEffectInstance(MobEffects.SPEED,600),new MobEffectInstance(MobEffects.NIGHT_VISION,3600));
        if (item == Items.GOLDEN_APPLE) return List.of(new MobEffectInstance(MobEffects.REGENERATION,100,1),new MobEffectInstance(MobEffects.ABSORPTION,6000));
        if (item == Items.ENCHANTED_GOLDEN_APPLE) return List.of(new MobEffectInstance(MobEffects.REGENERATION,400,1),new MobEffectInstance(MobEffects.RESISTANCE,6000),new MobEffectInstance(MobEffects.FIRE_RESISTANCE,6000),new MobEffectInstance(MobEffects.ABSORPTION,6000,3));
        return List.of();
    }
    public static void configure(ItemStack stack, Item filling) {
        int index = BURGERS.indexOf(DrinkData.id(stack));
        if (index < 0) return;
        var egg = MooshroomItems.all().get(EGGS.get(index)).components();
        var bread = Items.BREAD.components();
        var meat = filling.components();
        FoodProperties a = bread.get(DataComponents.FOOD), b = egg.get(DataComponents.FOOD), c = meat.get(DataComponents.FOOD);
        stack.set(DataComponents.FOOD,new FoodProperties(a.nutrition()+b.nutrition()+c.nutrition(),a.saturation()+b.saturation()+c.saturation(),false));
        var base = stack.getItem().components().get(DataComponents.CONSUMABLE);
        float seconds = bread.get(DataComponents.CONSUMABLE).consumeSeconds()+egg.get(DataComponents.CONSUMABLE).consumeSeconds()+meat.get(DataComponents.CONSUMABLE).consumeSeconds();
        stack.set(DataComponents.CONSUMABLE,new Consumable(seconds,base.animation(),base.sound(),false,
            List.of(new ApplyStatusEffectsConsumeEffect(effects(filling).stream().map(e -> e.withScaledDuration(multiplier(stack))).toList(),1f))));
        CustomData.update(DataComponents.CUSTOM_DATA,stack,tag -> {
            var data = new net.minecraft.nbt.CompoundTag();
            data.putString("filling",BuiltInRegistries.ITEM.getKey(filling).toString());
            tag.put("aste_burger",data);
        });
        stack.set(DataComponents.LORE,new ItemLore(List.of(Component.translatable(filling.getDescriptionId()))));
    }
}
