package dev.myvisuals.event;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class Events {
    private Events() {}

    public record Tick(MinecraftClient client) {}
    public record Hud(DrawContext context, RenderTickCounter tickCounter) {}
    /** key: код GLFW, action: GLFW_PRESS / RELEASE / REPEAT */
    public record Key(int key, int action) {}
}
