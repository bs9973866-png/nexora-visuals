package dev.nexora.client.feature;

public enum FeatureCategory {
    COMBAT("Combat"),
    VISUALS("Visuals"),
    HUD("HUD"),
    RENDER("Render"),
    SETTINGS("Settings");

    private final String title;

    FeatureCategory(String title) { this.title = title; }

    public String title() { return title; }
}
