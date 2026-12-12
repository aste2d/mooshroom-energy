package com.aste2d.mooshroom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** A single component-aware recipe owns all drink routes so generic potion recipes cannot shadow them. */
public final class DrinkRecipes extends CustomRecipe {
    public static final DrinkRecipes INSTANCE=new DrinkRecipes();
    public static final RecipeSerializer<DrinkRecipes> SERIALIZER=new RecipeSerializer<>(MapCodec.unit(INSTANCE),StreamCodec.unit(INSTANCE));
    public static void register() {Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,Identifier.parse("aste:drink_mixing"),SERIALIZER);}
    @Override public RecipeSerializer<DrinkRecipes> getSerializer(){return SERIALIZER;}
    @Override public boolean matches(CraftingInput input,Level level){return plan(input)!=null;}
    @Override public ItemStack assemble(CraftingInput input){var p=plan(input);return p==null?ItemStack.EMPTY:p.output;}
    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input){var p=plan(input);return p==null?NonNullList.withSize(input.size(),ItemStack.EMPTY):p.remainders;}
    private record Plan(ItemStack output,NonNullList<ItemStack> remainders){}
    private static int iceMaterial(ItemStack s){return s.is(Items.ICE)?1:s.is(Items.PACKED_ICE)?2:s.is(Items.BLUE_ICE)?3:0;}
    private static boolean consume(List<ItemStack> stacks,Item item){for(int i=0;i<stacks.size();i++)if(stacks.get(i).is(item)){stacks.remove(i);return true;}return false;}
    private static boolean consumeId(List<ItemStack> stacks,String id){for(int i=0;i<stacks.size();i++)if(DrinkData.id(stacks.get(i)).equals(id)){stacks.remove(i);return true;}return false;}
    private static int rawFlavor(List<ItemStack> stacks){
        Item[][] pair={{Items.HONEY_BOTTLE,Items.SEA_PICKLE},{Items.BLUE_ICE,Items.BREEZE_ROD},{Items.BEETROOT_SOUP,Items.SUGAR},{Items.OPEN_EYEBLOSSOM,Items.CLOSED_EYEBLOSSOM}};
        for(int i=0;i<4;i++){var copy=new ArrayList<>(stacks);if(consume(copy,pair[i][0])&&consume(copy,pair[i][1])){stacks.clear();stacks.addAll(copy);return i;}}
        return -1;
    }
    private static ItemStack item(String id){var item=MooshroomItems.all().get(id);return item==null?ItemStack.EMPTY:new ItemStack(item);}
    private static Plan plan(CraftingInput input){
        if(input.ingredientCount()<2||input.ingredientCount()>9)return null;
        var remaining=new ArrayList<ItemStack>();for(var s:input.items())if(!s.isEmpty())remaining.add(s);
        String output=null;int tier=0;var payloads=new ListTag();ItemStack inherited=ItemStack.EMPTY;

        // Frappes: one milk, one flavor and either an iced base or strict water plus one ice.
        if(consume(remaining,Items.MILK_BUCKET)){
            String flavor=null;
            if(consume(remaining,Items.SWEET_BERRIES))flavor="berry";
            else if(consumeId(remaining,"sunflower_butter"))flavor="sunflower";
            else if(consumeId(remaining,"chocolate_block"))flavor="chocolate";
            else if(consume(remaining,Items.PINK_PETALS))flavor="blossom";
            if(flavor==null)return null;
            if(remaining.size()==1&&(DrinkData.icedWater(remaining.getFirst())||DrinkData.id(remaining.getFirst()).equals("cocktail_iced"))){
                inherited=remaining.removeFirst();tier=DrinkData.ice(inherited);payloads=DrinkData.payloads(inherited);
            }else if(remaining.size()==2){
                ItemStack water=remaining.stream().filter(DrinkData::water).findFirst().orElse(ItemStack.EMPTY);
                if(water.isEmpty())return null;remaining.remove(water);tier=iceMaterial(remaining.removeFirst());
            }else return null;
            if(tier==0)return null;output=flavor+"_frappe";
        }else if(consume(remaining,Items.IRON_INGOT)){
            int flavor=rawFlavor(remaining);if(flavor<0||remaining.size()!=1)return null;
            var base=remaining.removeFirst();if(!DrinkData.water(base)&&!DrinkData.icedWater(base))return null;
            if(!DrinkData.payloads(base).isEmpty())return null;
            tier=DrinkData.ice(base);output=DrinkData.ENERGY[flavor];
        }else if(remaining.size()==2&&remaining.stream().anyMatch(DrinkData::water)&&remaining.stream().anyMatch(s->iceMaterial(s)>0)){
            tier=remaining.stream().mapToInt(DrinkRecipes::iceMaterial).max().orElse(0);remaining.clear();
            output="iced_water_"+new String[]{"","i","ii","iii"}[tier];
        }else{
            int flavor=-1,flavorSources=0,icedBases=0,waterCarriers=0,unflavoredCocktails=0;boolean bottledSource=false;
            for(var s:new ArrayList<>(remaining)) if(DrinkData.cocktail(s)||DrinkData.icedWater(s)||DrinkData.energy(s)){
                int sourceFlavor=DrinkData.flavor(s);
                if(sourceFlavor>=0){if(++flavorSources>1)return null;flavor=sourceFlavor;inherited=s;}
                else {
                    icedBases++;
                    if(DrinkData.icedWater(s)&&DrinkData.payloads(s).isEmpty()){if(++waterCarriers>1)return null;}
                    else if(++unflavoredCocktails>1)return null;
                    if(inherited.isEmpty())inherited=s;
                }
                bottledSource|=DrinkData.glass(s);
                tier=Math.max(tier,DrinkData.ice(s));
                for(var payload:DrinkData.payloads(s))payloads.add(payload.copy());
                remaining.remove(s);
            }
            if(flavorSources+icedBases>2)return null;
            if(flavorSources==0){
                int added=rawFlavor(remaining);
                if(added>=0)flavor=added;
                else if(icedBases==0)return null;
            }
            if(remaining.stream().anyMatch(s->!DrinkData.potion(s)))return null;
            if(remaining.isEmpty()&&!bottledSource)return null;
            for(var s:remaining){
                // Plain water is a carrier, not a status payload; splash/lingering water retains delivery semantics.
                if(!DrinkData.water(s))payloads.add(DrinkData.potionPayload(s));
            }
            remaining.clear();output=flavor<0?"iced_water_"+new String[]{"i","i","ii","iii"}[tier]:DrinkData.COCKTAIL[flavor];
        }
        if(!remaining.isEmpty()||output==null)return null;
        var result=item(output);if(result.isEmpty())return null;
        if(!inherited.isEmpty()&&DrinkData.renamed(inherited))result.set(DataComponents.CUSTOM_NAME,inherited.get(DataComponents.CUSTOM_NAME));
        DrinkData.configure(result,tier,payloads);
        var remainders=NonNullList.withSize(input.size(),ItemStack.EMPTY);boolean keepContainer=DrinkData.glass(result);
        for(int i=0;i<input.size();i++){
            var s=input.getItem(i);if(s.isEmpty())continue;
            if(DrinkData.potion(s)||DrinkData.glass(s)){
                if(keepContainer)keepContainer=false;else remainders.set(i,new ItemStack(Items.GLASS_BOTTLE));
            }else if(s.is(Items.BEETROOT_SOUP))remainders.set(i,new ItemStack(Items.BOWL));
            else{var remainder=s.getItem().getCraftingRemainder();if(remainder!=null)remainders.set(i,remainder.create());}
        }
        return new Plan(result,remainders);
    }
}
