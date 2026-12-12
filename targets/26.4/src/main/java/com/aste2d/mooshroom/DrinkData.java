package com.aste2d.mooshroom;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import java.util.ArrayList;
import java.util.List;

/** Raw potion contents stay unscaled; an ice bonus is applied exactly once, at use. */
public final class DrinkData {
    public static final String KEY = "aste_drink";
    public static final String[] ENERGY = {"mooshroom_energy", "mooshroom_energy_absolute_zero", "mooshroom_energy_pink", "mooshroom_energy_zero_ultra"};
    public static final String[] COCKTAIL = {"cocktail_classic", "cocktail_absolute_zero", "cocktail_pink", "cocktail_zero_sugar"};
    public static final String[] FLAVORS = {"berry", "sunflower", "chocolate", "blossom"};
    private DrinkData() {}

    public static String id(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("aste") ? id.getPath() : "";
    }
    public static int flavor(ItemStack stack) {
        String id = id(stack);
        for (int i=0;i<4;i++) if (ENERGY[i].equals(id) || COCKTAIL[i].equals(id)) return i;
        return -1;
    }
    public static boolean energy(ItemStack stack) { return id(stack).startsWith("mooshroom_energy"); }
    public static boolean icedWater(ItemStack stack) { return id(stack).startsWith("iced_water_"); }
    public static boolean cocktail(ItemStack stack) { return id(stack).startsWith("cocktail_"); }
    public static boolean frappe(ItemStack stack) { return id(stack).endsWith("_frappe"); }
    public static boolean hot(ItemStack stack) { return id(stack).endsWith("_hot_drink"); }
    public static boolean glass(ItemStack stack) { return icedWater(stack)||cocktail(stack)||frappe(stack)||hot(stack); }
    public static boolean drink(ItemStack stack) { return glass(stack)||energy(stack); }
    public static boolean renamed(ItemStack stack) {return stack.has(DataComponents.CUSTOM_NAME)&&!java.util.Objects.equals(stack.get(DataComponents.CUSTOM_NAME),stack.getItem().components().get(DataComponents.CUSTOM_NAME));}
    public static boolean potion(ItemStack stack) { return stack.is(Items.POTION)||stack.is(Items.SPLASH_POTION)||stack.is(Items.LINGERING_POTION); }
    public static boolean water(ItemStack stack) {
        var contents=stack.get(DataComponents.POTION_CONTENTS);
        return stack.is(Items.POTION) && contents!=null && contents.is(Potions.WATER) && contents.customEffects().isEmpty();
    }
    public static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompoundOrEmpty(KEY);
    }
    public static int ice(ItemStack stack) {
        int fallback=switch(id(stack)) {case "iced_water_i" -> 1; case "iced_water_ii" -> 2; case "iced_water_iii" -> 3; default -> frappe(stack)?1:0;};
        return Math.clamp(data(stack).getIntOr("ice",fallback),0,3);
    }
    public static float multiplier(int tier) {return switch(tier) {case 1->1.03f;case 2->1.09f;case 3->1.27f;default->1f;};}
    public static int coldTicks(int tier) {return switch(tier) {case 1->60;case 2->180;case 3->540;default->0;};}
    public static int fireTicks(int tier) {return coldTicks(tier);}
    public static ListTag payloads(ItemStack stack) {return data(stack).getListOrEmpty("potions").copy();}
    public static CompoundTag potionPayload(ItemStack stack) {
        var tag=new CompoundTag();
        tag.putString("delivery",stack.is(Items.SPLASH_POTION)?"splash":stack.is(Items.LINGERING_POTION)?"lingering":"drink");
        var lookup=RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        tag.store("contents",PotionContents.CODEC,lookup.createSerializationContext(NbtOps.INSTANCE),stack.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY));
        tag.putFloat("scale",stack.getOrDefault(DataComponents.POTION_DURATION_SCALE,1f));
        return tag;
    }
    public static PotionContents contents(CompoundTag tag) {
        var lookup=RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        return tag.read("contents",PotionContents.CODEC,lookup.createSerializationContext(NbtOps.INSTANCE)).orElse(PotionContents.EMPTY);
    }
    public static void configure(ItemStack out,int tier,ListTag payloads) {
        if(id(out).equals("cocktail_iced")&&tier>0){
            var water=MooshroomItems.all().get("iced_water_"+new String[]{"","i","ii","iii"}[tier]);
            if(water!=null)out.set(DataComponents.PROFILE,water.components().get(DataComponents.PROFILE));
        }
        var data=data(out);data.putInt("ice",Math.clamp(tier,0,3));data.put("potions",payloads.copy());
        CustomData.update(DataComponents.CUSTOM_DATA,out,tag->tag.put(KEY,data));
        // Use the item's original effects, never an already iced input's durations.
        Consumable base=out.getItem().components().get(DataComponents.CONSUMABLE);
        if(base!=null) {
            List<ConsumeEffect> effects=new ArrayList<>();
            for(var effect:base.onConsumeEffects()) {
                if(effect instanceof ApplyStatusEffectsConsumeEffect apply) effects.add(new ApplyStatusEffectsConsumeEffect(apply.effects().stream().map(e->e.withScaledDuration(multiplier(tier))).toList(),apply.probability()));
                else effects.add(effect);
            }
            out.set(DataComponents.CONSUMABLE,new Consumable(base.consumeSeconds(),base.animation(),base.sound(),base.hasConsumeParticles(),effects));
        }
        out.set(DataComponents.LORE,lore(out,false));
    }
    public static ItemLore lore(ItemStack out,boolean creative) {
        int tier=ice(out);
        var payloads=payloads(out);
        List<Component> lore=new ArrayList<>();
        if(tier>0) lore.add(Component.translatable("text.aste.freezing",coldTicks(tier)/20,new String[]{"","I","II","III"}[tier],new int[]{0,3,9,27}[tier]));
        if(frappe(out)) lore.add(Component.translatable("text.aste.ignition"));
        if(hot(out)) lore.add(Component.translatable("text.aste.warm"));
        long count=java.util.stream.StreamSupport.stream(payloads.spliterator(),false).distinct().count();
        if(count>0) lore.add(Component.translatable("text.aste.mixtures",count));
        if(creative) for(var raw:payloads) if(raw instanceof CompoundTag p) {
            lore.add(Component.translatable("text.aste."+switch(p.getStringOr("delivery","drink")){case "splash"->"splash";case "lingering"->"lingering";default->"drink";}));
            PotionContents.addPotionTooltip(contents(p).getAllEffects(),lore::add,p.getFloatOr("scale",1f)*multiplier(tier),20f);
        }
        return new ItemLore(lore);
    }
    public static ItemStack heated(ItemStack input,ItemStack output) {
        if(!frappe(input)||!hot(output)) return output;
        var result=output.copy();
        result.set(DataComponents.CUSTOM_DATA,input.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY));
        if(renamed(input)) result.set(DataComponents.CUSTOM_NAME,input.get(DataComponents.CUSTOM_NAME));
        configure(result,0,payloads(input));
        return result;
    }
}
