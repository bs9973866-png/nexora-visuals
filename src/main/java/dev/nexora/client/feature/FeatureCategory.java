package dev.nexora.client.feature;

public enum FeatureCategory {
    COMBAT("Бой"),
    VISUALS("Визуалы"),
    HUD("Интерфейс"),
    RENDER("Рендер"),
    SETTINGS("Настройки");
    private final String title;
    FeatureCategory(String title) { this.title = title; }
    public String title() { return title; }
}