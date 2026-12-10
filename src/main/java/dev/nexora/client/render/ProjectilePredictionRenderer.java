package dev.nexora.client.render;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Predicts a short, local-only projectile arc for projectiles owned by the player. */
public final class ProjectilePredictionRenderer {
    private ProjectilePredictionRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> render());
    }

    private static void render() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null
                || !FeatureManager.find("Prediction").map(Feature::isEnabled).orElse(false)) return;
        var search = client.player.getBoundingBox().expand(32.0);
        for (ProjectileEntity projectile : client.world.getEntitiesByClass(ProjectileEntity.class, search,
                entity -> entity.getOwner() == client.player)) {
            Vec3d point = new Vec3d(projectile.getX(), projectile.getY(), projectile.getZ());
            Vec3d velocity = projectile.getVelocity();
            for (int step = 0; step < 28; step++) {
                Vec3d next = point.add(velocity);
                var hit = client.world.raycast(new RaycastContext(point, next,
                        RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, projectile));
                if (hit.getType() != net.minecraft.util.hit.HitResult.Type.MISS) {
                    GizmoDrawing.line(point, hit.getPos(), 0xFFFFA6D5, 1.8f);
                    break;
                }
                int alpha = Math.max(45, 210 - step * 6);
                GizmoDrawing.line(point, next, (alpha << 24) | 0xA77BFF, 1.6f);
                point = next;
                if (!projectile.hasNoGravity()) velocity = velocity.add(0, -0.05, 0);
                velocity = velocity.multiply(0.99);
            }
        }
    }
}
