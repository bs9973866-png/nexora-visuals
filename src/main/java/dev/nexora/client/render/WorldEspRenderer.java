package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

import java.util.ArrayList;
import java.util.List;

/**
 * Cached world-space ESP. Entity queries are performed periodically on client
 * ticks rather than every rendered frame, keeping the render callback allocation-free.
 */
public final class WorldEspRenderer {
    private static final int MAX_TARGETS = 20;
    private static final double SEARCH_RADIUS = 24.0;
    private static final double SEARCH_RADIUS_SQUARED = SEARCH_RADIUS * SEARCH_RADIUS;
    private static final int REFRESH_INTERVAL_TICKS = 5;
    private static final DrawStyle BOX_STYLE = DrawStyle.stroked(0xEFFFFFFF, 1.35f);
    private static final List<LivingEntity> CACHED_ENTITIES = new ArrayList<>(MAX_TARGETS);

    private static ClientWorld cachedWorld;
    private static int ticksUntilRefresh;

    private WorldEspRenderer() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> refreshCache(client));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> render());
    }

    private static boolean isEnabled() {
        return FeatureManager.find("Target ESP")
                .map(Feature::isEnabled)
                .orElse(ClientConfig.targetEspEnabled);
    }

    private static void refreshCache(MinecraftClient client) {
        if (client.world != cachedWorld) {
            cachedWorld = client.world;
            CACHED_ENTITIES.clear();
            ticksUntilRefresh = 0;
        }

        if (!isEnabled() || client.world == null || client.player == null) {
            CACHED_ENTITIES.clear();
            ticksUntilRefresh = 0;
            return;
        }

        if (++ticksUntilRefresh < REFRESH_INTERVAL_TICKS) return;
        ticksUntilRefresh = 0;
        CACHED_ENTITIES.clear();

        var player = client.player;
        var searchBox = player.getBoundingBox().expand(SEARCH_RADIUS);
        for (var entity : client.world.getOtherEntities(player, searchBox,
                candidate -> candidate instanceof LivingEntity living && living.isAlive())) {
            if (!(entity instanceof LivingEntity living)
                    || living.squaredDistanceTo(player) > SEARCH_RADIUS_SQUARED) {
                continue;
            }

            CACHED_ENTITIES.add(living);
            if (CACHED_ENTITIES.size() >= MAX_TARGETS) break;
        }
    }

    private static void render() {
        if (!isEnabled() || CACHED_ENTITIES.isEmpty()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        for (LivingEntity living : CACHED_ENTITIES) {
            if (!living.isAlive() || living.getWorld() != client.world) continue;
            GizmoDrawing.box(living.getBoundingBox().expand(0.025), BOX_STYLE);
        }
    }
}
