package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.Feature;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/**
 * World-space ESP using Minecraft 1.21.11's native gizmo collector.
 * Boxes use the regular depth-tested path; they are occluded by terrain.
 */
public final class WorldEspRenderer {
    private WorldEspRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> render());
    }

    private static void render() {
        if (!FeatureManager.find("Target ESP").map(Feature::isEnabled).orElse(ClientConfig.targetEspEnabled)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        var nearby = client.world.getOtherEntities(client.player,
                client.player.getBoundingBox().expand(48.0),
                entity -> entity instanceof LivingEntity living && living.isAlive());
        DrawStyle style = DrawStyle.stroked(0xEFFFFFFF, 1.35f);
        int rendered = 0;
        for (var entity : nearby) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) continue;
            GizmoDrawing.box(living.getBoundingBox().expand(0.025), style);
            if (++rendered >= 64) break;
        }
    }
}
