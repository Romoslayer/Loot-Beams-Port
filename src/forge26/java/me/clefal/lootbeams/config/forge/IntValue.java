package me.clefal.lootbeams.config.forge;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Integer entry; the constructor takes (default, max, min) like fzzy_config's ValidatedInt. */
public final class IntValue implements ConfigValue {
    private final int max;
    private final int min;
    private int value;

    public IntValue(int defaultValue) {
        this(defaultValue, Integer.MAX_VALUE, Integer.MIN_VALUE);
    }

    public IntValue(int defaultValue, int max, int min) {
        this.max = max;
        this.min = min;
        this.value = clamp(defaultValue);
    }

    public int get() {
        return value;
    }

    public void set(int value) {
        this.value = clamp(value);
    }

    private int clamp(int v) {
        return Math.max(min, Math.min(max, v));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsInt());
    }

    @Override
    public String toText() {
        return Integer.toString(value);
    }

    @Override
    public boolean setFromText(String text) {
        try {
            int v = Integer.parseInt(text.trim());
            if (v < min || v > max) return false;
            value = v;
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String hint() {
        return rangeHint(min == Integer.MIN_VALUE ? null : (Object) min, max == Integer.MAX_VALUE ? null : (Object) max);
    }

    static String rangeHint(Object min, Object max) {
        if (min == null && max == null) return "";
        return (min == null ? "" : min.toString()) + " .. " + (max == null ? "" : max.toString());
    }
}
