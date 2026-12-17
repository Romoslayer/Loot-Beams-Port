package me.clefal.lootbeams.data.lbitementity.rarity;

import me.clefal.lootbeams.config.configs.LightConfig;
import me.clefal.lootbeams.config.impl.ModifyingConfigHandler;
import me.clefal.lootbeams.data.lbitementity.LBItemEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class ConfigColorOverride extends ModifyingConfigHandler {


    public ConfigColorOverride() {

    }


    @Override
    public LBItemEntity modify(LBItemEntity lbItemEntity) {
        LightConfig.CustomColorSetting customColorSetting = LightConfig.lightConfig.customColorSetting;
        if (!customColorSetting.enable_custom_color) return lbItemEntity;
        ItemStack item = lbItemEntity.item().getItem();
        ResourceLocation resourceLocation = BuiltInRegistries.ITEM.getKey(item.getItem());
        AtomicReference<LBItemEntity> result = new AtomicReference<>(lbItemEntity);
        // Colours are looked up as ARGB ints, so this works with fzzy_config's colour holders and with the
        // plain colour values of the Forge 26.x config alike.
        Supplier<Optional<Integer>> o = () -> Optional.ofNullable(customColorSetting.color_override_by_name.get(resourceLocation)).map(c -> c.argb());

        Supplier<Optional<Integer>> o1 = () -> item.getTags()
                .map(x -> "#" + x.location().toString())
                .filter(customColorSetting.color_override_by_tag::containsKey)
                .findFirst()
                .map(tag -> customColorSetting.color_override_by_tag.get(tag).argb());

        Supplier<Optional<Integer>> o2 = () -> Optional.ofNullable(customColorSetting.color_override_by_modid.get(resourceLocation.getNamespace())).map(c -> c.argb());

        Stream.of(o, o1, o2)
                .map(Supplier::get)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst()
                .ifPresent(x -> {
                    result.set(lbItemEntity.to(lbItemEntity.rarity().modifyColor(LBColor.of(x))));
                });

        return result.get();
    }
}
