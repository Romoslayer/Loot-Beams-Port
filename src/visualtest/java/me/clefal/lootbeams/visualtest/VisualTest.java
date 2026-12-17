package me.clefal.lootbeams.visualtest;

import me.clefal.lootbeams.LootBeamsConstants;
import me.clefal.lootbeams.config.configs.LootInfomationConfig;
import me.clefal.lootbeams.config.persistent.EquipmentConditions;
import me.clefal.lootbeams.data.lbitementity.LBItemEntity;
import me.clefal.lootbeams.data.lbitementity.LBItemEntityCache;
import me.clefal.lootbeams.events.EntityRenderDispatcherHookEvent;
import me.clefal.lootbeams.modules.beam.BeamRenderType;
import me.clefal.lootbeams.modules.tooltip.LootInformationEnableStatus;
import me.clefal.lootbeams.modules.tooltip.overlay.AdvanceTooltipOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import com.clefal.nirvana_lib.relocated.net.neoforged.bus.api.EventPriority;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * Dev-only automated visual test for Loot Beams (compiled in with {@code -PvisualTest}, never in a release jar).
 * <p>
 * Runs in a hidden window (see the mixins next to this class): makes a fresh superflat creative world, drops a row of
 * items, and screenshots the beams at night, the name tag and the tooltip overlay while looking at an item, the beams
 * through the shader render path (the order-independent-transparency particle pipeline), the beams by day and the
 * config screen. Each check logs {@code [visualtest] OK} or {@code FAIL}; the results also go to
 * {@code results.txt} next to the screenshots. Quits by itself when done (or after a timeout).
 */
public final class VisualTest {
    private static final String WORLD = "LB Visual Test";
    private static final String LABEL = System.getProperty("lootbeams.visualTest.label", "client");
    private static final int TIMEOUT_TICKS = 20 * 60 * 4;

    private static final List<String> results = new ArrayList<>();
    private static int totalTicks;
    private static int readyTicks;
    private static boolean worldRequested;
    private static int ticksInWorld;
    private static BlockPos origin;
    private static boolean finished;

    private static boolean forceShaderPath;
    private static int shaderPathHits;
    private static boolean listenerRegistered;

    private VisualTest() {
    }

    public static void tick(Minecraft client) {
        if (finished) {
            return;
        }
        totalTicks++;
        if (totalTicks > TIMEOUT_TICKS) {
            check(false, "finished before the timeout (stuck at world tick " + ticksInWorld + ")");
            finish(client);
            return;
        }
        try {
            if (client.level == null) {
                if (!worldRequested) {
                    waitThenCreateWorld(client);
                }
                return;
            }
            IntegratedServer server = client.getSingleplayerServer();
            if (client.player == null || server == null) {
                return;
            }
            ticksInWorld++;
            step(client, server);
        } catch (Throwable t) {
            LootBeamsConstants.LOGGER.error("[visualtest] FAIL: exception at world tick {}", ticksInWorld, t);
            results.add("FAIL exception at world tick " + ticksInWorld + ": " + t);
            finish(client);
        }
    }

    private static void waitThenCreateWorld(Minecraft client) throws IOException {
        // Wait until resource loading is over and a menu has been up for a second.
        if (client.gui.overlay() != null || client.gui.screen() == null) {
            readyTicks = 0;
            return;
        }
        if (++readyTicks < 20) {
            return;
        }
        worldRequested = true;
        Path save = client.gameDirectory.toPath().resolve("saves").resolve(WORLD);
        if (Files.exists(save)) {
            try (Stream<Path> files = Files.walk(save)) {
                for (Path p : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(p);
                }
            }
        }
        client.options.pauseOnLostFocus = false;
        client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
        log("creating fresh world '" + WORLD + "' (screen was " + client.gui.screen().getClass().getSimpleName() + ")");
        LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        client.createWorldOpenFlows().createFreshLevel(WORLD, settings, WorldOptions.testWorldWithRandomSeed(),
                WorldPresets::createTestWorldDimensions, new TitleScreen());
    }

