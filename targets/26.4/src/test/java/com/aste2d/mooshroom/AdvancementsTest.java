package com.aste2d.mooshroom;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AdvancementsTest {
    @BeforeAll static void bootstrap() { ConsumablesTest.bootstrap(); }

    static ResourceManager resources(String... present) {
        Set<String> paths = Set.of(present);
        return (ResourceManager) Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),
            new Class<?>[]{ResourceManager.class}, (proxy, method, args) -> switch (method.getName()) {
                case "getResource" -> paths.contains(args[0].toString())
                    ? Optional.of(new Resource(null, () -> new ByteArrayInputStream(new byte[0]))) : Optional.empty();
                case "getNamespaces" -> Set.of();
                case "listResources", "listResourceStacks" -> Map.of();
                case "getResourceStack" -> List.of();
                case "listPacks" -> java.util.stream.Stream.empty();
                default -> throw new UnsupportedOperationException(method.getName());
            });
    }

    static Map<Identifier, Advancement> load(ResourceManager resources) {
        return AsteAdvancements.withLoadedProjects(Map.of(), resources, ConsumablesTest.lookup);
    }

    @Test void onlyLoadedProjectsAppearAndDisableRemovesThem() {
        assertTrue(load(resources()).isEmpty());
        var active = load(resources("aste:project/mooshroom_energy.json", "foodbuffs:function/foodstatus/cooked_beef.mcfunction",
            "foodbuffs:advancement/foodstatus/cooked_beef.json", "xp_management:function/setup.mcfunction",
            "minecraft:recipe/shattered_golden_apple.json"));
        assertEquals(Set.of(Identifier.parse("aste:loaded/apple_enchant"), Identifier.parse("aste:loaded/food_balance"),
            Identifier.parse("aste:loaded/mooshroom_energy")), active.keySet());
        // A new resource-manager view on /reload cannot inherit the previous enabled set.
        assertEquals(Set.of(Identifier.parse("aste:loaded/mooshroom_energy")),
            load(resources("aste:project/mooshroom_energy.json")).keySet());
        assertTrue(load(resources("foodbuffs:advancement/foodstatus/cooked_beef.json")).isEmpty());
        assertEquals(1, load(resources("aste:project/millers_planet.json")).size());
    }

    @Test void sharedRootIsIdenticalAcrossAllFourIntegrationOverlays() throws Exception {
        var file = Path.of("src/main/resources/data/aste/advancement/root.json");
        var expected = Files.readString(file);
        var root = Advancement.CODEC.parse(ConsumablesTest.lookup.createSerializationContext(JsonOps.INSTANCE),
            JsonParser.parseString(expected)).getOrThrow();
        var icon = root.display().orElseThrow().icon().create();
        assertTrue(icon.is(Items.GOLDEN_CARROT));
        assertFalse(icon.hasFoil());
        assertEquals("aste", root.display().orElseThrow().title().getString());
        assertEquals("adv.aste.root.description", ((net.minecraft.network.chat.contents.TranslatableContents)root.display().orElseThrow().description().getContents()).getKey());
        assertEquals("minecraft:block/moss_block",JsonParser.parseString(expected).getAsJsonObject().getAsJsonObject("display").get("background").getAsString());
        var energy=load(resources("aste:project/mooshroom_energy.json")).values().iterator().next().display().orElseThrow().icon().create();
        assertTrue(energy.is(Items.PLAYER_HEAD));
        assertEquals(MooshroomItems.all().get("mooshroom_energy").components().get(DataComponents.PROFILE),energy.get(DataComponents.PROFILE));
        for (String project : List.of("apple_enchant", "food_balance", "mooshroom_energy", "millers_planet")) {
            var overlay = Path.of("integrations/aste-hub", project);
            assertEquals(expected, Files.readString(overlay.resolve("data/aste/advancement/root.json")));
            assertTrue(Files.exists(overlay.resolve("data/aste/advancement/loaded/" + project + ".json")));
        }
        var click = AsteAdvancements.homepageMessage().getSiblings().getFirst().getStyle().getClickEvent();
        assertEquals(AsteAdvancements.HOMEPAGE, ((ClickEvent.OpenUrl) click).uri());
        assertEquals("https://www.aste.uk", AsteAdvancements.HOMEPAGE.toString());
    }

    @Test void allCollectionNodesUseInventoryAndExplainObtaining() throws Exception {
        int count = 0;
        try (var files = Files.list(Path.of("src/main/resources/data/aste/advancement/mooshroom"))) {
            for (var file : files.toList()) {
                var json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                for (var criterion : json.getAsJsonObject("criteria").entrySet())
                    assertEquals("minecraft:inventory_changed", criterion.getValue().getAsJsonObject().get("trigger").getAsString());
                assertTrue(JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/aste/lang/en_us.json"))).getAsJsonObject().get(json.getAsJsonObject("display").getAsJsonObject("description").get("translate").getAsString()).getAsString().length() >= 20);
                count++;
            }
        }
        assertEquals(18, count);
    }
}
