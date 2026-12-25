package dev.myvisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.myvisuals.MyVisualsClient;
import dev.myvisuals.module.Module;
import dev.myvisuals.module.ModuleManager;
import dev.myvisuals.module.hud.Watermark;
import dev.myvisuals.setting.Setting;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve(MyVisualsClient.ID);
    private final ModuleManager modules;

    public ConfigManager(ModuleManager modules) {
        this.modules = modules;
    }

    public void load() {
        Path file = dir.resolve("default.json");
        if (!Files.exists(file)) {
            modules.get(Watermark.class).setEnabled(true); // первый запуск
            save();
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Module module : modules.all()) {
                if (!root.has(module.getName())) continue;
                try {
                    read(module, root.getAsJsonObject(module.getName()));
                } catch (RuntimeException e) {
                    MyVisualsClient.LOGGER.warn("Битые настройки модуля {}", module.getName(), e);
                }
            }
        } catch (IOException | RuntimeException e) {
            MyVisualsClient.LOGGER.error("Не удалось прочитать {}", file, e);
            backup(file);
        }
    }

    private void read(Module module, JsonObject json) {
        if (json.has("key")) module.setKey(json.get("key").getAsInt());
        if (json.has("settings")) {
            JsonObject settings = json.getAsJsonObject("settings");
            for (Setting<?> setting : module.getSettings()) {
                if (settings.has(setting.getName())) setting.fromJson(settings.get(setting.getName()));
            }
        }
        if (json.has("enabled")) module.setEnabled(json.get("enabled").getAsBoolean());
    }

    public void save() {
        JsonObject root = new JsonObject();
        for (Module module : modules.all()) {
            JsonObject json = new JsonObject();
            json.addProperty("enabled", module.isEnabled());
            json.addProperty("key", module.getKey());
            JsonObject settings = new JsonObject();
            module.getSettings().forEach(s -> settings.add(s.getName(), s.toJson()));
            json.add("settings", settings);
            root.add(module.getName(), json);
        }
        try {
            Files.createDirectories(dir);
            Path temp = dir.resolve("default.json.tmp");
            Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
            Files.move(temp, dir.resolve("default.json"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            MyVisualsClient.LOGGER.error("Не удалось сохранить конфиг", e);
        }
    }

    private void backup(Path file) {
        try {
            Files.move(file, dir.resolve("default.json.broken"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            MyVisualsClient.LOGGER.error("Не удалось переименовать битый конфиг", e);
        }
    }
}
