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
    private static final DrawStyle HALO = DrawStyle.stroked(0xFFFFD98A, 2.4f);
    private static final DrawStyle ORBIT = DrawStyle.stroked(0xFFB58BFF, 1.8f);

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

        if (FeatureManager.find("Halo").map(Feature::isEnabled).orElse(false)) {
            double cy = y + 0.48;
            Vec3d previous = null;
            for (int i = 0; i <= 48; i++) {
                double angle = Math.PI * 2.0 * i / 48.0;
                Vec3d point = new Vec3d(x + Math.cos(angle) * 0.30, cy + Math.sin(angle) * 0.055, z + Math.sin(angle) * 0.30);
                if (previous != null) GizmoDrawing.line(previous, point, 0xFFFFD98A, 2.4f);
                previous = point;
            }
        }

        if (FeatureManager.find("Orbitals").map(Feature::isEnabled).orElse(false)) {
            long time = client.world.getTime();
            for (int ring = 0; ring < 2; ring++) {
                Vec3d previous = null;
                double phase = time * 0.035 * (ring == 0 ? 1.0 : -1.0);
                for (int i = 0; i <= 40; i++) {
                    double angle = Math.PI * 2.0 * i / 40.0 + phase;
                    double radius = ring == 0 ? 0.38 : 0.46;
                    double tilt = ring == 0 ? 0.18 : -0.18;
                    Vec3d point = new Vec3d(x + Math.cos(angle) * radius, y + 0.55 + Math.sin(angle) * radius * tilt, z + Math.sin(angle) * radius);
                    if (previous != null) GizmoDrawing.line(previous, point, 0xFFB58BFF, 1.8f);
                    previous = point;
                }
            }
        }

        if (FeatureManager.find("Custom Sword").map(Feature::isEnabled).orElse(false)) {
            double yaw = Math.toRadians(client.player.getYaw());
            Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw));
            Vec3d side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
            Vec3d center = new Vec3d(x, y + 0.36, z).add(back.multiply(0.24));
            Vec3d pommel = center.add(0, 0.08, 0);
            Vec3d grip = center.add(0, 0.48, 0);
            Vec3d guardLeft = grip.add(side.multiply(-0.19));
            Vec3d guardRight = grip.add(side.multiply(0.19));
            Vec3d tip = grip.add(0, 0.88, 0);
            Vec3d bladeLeft = grip.add(side.multiply(-0.075)).add(0, 0.12, 0);
            Vec3d bladeRight = grip.add(side.multiply(0.075)).add(0, 0.12, 0);
            GizmoDrawing.line(pommel, grip, 0xFF9B6CFF, 3.0f);
            GizmoDrawing.line(guardLeft, guardRight, 0xFFFFD98A, 3.0f);
            GizmoDrawing.line(grip, bladeLeft, 0xFFE6DFFF, 2.6f);
            GizmoDrawing.line(bladeLeft, tip, 0xFFE6DFFF, 2.6f);
            GizmoDrawing.line(tip, bladeRight, 0xFFE6DFFF, 2.6f);
            GizmoDrawing.line(bladeRight, grip, 0xFFE6DFFF, 2.6f);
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
