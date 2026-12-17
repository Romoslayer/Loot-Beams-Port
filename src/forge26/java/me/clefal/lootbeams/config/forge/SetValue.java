package me.clefal.lootbeams.config.forge;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import net.minecraft.resources.Identifier;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A set of item ids, tags ({@code #namespace:path}) or mod ids, like fzzy_config's ValidatedSet: it is a
 * {@link Set} itself and {@code get()} returns its contents. Edited as a comma-separated list.
 */
public final class SetValue<T> extends AbstractSet<T> implements ConfigValue {
    private final Set<T> values = new LinkedHashSet<>();
    /** Returns null for an invalid entry. */
    private final Function<String, T> parser;
    private final String hint;

    private SetValue(Function<String, T> parser, String hint, Collection<? extends T> defaults) {
        this.parser = parser;
        this.hint = hint;
        this.values.addAll(defaults);
    }

    /** Item ids such as {@code minecraft:diamond}. */
    public static SetValue<Identifier> itemIds(Collection<Identifier> defaults) {
        return new SetValue<>(Identifier::tryParse, "minecraft:diamond, ...", defaults);
    }

    public static SetValue<Identifier> itemIds() {
        return itemIds(List.of());
    }

    /** Item tags written with a leading '#', such as {@code #minecraft:swords}. */
    public static SetValue<String> tags(Collection<String> defaults) {
        return new SetValue<>(SetValue::parseTag, "#minecraft:swords, ...", defaults);
    }

    public static SetValue<String> tags() {
        return tags(List.of());
    }

    /** Mod ids such as {@code minecraft}. */
    public static SetValue<String> modIds(Collection<String> defaults) {
        return new SetValue<>(SetValue::parseModId, "minecraft, ...", defaults);
    }

    public static SetValue<String> modIds() {
        return modIds(List.of());
    }

    static String parseTag(String s) {
        s = s.trim();
        return s.startsWith("#") && Identifier.tryParse(s.substring(1)) != null && s.indexOf(':') > 1 ? s : null;
    }

    static String parseModId(String s) {
        s = s.trim();
        return !s.isEmpty() && !s.contains("#") && !s.contains(":") ? s : null;
    }

    public Set<T> get() {
        return values;
    }

    @Override
    public Iterator<T> iterator() {
        return values.iterator();
    }

    @Override
    public int size() {
        return values.size();
    }

    @Override
    public boolean contains(Object o) {
        return values.contains(o);
    }

    @Override
    public JsonElement toJson() {
        JsonArray array = new JsonArray();
        values.forEach(v -> array.add(v.toString()));
        return array;
    }

    @Override
    public void fromJson(JsonElement json) {
        Set<T> parsed = new LinkedHashSet<>();
        for (JsonElement e : json.getAsJsonArray()) {
            T v = parser.apply(e.getAsString());
            if (v == null) throw new IllegalArgumentException("invalid entry '" + e.getAsString() + "'");
            parsed.add(v);
        }
        values.clear();
        values.addAll(parsed);
    }

    @Override
    public String toText() {
        return values.stream().map(Object::toString).collect(Collectors.joining(", "));
    }

    @Override
    public boolean setFromText(String text) {
        Set<T> parsed = new LinkedHashSet<>();
        for (String part : text.split(",")) {
            if (part.isBlank()) continue;
            T v = parser.apply(part);
            if (v == null) return false;
            parsed.add(v);
        }
        values.clear();
        values.addAll(parsed);
        return true;
    }

    @Override
    public String hint() {
        return hint;
    }
}
