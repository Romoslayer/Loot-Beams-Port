package me.clefal.lootbeams.config.forge;

import me.clefal.lootbeams.LootBeamsConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Forge 26.x settings screen (Mods list -> Loot Beams Refork -> Config): one button per config, each opening a
 * page with all its entries. Uses fzzy_config's translation keys, falling back to the entry's name.
 */
public class LootBeamsConfigScreen extends OptionsSubScreen {
    private static final int TEXT_OK = 0xFFE0E0E0;
    private static final int TEXT_INVALID = 0xFFFF5555;

    public LootBeamsConfigScreen(Screen lastScreen) {
        super(lastScreen, Minecraft.getInstance().options, Component.literal(LootBeamsConstants.MOD_NAME));
    }

    @Override
    protected void addOptions() {
        List<AbstractWidget> buttons = new ArrayList<>();
        for (ForgeConfig config : ForgeConfig.all()) {
            String key = LootBeamsConstants.MODID + "." + config.name();
            buttons.add(Button.builder(label(key, config.name()), b -> this.minecraft.gui.setScreen(new Page(this, config))).build());
        }
        for (int i = 0; i < buttons.size(); i += 2) {
            if (i + 1 < buttons.size()) this.list.addSmall(buttons.get(i), buttons.get(i + 1));
            else this.list.addSmall(List.of(buttons.get(i)));
        }
    }

    static Component label(String key, String name) {
        return Component.translatableWithFallback(key, pretty(name));
    }

    /** {@code beam_fade_in_time} / {@code showInfoForAllItem} -> "Beam Fade In Time" / "Show Info For All Item". */
    static String pretty(String name) {
        String spaced = name.replace('_', ' ').replaceAll("([a-z0-9])([A-Z])", "$1 $2");
        StringBuilder out = new StringBuilder();
        for (String word : spaced.trim().split("\\s+")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase(Locale.ROOT));
        }
        return out.toString();
    }

    /** All entries of one config. */
    static class Page extends OptionsSubScreen {
        private final ForgeConfig config;

        Page(Screen lastScreen, ForgeConfig config) {
            super(lastScreen, Minecraft.getInstance().options, label(LootBeamsConstants.MODID + "." + config.name(), config.name()));
            this.config = config;
        }

        @Override
        protected void addOptions() {
            String root = LootBeamsConstants.MODID + "." + config.name();
            for (Field field : ForgeConfig.entries(config)) {
                if (ForgeConfig.value(field, config) instanceof ConfigSection section) {
                    String sectionKey = root + "." + field.getName();
                    this.list.addHeader(label(sectionKey, field.getName()));
                    for (Field entry : ForgeConfig.entries(section)) addEntry(sectionKey, entry, section);
                } else {
                    addEntry(root, field, config);
                }
            }
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private void addEntry(String parentKey, Field field, Object holder) {
            String key = parentKey + "." + field.getName();
            Component label = label(key, field.getName());
            Object value = ForgeConfig.value(field, holder);
            AbstractWidget widget;
            switch (value) {
                case Boolean b -> {
                    widget = CycleButton.onOffBuilder(b).create(label, (button, v) -> ForgeConfig.set(field, holder, v));
                    this.list.addBig(widget);
                }
                case Enum<?> e -> {
                    widget = enumButton(key, label, (Enum) e, v -> ForgeConfig.set(field, holder, v));
                    this.list.addBig(widget);
                }
                case EnumValue<?> ev -> {
                    widget = enumButton(key, label, (Enum) ev.get(), v -> ((EnumValue) ev).set(v));
                    this.list.addBig(widget);
                }
                case ConfigValue cv -> {
                    EditBox box = textBox(label, cv);
                    widget = box;
                    if (cv instanceof IntValue || cv instanceof FloatValue) {
                        this.list.addSmall(new StringWidget(150, 20, label, this.font), box);
                    } else {
                        this.list.addBig(new StringWidget(310, 20, label, this.font));
                        this.list.addBig(box);
                    }
                }
                default -> {
                    return;
                }
            }
            if (Language.getInstance().has(key + ".desc")) {
                widget.setTooltip(Tooltip.create(Component.translatable(key + ".desc")));
            }
        }

        private <E extends Enum<E>> AbstractWidget enumButton(String key, Component label, E current, java.util.function.Consumer<E> setter) {
            List<E> constants = Arrays.asList(current.getDeclaringClass().getEnumConstants());
            return CycleButton.<E>builder(v -> Component.translatableWithFallback(key + "." + v.name(), pretty(v.name())), current)
                    .withValues(constants)
                    .create(label, (button, v) -> setter.accept(v));
        }

        private EditBox textBox(Component label, ConfigValue value) {
            EditBox box = new EditBox(this.font, 150, 20, label);
            box.setMaxLength(32767);
            box.setValue(value.toText());
            if (!value.hint().isEmpty()) box.setHint(Component.literal(value.hint()));
            box.setResponder(text -> box.setTextColor(value.setFromText(text) ? TEXT_OK : TEXT_INVALID));
            return box;
        }

        @Override
        protected void addFooter() {
            LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
            footer.addChild(Button.builder(Component.translatableWithFallback("controls.reset", "Reset"), b -> {
                config.resetToDefaults();
                this.minecraft.gui.setScreen(new Page(this.lastScreen, config));
            }).width(150).build());
            footer.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).width(150).build());
        }

        @Override
        public void removed() {
            super.removed();
            config.save();
        }
    }
}
