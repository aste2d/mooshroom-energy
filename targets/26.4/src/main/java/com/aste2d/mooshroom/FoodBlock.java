package com.aste2d.mooshroom;

import com.mojang.serialization.MapCodec;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PlayerHeadBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public final class FoodBlock extends PlayerHeadBlock implements PolymerBlock {


    public FoodBlock(Properties properties) { super(properties); }



    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoodBlockEntity(pos, state);
    }

    @Override public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        return Blocks.PLAYER_HEAD.defaultBlockState().setValue(ROTATION, state.getValue(ROTATION));
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                                      LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof FoodBlockEntity food) food.setFood(stack);
    }

    @Override protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        var entity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (entity instanceof FoodBlockEntity food && !food.food().isEmpty()) {
            return List.of(food.food());
        }
        return List.of();
    }

    @Override protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos,
                                                   BlockState state, boolean includeData) {
        return level.getBlockEntity(pos) instanceof FoodBlockEntity food ? food.food() : ItemStack.EMPTY;
    }
}
