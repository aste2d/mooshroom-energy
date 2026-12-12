package com.aste2d.mooshroom;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.triggers.ConsumeItemTrigger;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConsumablesTest {
    static HolderLookup.Provider lookup;

    @BeforeAll static void bootstrap() {
        if (lookup != null) return;
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        if (MooshroomItems.all().isEmpty()) MooshroomItems.register();
        DrinkRecipes.register();
        BurgerRecipes.register();
        lookup = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup).forEach(p -> p.apply());
        Map<TagKey<Item>, List<net.minecraft.core.Holder<Item>>> tags = new HashMap<>();
        for (String name : List.of("fried_chicken_eggs", "fried_rare_eggs", "fried_eggs", "mooshroom_items", "seeds", "burgers", "ordinary_burgers", "grand_burgers", "snacks", "frappes", "hot_drinks", "iced_water", "cocktails", "ordinary_sandwiches", "rare_sandwiches", "energy", "flavored_cocktails")) {
            tags.put(tag(name), loadTag("aste:"+name));
        }
        ((MappedRegistry<Item>) BuiltInRegistries.ITEM).bindAllTagsToEmpty();
        ((MappedRegistry<Item>) BuiltInRegistries.ITEM).bindTags(tags);
        BuiltInRegistries.ITEM.freeze();
        var recipeRegistry = new MappedRegistry<Recipe<?>>(Registries.RECIPE, com.mojang.serialization.Lifecycle.stable());
        try (var files=Files.list(Path.of("src/main/resources/data/aste/recipe"))) {
            for (var file:files.filter(p->p.toString().endsWith(".json")).toList()) {
                var name=file.getFileName().toString().replace(".json", "");
                net.minecraft.core.Registry.register(recipeRegistry,Identifier.parse("aste:"+name),recipe(name));
            }
        } catch (Exception e) { throw new RuntimeException(e); }
        recipeRegistry.freeze();
        lookup=HolderLookup.Provider.create(java.util.stream.Stream.concat(lookup.listRegistries(),java.util.stream.Stream.of(recipeRegistry)));

    }

    static TagKey<Item> tag(String name) { return TagKey.create(Registries.ITEM, Identifier.parse("aste:"+name)); }
    static List<net.minecraft.core.Holder<Item>> loadTag(String name) {
        var id = Identifier.parse(name);
        var path = "/data/"+id.getNamespace()+"/tags/item/"+id.getPath()+".json";
        try (var reader = new InputStreamReader(Objects.requireNonNull(ConsumablesTest.class.getResourceAsStream(path)), StandardCharsets.UTF_8)) {
            List<net.minecraft.core.Holder<Item>> result = new ArrayList<>();
            for (var value : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values")) {
                var entry = value.getAsString();
                if (entry.startsWith("#")) result.addAll(loadTag(entry.substring(1)));
                else result.add(BuiltInRegistries.ITEM.get(Identifier.parse(entry)).orElseThrow());
            }
            return result;
        } catch (Exception e) { throw new RuntimeException(name, e); }
    }
    static Recipe<?> recipe(String name) {
        try (var stream = ConsumablesTest.class.getResourceAsStream("/data/aste/recipe/"+name+".json");
             var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            return Recipe.CODEC.parse(lookup.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseReader(reader)).getOrThrow().value();
        } catch (Exception e) { throw new RuntimeException(name, e); }
    }

    @Test void savedDrinkReceivesNewTextureWithoutLosingRecipeOrName() {
        var stack=new ItemStack(MooshroomItems.all().get("cocktail_classic"));
        var potion=new ItemStack(Items.POTION);
        potion.set(DataComponents.POTION_CONTENTS,new net.minecraft.world.item.alchemy.PotionContents(net.minecraft.world.item.alchemy.Potions.HEALING));
        var payloads=new net.minecraft.nbt.ListTag();
        payloads.add(DrinkData.potionPayload(potion));
        // A persisted stack can have old explicit components even after item defaults change.
        DrinkData.configure(stack,3,payloads);
        stack.set(DataComponents.PROFILE,MooshroomItems.all().get("mooshroom_big").components().get(DataComponents.PROFILE));
        stack.set(DataComponents.CUSTOM_NAME,Component.literal("My drink"));
        CustomData.update(DataComponents.CUSTOM_DATA,stack,tag -> tag.putInt("aste_catalog",3));
        var recipe=DrinkData.data(stack).copy();
        CatalogUpgrade.apply(stack);
        assertEquals(stack.getItem().components().get(DataComponents.PROFILE),stack.get(DataComponents.PROFILE));
        assertEquals(recipe,DrinkData.data(stack));
        assertEquals("My drink",stack.get(DataComponents.CUSTOM_NAME).getString());
    }

    @Test void namespacesAndConsumption() {
        assertEquals(57, MooshroomItems.all().size());
        for (var entry : MooshroomItems.all().entrySet()) {
            String name = entry.getKey();
            var item = entry.getValue();
            var stack = new ItemStack(item);
            assertEquals("aste:"+name, BuiltInRegistries.ITEM.getKey(item).toString());
            if (name.startsWith("fried_")) assertFalse(name.contains("white") || name.contains("cup"));
            boolean glassDrink = name.startsWith("cocktail_") || name.startsWith("iced_water_") || name.endsWith("_frappe") || name.endsWith("_hot_drink");
            assertEquals(glassDrink ? 1 : 64, stack.getMaxStackSize());
            assertEquals("aste:"+name, stack.get(DataComponents.ITEM_MODEL).toString());
            assertNotNull(stack.get(DataComponents.PROFILE));
            assertEquals(glassDrink, stack.has(DataComponents.USE_REMAINDER));
            assertTrue(stack.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().isEmpty());
            var food = stack.get(DataComponents.FOOD);
            var consume = stack.get(DataComponents.CONSUMABLE);
            if (name.startsWith("mooshroom_energy") || glassDrink) {
                assertTrue(food == null || food.canAlwaysEat(), "Drinks must not be hunger-gated");
                assertEquals(ItemUseAnimation.DRINK, consume.animation());
                assertEquals(60, consume.consumeTicks());
                assertEquals(Items.POTION, item.getPolymerItem(stack, null));
            } else {
                assertNotNull(food);
                assertFalse(food.canAlwaysEat());
                if (name.startsWith("fried_")) {
                    assertEquals(name.contains("sniffer") || name.contains("dragon") ? 2 : 1, food.nutrition());
                    assertEquals(name.contains("sniffer") || name.contains("dragon") ? 32 : 16, consume.consumeTicks());
                    boolean special = name.contains("turtle") || name.contains("sniffer");
                    assertEquals(special, !consume.onConsumeEffects().isEmpty());
                } else {
                    assertTrue(food.nutrition() > 0);
                    assertTrue(food.saturation() >= 0);
                }
            }
            // Verify our client-side customization independently of networking.
            var out = new ItemStack(item.getPolymerItem(stack, null));
            item.modifyBasePolymerItemStack(out, stack, null, lookup);
            assertEquals(stack.get(DataComponents.PROFILE), out.get(DataComponents.PROFILE));
            assertEquals(stack.get(DataComponents.USE_REMAINDER), out.get(DataComponents.USE_REMAINDER));
            assertFalse(out.has(DataComponents.POTION_CONTENTS));
            for (int count : new int[]{1,64}) {
                var consumed = stack.copyWithCount(count);
                consumed.consume(1, null);
                assertEquals(count-1, consumed.getCount());
            }
        }
    }

    @Test void sandwichesRequireExactHomogeneousEggCounts() {
        String[] kinds={"egg","blue_egg","brown_egg","turtle_egg","sniffer_egg","dragon_egg"};
        for(String kind:kinds) for(int n=1;n<=3;n++) {
            String id="sandwich_"+kind+"_"+n;
            var recipe=(CraftingRecipe)recipe(id);
            var slots=new ArrayList<ItemStack>(Collections.nCopies(9,ItemStack.EMPTY));
            slots.set(0,new ItemStack(Items.BREAD));
            for(int i=1;i<=n;i++) slots.set(i,new ItemStack(MooshroomItems.all().get("fried_"+kind)));
            var input=CraftingInput.of(3,3,slots);
            assertTrue(recipe.matches(input,null),id);
            var result=recipe.assemble(input);
            assertTrue(result.is(MooshroomItems.all().get(id)));
            assertEquals("Sandwich",result.getHoverName().getString());
            var eggFood=MooshroomItems.all().get("fried_"+kind).components().get(DataComponents.FOOD);
            assertEquals(5+eggFood.nutrition()*n,result.get(DataComponents.FOOD).nutrition());
            assertTrue(result.get(DataComponents.CONSUMABLE).onConsumeEffects().isEmpty());
            assertEquals(1.6f+MooshroomItems.all().get("fried_"+kind).components().get(DataComponents.CONSUMABLE).consumeSeconds()*n,result.get(DataComponents.CONSUMABLE).consumeSeconds(),0.001);
            assertFalse(result.get(DataComponents.FOOD).canAlwaysEat());
            assertEquals(6+eggFood.saturation()*n,result.get(DataComponents.FOOD).saturation(),0.001);
            if(n==3) { var extra=new ArrayList<>(slots); extra.set(4,new ItemStack(MooshroomItems.all().get("fried_"+kind))); assertFalse(recipe.matches(CraftingInput.of(3,3,extra),null)); }
            for(String other:kinds) if(!kind.equals(other)) {
                var mixed=new ArrayList<>(slots);
                mixed.set(n,new ItemStack(MooshroomItems.all().get("fried_"+other)));
                assertFalse(recipe.matches(CraftingInput.of(3,3,mixed),null));
            }
            var raw=new ArrayList<>(slots);raw.set(n,new ItemStack(Items.EGG));
            assertFalse(recipe.matches(CraftingInput.of(3,3,raw),null));
            for(int different=1;different<=3;different++) if(different!=n)
                assertFalse(((CraftingRecipe)recipe("sandwich_"+kind+"_"+different)).matches(input,null));
        }
    }

    static CraftingInput burger(ItemStack egg, boolean grand) {
        return CraftingInput.of(2,2,List.of(new ItemStack(Items.BREAD), egg,
                new ItemStack(Items.BREAD),
                new ItemStack(grand ? Items.ENCHANTED_GOLDEN_APPLE : Items.COOKED_BEEF)));
    }

    @Test void burgersKeepAllSixCookedEggIdentities() {
        String[] burgers = {"mooshroom_big","mooshroom_big_blue_egg","mooshroom_big_brown_egg","mooshroom_big_turtle_egg","mooshroom_big_sniffer_egg","mooshroom_big_grand"};
        String[] eggs = {"fried_egg","fried_blue_egg","fried_brown_egg","fried_turtle_egg","fried_sniffer_egg","fried_dragon_egg"};
        for (int i=0;i<burgers.length;i++) {
            boolean grand = i>=3;
            var recipe = (CraftingRecipe)recipe(burgers[i]);
            for (int j=0;j<eggs.length;j++) {
                var input = burger(new ItemStack(MooshroomItems.all().get(eggs[j])), grand);
                assertEquals(i==j, recipe.matches(input, null), eggs[j]+" identity");
                if (i==j) assertTrue(recipe.assemble(input).is(MooshroomItems.all().get(burgers[i])));
            }
            for (Item wrong : new Item[]{Items.EGG, Items.BLUE_EGG, Items.BROWN_EGG, Items.TURTLE_EGG, Items.SNIFFER_EGG, Items.DRAGON_EGG, Items.COOKED_CHICKEN}) {
                assertFalse(recipe.matches(burger(new ItemStack(wrong), grand), null), "Must reject raw/substitute "+wrong);
            }
        }
    }

    @Test void furnaceKeepsAllSixEggIdentities() {
        String[] names = {"fried_egg","fried_blue_egg","fried_brown_egg","fried_turtle_egg","fried_sniffer_egg","fried_dragon_egg"};
        Item[] raw = {Items.EGG,Items.BLUE_EGG,Items.BROWN_EGG,Items.TURTLE_EGG,Items.SNIFFER_EGG,Items.DRAGON_EGG};
        for (int i=0;i<names.length;i++) {
            var recipe = (SmeltingRecipe)recipe(names[i]);
            for (int j=0;j<raw.length;j++) assertEquals(i==j, recipe.matches(new SingleRecipeInput(new ItemStack(raw[j])), null));
            var result = recipe.assemble(new SingleRecipeInput(new ItemStack(raw[i])));
            assertTrue(result.is(MooshroomItems.all().get(names[i])));
            assertEquals(1,result.getCount());
        }
    }

    @Test void restoredAndNewSnackRecipesConsumeTheSpecifiedIngredients() {
        Map<String,List<ItemStack>> cases = Map.of(
                "mooshroom_donalds", List.of(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:red_dye"))),new ItemStack(Items.BAKED_POTATO),new ItemStack(Items.PAPER),new ItemStack(Items.BAKED_POTATO)),
                "macaron", List.of(new ItemStack(Items.SUGAR),new ItemStack(Items.WHEAT),new ItemStack(Items.MILK_BUCKET),new ItemStack(Items.TALL_GRASS)),
                "chocolate_block", List.of(new ItemStack(Items.COCOA_BEANS),new ItemStack(Items.COCOA_BEANS),new ItemStack(Items.COCOA_BEANS),new ItemStack(Items.COCOA_BEANS)),
                "sauteed_kale", List.of(new ItemStack(Items.SEA_PICKLE),new ItemStack(Items.SEA_PICKLE),new ItemStack(Items.SEA_PICKLE),new ItemStack(Items.TALL_GRASS)));
        for (var entry:cases.entrySet()) {
            var recipe = (CraftingRecipe)recipe(entry.getKey());
            var input = CraftingInput.of(2,2,entry.getValue());
            assertTrue(recipe.matches(input,null));
            assertEquals(entry.getKey().equals("macaron")?16:entry.getKey().equals("sauteed_kale")?2:1,recipe.assemble(input).getCount());
            assertTrue(recipe.assemble(input).is(MooshroomItems.all().get(entry.getKey())));
            var wrong = new ArrayList<>(entry.getValue());
            wrong.set(0,new ItemStack(Items.DIRT));
            assertFalse(recipe.matches(CraftingInput.of(2,2,wrong),null));
            // Four in one slot is one recipe ingredient, not four occupied ingredient slots.
            assertFalse(recipe.matches(CraftingInput.of(1,1,List.of(entry.getValue().getFirst().copyWithCount(4))),null));
        }
        var pickles = (CraftingRecipe)recipe("sauteed_kale");
        assertFalse(pickles.matches(CraftingInput.of(2,2,List.of(
                new ItemStack(Items.KELP),new ItemStack(Items.KELP),new ItemStack(Items.KELP),new ItemStack(Items.KELP))),null));
        var picklesStack = new ItemStack(MooshroomItems.all().get("sauteed_kale"));
        assertEquals("Pickles",picklesStack.get(DataComponents.CUSTOM_NAME).getString());
        assertEquals(5,picklesStack.get(DataComponents.FOOD).nutrition());
        assertEquals(6,picklesStack.get(DataComponents.FOOD).saturation());
        var cake = (CraftingRecipe)recipe("small_cake");
        var cut = CraftingInput.of(1,1,List.of(new ItemStack(Items.CAKE)));
        assertTrue(cake.matches(cut,null));
        assertEquals(4,cake.assemble(cut).getCount());
        assertEquals(10,new ItemStack(MooshroomItems.all().get("mooshroom_donalds")).get(DataComponents.FOOD).nutrition());
        assertEquals(12,new ItemStack(MooshroomItems.all().get("mooshroom_donalds")).get(DataComponents.FOOD).saturation());
    }

    @Test void migrationPreservesPlayerChangesAndRejectsOrdinaryHeads() {
        var signatures = LegacyMigration.signatures(lookup);
        for (var entry : signatures.entrySet()) {
            for (int count : new int[]{1,64}) {
                var old = entry.getValue().copyWithCount(count);
                old.set(DataComponents.CUSTOM_NAME, Component.literal("Player's renamed item"));
                var data = new CompoundTag();
                data.putInt("preserve_me", 7);
                old.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
                var converted = LegacyMigration.convert(old, signatures);
                assertNotSame(old, converted);
                assertTrue(converted.is(MooshroomItems.all().get(entry.getKey())));
                assertEquals(count, converted.getCount());
                assertEquals(old.get(DataComponents.CUSTOM_NAME), converted.get(DataComponents.CUSTOM_NAME));
                assertEquals(old.get(DataComponents.CUSTOM_DATA), converted.get(DataComponents.CUSTOM_DATA));
                var current = new ItemStack(MooshroomItems.all().get(entry.getKey()));
                assertEquals(current.get(DataComponents.CONSUMABLE), converted.get(DataComponents.CONSUMABLE));
                assertEquals(current.get(DataComponents.FOOD), converted.get(DataComponents.FOOD));
                assertEquals(old.get(DataComponents.PROFILE), converted.get(DataComponents.PROFILE));
                assertTrue(converted.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().isEmpty());
                assertFalse(converted.has(DataComponents.USE_REMAINDER));
                if (!entry.getKey().startsWith("mooshroom_energy")) assertFalse(converted.get(DataComponents.FOOD).canAlwaysEat());
                assertSame(converted, LegacyMigration.convert(converted, signatures));
            }
            var unchangedName = LegacyMigration.convert(entry.getValue().copy(), signatures);
            assertEquals(new ItemStack(MooshroomItems.all().get(entry.getKey())).get(DataComponents.CUSTOM_NAME), unchangedName.get(DataComponents.CUSTOM_NAME));
        }
        var normal = new ItemStack(Items.PLAYER_HEAD);
        assertSame(normal, LegacyMigration.convert(normal, signatures));
        var decorative = signatures.values().iterator().next().copy();
        decorative.remove(DataComponents.CONSUMABLE);
        assertSame(decorative, LegacyMigration.convert(decorative, signatures));
    }

    @Test void vanillaClientRepresentationUsesVanillaIdsAndTextures() {
        var context = new PacketContext() {
            @Override public <T> T get(PacketContext.ReadKey<T> key) { return null; }
            @Override public <T> void set(PacketContext.Key<T> key, T value) {}
        };
        for (var item : MooshroomItems.all().values()) {
            var original = new ItemStack(item,64);
            var client = item.getPolymerItemStack(original, TooltipFlag.NORMAL, context, lookup);
            assertEquals("minecraft", BuiltInRegistries.ITEM.getKey(client.getItem()).getNamespace());
            assertEquals("minecraft:player_head", client.get(DataComponents.ITEM_MODEL).toString());
            assertEquals(original.get(DataComponents.PROFILE),client.get(DataComponents.PROFILE));
            assertEquals(original.get(DataComponents.FOOD),client.get(DataComponents.FOOD));
            assertEquals(original.get(DataComponents.CONSUMABLE).consumeSeconds(),client.get(DataComponents.CONSUMABLE).consumeSeconds());
            assertTrue(client.get(DataComponents.CONSUMABLE).onConsumeEffects().isEmpty(),"Client tooltip exposes no hidden effects");
            assertEquals(64,client.getCount());
            assertEquals(original.get(DataComponents.USE_REMAINDER),client.get(DataComponents.USE_REMAINDER));
            assertFalse(client.has(DataComponents.POTION_CONTENTS));
        }
    }

    @Test void allPackResourcesDecodeWithGameCodecs() throws Exception {
        int recipes=0, advancements=0, loot=0;
        try(var files=Files.walk(Path.of("src/main/resources/data/aste"))) {
            for(var file:files.filter(p->p.toString().endsWith(".json")).toList()) {
                var json=JsonParser.parseString(Files.readString(file));
                var path=file.toString().replace('\\','/');
                var ops=lookup.createSerializationContext(JsonOps.INSTANCE);
                if(path.contains("/recipe/")) { Recipe.CODEC.parse(ops,json).getOrThrow(); recipes++; }
                if(path.contains("/advancement/")) { Advancement.CODEC.parse(ops,json).getOrThrow(); advancements++; }
                if(path.contains("/loot_table/")) { LootTable.DIRECT_CODEC.parse(ops,json).getOrThrow(); loot++; }
            }
        }
        assertTrue(recipes >= 23); assertTrue(advancements >= 22); assertEquals(57,loot);
    }

    @Test void foodBalanceChecksServerIdsInsteadOfClientDisguises() throws Exception {
        for (String name:List.of("bread","baked_potato","cooked_chicken")) {
            try(var reader=new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/food-balance/"+name+".json")),StandardCharsets.UTF_8)) {
                var advancement=Advancement.CODEC.parse(lookup.createSerializationContext(JsonOps.INSTANCE),JsonParser.parseReader(reader)).getOrThrow();
                var trigger=(ConsumeItemTrigger.TriggerInstance)advancement.criteria().get("requirement").triggerInstance();
                var vanilla=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:"+name)));
                assertTrue(trigger.matches(vanilla));
                vanilla.set(DataComponents.CUSTOM_NAME,Component.literal("A renamed vanilla food"));
                assertTrue(trigger.matches(vanilla));
                for(var item:MooshroomItems.all().values()) assertFalse(trigger.matches(new ItemStack(item)));
            }
        }
    }

    @Test void allVisibleNamesAndLoreUseCompleteTranslationKeys() throws Exception {
        var keys=new java.util.HashSet<String>();
        for(var item:MooshroomItems.all().values()) {
            collectTranslated(item.components().get(DataComponents.CUSTOM_NAME),keys);
            var lore=item.components().get(DataComponents.LORE);
            if(lore!=null)for(var line:lore.lines())collectTranslated(line,keys);
        }
        for(String language:List.of("en_us","zh_cn","zh_tw","ja_jp")) {
            var json=JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/aste/lang/"+language+".json"))).getAsJsonObject();
            for(String key:keys)if(key.contains(".aste."))assertTrue(json.has(key)&&!json.get(key).getAsString().isBlank(),language+": "+key);
        }
    }
    private static void collectTranslated(Component component,java.util.Set<String> keys) {
        assertNotNull(component);
        assertInstanceOf(net.minecraft.network.chat.contents.TranslatableContents.class,component.getContents(),"Food text must not pin a language");
        var content=(net.minecraft.network.chat.contents.TranslatableContents)component.getContents();
        assertNull(content.getFallback(),"Server translation must choose the player's language");
        keys.add(content.getKey());
        for(var arg:content.getArgs())if(arg instanceof Component c)collectTranslated(c,keys);
    }
}