    private static void step(Minecraft client, IntegratedServer server) {
        switch (ticksInWorld) {
            case 40 -> setUpScene(client, server);
            case 120 -> {
                check(countItemsNearOrigin(client) == ITEMS.length + 1, "all " + (ITEMS.length + 1) + " test items are in the client world");
                checkRenderTypes();
                shot(client, "01_beams_night");
            }
            case 125 -> teleport(server, 26f);
            case 150 -> {
                EntityHitResult hit = AdvanceTooltipOverlay.getEntityItem(client.player, 1f);
                boolean onFocus = hit != null && hit.getEntity() instanceof ItemEntity item && item.getItem().is(Items.DIAMOND_SWORD);
                check(onFocus, "crosshair ray finds the diamond sword in front of the player");
                if (hit != null && hit.getEntity() instanceof ItemEntity item) {
                    LBItemEntity lb = LBItemEntityCache.ask(item);
                    check(lb != null && lb.rarity() != null, "Loot Beams knows the looked-at item and its rarity (" + (lb == null ? null : lb.rarity().name().getString()) + ")");
                    // Swords count as equipment only through the "#minecraft:swords" entry of the equipment tag list.
                    check(lb != null && EquipmentConditions.isEquipment(lb), "the diamond sword counts as equipment (tag list match)");
                }
                shot(client, "02_name_tag_on_look");
            }
            case 155 -> {
                LootInfomationConfig config = LootInfomationConfig.lootInfomationConfig;
                config.lootInformationControl.loot_information_status = LootInformationEnableStatus.LootInformationStatus.NAME_AND_RARITY_IN_TOOLTIPS;
                config.tooltips.render_tooltips_on_crouch = false;
                log("switched loot information to the tooltip overlay");
            }
            case 175 -> shot(client, "03_tooltip_overlay");
            case 176 -> {
                LootInfomationConfig config = LootInfomationConfig.lootInfomationConfig;
                config.lootInformationControl.loot_information_status = LootInformationEnableStatus.LootInformationStatus.NAME_AND_RARITY_IN_NAMETAG;
                config.tooltips.render_tooltips_on_crouch = true;
                forceShaderPath = true;
                teleport(server, 5f);
                log("forcing the shader render path (as with an Iris shader pack)");
            }
            case 200 -> {
                check(shaderPathHits > 0, "beams were drawn through the shader render path (" + shaderPathHits + " beam draws)");
                shot(client, "04_beams_shader_path");
            }
            case 201 -> {
                forceShaderPath = false;
                run(server, "time set noon");
            }
            case 225 -> shot(client, "05_beams_day");
            case 230 -> openConfigScreen(client);
            case 250 -> {
                Screen screen = client.gui.screen();
                String name = screen == null ? null : screen.getClass().getName();
                check(name != null && (forgeConfigScreen ? name.endsWith("LootBeamsConfigScreen") : name.contains("fzzy")),
                        (forgeConfigScreen ? "Forge config screen" : "fzzy_config screen") + " is open (" + name + ")");
                shot(client, "06_config_screen");
            }
            case 255 -> {
                if (forgeConfigScreen) openForgeConfigPage(client);
                else client.gui.setScreen(null);
            }
            case 275 -> {
                if (forgeConfigScreen) {
                    Screen screen = client.gui.screen();
                    String name = screen == null ? null : screen.getClass().getName();
                    check(name != null && name.endsWith("LootBeamsConfigScreen$Page"), "Forge config page is open (" + name + ")");
                    shot(client, "07_config_page");
                }
            }
            case 280 -> client.gui.setScreen(null);
            case 295 -> finish(client);
            default -> {
            }
        }
    }

    /** Set when Forge 26.x's own config screen (no fzzy_config there) was opened instead of fzzy_config's. */
    private static boolean forgeConfigScreen;

    /**
     * Opens the config screen the way a player would: fzzy_config's screen where it exists, otherwise (Forge 26.x)
     * through the factory Forge's Mods list Config button uses. Reflective, so this file compiles on every loader.
     */
    private static void openConfigScreen(Minecraft client) {
        try {
            Class<?> fzzy = Class.forName("me.fzzyhmstrs.fzzy_config.api.ConfigApiJava");
            fzzy.getMethod("openScreen", String.class).invoke(fzzy.getField("INSTANCE").get(null), LootBeamsConstants.MODID);
            log("opened the fzzy_config screen");
        } catch (ClassNotFoundException noFzzy) {
            try {
                Class<?> modList = Class.forName("net.minecraftforge.fml.ModList");
                Class<?> modInfo = Class.forName("net.minecraftforge.forgespi.language.IModInfo");
                Object info = ((List<?>) modList.getMethod("getMods").invoke(null)).stream()
                        .filter(mod -> LootBeamsConstants.MODID.equals(invoke(modInfo, mod, "getModId")))
                        .findFirst().orElseThrow();
                Class<?> handler = Class.forName("net.minecraftforge.client.ConfigScreenHandler");
                Optional<?> factory = (Optional<?>) handler.getMethod("getScreenFactoryFor", modInfo).invoke(null, info);
                @SuppressWarnings("unchecked")
                BiFunction<Minecraft, Screen, Screen> screenFactory = (BiFunction<Minecraft, Screen, Screen>) factory.orElseThrow();
                client.gui.setScreen(screenFactory.apply(client, client.gui.screen()));
                forgeConfigScreen = true;
                log("opened the config screen through Forge's Mods list hook");
            } catch (ReflectiveOperationException | RuntimeException e) {
                check(false, "could not open the Forge config screen: " + e);
            }
        } catch (ReflectiveOperationException e) {
            check(false, "could not open the fzzy_config screen: " + e);
        }
    }

