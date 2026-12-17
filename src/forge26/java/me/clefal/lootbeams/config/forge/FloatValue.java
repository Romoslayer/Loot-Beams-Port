package me.clefal.lootbeams.config.forge;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Float entry; the constructor takes (default, max, min) like fzzy_config's ValidatedFloat. */
public final class FloatValue implements ConfigValue {
    private final float max;
    private final float min;
    private float value;

    public FloatValue(float defaultValue) {
        this(defaultValue, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
    }

    public FloatValue(float defaultValue, float max, float min) {
        this.max = max;
        this.min = min;
        this.value = clamp(defaultValue);
    }

    public float get() {
        return value;
    }

    public void set(float value) {
        this.value = clamp(value);
    }

    private float clamp(float v) {
        return Float.isNaN(v) ? value : Math.max(min, Math.min(max, v));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsFloat());
    }

    @Override
    public String toText() {
        return Float.toString(value);
    }

    @Override
    public boolean setFromText(String text) {
        try {
            float v = Float.parseFloat(text.trim());
            if (Float.isNaN(v) || v < min || v > max) return false;
            value = v;
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String hint() {
        return IntValue.rangeHint(Float.isInfinite(min) ? null : (Object) min, Float.isInfinite(max) ? null : (Object) max);
    }
}
