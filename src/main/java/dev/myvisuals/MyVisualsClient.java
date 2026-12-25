package dev.myvisuals;

import dev.myvisuals.config.ConfigManager;
import dev.myvisuals.event.EventBus;
import dev.myvisuals.event.Events;
import dev.myvisuals.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MyVisualsClient implements ClientModInitializer {
    public static final String ID = "myvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);
    public static final EventBus EVENTS = new EventBus();
    public static final ModuleManager MODULES = new ModuleManager();
    public static final ConfigManager CONFIG = new ConfigManager(MODULES);

    @Override
    public void onInitializeClient() {
        MODULES.init();
        EVENTS.subscribe(Events.Key.class, MODULES, MODULES::onKey);

        // Конфиг грузим, когда клиент уже полностью создан
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> CONFIG.load());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> CONFIG.save());
        ClientTickEvents.END_CLIENT_TICK.register(client -> EVENTS.post(new Events.Tick(client)));
        HudElementRegistry.addLast(Identifier.of(ID, "hud"),
                (context, tickCounter) -> EVENTS.post(new Events.Hud(context, tickCounter)));
    }
}
