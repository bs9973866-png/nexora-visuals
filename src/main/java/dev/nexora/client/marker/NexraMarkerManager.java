package dev.nexora.client.marker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class NexraMarkerManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = net.fabricmc.loader.api.FabricLoader.getInstance()
            .getConfigDir().resolve("nexra-markers.json");
    private static final List<Marker> MARKERS = new ArrayList<>();
    private static Marker PING;
    private static int pingTicks;

    private NexraMarkerManager() {}

    public static void register() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("marker")
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                                .executes(context -> add(context.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name")))))
                                .then(ClientCommandManager.literal("remove")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                                .executes(context -> remove(context.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name")))))
                                .then(ClientCommandManager.literal("list")
                                        .executes(context -> list(context.getSource())))
                                .then(ClientCommandManager.literal("clear")
                                        .executes(context -> clear(context.getSource()))))));
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
        ClientTickEvents.END_CLIENT_TICK.register(client -> { if (pingTicks > 0) pingTicks--; else PING = null; });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("nexra").then(ClientCommandManager.literal("ping")
                        .executes(context -> setPing(context.getSource())))));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderWorldLines());
    }

    private static int add(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            source.sendFeedback(Text.literal("NEXRA: enter a world before adding a marker."));
            return 0;
        }
        String clean = name.trim();
        if (clean.isEmpty()) return 0;
        String dimension = client.world.getRegistryKey().getValue().toString();
        MARKERS.removeIf(marker -> marker.name.equalsIgnoreCase(clean) && marker.dimension.equals(dimension));
        Vec3d pos = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
        MARKERS.add(new Marker(clean, dimension, pos.x, pos.y, pos.z));
        save();
        source.sendFeedback(Text.literal("NEXRA: marker saved — " + clean));
        return 1;
    }

    private static int remove(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        String clean = name.trim();
        boolean removed = MARKERS.removeIf(marker -> marker.name.equalsIgnoreCase(clean));
        if (removed) save();
        source.sendFeedback(Text.literal(removed ? "NEXRA: marker removed — " + clean : "NEXRA: marker not found — " + clean));
        return removed ? 1 : 0;
    }

    private static int list(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        if (MARKERS.isEmpty()) {
            source.sendFeedback(Text.literal("NEXRA: no saved markers. Use /nexra marker add <name>."));
        } else {
            source.sendFeedback(Text.literal("NEXRA markers: " + MARKERS.size()));
            for (Marker marker : MARKERS) {
                source.sendFeedback(Text.literal("• " + marker.name + " — " + Math.round(marker.x) + " " + Math.round(marker.y) + " " + Math.round(marker.z) + " [" + marker.dimension + "]"));
            }
        }
        return MARKERS.size();
    }

    private static int clear(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        int count = MARKERS.size();
        MARKERS.clear();
        save();
        source.sendFeedback(Text.literal("NEXRA: cleared " + count + " marker(s)."));
        return count;
    }

    private static void renderWorldLines() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        boolean worldLines = FeatureManager.find("World Lines").map(feature -> feature.isEnabled()).orElse(false);
        boolean pingEnabled = FeatureManager.find("Ping Marker").map(feature -> feature.isEnabled()).orElse(false);
        if (!worldLines && !pingEnabled) return;
        String dimension = client.world.getRegistryKey().getValue().toString();
        Vec3d origin = client.player.getEyePos();
        if (worldLines) {
            for (Marker marker : MARKERS) {
                if (!marker.dimension.equals(dimension)) continue;
                Vec3d target = new Vec3d(marker.x, marker.y + 0.15, marker.z);
                GizmoDrawing.line(origin, target, 0xB07F6BFF, 1.35f);
            }
        }
        if (PING != null && pingTicks > 0 && PING.dimension.equals(dimension) && pingEnabled) {
            GizmoDrawing.line(origin, new Vec3d(PING.x, PING.y + 0.15, PING.z), 0xFFFF79B8, 1.8f);
        }
    }

    private static int setPing(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return 0;
        Vec3d pos = client.crosshairTarget == null ? new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ()).add(client.player.getRotationVec(1.0f).multiply(8.0)) : client.crosshairTarget.getPos();
        PING = new Marker("PING", client.world.getRegistryKey().getValue().toString(), pos.x, pos.y, pos.z);
        pingTicks = 1200;
        source.sendFeedback(Text.literal("NEXRA: ping placed for 60 seconds."));
        return 1;
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) return;
        boolean markersEnabled = FeatureManager.find("Nexra Markers").map(feature -> feature.isEnabled()).orElse(false);
        boolean pingEnabled = FeatureManager.find("Ping Marker").map(feature -> feature.isEnabled()).orElse(false);
        if (!markersEnabled && !pingEnabled) return;

        String dimension = client.world.getRegistryKey().getValue().toString();
        Vec3d playerPos = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
        List<Marker> visible = markersEnabled ? MARKERS.stream()
                .filter(marker -> marker.dimension.equals(dimension))
                .sorted(Comparator.comparingDouble(marker -> playerPos.squaredDistanceTo(new Vec3d(marker.x, marker.y, marker.z))))
                .limit(5).toList() : List.of();
        boolean showPing = pingEnabled && PING != null && pingTicks > 0 && PING.dimension.equals(dimension);
        if (visible.isEmpty() && !showPing) return;

        if (!visible.isEmpty()) {
            int width = 188;
            int height = 22 + visible.size() * 18;
            int x = context.getScaledWindowWidth() - width - 12;
            int y = context.getScaledWindowHeight() - height - 14;
            context.fill(x, y, x + width, y + height, 0xD9211438);
            context.fill(x + 10, y + 1, x + width - 10, y + 2, 0x887C55B5);
            context.drawText(client.textRenderer, Text.literal("NEXRA  ·  МЕТКИ"), x + 10, y + 8, 0xFFDCCBFF, false);
            int rowY = y + 25;
            for (Marker marker : visible) {
                double distance = playerPos.distanceTo(new Vec3d(marker.x, marker.y, marker.z));
                String label = marker.name.length() > 17 ? marker.name.substring(0, 16) + "…" : marker.name;
                context.drawText(client.textRenderer, Text.literal(label), x + 10, rowY, 0xFFF1E8FF, false);
                String value = Math.round(distance) + " m";
                context.drawText(client.textRenderer, Text.literal(value), x + width - 10 - client.textRenderer.getWidth(value), rowY, 0xFFBCA8D8, false);
                rowY += 18;
            }
        }

        if (showPing) {
            double distance = playerPos.distanceTo(new Vec3d(PING.x, PING.y, PING.z));
            String label = "PING  ·  " + Math.round(distance) + " m  ·  " + (pingTicks / 20) + "s";
            int x = 12;
            int y = context.getScaledWindowHeight() - 36;
            int width = client.textRenderer.getWidth(label) + 20;
            context.fill(x, y, x + width, y + 24, 0xD9271740);
            context.drawText(client.textRenderer, Text.literal(label), x + 10, y + 8, 0xFFFFB5D5, false);
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data != null && data.markers != null) {
                MARKERS.clear();
                MARKERS.addAll(data.markers);
            }
        } catch (IOException | RuntimeException exception) {
            System.err.println("[NEXRA] Marker load failed: " + exception.getMessage());
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.markers = new ArrayList<>(MARKERS);
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[NEXRA] Marker save failed: " + exception.getMessage());
        }
    }

    private static final class Data {
        List<Marker> markers = new ArrayList<>();
    }

    private static final class Marker {
        String name;
        String dimension;
        double x;
        double y;
        double z;

        Marker(String name, String dimension, double x, double y, double z) {
            this.name = name;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
