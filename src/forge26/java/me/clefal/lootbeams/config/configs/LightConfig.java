package me.clefal.lootbeams.config.configs;

import me.clefal.lootbeams.config.forge.ColorMap;
import me.clefal.lootbeams.config.forge.ConfigSection;
import me.clefal.lootbeams.config.forge.FloatValue;
import me.clefal.lootbeams.config.forge.ForgeConfig;
import me.clefal.lootbeams.config.forge.IntValue;
import me.clefal.lootbeams.config.forge.SetValue;
import net.minecraft.resources.Identifier;

import java.util.List;

/** Forge 26.x version of src/main's fzzy_config LightConfig: same sections, entries and defaults. */
public class LightConfig extends ForgeConfig {
    public static LightConfig lightConfig = ForgeConfig.register(new LightConfig());

    public Beam beam = new Beam();
    public Glow glow = new Glow();
    public CustomColorSetting customColorSetting = new CustomColorSetting();
    public LightEffectFilter lightEffectFilter = new LightEffectFilter();

    public LightConfig() {
        super("light_config");
    }

    public static void init() {
    }

    public static class Beam extends ConfigSection {
        public boolean enable_beam = true;
        public IntValue beam_fade_in_time = new IntValue(10, 100, 1);
        public FloatValue beam_fade_in_distance = new FloatValue(15f, 100f, 1f);

        public FloatValue beam_radius = new FloatValue(0.55f, 5f, 0f);
        public FloatValue beam_height = new FloatValue(1.5f, 10f, 0f);
        // Keeps the beam at a fixed height: no pulsing up and down with the dynamic effect, and no
        // growing out of the ground when an item drops. Alpha still fades in and pulses as usual.
        public boolean static_beam_height = false;
        public FloatValue beam_y_offset = new FloatValue(0.5f, 30f, -30f);
        public FloatValue beam_alpha = new FloatValue(0.75f, 1f, 0f);
        public boolean common_shorter_beam = true;
        public boolean solid_beam = true;

        public boolean require_on_ground = true;

        public boolean allow_use_name_color_as_beam_color = true;
    }

    public static class Glow extends ConfigSection {
        public boolean enable_glow = true;
        public FloatValue glow_effect_radius = new FloatValue(0.5f, 1f, 0.00001f);
    }

    public static class CustomColorSetting extends ConfigSection {
        public boolean enable_custom_color = false;
        public ColorMap<Identifier> color_override_by_name = ColorMap.byItemId();
        public ColorMap<String> color_override_by_tag = ColorMap.byTag();
        public ColorMap<String> color_override_by_modid = ColorMap.byModId();
    }

    public static class LightEffectFilter extends ConfigSection {
        public boolean all_item = false;
        public boolean only_rare = false;

        public boolean only_equipment = true;

        public SetValue<Identifier> whitelist_by_name = SetValue.itemIds(List.of(
                "minecraft:totem_of_undying",
                "minecraft:end_crystal",
                "minecraft:nether_star",
                "minecraft:wither_skeleton_skull",
                "minecraft:diamond").stream().map(Identifier::parse).toList());
        public SetValue<String> whitelist_by_tag = SetValue.tags();
        public SetValue<String> whitelist_by_modid = SetValue.modIds();

        public SetValue<Identifier> blacklist_by_name = SetValue.itemIds();
        public SetValue<String> blacklist_by_tag = SetValue.tags();
        public SetValue<String> blacklist_by_modid = SetValue.modIds();
    }
}
