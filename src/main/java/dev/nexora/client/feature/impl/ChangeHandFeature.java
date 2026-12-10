package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Arm;

/** Temporarily switches the player's main hand to left-handed view. */
public final class ChangeHandFeature extends Feature {
    private Arm previous;

    public ChangeHandFeature() {
        super("Change Hand", "Switches the main hand to left-handed view", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previous == null) previous = client.options.getMainArm().getValue();
        if (client.options.getMainArm().getValue() != Arm.LEFT) client.options.getMainArm().setValue(Arm.LEFT);
    }

    @Override protected void onEnable() {
        previous = MinecraftClient.getInstance().options.getMainArm().getValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previous == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getMainArm().setValue(previous);
        previous = null;
    }
}
