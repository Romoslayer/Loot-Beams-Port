package me.clefal.lootbeams.config.forge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;

import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Colour overrides keyed by item id, tag or mod id, like fzzy_config's ValidatedMap of colours. Values have
 * {@code argb()}. Edited as {@code key=#AARRGGBB} pairs separated by commas.
 */
public final class ColorMap<K> extends AbstractMap<K, ConfigColor> implements ConfigValue {
    private final Map<K, ConfigColor> values = new LinkedHashMap<>();
    private final Function<String, K> keyParser;
    private final String hint;

    private ColorMap(Function<String, K> keyParser, String hint) {
        this.keyParser = keyParser;
        this.hint = hint;
    }

    public static ColorMap<Identifier> byItemId() {
        return new ColorMap<>(Identifier::tryParse, "minecraft:diamond=#FF55FFFF, ...");
    }

    public static ColorMap<String> byTag() {
        return new ColorMap<>(SetValue::parseTag, "#minecraft:swords=#FFFFAA00, ...");
    }

    public static ColorMap<String> byModId() {
        return new ColorMap<>(SetValue::parseModId, "minecraft=#FFFFFFFF, ...");
    }

    @Override
    public Set<Entry<K, ConfigColor>> entrySet() {
        return values.entrySet();
    }

    @Override
    public ConfigColor get(Object key) {
        return values.get(key);
    }

    @Override
    public boolean containsKey(Object key) {
        return values.containsKey(key);
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        values.forEach((k, v) -> object.addProperty(k.toString(), v.toString()));
        return object;
    }

    @Override
    public void fromJson(JsonElement json) {
        Map<K, ConfigColor> parsed = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> e : json.getAsJsonObject().entrySet()) {
            K key = keyParser.apply(e.getKey());
            ConfigColor color = ConfigColor.parse(e.getValue().getAsString());
            if (key == null || color == null) throw new IllegalArgumentException("invalid entry '" + e.getKey() + "'");
            parsed.put(key, color);
        }
        values.clear();
        values.putAll(parsed);
    }

    @Override
    public String toText() {
        return values.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining(", "));
    }

    @Override
    public boolean setFromText(String text) {
        Map<K, ConfigColor> parsed = new LinkedHashMap<>();
        for (String part : text.split(",")) {
            if (part.isBlank()) continue;
            int eq = part.lastIndexOf('=');
            if (eq < 0) return false;
            K key = keyParser.apply(part.substring(0, eq));
            ConfigColor color = ConfigColor.parse(part.substring(eq + 1));
            if (key == null || color == null) return false;
            parsed.put(key, color);
        }
        values.clear();
        values.putAll(parsed);
        return true;
    }

    @Override
    public String hint() {
        return hint;
    }
}
