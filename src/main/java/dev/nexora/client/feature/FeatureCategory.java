package dev.nexora.client.feature;

public enum FeatureCategory {
    COMBAT("Бой"),
    VISUALS("Визуалы"),
    HUD("Интерфейс"),
    RENDER("Рендер"),
    COSMETICS("Косметика"),
    SETTINGS("Настройки");
    private final String title;
    FeatureCategory(String title) { this.title = title; }
    public String title() { return title; }
}