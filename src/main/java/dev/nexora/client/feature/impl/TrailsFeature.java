package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.List;

/** Draws a short local movement trail without retaining world or player data. */
public final class TrailsFeature extends Feature {
    private static final int MAX_POINTS = 80;
    private static final List<Vec3d> POINTS = new ArrayList<>(MAX_POINTS);
    private static ClientWorld lastWorld;

    public TrailsFeature() {
        super("Trails", "Draws a short glowing trail behind your movement", FeatureCategory.RENDER, false);
    }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> render());
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != lastWorld) {
            POINTS.clear();
            lastWorld = client.world;
        }
        if (client.player == null) {
            POINTS.clear();
            return;
        }
        Vec3d point = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ()).add(0, 0.08, 0);
        if (POINTS.isEmpty() || POINTS.get(POINTS.size() - 1).squaredDistanceTo(point) > 0.015) {
            POINTS.add(point);
            if (POINTS.size() > MAX_POINTS) POINTS.remove(0);
        }
    }

    private static void render() {
        if (!FeatureManager.find("Trails").map(Feature::isEnabled).orElse(false) || POINTS.size() < 2) return;
        for (int i = 1; i < POINTS.size(); i++) {
            int alpha = 55 + (int)(150.0 * i / POINTS.size());
            int color = (alpha << 24) | 0xA77BFF;
            GizmoDrawing.line(POINTS.get(i - 1), POINTS.get(i), color, 2.0f);
        }
    }

    @Override protected void onDisable() { POINTS.clear(); }
}