    /** Forge 26.x: opens the Light Config page of the settings screen, which shows every kind of entry widget. */
    private static void openForgeConfigPage(Minecraft client) {
        try {
            Class<?> page = Class.forName("me.clefal.lootbeams.config.forge.LootBeamsConfigScreen$Page");
            Class<?> forgeConfig = Class.forName("me.clefal.lootbeams.config.forge.ForgeConfig");
            Object lightConfig = ((List<?>) forgeConfig.getMethod("all").invoke(null)).get(0);
            var constructor = page.getDeclaredConstructor(Screen.class, forgeConfig);
            constructor.setAccessible(true);
            client.gui.setScreen((Screen) constructor.newInstance(client.gui.screen(), lightConfig));
            log("opened the Light Config page");
        } catch (ReflectiveOperationException | RuntimeException e) {
            check(false, "could not open the Forge config page: " + e);
        }
    }

    private static Object invoke(Class<?> type, Object target, String method) {
        try {
            return type.getMethod(method).invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final Item[] ITEMS = {Items.NETHERITE_CHESTPLATE, Items.DIAMOND_AXE, Items.TRIDENT, Items.BOW,
            Items.NETHER_STAR, Items.TOTEM_OF_UNDYING, Items.DIAMOND, Items.DIRT};

    private static void setUpScene(Minecraft client, IntegratedServer server) {
        if (client.gui.screen() != null) {
            client.gui.setScreen(null);
        }
        if (!listenerRegistered) {
            listenerRegistered = true;
            LootBeamsConstants.EVENT_BUS.addListener(EventPriority.HIGHEST, false, EntityRenderDispatcherHookEvent.RenderLootBeamEvent.class, event -> {
                if (forceShaderPath) {
                    event.isShaderOn = true;
                    shaderPathHits++;
                }
            });
        }
        origin = client.player.blockPosition();
        log("scene origin " + origin.toShortString());
        for (String command : new String[]{"time set midnight", "gamerule advance_time false", "weather clear",
                "gamerule advance_weather false"}) {
            run(server, command);
        }
        teleport(server, 5f);
        server.execute(() -> {
            ServerLevel level = server.overworld();
            // Diamond sword straight ahead at 3 blocks: the item looked at for the name tag and tooltip shots.
            spawn(level, origin.getX() + 3.5, origin.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD));
            // A row further back: equipment, whitelisted rare items, and dirt (no beam expected by default).
            for (int i = 0; i < ITEMS.length; i++) {
                spawn(level, origin.getX() + 7.5, origin.getZ() + 0.5 + (i - ITEMS.length / 2) * 2, new ItemStack(ITEMS[i]));
            }
        });
    }

    private static void spawn(ServerLevel level, double x, double z, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, x, origin.getY() + 0.1, z, stack, 0, 0, 0);
        item.setNeverPickUp();
        item.setUnlimitedLifetime();
        level.addFreshEntity(item);
    }

    private static int countItemsNearOrigin(Minecraft client) {
        AABB box = new AABB(origin).inflate(12);
        return client.level.getEntitiesOfClass(ItemEntity.class, box).size();
    }

    private static void checkRenderTypes() {
        for (boolean shader : new boolean[]{false, true}) {
            try {
                Object type = BeamRenderType.getBeamRendertype(BeamRenderType.GLOW_TEXTURE, shader);
                check(type != null, "beam render type builds (shader path: " + shader + ")");
            } catch (Throwable t) {
                LootBeamsConstants.LOGGER.error("[visualtest] beam render type failed", t);
                check(false, "beam render type builds (shader path: " + shader + "): " + t);
            }
        }
    }

    private static void teleport(IntegratedServer server, float pitch) {
        run(server, String.format("tp @a %.1f %d %.1f -90 %.1f", origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5, pitch));
    }

    private static void run(IntegratedServer server, String command) {
        // Suppressed output keeps the command feedback out of the chat, and so out of the screenshots.
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command));
    }

    private static File outputDir(Minecraft client) {
        return new File(System.getProperty("lootbeams.visualTest.dir", new File(client.gameDirectory, "visualtest").getPath()));
    }

    private static void shot(Minecraft client, String name) {
        File dir = outputDir(client);
        dir.mkdirs();
        Screenshot.grab(dir, LABEL + "_" + name + ".png", client.gameRenderer.mainRenderTarget(), 1,
                message -> LootBeamsConstants.LOGGER.info("[visualtest] {}", message.getString()));
    }

    private static void check(boolean ok, String what) {
        String line = (ok ? "OK   " : "FAIL ") + what;
        results.add(line);
        if (ok) {
            LootBeamsConstants.LOGGER.info("[visualtest] {}", line);
        } else {
            LootBeamsConstants.LOGGER.error("[visualtest] {}", line);
        }
    }

    private static void log(String message) {
        LootBeamsConstants.LOGGER.info("[visualtest] {}", message);
    }

    private static void finish(Minecraft client) {
        finished = true;
        long failed = results.stream().filter(r -> r.startsWith("FAIL")).count();
        String summary = "RESULT: " + (results.size() - failed) + " passed, " + failed + " failed";
        log(summary);
        try {
            File dir = outputDir(client);
            dir.mkdirs();
            List<String> lines = new ArrayList<>(results);
            lines.add(summary);
            Files.write(new File(dir, LABEL + "_results.txt").toPath(), lines);
        } catch (IOException e) {
            LootBeamsConstants.LOGGER.error("[visualtest] could not write results", e);
        }
        client.stop();
    }
}
