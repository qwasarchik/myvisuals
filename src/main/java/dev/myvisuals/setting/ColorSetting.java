package dev.myvisuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;

/** Цвет в формате ARGB с опциональным RGB-переливом. */
public final class ColorSetting extends Setting<Integer> {
    private boolean rainbow;

    public ColorSetting(String name, int argb) { super(name, argb); }

    public boolean isRainbow() { return rainbow; }
    public void setRainbow(boolean rainbow) { this.rainbow = rainbow; }

    /** offset (0..1) сдвигает оттенок, удобно для градиентов. */
    public int getColor(float offset) {
        if (!rainbow) return value;
        float hue = (System.currentTimeMillis() % 4000L) / 4000f + offset;
        return (value & 0xFF000000) | (Color.HSBtoRGB(hue, 0.7f, 1f) & 0x00FFFFFF);
    }

    public int getColor() { return getColor(0f); }

    @Override
    public JsonElement toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("argb", value);
        o.addProperty("rainbow", rainbow);
        return o;
    }

    @Override
    public void fromJson(JsonElement json) {
        JsonObject o = json.getAsJsonObject();
        if (o.has("argb")) value = o.get("argb").getAsInt();
        if (o.has("rainbow")) rainbow = o.get("rainbow").getAsBoolean();
    }
}
