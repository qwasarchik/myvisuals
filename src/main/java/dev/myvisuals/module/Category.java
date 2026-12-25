package dev.myvisuals.module;

public enum Category {
    VISUALS("Visuals"), HUD("HUD"), RENDER("Render"), SETTINGS("Settings");

    private final String title;
    Category(String title) { this.title = title; }
    public String title() { return title; }
}
