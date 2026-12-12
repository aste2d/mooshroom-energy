package com.aste2d.mooshroom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DrinkRecipesTest {
    @BeforeAll static void bootstrap(){ConsumablesTest.bootstrap();}
    static ItemStack item(String id){return new ItemStack(MooshroomItems.all().get(id));}
    static ItemStack water(){return PotionContents.createItemStack(Items.POTION,Potions.WATER);}
    static ItemStack potion(Item item){return PotionContents.createItemStack(item,Potions.LONG_SWIFTNESS);}
    static CraftingInput grid(ItemStack... stacks){var list=new ArrayList<>(List.of(stacks));while(list.size()<9)list.add(ItemStack.EMPTY);return CraftingInput.of(3,3,list);}
    static ItemStack craft(ItemStack... stacks){var input=grid(stacks);assertTrue(DrinkRecipes.INSTANCE.matches(input,null));return DrinkRecipes.INSTANCE.assemble(input);}
    static int remainderCount(CraftingInput input,Item item){return DrinkRecipes.INSTANCE.getRemainingItems(input).stream().filter(s->s.is(item)).mapToInt(ItemStack::getCount).sum();}

    @Test void allEightPotionsKeepTheirDeliveryAndReturnOnlyExcessBottles(){
        var stacks=new ArrayList<ItemStack>();stacks.add(item("iced_water_iii"));
        for(int i=0;i<8;i++)stacks.add(potion(new Item[]{Items.POTION,Items.SPLASH_POTION,Items.LINGERING_POTION}[i%3]));
        var input=grid(stacks.toArray(ItemStack[]::new));var result=DrinkRecipes.INSTANCE.assemble(input);
        assertEquals("iced_water_iii",DrinkData.id(result));assertEquals(3,DrinkData.ice(result));
        var payloads=DrinkData.payloads(result);assertEquals(8,payloads.size());assertEquals(8,remainderCount(input,Items.GLASS_BOTTLE));
        for(int i=0;i<8;i++)assertEquals(new String[]{"drink","splash","lingering"}[i%3],((CompoundTag)payloads.get(i)).getStringOr("delivery",""));
        Collections.reverse(stacks);var reversed=craft(stacks.toArray(ItemStack[]::new));
        assertEquals(8,DrinkData.payloads(reversed).size());assertEquals(3,DrinkData.ice(reversed));
        assertEquals(1,result.getMaxStackSize());assertFalse(result.has(DataComponents.POTION_CONTENTS),"Would directly drink splash/cloud contents twice");
    }
    @Test void icyWaterWorksInAllThreeFlavorRoutes(){
        var iced=item("iced_water_ii");
        var direct=craft(iced,new ItemStack(Items.HONEY_BOTTLE),new ItemStack(Items.SEA_PICKLE));
        var fromEnergy=craft(iced,item("mooshroom_energy"));
        var fromCocktail=craft(iced,item("cocktail_classic"));
        for(var out:List.of(direct,fromEnergy,fromCocktail)){assertEquals("cocktail_classic",DrinkData.id(out));assertEquals(2,DrinkData.ice(out));}
        assertEquals(1,remainderCount(grid(iced,item("cocktail_classic")),Items.GLASS_BOTTLE));
        assertEquals(0,remainderCount(grid(iced,item("mooshroom_energy")),Items.GLASS_BOTTLE));
        assertEquals(1,remainderCount(grid(iced,new ItemStack(Items.HONEY_BOTTLE),new ItemStack(Items.SEA_PICKLE)),Items.GLASS_BOTTLE));
        var pink=grid(water(),new ItemStack(Items.BEETROOT_SOUP),new ItemStack(Items.SUGAR));
        assertTrue(DrinkRecipes.INSTANCE.matches(pink,null));assertEquals(1,remainderCount(pink,Items.BOWL));assertEquals(0,remainderCount(pink,Items.GLASS_BOTTLE));
        var unflavored=craft(item("iced_water_i"),potion(Items.SPLASH_POTION));
        var remixed=craft(item("iced_water_iii"),unflavored);
        assertEquals("iced_water_iii",DrinkData.id(remixed));assertEquals(3,DrinkData.ice(remixed));
        assertEquals(DrinkData.payloads(unflavored),DrinkData.payloads(remixed));
        assertEquals(1,remainderCount(grid(item("iced_water_iii"),unflavored),Items.GLASS_BOTTLE));
        assertTrue(ItemStack.isSameItemSameComponents(remixed,craft(unflavored,item("iced_water_iii"))));
    }
    @Test void energyOnlyAcceptsStrictWaterAndReturnsItsGlass(){
        var input=grid(water(),new ItemStack(Items.OPEN_EYEBLOSSOM),new ItemStack(Items.CLOSED_EYEBLOSSOM),new ItemStack(Items.IRON_INGOT));
        assertEquals("mooshroom_energy_zero_ultra",DrinkData.id(DrinkRecipes.INSTANCE.assemble(input)));
        assertEquals(1,remainderCount(input,Items.GLASS_BOTTLE));
        assertFalse(DrinkRecipes.INSTANCE.matches(grid(potion(Items.POTION),new ItemStack(Items.OPEN_EYEBLOSSOM),new ItemStack(Items.CLOSED_EYEBLOSSOM),new ItemStack(Items.IRON_INGOT)),null));
        assertFalse(DrinkRecipes.INSTANCE.matches(grid(new ItemStack(Items.POTION),new ItemStack(Items.OPEN_EYEBLOSSOM),new ItemStack(Items.CLOSED_EYEBLOSSOM),new ItemStack(Items.IRON_INGOT)),null));
        assertFalse(DrinkRecipes.INSTANCE.matches(grid(water(),water()),null));
        assertFalse(DrinkRecipes.INSTANCE.matches(grid(item("cocktail_classic"),item("cocktail_pink")),null));
    }
    @Test void iceBonusesDoNotCompoundAcrossRemixing(){
        var original=craft(item("iced_water_iii"),item("mooshroom_energy"),potion(Items.POTION));
        var once=DrinkData.payloads(original).copy();var again=original;
        for(int i=0;i<10;i++)again=craft(again,water());
        assertEquals(once,DrinkData.payloads(again));
        assertEquals(original.get(DataComponents.CONSUMABLE),again.get(DataComponents.CONSUMABLE));
        var base=item("mooshroom_energy").get(DataComponents.CONSUMABLE);
        var scaled=again.get(DataComponents.CONSUMABLE);
        int raw=((ApplyStatusEffectsConsumeEffect)base.onConsumeEffects().getFirst()).effects().getFirst().getDuration();
        int iced=((ApplyStatusEffectsConsumeEffect)scaled.onConsumeEffects().getFirst()).effects().getFirst().getDuration();
        assertEquals(Math.round(raw*1.27f),iced);
    }
    @Test void frappeAlternativesAreEquivalentAndHeatingPreservesPotions(){
        String[] flavors={"berry","sunflower","chocolate","blossom"};
        ItemStack[] ingredients={new ItemStack(Items.SWEET_BERRIES),item("sunflower_butter"),item("chocolate_block"),new ItemStack(Items.PINK_PETALS)};
        Item[] ice={Items.ICE,Items.PACKED_ICE,Items.BLUE_ICE};String[] suffix={"i","ii","iii"};
        for(int f=0;f<4;f++)for(int t=0;t<3;t++){
            var one=craft(new ItemStack(Items.MILK_BUCKET),item("iced_water_"+suffix[t]),ingredients[f]);
            var two=craft(new ItemStack(Items.MILK_BUCKET),water(),new ItemStack(ice[t]),ingredients[f]);
            assertTrue(ItemStack.isSameItemSameComponents(one,two));assertEquals(t+1,DrinkData.ice(one));
            assertEquals(flavors[f]+"_frappe",DrinkData.id(one));
            var input=grid(new ItemStack(Items.MILK_BUCKET),water(),new ItemStack(ice[t]),ingredients[f]);
            assertEquals(1,remainderCount(input,Items.BUCKET));assertEquals(0,remainderCount(input,Items.GLASS_BOTTLE));
            var mixed=craft(item("iced_water_"+suffix[t]),potion(Items.SPLASH_POTION),potion(Items.LINGERING_POTION));
            var frappe=craft(new ItemStack(Items.MILK_BUCKET),mixed,ingredients[f]);
            var hot=DrinkData.heated(frappe,item(flavors[f]+"_hot_drink"));
            assertEquals(0,DrinkData.ice(hot));assertEquals(DrinkData.payloads(mixed),DrinkData.payloads(hot));
            assertEquals(frappe.get(DataComponents.FOOD),hot.get(DataComponents.FOOD));
        }
    }
}
