package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Separates camera rotation from player rotation while enabled. */
public final class FreelookFeature extends Feature {
    private static float cameraYaw;
    private static float cameraPitch;
    private static boolean initialized;

    public FreelookFeature() {
        super("Freelook", "Moves the camera independently while keeping player facing direction", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!initialized && client.player != null) {
            cameraYaw = client.player.getYaw();
            cameraPitch = client.player.getPitch();
            initialized = true;
        }
    }

    public static boolean isActive() { return initialized; }
    public static float getCameraYaw() { return cameraYaw; }
    public static float getCameraPitch() { return cameraPitch; }

    public static void rotate(double deltaX, double deltaY) {
        cameraYaw += (float)(deltaX * 0.15);
        cameraPitch = Math.max(-90.0f, Math.min(90.0f, cameraPitch + (float)(deltaY * 0.15)));
    }

    @Override protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            cameraYaw = client.player.getYaw();
            cameraPitch = client.player.getPitch();
            initialized = true;
        } else initialized = false;
    }

    @Override protected void onDisable() { initialized = false; }
}
