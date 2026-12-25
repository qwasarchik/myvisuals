package dev.myvisuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    /** Первый режим является значением по умолчанию. */
    public ModeSetting(String name, String... modes) {
        super(name, modes[0]);
        this.modes = List.of(modes);
    }

    @Override
    public void set(String mode) {
        if (modes.contains(mode)) value = mode;
    }

    public void cycle(int direction) {
        value = modes.get(Math.floorMod(modes.indexOf(value) + direction, modes.size()));
    }

    public boolean is(String mode) { return value.equals(mode); }
    public List<String> getModes() { return modes; }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement json) { set(json.getAsString()); }
}
