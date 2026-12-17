package me.clefal.lootbeams.config.configs;

import me.clefal.lootbeams.config.forge.ConfigSection;
import me.clefal.lootbeams.config.forge.EnumValue;
import me.clefal.lootbeams.config.forge.FloatValue;
import me.clefal.lootbeams.config.forge.ForgeConfig;
import me.clefal.lootbeams.config.forge.IntValue;
import me.clefal.lootbeams.modules.tooltip.LootInformationEnableStatus;
import me.clefal.lootbeams.modules.tooltip.overlay.AdvanceTooltipOverlay;

/** Forge 26.x version of src/main's fzzy_config LootInfomationConfig: same sections, entries and defaults. */
public class LootInfomationConfig extends ForgeConfig {
    public static LootInfomationConfig lootInfomationConfig = ForgeConfig.register(new LootInfomationConfig());

    public LootInformationControlSection lootInformationControl = new LootInformationControlSection();
    public raritySection rarity = new raritySection();
    public nameTagSection nameTag = new nameTagSection();
    public TooltipsSection tooltips = new TooltipsSection();

    public LootInfomationConfig() {
        super("loot_information_config");
    }

    public static void init() {
    }

    public enum ShowRarityTarget {
        NONE,
        RARE,
        ALL
    }

    public static class LootInformationControlSection extends ConfigSection {
        public LootInformationEnableStatus.LootInformationStatus loot_information_status = LootInformationEnableStatus.LootInformationStatus.NAME_AND_RARITY_IN_NAMETAG;
        public boolean showInfoForAllItem = true;
    }

    public static class raritySection extends ConfigSection {
        public EnumValue<ShowRarityTarget> showRarityFor = new EnumValue<>(ShowRarityTarget.RARE);
    }

    public static class nameTagSection extends ConfigSection {
        public boolean render_name_tag_on_look = true;
        public boolean add_text_border = true;
        public boolean render_stack_count = true;
        public FloatValue name_tag_look_sensitivity = new FloatValue(0.018f);
        public FloatValue name_tag_text_alpha = new FloatValue(1, 1, 0);
        public FloatValue name_tag_background_alpha = new FloatValue(0.5f, 1, 0);
        public FloatValue name_tag_scale = new FloatValue(1);
        public FloatValue name_tag_y_offset = new FloatValue(0.75f);
    }

    public static class TooltipsSection extends ConfigSection {
        public boolean render_tooltips_on_crouch = true;
        public EnumValue<AdvanceTooltipOverlay.Style> TooltipsAtCenter = new EnumValue<>(AdvanceTooltipOverlay.Style.Custom);
        public IntValue offsetXFromLeft = new IntValue(10);
        public IntValue offsetYFromBottom = new IntValue(72);
    }
}
