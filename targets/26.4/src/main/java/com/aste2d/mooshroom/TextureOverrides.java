package com.aste2d.mooshroom;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Pattern;

/** Optional published skin profiles; does not distribute a resource pack or contact a skin service. */
public final class TextureOverrides {
    private static final Pattern MOJANG_TEXTURE = Pattern.compile("https?://textures\\.minecraft\\.net/texture/[a-fA-F0-9]{32,64}");
    private static Map<String, String> overrides = Map.of();

    private TextureOverrides() {}

    public static void load() {
        var file = FabricLoader.getInstance().getConfigDir().resolve("mooshroom-energy-textures.json");
        if (!Files.isRegularFile(file)) return;
        try {
            var values = new java.util.LinkedHashMap<String, String>();
            var json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for (var entry : json.entrySet()) {
                if (entry.getKey().startsWith("_")) continue;
                String id = entry.getKey().startsWith("aste:") ? entry.getKey().substring(5) : entry.getKey();
                String value = entry.getValue().getAsString();
                String url;
                if (MOJANG_TEXTURE.matcher(value).matches()) {
                    url = value;
                    var skin = new JsonObject();
                    skin.addProperty("url", url);
                    var textures = new JsonObject();
                    textures.add("SKIN", skin);
                    var object = new JsonObject();
                    object.add("textures", textures);
                    value = Base64.getEncoder().encodeToString(object.toString().getBytes(StandardCharsets.UTF_8));
                } else {
                    var decoded = JsonParser.parseString(new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8)).getAsJsonObject();
                    url = decoded.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
                }
                if (!MOJANG_TEXTURE.matcher(url).matches()) throw new IllegalArgumentException("Invalid Mojang skin URL for " + id);
                values.put(id, value);
            }
            overrides = Map.copyOf(values);
        } catch (Exception exception) {
            throw new IllegalStateException("Invalid published texture overrides in " + file, exception);
        }
    }

    public static void applyTo(JsonObject definition) {
        String value = overrides.get(definition.get("id").getAsString());
        if (value == null) return;
        var property = new JsonObject();
        property.addProperty("name", "textures");
        property.addProperty("value", value);
        var properties = new com.google.gson.JsonArray();
        properties.add(property);
        var profile = new JsonObject();
        profile.add("properties", properties);
        definition.getAsJsonObject("components").add("minecraft:profile", profile);
    }
}
