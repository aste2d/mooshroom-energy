package com.aste2d.mooshroom;

import eu.pb4.polymer.core.api.item.PolymerCreativeModeTabUtils;
import eu.pb4.polymer.core.impl.ui.MicroUi;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class MooshroomEnergy implements ModInitializer {
    @Override
    public void onInitialize() {
        MooshroomItems.register();
        var items = MooshroomItems.all();
        var tab = PolymerCreativeModeTabUtils.builder()
            .title(Component.literal("Mooshroom Energy"))
            .icon(() -> items.get("mooshroom_energy").getDefaultInstance())
            .displayItems((parameters, output) -> items.values().forEach(output::accept))
            .build();
        PolymerCreativeModeTabUtils.registerPolymerCreativeModeTab(
            Identifier.fromNamespaceAndPath("aste", "mooshroom_energy"), tab);
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
            dispatcher.register(Commands.literal("aste").then(Commands.literal("catalog")
                .then(Commands.literal("aste:mooshroom_energy").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (player.isCreative()) {
                        new eu.pb4.polymer.core.impl.ui.CreativeTabUi(player, tab);
                    } else {
                        showCatalog(player, List.copyOf(items.values()), 0);
                    }
                    return 1;
                })))));
        DrinkRecipes.register();
        BurgerRecipes.register();
        FoodRuntime.register();
        DrinkRuntime.register();
        LegacyMigration.registerCommand();
        AsteAdvancements.register();
    }

    private static void showCatalog(ServerPlayer player, List<MooshroomItem> items, int page) {
        var ui = new MicroUi(6).title(Component.literal("Mooshroom Energy"));
        int start = page * 45;
        int end = Math.min(start + 45, items.size());
        for (int i = start; i < end; i++) ui.slot(i - start, items.get(i).getDefaultInstance());
        if (page > 0) ui.slot(45, navigation(Items.ARROW, "◀"), (p, slot, button, input) -> showCatalog(p, items, page - 1));
        ui.slot(49, navigation(Items.BARRIER, "×"), (p, slot, button, input) -> p.closeContainer());
        if (end < items.size()) ui.slot(53, navigation(Items.ARROW, "▶"), (p, slot, button, input) -> showCatalog(p, items, page + 1));
        ui.open(player);
    }

    private static ItemStack navigation(net.minecraft.world.item.Item item, String label) {
        var stack = new ItemStack(item);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal(label));
        return stack;
    }
}
