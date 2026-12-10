package dev.nexora.client.render;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Original NEXRA cosmetic geometry rendered in world space. */
public final class NexraCosmeticRenderer {
    private static final DrawStyle HAT_CROWN = DrawStyle.stroked(0xFFE2C8FF, 2.0f);
    private static final DrawStyle HAT_BRIM = DrawStyle.stroked(0xFF9D6BDE, 2.2f);

    private NexraCosmeticRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> render());
    }

    private static void render() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        double x = client.player.getX();
        double y = client.player.getY() + client.player.getHeight();
        double z = client.player.getZ();

        if (FeatureManager.find("Hats").map(Feature::isEnabled).orElse(false)) {
            GizmoDrawing.box(new Box(x - 0.23, y + 0.02, z - 0.23, x + 0.23, y + 0.11, z + 0.23), HAT_BRIM);
            GizmoDrawing.box(new Box(x - 0.15, y + 0.11, z - 0.15, x + 0.15, y + 0.34, z + 0.15), HAT_CROWN);
        }

        if (FeatureManager.find("Custom Models").map(Feature::isEnabled).orElse(false)) {
            Vec3d base = new Vec3d(x, y + 0.45, z);
            Vec3d leftBottom = base.add(-0.12, 0, 0);
            Vec3d leftTop = base.add(-0.12, 0.28, 0);
            Vec3d rightBottom = base.add(0.12, 0, 0);
            Vec3d rightTop = base.add(0.12, 0.28, 0);
            GizmoDrawing.line(leftBottom, leftTop, 0xFFE0C7FF, 2.2f);
            GizmoDrawing.line(leftTop, rightBottom, 0xFFB58BFF, 2.2f);
            GizmoDrawing.line(rightBottom, rightTop, 0xFFE0C7FF, 2.2f);
        }
    }
}
