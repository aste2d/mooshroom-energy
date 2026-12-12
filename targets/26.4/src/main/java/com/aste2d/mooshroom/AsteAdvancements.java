package com.aste2d.mooshroom;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** A shared author tab, with legacy detection based on active server resources, never filenames. */
public final class AsteAdvancements {
    public static final URI HOMEPAGE = URI.create("https://www.aste.uk");
    private static final List<String> PROJECTS = List.of("apple_enchant", "food_balance", "mooshroom_energy", "millers_planet");
    private AsteAdvancements() {}

    public static void register() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(AsteAdvancements::installLoadedProjects);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> { if(success) installLoadedProjects(server); });
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
            dispatcher.register(Commands.literal("aste").executes(context -> {
                context.getSource().sendSuccess(AsteAdvancements::homepageMessage, false);
                return 1;
            }).then(Commands.literal("home").executes(context -> {
                context.getSource().sendSuccess(AsteAdvancements::homepageMessage, false);
                return 1;
            }))));
    }

    private static void installLoadedProjects(net.minecraft.server.MinecraftServer server) {
        var manager=server.getAdvancements();
        var current=new java.util.LinkedHashMap<Identifier,Advancement>();
        manager.getAllAdvancements().forEach(entry->current.put(entry.id(),entry.value()));
        var expanded=withLoadedProjects(current,server.getResourceManager(),server.registryAccess());
        ((HubRegistryAccess)manager).aste$replace(expanded);
        arrange(manager);
        server.getPlayerList().getPlayers().forEach(player->player.getAdvancements().reload(manager));
    }

    public static Component homepageMessage() {
        return Component.literal("aste · ").append(Component.translatable("text.aste.home")
            .withStyle(style -> style.withUnderlined(true).withColor(0x70BCD1)
                .withClickEvent(new ClickEvent.OpenUrl(HOMEPAGE))));
    }

    public static boolean detected(String project, ResourceManager resources) {
        if (has(resources, "aste:project/" + project + ".json")) return true;
        return switch (project) {
            case "apple_enchant" -> has(resources, "xp_management:function/setup.mcfunction")
                && has(resources, "minecraft:recipe/shattered_golden_apple.json");
            case "food_balance" -> has(resources, "foodbuffs:function/foodstatus/cooked_beef.mcfunction")
                && has(resources, "foodbuffs:advancement/foodstatus/cooked_beef.json");
            case "mooshroom_energy" -> has(resources, "minecraft:recipe/mooshroom_energy_pink.json")
                && has(resources, "minecraft:recipe/mooshroom_energy_absolute_zero.json");
            // The upstream mod shares its ID. Only an explicit fork name or its own marker is evidence.
            case "millers_planet" -> FabricLoader.getInstance().getModContainer("carpetskyadditions")
                .map(mod -> mod.getMetadata().getName().toLowerCase(java.util.Locale.ROOT).contains("miller"))
                .orElse(false);
            default -> false;
        };
    }

    private static boolean has(ResourceManager resources, String id) {
        return resources.getResource(Identifier.parse(id)).isPresent();
    }

    public static Map<Identifier, Advancement> withLoadedProjects(Map<Identifier, Advancement> original,
            ResourceManager resources, HolderLookup.Provider registries) {
        var result = new LinkedHashMap<>(original);
        for (var project : PROJECTS) {
            var id = Identifier.parse("aste:loaded/" + project);
            if (!result.containsKey(id) && detected(project, resources)) {
                try (var stream = Objects.requireNonNull(AsteAdvancements.class.getResourceAsStream("/aste-hub/" + project + ".json"));
                     var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    result.put(id, Advancement.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE),
                        JsonParser.parseReader(reader)).getOrThrow());
                } catch (Exception error) {
                    throw new IllegalStateException("Could not load aste project advancement: " + project, error);
                }
            }
        }
        return result;
    }

    /** Keep the requested reading order instead of relying on hash-map iteration order. */
    public static void arrange(ServerAdvancementManager manager) {
        int row = 0;
        for (var project : PROJECTS) {
            if (manager.get(Identifier.parse("aste:loaded/" + project)) != null)
                place(manager, "loaded/" + project, 1, row++);
        }
        place(manager, "root", 0, Math.max(0, row - 1) / 2f);
        place(manager, "mooshroom/root", 0, 4);
        String[][] routes = {
            {"fried_eggs", "burger", "sandwich"},
            {"rare_fried_eggs", "rare_sandwich", "grand_burger"},
            {"iced_water", "cocktail"}, {"frappe", "hot_drink"}, {"first_drink", "all_energy"},
            {"small_cake", "raccoon_cupcake"}, {"potato_chips"}, {"macaron"}, {"pickles"}
        };
        for (int y = 0; y < routes.length; y++)
            for (int x = 0; x < routes[y].length; x++) place(manager, "mooshroom/" + routes[y][x], x + 1, y);
    }

    private static void place(ServerAdvancementManager manager, String path, float x, float y) {
        var entry = manager.get(Identifier.parse("aste:" + path));
        if (entry != null && manager.tree().get(entry) != null) manager.tree().get(entry).setLocation(x, y);
    }
}
