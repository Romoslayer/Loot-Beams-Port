package me.clefal.lootbeams.config.configs;

import me.clefal.lootbeams.config.forge.ConfigSection;
import me.clefal.lootbeams.config.forge.FloatValue;
import me.clefal.lootbeams.config.forge.ForgeConfig;
import me.clefal.lootbeams.config.forge.SetValue;
import net.minecraft.resources.Identifier;

/** Forge 26.x version of src/main's fzzy_config SoundConfig: same sections, entries and defaults. */
public class SoundConfig extends ForgeConfig {
    public static SoundConfig soundConfig = ForgeConfig.register(new SoundConfig());

    public SoundSection sound = new SoundSection();
    public SoundFilter soundFilter = new SoundFilter();

    public SoundConfig() {
        super("sound_config");
    }

    public static void init() {
    }

    public static class SoundSection extends ConfigSection {
        public boolean enable_sound = true;
        public FloatValue sound_volume = new FloatValue(1, 1, 0);
    }

    public static class SoundFilter extends ConfigSection {
        public SetValue<Identifier> blacklist_by_name = SetValue.itemIds();
        public SetValue<String> blacklist_by_tag = SetValue.tags();
        public SetValue<String> blacklist_by_modid = SetValue.modIds();
    }
}
