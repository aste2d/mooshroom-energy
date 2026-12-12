package com.aste2d.mooshroom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/** Upgrade saved preview stacks once, preserving names, textures and mixed potion data. */
public final class CatalogUpgrade {
    private CatalogUpgrade() {}
    private static final java.util.Map<String,String> ORIGINAL_NAMES = originalNames();
    private static java.util.Map<String,String> originalNames() {
        try(var stream=CatalogUpgrade.class.getResourceAsStream("/mooshroom/original-item-names.json")) {
            var result=new java.util.HashMap<String,String>();
            if(stream!=null)com.google.gson.JsonParser.parseString(new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject()
                .entrySet().forEach(entry->result.put(entry.getKey(),entry.getValue().getAsString()));
            return result;
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    public static void apply(ItemStack stack) {
        String id = DrinkData.id(stack);
        if (id.isEmpty()) return;
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        if (id.startsWith("sandwich_") && data.getIntOr("aste_locale_version",0) < 1) {
            stack.set(DataComponents.LORE,stack.getItem().components().get(DataComponents.LORE));
            CustomData.update(DataComponents.CUSTOM_DATA,stack,tag -> tag.putInt("aste_locale_version",1));
        }
        var oldName=stack.get(DataComponents.CUSTOM_NAME);
        if(oldName!=null && java.util.Objects.equals(ORIGINAL_NAMES.get(id),oldName.getString()))
            stack.set(DataComponents.CUSTOM_NAME,stack.getItem().components().get(DataComponents.CUSTOM_NAME));
        if (data.getIntOr("aste_texture_version",0) < 2) {
            stack.set(DataComponents.PROFILE,stack.getItem().components().get(DataComponents.PROFILE));
            if (DrinkData.id(stack).equals("cocktail_iced"))
                DrinkData.configure(stack,DrinkData.ice(stack),DrinkData.payloads(stack));
            CustomData.update(DataComponents.CUSTOM_DATA,stack,tag -> tag.putInt("aste_texture_version",2));
        }
        if (data.getIntOr("aste_catalog",0) >= 3) return;
        var defaults = stack.getItem().components();
        var food = defaults.get(DataComponents.FOOD);
        if (food == null) stack.remove(DataComponents.FOOD);
        else stack.set(DataComponents.FOOD,food);
        stack.set(DataComponents.CONSUMABLE,defaults.get(DataComponents.CONSUMABLE));
        var name = stack.get(DataComponents.CUSTOM_NAME);
        if (name != null && java.util.Set.of("Classic Cocktail","Absolute Zero Cocktail","Pink Cocktail","Zero Sugar Cocktail","Iced Cocktail",
                "Big Moosh · Blue Egg","Big Moosh · Brown Egg","Grand Big Moosh","Grand Big Moosh · Turtle Egg","Grand Big Moosh · Sniffer Egg").contains(name.getString())) {
            stack.set(DataComponents.CUSTOM_NAME,defaults.get(DataComponents.CUSTOM_NAME));
        }
        var lore = defaults.get(DataComponents.LORE);
        if (lore == null) stack.remove(DataComponents.LORE);
        else stack.set(DataComponents.LORE,lore);
        if (BurgerRecipes.BURGERS.contains(id)) {
            var key = Identifier.tryParse(BurgerRecipes.filling(stack));
            var filling = key == null ? Items.COOKED_BEEF : BuiltInRegistries.ITEM.getValue(key);
            if (filling == null || !BurgerRecipes.isFilling(new ItemStack(filling))) filling = Items.COOKED_BEEF;
            BurgerRecipes.configure(stack,filling);
        }
        if (DrinkData.drink(stack)) DrinkData.configure(stack,DrinkData.ice(stack),DrinkData.payloads(stack));
        CustomData.update(DataComponents.CUSTOM_DATA,stack,tag -> tag.putInt("aste_catalog",3));
    }
}
