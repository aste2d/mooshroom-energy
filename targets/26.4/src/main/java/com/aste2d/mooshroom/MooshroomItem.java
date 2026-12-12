package com.aste2d.mooshroom;

import eu.pb4.polymer.core.api.item.PolymerItem;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;

public final class MooshroomItem extends BlockItem implements PolymerItem {
    public static final double PLACEMENT_DISTANCE = 2.0;
    private final Item clientItem;

    public MooshroomItem(Properties properties, Item clientItem) {
        super(FoodBlocks.FOOD, properties);
        this.clientItem = clientItem;
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level,
            net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        CatalogUpgrade.apply(stack);
        super.inventoryTick(stack,level,entity,slot);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!withinPlacementRange(player.getEyePosition().distanceToSqr(context.getClickLocation()))) {
            return use(context.getLevel(), player, context.getHand());
        }
        return super.useOn(context);
    }

    static boolean withinPlacementRange(double distanceSquared) {
        return distanceSquared >= 0 && distanceSquared <= PLACEMENT_DISTANCE * PLACEMENT_DISTANCE;
    }

    @Override
    public Item getPolymerItem(ItemStack stack, PacketContext context) {
        return clientItem;
    }

    @Override
    public void modifyBasePolymerItemStack(ItemStack out, ItemStack original, PacketContext context, HolderLookup.Provider lookup) {
        var server = context == null ? null : context.get(PacketContext.SERVER_INSTANCE);
        var profile = context == null ? null : context.get(PacketContext.GAME_PROFILE);
        var player = server != null && profile != null ? server.getPlayerList().getPlayer(profile.id()) : null;
        // PROFILE is not part of Polymer's generic copied-component list. Copy it
        // explicitly so the vanilla head model renders the selected food texture.
        out.set(DataComponents.ITEM_MODEL, net.minecraft.resources.Identifier.parse("minecraft:player_head"));
        out.set(DataComponents.PROFILE, original.get(DataComponents.PROFILE));
        if (original.has(DataComponents.USE_REMAINDER)) {
            out.set(DataComponents.USE_REMAINDER, original.get(DataComponents.USE_REMAINDER));
        } else out.remove(DataComponents.USE_REMAINDER);
        out.remove(DataComponents.POTION_CONTENTS);
        if (DrinkData.drink(original)) {
            out.set(DataComponents.LORE,DrinkData.lore(original,player != null && player.isCreative()));
        }
        // The server consumes the real stack. The display component need only animate eating.
        var consume = out.get(DataComponents.CONSUMABLE);
        if (consume != null) out.set(DataComponents.CONSUMABLE,new net.minecraft.world.item.component.Consumable(
            consume.consumeSeconds(),consume.animation(),consume.sound(),consume.hasConsumeParticles(),java.util.List.of()));
    }
}
