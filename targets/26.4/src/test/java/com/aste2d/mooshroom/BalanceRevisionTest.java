package com.aste2d.mooshroom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.CraftingInput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BalanceRevisionTest {
    @BeforeAll static void bootstrap() { ConsumablesTest.bootstrap(); }
    @Test void everyFillingUsesOneBreadForNutritionAndTwoForCrafting() {
        var fillings=List.of(Items.COOKED_BEEF,Items.COOKED_PORKCHOP,Items.COOKED_MUTTON,Items.COOKED_CHICKEN,Items.COOKED_RABBIT,Items.COOKED_COD,Items.COOKED_SALMON,Items.GOLDEN_CARROT,Items.GOLDEN_APPLE,Items.ENCHANTED_GOLDEN_APPLE);
        for (String eggId:BurgerRecipes.EGGS) for(Item filling:fillings) {
            var recipe=new BurgerRecipes(eggId);
            var egg=new ItemStack(MooshroomItems.all().get(eggId));
            var input=CraftingInput.of(2,2,List.of(new ItemStack(Items.BREAD),egg,new ItemStack(filling),new ItemStack(Items.BREAD)));
            var out=recipe.assemble(input);
            assertFalse(out.isEmpty());
            assertEquals(5+egg.get(DataComponents.FOOD).nutrition()+filling.components().get(DataComponents.FOOD).nutrition(),out.get(DataComponents.FOOD).nutrition());
            assertEquals(6+egg.get(DataComponents.FOOD).saturation()+filling.components().get(DataComponents.FOOD).saturation(),out.get(DataComponents.FOOD).saturation(),0.001);
            assertEquals(1,out.get(DataComponents.LORE).lines().size());
            assertEquals(Component.translatable(filling.getDescriptionId()),out.get(DataComponents.LORE).lines().getFirst());
            assertTrue(recipe.assemble(CraftingInput.of(2,2,List.of(new ItemStack(Items.BREAD,2),egg,new ItemStack(filling),ItemStack.EMPTY))).isEmpty());
        }
    }
    @Test void survivalOnlySeesDistinctRecipeCountAndCreativeSeesDeliveryDetails() {
        var drink=DrinkRecipesTest.item("iced_water_iii");
        var added=new ListTag();
        var normal=DrinkData.potionPayload(PotionContents.createItemStack(Items.POTION,Potions.SWIFTNESS));
        added.add(normal); added.add(normal.copy());
        added.add(DrinkData.potionPayload(PotionContents.createItemStack(Items.SPLASH_POTION,Potions.SWIFTNESS)));
        DrinkData.configure(drink,3,added);
        var survival=DrinkData.lore(drink,false).lines();
        assertEquals(2,survival.size());
        assertEquals(Component.translatable("text.aste.freezing",27,"III",27),survival.getFirst());
        assertEquals(Component.translatable("text.aste.mixtures",2L),survival.getLast());
        assertTrue(DrinkData.lore(drink,true).lines().size()>survival.size());
        assertEquals(Component.translatable("item.aste.iced_water_iii").getContents(),drink.getHoverName().getContents());
    }
    @Test void upgradeKeepsCustomNamesPotionsAndIsIdempotent() {
        var drink=DrinkRecipesTest.item("cocktail_classic");
        var added=new ListTag();
        added.add(DrinkData.potionPayload(PotionContents.createItemStack(Items.LINGERING_POTION,Potions.POISON)));
        DrinkData.configure(drink,2,added);
        drink.set(DataComponents.CUSTOM_NAME,Component.literal("Personal mix"));
        var profile=drink.get(DataComponents.PROFILE);
        CatalogUpgrade.apply(drink);
        var once=drink.copy();
        CatalogUpgrade.apply(drink);
        assertTrue(ItemStack.isSameItemSameComponents(once,drink));
        assertEquals(profile,drink.get(DataComponents.PROFILE));
        assertEquals(added,DrinkData.payloads(drink));
        assertEquals("Personal mix",drink.getHoverName().getString());
        var chips=DrinkRecipesTest.item("mooshroom_donalds");
        chips.set(DataComponents.FOOD,new FoodProperties(4,2,false));
        CatalogUpgrade.apply(chips);
        assertEquals(10,chips.get(DataComponents.FOOD).nutrition());
        assertEquals(12,chips.get(DataComponents.FOOD).saturation());
        for(int n=1;n<=3;n++) assertEquals(n,FoodRuntime.dragonEggs(DrinkRecipesTest.item("sandwich_dragon_egg_"+n)));
    }
}
