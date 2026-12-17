package me.clefal.lootbeams.config.forge;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Enum entry with {@code get()}, like fzzy_config's ValidatedEnum. Plain enum fields work too. */
public final class EnumValue<E extends Enum<E>> implements ConfigValue {
    private final Class<E> type;
    private E value;

    @SuppressWarnings("unchecked")
    public EnumValue(E defaultValue) {
        this.type = (Class<E>) defaultValue.getDeclaringClass();
        this.value = defaultValue;
    }

    public E get() {
        return value;
    }

    public void set(E value) {
        this.value = value;
    }

    public Class<E> type() {
        return type;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value.name());
    }

    @Override
    public void fromJson(JsonElement json) {
        value = Enum.valueOf(type, json.getAsString());
    }

    @Override
    public String toText() {
        return value.name();
    }

    @Override
    public boolean setFromText(String text) {
        try {
            value = Enum.valueOf(type, text.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
