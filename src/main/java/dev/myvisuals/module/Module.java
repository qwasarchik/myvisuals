package dev.myvisuals.module;

import dev.myvisuals.MyVisualsClient;
import dev.myvisuals.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;

public abstract class Module {
    public static final int NO_KEY = -1;

    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String name;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int key = NO_KEY;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    /** Подписка действует, пока модуль включён. Вызывать из onEnable(). */
    protected <T> void listen(Class<T> type, Consumer<? super T> action) {
        MyVisualsClient.EVENTS.subscribe(type, this, action);
    }

    public void setEnabled(boolean state) {
        if (enabled == state) return;
        enabled = state;
        if (state) {
            onEnable();
        } else {
            MyVisualsClient.EVENTS.unsubscribe(this);
            onDisable();
        }
    }

    public void toggle() { setEnabled(!enabled); }
    protected void onEnable() {}
    protected void onDisable() {}

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }
    public boolean isEnabled() { return enabled; }
    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }
}
