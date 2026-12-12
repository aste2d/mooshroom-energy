package com.aste2d.mooshroom;

import eu.pb4.polymer.core.api.utils.PolymerSyncedObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the placed-item persistence boundary, where head-only drops would lose food data. */
class FoodPlacementTest {
    private static final BlockPos POS = new BlockPos(12, 70, -8);

    @BeforeAll static void bootstrap() { ConsumablesTest.bootstrap(); }

    private static FoodBlockEntity blockEntity() {
        return new FoodBlockEntity(POS, FoodBlocks.FOOD.defaultBlockState());
    }

    private static ItemStack mixedCocktail() {
        var result = new ItemStack(MooshroomItems.all().get("cocktail_classic"));
        var payloads = new ListTag();
        for (var item : new net.minecraft.world.item.Item[]{Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
            var potion = new ItemStack(item);
            potion.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.POISON));
            payloads.add(DrinkData.potionPayload(potion));
        }
        DrinkData.configure(result, 3, payloads);
        result.set(DataComponents.CUSTOM_NAME, Component.literal("My iced mix"));
        CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.putString("preserve_player_data", "yes"));
        return result;
    }

    @Test void placedFoodSurvivesSavingAndStillDropsAnEdibleItem() {
        for (var entry : MooshroomItems.all().entrySet()) {
            var input = new ItemStack(entry.getValue(), 64);
            input.set(DataComponents.CUSTOM_NAME, Component.literal("Renamed " + entry.getKey()));
            var data = new CompoundTag();
            data.putString("player_data", entry.getKey());
            input.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
            var placed = blockEntity();
            placed.setFood(input);

            var saved = placed.saveWithFullMetadata(ConsumablesTest.lookup);
            var restored = assertInstanceOf(FoodBlockEntity.class,
                    BlockEntity.loadStatic(POS, FoodBlocks.FOOD.defaultBlockState(), saved, ConsumablesTest.lookup));
            var drops = FoodBlocks.FOOD.getDrops(restored.getBlockState(),
                    new LootParams.Builder(null).withParameter(LootContextParams.BLOCK_ENTITY, restored));

            assertEquals(1, drops.size(), entry.getKey());
            assertEquals(1, drops.getFirst().getCount(), "One placed serving must not drop the held stack");
            // Loading older stored servings now upgrades their catalog/texture metadata.
            CatalogUpgrade.apply(input);
            assertTrue(ItemStack.isSameItemSameComponents(input, drops.getFirst()), entry.getKey());
            assertNotNull(drops.getFirst().get(DataComponents.CONSUMABLE), entry.getKey());
            assertEquals(input.get(DataComponents.FOOD), drops.getFirst().get(DataComponents.FOOD));
            assertEquals(input.get(DataComponents.PROFILE), drops.getFirst().get(DataComponents.PROFILE));
        }
    }

    @Test void mixedPotionDeliveriesAndIceSurviveBlockRoundTrip() {
        var input = mixedCocktail();
        var placed = blockEntity();
        placed.setFood(input);
        var restored = assertInstanceOf(FoodBlockEntity.class,
                BlockEntity.loadStatic(POS, FoodBlocks.FOOD.defaultBlockState(),
                        placed.saveWithFullMetadata(ConsumablesTest.lookup), ConsumablesTest.lookup));
        var recovered = FoodBlocks.FOOD.getDrops(restored.getBlockState(),
                new LootParams.Builder(null).withParameter(LootContextParams.BLOCK_ENTITY, restored)).getFirst();

        // Vanilla's text codec canonicalizes literal Component translation arguments
        // (e.g. the potion duration "00:57") to strings. Compare the complete persisted
        // representation, rather than the pre-codec Java object shapes of lore.
        var ops=ConsumablesTest.lookup.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        CatalogUpgrade.apply(input);
        assertEquals(ItemStack.CODEC.encodeStart(ops,input).getOrThrow(),ItemStack.CODEC.encodeStart(ops,recovered).getOrThrow());
        assertEquals(3, DrinkData.ice(recovered));
        assertEquals(DrinkData.payloads(input), DrinkData.payloads(recovered));
        assertEquals(3, DrinkData.payloads(recovered).size());
        assertEquals("yes", recovered.get(DataComponents.CUSTOM_DATA).copyTag().getStringOr("preserve_player_data", ""));
    }

    @Test void storedStackIsNotAliasedToTheHandOrDroppedStack() {
        var input = mixedCocktail();
        var placed = blockEntity();
        placed.setFood(input);
        var expected = input.copyWithCount(1);
        input.set(DataComponents.CUSTOM_NAME, Component.literal("Changed after placing"));
        input.setCount(0);
        assertTrue(ItemStack.isSameItemSameComponents(expected, placed.food()));

        var drop = FoodBlocks.FOOD.getDrops(placed.getBlockState(),
                new LootParams.Builder(null).withParameter(LootContextParams.BLOCK_ENTITY, placed)).getFirst();
        drop.remove(DataComponents.CONSUMABLE);
        drop.remove(DataComponents.CUSTOM_DATA);
        drop.setCount(64);
        assertEquals(1, placed.food().getCount());
        assertTrue(ItemStack.isSameItemSameComponents(expected, placed.food()));
    }

    @Test void onlySkinDataIsExposedToTheVanillaBlockEntity() {
        var input = mixedCocktail();
        var placed = blockEntity();
        placed.setFood(input);
        var visible = placed.getUpdateTag(ConsumablesTest.lookup);
        assertEquals(Set.of("profile"), visible.keySet());
        assertEquals(input.get(DataComponents.PROFILE), visible.read("profile", ResolvableProfile.CODEC).orElseThrow());
        var mapped = PolymerSyncedObject.getSyncedObject(BuiltInRegistries.BLOCK_ENTITY_TYPE, FoodBlocks.FOOD_ENTITY);
        assertNotNull(mapped);
        assertSame(BlockEntityTypes.SKULL, mapped.getPolymerReplacement(FoodBlocks.FOOD_ENTITY, null));
    }

    @Test void emptyPlacedBlocksDoNotManufactureFood() {
        var empty = blockEntity();
        assertTrue(FoodBlocks.FOOD.getDrops(empty.getBlockState(),
                new LootParams.Builder(null).withParameter(LootContextParams.BLOCK_ENTITY, empty)).isEmpty());
        assertTrue(FoodBlocks.FOOD.getDrops(empty.getBlockState(), new LootParams.Builder(null)).isEmpty());
        empty.setFood(ItemStack.EMPTY);
        assertTrue(empty.food().isEmpty());
    }

    @Test void instantMiningAndShortPlacementDoNotChangeGlobalReach() {
        assertEquals(0, FoodBlocks.FOOD.defaultDestroyTime());
        assertEquals(PushReaction.IMMOVEABLE, FoodBlocks.FOOD.defaultBlockState().getPistonPushReaction());
        assertTrue(FoodBlocks.FOOD.handleMiningOnServer(ItemStack.EMPTY, FoodBlocks.FOOD.defaultBlockState(), POS, null));
        for (int rotation = 0; rotation < 16; rotation++) {
            var client = FoodBlocks.FOOD.getPolymerBlockState(
                    FoodBlocks.FOOD.defaultBlockState().setValue(SkullBlock.ROTATION, rotation), null);
            assertTrue(client.is(Blocks.PLAYER_HEAD));
            assertEquals(rotation, client.getValue(SkullBlock.ROTATION));
        }
        assertTrue(MooshroomItem.withinPlacementRange(1.62 * 1.62), "Standing ground placement remains possible");
        assertTrue(MooshroomItem.withinPlacementRange(4));
        assertFalse(MooshroomItem.withinPlacementRange(4.000001));
        assertFalse(MooshroomItem.withinPlacementRange(Double.NaN));
        assertFalse(MooshroomItem.withinPlacementRange(Double.POSITIVE_INFINITY));
    }
}
