package dev.nexora.client.events;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** User-managed local event list; no private server API or credentials are used. */
public final class NexraEventManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("nexra-events.json");
    private static final List<Entry> EVENTS = new ArrayList<>();

    private NexraEventManager() {}

    public static void register() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("event")
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .then(ClientCommandManager.argument("when", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                                        .executes(ctx -> add(ctx.getSource(),
                                                                com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name"),
                                                                com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "when"))))))
                                .then(ClientCommandManager.literal("remove")
                                        .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .executes(ctx -> remove(ctx.getSource(),
                                                        com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")))))
                                .then(ClientCommandManager.literal("list").executes(ctx -> list(ctx.getSource())))
                                .then(ClientCommandManager.literal("clear").executes(ctx -> clear(ctx.getSource()))))));
    }

    private static boolean enabled() { return FeatureManager.find("Events").map(Feature::isEnabled).orElse(false); }

    private static int add(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name, String when) {
        if (!enabled()) return disabled(source);
        if (EVENTS.size() >= 20) {
            source.sendFeedback(Text.literal("NEXRA: event list limit reached."));
            return 0;
        }
        EVENTS.add(new Entry(name, when));
        save();
        source.sendFeedback(Text.literal("NEXRA: event saved — " + name));
        return 1;
    }

    private static int remove(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String name) {
        if (!enabled()) return disabled(source);
        boolean removed = EVENTS.removeIf(entry -> entry.name.equalsIgnoreCase(name));
        if (removed) save();
        source.sendFeedback(Text.literal(removed ? "NEXRA: event removed." : "NEXRA: event not found."));
        return removed ? 1 : 0;
    }

    private static int list(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        if (!enabled()) return disabled(source);
        source.sendFeedback(Text.literal("NEXRA events: " + (EVENTS.isEmpty() ? "none" : EVENTS.stream().map(e -> e.name + " — " + e.when).reduce((a,b)->a+" | "+b).orElse("none"))));
        return EVENTS.size();
    }

    private static int clear(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        if (!enabled()) return disabled(source);
        int count = EVENTS.size();
        EVENTS.clear();
        save();
        source.sendFeedback(Text.literal("NEXRA: cleared " + count + " event(s)."));
        return count;
    }

    private static int disabled(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        source.sendFeedback(Text.literal("NEXRA: enable the Events module first."));
        return 0;
    }

    public static void render(DrawContext context) {
        if (!enabled() || EVENTS.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        Entry entry = EVENTS.get(0);
        String label = "EVENT  ·  " + entry.name + "  ·  " + entry.when;
        if (label.length() > 70) label = label.substring(0, 67) + "...";
        context.fill(12, 42, 12 + client.textRenderer.getWidth(label) + 20, 66, 0xD9211438);
        context.drawText(client.textRenderer, Text.literal(label), 22, 50, 0xFFE7D6FF, false);
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data != null && data.events != null) EVENTS.addAll(data.events);
        } catch (IOException | RuntimeException exception) {
            System.err.println("[NEXRA] Events load failed: " + exception.getMessage());
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.events.addAll(EVENTS);
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[NEXRA] Events save failed: " + exception.getMessage());
        }
    }

    private static final class Entry {
        String name;
        String when;
        Entry(String name, String when) { this.name = name; this.when = when; }
    }
    private static final class Data { List<Entry> events = new ArrayList<>(); }
}
