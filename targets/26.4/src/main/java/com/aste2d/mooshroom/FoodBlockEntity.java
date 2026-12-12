package com.aste2d.mooshroom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class FoodBlockEntity extends BlockEntity {
    private ItemStack storedFood = ItemStack.EMPTY;

    public FoodBlockEntity(BlockPos pos, BlockState state) { super(FoodBlocks.FOOD_ENTITY, pos, state); }

    /** Never expose mutable stored stacks to loot, crafting, or callers. */
    public ItemStack food() { return storedFood.copy(); }

    public void setFood(ItemStack stack) {
        storedFood = stack.copyWithCount(1);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!storedFood.isEmpty()) output.store("food", ItemStack.CODEC, storedFood);
    }

    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        storedFood = input.read("food", ItemStack.CODEC).orElse(ItemStack.EMPTY).copyWithCount(1);
        CatalogUpgrade.apply(storedFood);
    }

    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider lookup) {
        // Vanilla clients only need the two-layer skin, not the server's full item payload.
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, lookup);
        output.storeNullable("profile", ResolvableProfile.CODEC, storedFood.get(DataComponents.PROFILE));
        return output.buildResult();
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
