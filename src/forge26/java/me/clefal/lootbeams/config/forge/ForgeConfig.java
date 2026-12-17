package me.clefal.lootbeams.config.forge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import me.clefal.lootbeams.LootBeamsConstants;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Forge 26.x stand-in for fzzy_config's {@code Config}, which has no Forge build. A config is a plain object whose
 * public fields are its entries: booleans, enums, {@link ConfigValue}s and {@link ConfigSection}s holding more
 * entries. It is stored as {@code config/lootbeams/<name>.json} and edited in {@link LootBeamsConfigScreen}.
 * Entry translation keys follow fzzy_config's: {@code lootbeams.<name>.<section>.<entry>} (+ {@code .desc}).
 */
public abstract class ForgeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<ForgeConfig> ALL = new ArrayList<>();

    private final String name;

    protected ForgeConfig(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    /** Loads the config from disk (writing defaults for anything missing) and lists it in the settings screen. */
    public static <T extends ForgeConfig> T register(T config) {
        config.load();
        ALL.add(config);
        return config;
    }

    public static List<ForgeConfig> all() {
        return Collections.unmodifiableList(ALL);
    }

    private Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(LootBeamsConstants.MODID).resolve(name + ".json");
    }

    public void load() {
        Path file = file();
        if (Files.exists(file)) {
            try {
                read(this, JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject(), name);
            } catch (Exception e) {
                LootBeamsConstants.LOG.warn("Could not read {}; using defaults for what could not be read", file, e);
            }
        }
        save();
    }

    public void save() {
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(write(this)), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LootBeamsConstants.LOG.warn("Could not save {}", file, e);
        }
    }

    public void resetToDefaults() {
        try {
            read(this, write(getClass().getConstructor().newInstance()), name);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Config " + name + " needs a public no-argument constructor", e);
        }
    }

    /** The entries of a config or section, in declaration order: public, non-static, non-transient fields. */
    public static List<Field> entries(Object holder) {
        return Arrays.stream(holder.getClass().getDeclaredFields())
                .filter(f -> Modifier.isPublic(f.getModifiers()) && !Modifier.isStatic(f.getModifiers()) && !Modifier.isTransient(f.getModifiers()))
                .toList();
    }

    public static Object value(Field field, Object holder) {
        try {
            return field.get(holder);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void set(Field field, Object holder, Object value) {
        try {
            field.set(holder, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JsonObject write(Object holder) {
        JsonObject json = new JsonObject();
        for (Field field : entries(holder)) {
            Object value = value(field, holder);
            JsonElement element = switch (value) {
                case Boolean b -> new JsonPrimitive(b);
                case Enum<?> e -> new JsonPrimitive(e.name());
                case ConfigValue v -> v.toJson();
                case ConfigSection s -> write(s);
                default -> null;
            };
            if (element != null) json.add(field.getName(), element);
        }
        return json;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void read(Object holder, JsonObject json, String path) {
        for (Field field : entries(holder)) {
            JsonElement element = json.get(field.getName());
            if (element == null) continue;
            Object value = value(field, holder);
            try {
                switch (value) {
                    case Boolean b -> set(field, holder, element.getAsBoolean());
                    case Enum<?> e -> set(field, holder, Enum.valueOf((Class) e.getDeclaringClass(), element.getAsString()));
                    case ConfigValue v -> v.fromJson(element);
                    case ConfigSection s -> read(s, element.getAsJsonObject(), path + "." + field.getName());
                    default -> { }
                }
            } catch (Exception e) {
                LootBeamsConstants.LOG.warn("Ignoring invalid config value {}.{}: {}", path, field.getName(), e.toString());
            }
        }
    }
}
