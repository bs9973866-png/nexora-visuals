package dev.nexora.client.macro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/** Local persistence for manually triggered chat macros. */
public final class NexraMacroManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("nexra-macros.json");
    private static final Map<String, String> MACROS = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private static long lastRun;

    private NexraMacroManager() {}

    public static void register() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("macro")
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .then(ClientCommandManager.argument("message", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                                        .executes(ctx -> add(ctx.getSource(),
                                                                com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name"),
                                                                com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "message"))))))
                                .then(ClientCommandManager.literal("remove")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .executes(ctx -> remove(ctx.getSource(),
                                                        com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")))))
                                .then(ClientCommandManager.literal("run")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .executes(ctx -> run(ctx.getSource(),
                                                        com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")))))
                                .then(ClientCommandManager.literal("list").executes(ctx -> list(ctx.getSource()))))));
    }

    private static boolean enabled() { return FeatureManager.find("Macros").map(Feature::isEnabled).orElse(false); }

    private static int add(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name, String message) {
        if (!enabled()) return disabled(source);
        String key = name.trim();
        String value = message.trim();
        if (key.isEmpty() || value.isEmpty() || value.length() > 256 || MACROS.size() >= 20 && !MACROS.containsKey(key)) {
            source.sendFeedback(Text.literal("NEXRA: macro name/message invalid or macro limit reached."));
            return 0;
        }
        MACROS.put(key, value);
        save();
        source.sendFeedback(Text.literal("NEXRA: macro saved — " + key));
        return 1;
    }

    private static int remove(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        if (!enabled()) return disabled(source);
        boolean removed = MACROS.remove(name) != null;
        if (removed) save();
        source.sendFeedback(Text.literal(removed ? "NEXRA: macro removed." : "NEXRA: macro not found."));
        return removed ? 1 : 0;
    }

    private static int list(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        if (!enabled()) return disabled(source);
        source.sendFeedback(Text.literal("NEXRA macros: " + (MACROS.isEmpty() ? "none" : String.join(", ", MACROS.keySet()))));
        return MACROS.size();
    }

    private static int run(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        if (!enabled()) return disabled(source);
        String message = MACROS.get(name);
        MinecraftClient client = MinecraftClient.getInstance();
        if (message == null || client.player == null) {
            source.sendFeedback(Text.literal("NEXRA: macro not found or player is unavailable."));
            return 0;
        }
        long now = System.currentTimeMillis();
        if (now - lastRun < 1000) {
            source.sendFeedback(Text.literal("NEXRA: wait before running another macro."));
            return 0;
        }
        lastRun = now;
        client.player.networkHandler.sendChatMessage(message);
        return 1;
    }

    private static int disabled(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        source.sendFeedback(Text.literal("NEXRA: enable the Macros module first."));
        return 0;
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data != null && data.macros != null) MACROS.putAll(data.macros);
        } catch (IOException | RuntimeException exception) {
            System.err.println("[NEXRA] Macro load failed: " + exception.getMessage());
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.macros.putAll(MACROS);
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[NEXRA] Macro save failed: " + exception.getMessage());
        }
    }

    private static final class Data { Map<String, String> macros = new TreeMap<>(String.CASE_INSENSITIVE_ORDER); }
}
