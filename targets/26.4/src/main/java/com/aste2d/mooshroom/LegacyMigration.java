package com.aste2d.mooshroom;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

/** Explicit migration, never a background inventory rewrite. */
public final class LegacyMigration {
    private LegacyMigration() {}

    public static void registerCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
            dispatcher.register(Commands.literal("aste")
                .then(Commands.literal("migrate_mooshroom")
                    .requires(net.minecraft.commands.Commands.hasPermission(new net.minecraft.server.permissions.PermissionCheck.Require(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)))
                    .executes(context -> {
                        var source = context.getSource();
                        var signatures = signatures(source.getServer().registryAccess());
                        int changed = 0;
                        for (var player : source.getServer().getPlayerList().getPlayers()) {
                            changed += convert(player.getInventory(), signatures);
                            changed += convert(player.getEnderChestInventory(), signatures);
                            player.containerMenu.broadcastChanges();
                        }
                        int count = changed;
                        source.sendSuccess(() -> Component.translatable("text.aste.converted",count), false);
                        return count;
                    }))));
    }

    static Map<String, ItemStack> signatures(HolderLookup.Provider lookup) {
        try (var stream = Objects.requireNonNull(LegacyMigration.class.getResourceAsStream("/mooshroom/legacy.json"));
             var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            Map<String, ItemStack> result = new LinkedHashMap<>();
            for (var entry : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                var stack = new ItemStack(Items.PLAYER_HEAD);
                var patch = DataComponentPatch.CODEC.parse(lookup.createSerializationContext(JsonOps.INSTANCE), entry.getValue()).getOrThrow();
                stack.applyComponents(patch);
                result.put(entry.getKey(), stack);
            }
            return result;
        } catch (Exception e) { throw new IllegalStateException("Could not read legacy Mooshroom signatures", e); }
    }

    static ItemStack convert(ItemStack original, Map<String, ItemStack> signatures) {
        if (!original.is(Items.PLAYER_HEAD)) return original;
        for (var entry : signatures.entrySet()) {
            var signature = entry.getValue();
            var profile = original.get(DataComponents.PROFILE);
            var expected = signature.get(DataComponents.PROFILE);
            if (profile == null || !profile.partialProfile().properties().equals(expected.partialProfile().properties())) continue;
            if (!Objects.equals(original.get(DataComponents.CONSUMABLE), signature.get(DataComponents.CONSUMABLE))) continue;
            if (!Objects.equals(original.get(DataComponents.ATTRIBUTE_MODIFIERS), signature.get(DataComponents.ATTRIBUTE_MODIFIERS))) continue;
            var result = new ItemStack(MooshroomItems.all().get(entry.getKey()), original.getCount());
            var defaults = result.copy();
            result.applyComponents(original.getComponentsPatch());
            // Preserve names supplied by players, profiles and unrelated custom data,
            // but do not import the old infinite absorption / random effect balance.
            for (DataComponentType<?> type : List.<DataComponentType<?>>of(
                    DataComponents.FOOD, DataComponents.CONSUMABLE, DataComponents.ITEM_NAME,
                    DataComponents.LORE, DataComponents.MAX_STACK_SIZE, DataComponents.ATTRIBUTE_MODIFIERS,
                    DataComponents.EQUIPPABLE, DataComponents.USE_REMAINDER, DataComponents.POTION_CONTENTS,
                    DataComponents.ITEM_MODEL)) restoreDefault(result, defaults, type);
            if (Objects.equals(original.get(DataComponents.CUSTOM_NAME), signature.get(DataComponents.CUSTOM_NAME))) {
                restoreDefault(result, defaults, DataComponents.CUSTOM_NAME);
            }
            return result;
        }
        return original;
    }

    private static <T> void restoreDefault(ItemStack result, ItemStack defaults, DataComponentType<T> type) {
        T value = defaults.get(type);
        if (value == null) result.remove(type);
        else result.set(type, value);
    }

    private static int convert(Container container, Map<String, ItemStack> signatures) {
        int count = 0;
        for (int slot=0; slot<container.getContainerSize(); slot++) {
            var original = container.getItem(slot);
            var replacement = convert(original, signatures);
            if (replacement != original) {
                container.setItem(slot, replacement);
                count++;
            }
        }
        if (count > 0) container.setChanged();
        return count;
    }
}
