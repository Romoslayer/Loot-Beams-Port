package me.clefal.lootbeams.config.configs;

import me.clefal.lootbeams.config.forge.ForgeConfig;
import me.clefal.lootbeams.config.forge.IntValue;

/** Forge 26.x version of src/main's fzzy_config DynamicConfig: same entries and defaults. */
public class DynamicConfig extends ForgeConfig {
    public static DynamicConfig dynamicConfig = ForgeConfig.register(new DynamicConfig());

    public boolean enable_dynamic = true;
    public IntValue half_round_ticks = new IntValue(30);

    public DynamicConfig() {
        super("dynamic_config");
    }

    public static void init() {
    }
}
