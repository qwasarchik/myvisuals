package dev.myvisuals.module;

import dev.myvisuals.event.Events;
import dev.myvisuals.module.hud.Watermark;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        register(new Watermark());
    }

    private void register(Module module) { modules.add(module); }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public List<Module> byCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).toList();
    }

    public <T extends Module> T get(Class<T> type) {
        return modules.stream().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    public void onKey(Events.Key event) {
        // Бинды не срабатывают в чате, инвентаре и меню
        if (event.action() != GLFW.GLFW_PRESS || MinecraftClient.getInstance().currentScreen != null) return;
        for (Module module : modules) {
            if (module.getKey() != Module.NO_KEY && module.getKey() == event.key()) module.toggle();
        }
    }
}
