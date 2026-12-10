package dev.nexora.client.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

public final class NexraFriendManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("nexra-friends.json");
    private static final Set<String> FRIENDS = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    private NexraFriendManager() {}

    public static void register() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("friend")
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .executes(ctx -> add(ctx.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")))))
                                .then(ClientCommandManager.literal("remove")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .executes(ctx -> remove(ctx.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")))))
                                .then(ClientCommandManager.literal("list").executes(ctx -> list(ctx.getSource())))
                                .then(ClientCommandManager.literal("clear").executes(ctx -> clear(ctx.getSource()))))));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("nexra").then(ClientCommandManager.literal("friend")
                        .then(ClientCommandManager.literal("screen").executes(ctx -> {
                            MinecraftClient.getInstance().setScreen(new NexraFriendsScreen(MinecraftClient.getInstance().currentScreen));
                            return 1;
                        })))));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderFriendLines());
    }

    public static boolean isFriend(String name) { return name != null && FRIENDS.contains(name.trim()); }
    public static java.util.List<String> getFriends() { return java.util.List.copyOf(FRIENDS); }
    public static void addFromUi(String name) { String clean = name == null ? "" : name.trim(); if (!clean.isEmpty() && FRIENDS.add(clean)) save(); }
    public static void removeFromUi(String name) { if (name != null && FRIENDS.remove(name.trim())) save(); }

    private static int add(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        String clean = name.trim();
        if (clean.isEmpty()) return 0;
        boolean added = FRIENDS.add(clean);
        save();
        source.sendFeedback(Text.literal(added ? "NEXRA: friend added — " + clean : "NEXRA: already a friend — " + clean));
        return added ? 1 : 0;
    }

    private static int remove(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        boolean removed = FRIENDS.remove(name.trim());
        if (removed) save();
        source.sendFeedback(Text.literal(removed ? "NEXRA: friend removed — " + name : "NEXRA: friend not found — " + name));
        return removed ? 1 : 0;
    }

    private static int list(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        source.sendFeedback(Text.literal("NEXRA friends: " + (FRIENDS.isEmpty() ? "none" : String.join(", ", FRIENDS))));
        return FRIENDS.size();
    }

    private static int clear(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        int count = FRIENDS.size();
        FRIENDS.clear();
        save();
        source.sendFeedback(Text.literal("NEXRA: cleared " + count + " friend(s)."));
        return count;
    }

    private static void renderFriendLines() {
        if (!FeatureManager.find("Friend Markers").map(f -> f.isEnabled()).orElse(false)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        Vec3d origin = client.player.getEyePos();
        for (var player : client.world.getPlayers()) {
            if (player == client.player || !isFriend(player.getName().getString())) continue;
            GizmoDrawing.line(origin, new Vec3d(player.getX(), player.getY(), player.getZ()).add(0, player.getHeight() * 0.55, 0), 0xFF63D6A6, 1.6f);
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data != null && data.friends != null) FRIENDS.addAll(data.friends);
        } catch (IOException | RuntimeException exception) {
            System.err.println("[NEXRA] Friend list load failed: " + exception.getMessage());
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.friends.addAll(FRIENDS);
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[NEXRA] Friend list save failed: " + exception.getMessage());
        }
    }

    private static final class Data { Set<String> friends = new TreeSet<>(String.CASE_INSENSITIVE_ORDER); }
}
