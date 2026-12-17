//? if forge && !legacy {
/*package me.clefal.lootbeams.loaders.forge;

import me.clefal.lootbeams.LootBeamsConstants;
import me.clefal.lootbeams.config.ConfigHandlers;
import me.clefal.lootbeams.config.configs.ConfigManager;
import me.clefal.lootbeams.config.forge.LootBeamsConfigScreen;
import me.clefal.lootbeams.events.LBClientTickEvent;
import me.clefal.lootbeams.modules.ModulesManager;
import me.clefal.lootbeams.modules.tooltip.overlay.AdvanceTooltipOverlay;
import me.clefal.lootbeams.utils.ResourceLocationHelper;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// Forge 26.x client setup, the counterpart of loaders/neoforge/*. Only called on the physical client.
final class LootBeamsForgeClient {
    private LootBeamsForgeClient() {
    }

    static void init(FMLJavaModLoadingContext context) {
        // Load every config up front (src/forge26: Forge has no fzzy_config) and offer the settings screen
        // through the Mods list's Config button.
        ConfigManager.init();
        context.getContainer().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(parent -> new LootBeamsConfigScreen(parent)));

        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> LootBeamsConstants.EVENT_BUS.post(new LBClientTickEvent()));

        // The loot tooltip overlay, drawn right above the crosshair as on NeoForge.
        AddGuiOverlayLayersEvent.BUS.addListener(event -> event.getLayeredDraw().addAbove(
                ForgeLayeredDraw.PRE_SLEEP_STACK,
                ResourceLocationHelper.fromNameAndPath(LootBeamsConstants.MODID, "lb_tooltips"),
                ForgeLayeredDraw.CROSSHAIR,
                (guiGraphics, deltaTracker) -> AdvanceTooltipOverlay.INSTANCE.render(guiGraphics, deltaTracker)));

        FMLLoadCompleteEvent.getBus(context.getModBusGroup()).addListener(event -> {
            LootBeamsConstants.LOGGER.info("register all modules");
            ModulesManager.enableAll();
            ConfigHandlers.init();
        });
    }
}
*///?}
