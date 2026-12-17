package me.clefal.lootbeams.config.forge;

import java.util.Locale;

/** An ARGB colour, written as {@code #AARRGGBB} (or {@code #RRGGBB}, which means fully opaque). */
public record ConfigColor(int argb) {
    public static ConfigColor parse(String text) {
        String s = text.trim();
        if (s.startsWith("#")) s = s.substring(1);
        else if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
        if (s.length() != 6 && s.length() != 8) return null;
        try {
            long v = Long.parseLong(s, 16);
            return new ConfigColor(s.length() == 6 ? (int) (0xFF000000L | v) : (int) v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "#%08X", argb);
    }
}
