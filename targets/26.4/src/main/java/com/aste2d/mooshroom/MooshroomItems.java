package com.aste2d.mooshroom;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class MooshroomItems {
    private static final Map<String, MooshroomItem> ITEMS = new LinkedHashMap<>();

    private MooshroomItems() {}

    public static void register() {
        if (!ITEMS.isEmpty()) throw new IllegalStateException("Mooshroom items already registered");
        FoodBlocks.register();
        TextureOverrides.load();
        try (var stream = Objects.requireNonNull(MooshroomItems.class.getResourceAsStream("/mooshroom/items.json"));
             var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            for (var entry : JsonParser.parseReader(reader).getAsJsonArray()) {
                var definition = entry.getAsJsonObject();
                TextureOverrides.applyTo(definition);
                String name = definition.get("id").getAsString();
                var id = Identifier.fromNamespaceAndPath("aste", name);
                var key = ResourceKey.create(Registries.ITEM, id);
                var properties = new Item.Properties().setId(key).stacksTo(64);
                for (var component : definition.getAsJsonObject("components").entrySet()) {
                    var type = Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(Identifier.parse(component.getKey())));
                    addComponent(properties, type, component.getValue());
                }
                var clientItem = Objects.requireNonNull(BuiltInRegistries.ITEM.getValue(Identifier.parse(definition.get("client_item").getAsString())));
                var item = new MooshroomItem(properties, clientItem);
                Registry.register(BuiltInRegistries.ITEM, key, item);
                ITEMS.put(name, item);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Could not register aste consumables", exception);
        }
    }

    private static <T> void addComponent(Item.Properties properties, DataComponentType<T> type, JsonElement value) {
        // 26.2 initializes item components only after registry loading. Effect holders
        // must be decoded with that registry lookup, not an early global snapshot.
        properties.delayedComponent(type, lookup -> type.codecOrThrow()
                .parse(lookup.createSerializationContext(JsonOps.INSTANCE), value).getOrThrow());
    }

    public static Map<String, MooshroomItem> all() { return Collections.unmodifiableMap(ITEMS); }
}
