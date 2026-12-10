package dev.nexora.client.feature;

public abstract class Feature {
    private final String name;
    private final String description;
    private final FeatureCategory category;
    private boolean enabled;

    protected Feature(String name, String description, FeatureCategory category, boolean enabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public FeatureCategory getCategory() { return category; }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }
    protected void onEnable() {}
    protected void onDisable() {}
}
