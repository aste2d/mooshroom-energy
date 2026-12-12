package com.aste2d.mooshroom;

import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

/** One physical block; its block entity retains the exact food that was placed. */
public final class FoodBlocks {
    public static FoodBlock FOOD;
    public static BlockEntityType<FoodBlockEntity> FOOD_ENTITY;

    private FoodBlocks() {}

    public static void register() {
        if (FOOD != null) return;
        var id = Identifier.fromNamespaceAndPath("aste", "placed_food");
        FOOD = Registry.register(BuiltInRegistries.BLOCK, id, new FoodBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.PLAYER_HEAD)
                        .setId(ResourceKey.create(Registries.BLOCK, id))
                        .strength(0.0F).pushReaction(PushReaction.IMMOVEABLE)));
        FOOD_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id,
                FabricBlockEntityTypeBuilder.create(FoodBlockEntity::new, FOOD).build());
        PolymerBlockUtils.registerBlockEntity(FOOD_ENTITY, (type, context) -> BlockEntityTypes.SKULL);
    }
}
