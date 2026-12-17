package me.clefal.lootbeams.config.configs;

import me.clefal.lootbeams.config.forge.ConfigSection;
import me.clefal.lootbeams.config.forge.ForgeConfig;
import me.clefal.lootbeams.config.forge.IntValue;
import me.clefal.lootbeams.config.forge.SetValue;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Forge 26.x version of src/main's fzzy_config CustomConfig: same sections, entries and defaults. As with
 * fzzy_config, changes to the equipment lists take effect after a restart.
 */
public class CustomConfig extends ForgeConfig {
    public static CustomConfig customConfig = ForgeConfig.register(new CustomConfig());

    public EquipmentRegister equipmentRegister = new EquipmentRegister();
    public RareCondition rareCondition = new RareCondition();

    public CustomConfig() {
        super("custom_config");
    }

    public static void init() {
    }

    public static class EquipmentRegister extends ConfigSection {
        public SetValue<Identifier> by_name = SetValue.itemIds();

        public SetValue<String> by_tag = SetValue.tags(List.of(
                "#minecraft:swords",
                "#minecraft:axes",
                "#forge:tools/tridents",
                "#c:spears",
                "#c:tools/daggers",
                "#c:tools/clubs",
                "#c:tools/hammers",
                "#c:tools/quarterstaves",
                "#c:tools/spears",
                "#c:tools/knife",
                "#c:tools/spear"));

        public SetValue<String> by_modid = SetValue.modIds(List.of("weaponmod"));

        public SetValue<Identifier> blacklist_by_name = SetValue.itemIds(List.of(
                "weaponmod:bullet",
                "weaponmod:cannonball",
                "weaponmod:shot",
                "weaponmod:bolt",
                "weaponmod:shell",
                "weaponmod:musket-ironpart",
                "weaponmod:blunder-ironpart",
                "weaponmod:gun-stock",
                "weaponmod:mortar-ironpart",
                "weaponmod:dummy").stream().map(Identifier::parse).toList());
    }

    public static class RareCondition extends ConfigSection {
        public IntValue rare_ordinal_min = new IntValue(3);
    }
}
