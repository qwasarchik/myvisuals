package dev.myvisuals.module.hud;

import dev.myvisuals.event.Events;
import dev.myvisuals.module.Category;
import dev.myvisuals.module.Module;
import dev.myvisuals.setting.BooleanSetting;
import dev.myvisuals.setting.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public final class Watermark extends Module {
    private final BooleanSetting showPing = add(new BooleanSetting("Ping", true));
    private final ColorSetting accent = add(new ColorSetting("Accent", 0xFF8B5CF6));

    public Watermark() {
        super("Watermark", Category.HUD);
    }

    @Override
    protected void onEnable() {
        listen(Events.Hud.class, this::render);
    }

    private void render(Events.Hud event) {
        if (mc.player == null || mc.options.hudHidden) return;

        String text = "MyVisuals | " + mc.getSession().getUsername() + " | " + mc.getCurrentFps() + " fps";
        if (showPing.get() && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) text += " | " + entry.getLatency() + " ms";
        }

        DrawContext ctx = event.context();
        int width = mc.textRenderer.getWidth(text) + 10;
        ctx.fill(5, 5, 5 + width, 21, 0xC0101014);
        ctx.fill(5, 5, 5 + width, 6, accent.getColor());
        ctx.drawTextWithShadow(mc.textRenderer, text, 10, 10, 0xFFFFFFFF);
    }
}
