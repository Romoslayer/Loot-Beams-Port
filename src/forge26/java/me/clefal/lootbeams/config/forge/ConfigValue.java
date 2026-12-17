package me.clefal.lootbeams.config.forge;

import com.google.gson.JsonElement;

/** A config entry that is more than a plain boolean or enum: it reads and writes JSON and the settings screen's text. */
public interface ConfigValue {
    JsonElement toJson();

    /** Throws on malformed input; the entry then keeps its current value. */
    void fromJson(JsonElement json);

    String toText();

    /** Applies the text typed in the settings screen. Returns false (and changes nothing) if it is invalid. */
    boolean setFromText(String text);

    /** Shown in the empty text box. */
    default String hint() {
        return "";
    }
}
