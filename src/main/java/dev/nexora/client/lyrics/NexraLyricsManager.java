package dev.nexora.client.lyrics;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Timed overlay for text supplied directly by the user. */
public final class NexraLyricsManager {
    private static String line = "";
    private static long expiresAt;

    private NexraLyricsManager() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("lyrics")
                                .then(ClientCommandManager.argument("line", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                        .executes(context -> show(
                                                com.mojang.brigadier.arguments.StringArgumentType.getString(context, "line")))))));
    }

    private static int show(String value) {
        if (!FeatureManager.find("World Lyrics").map(Feature::isEnabled).orElse(false)) return 0;
        String clean = value == null ? "" : value.trim();
        if (clean.isEmpty()) return 0;
        line = clean.length() > 120 ? clean.substring(0, 120) : clean;
        expiresAt = System.currentTimeMillis() + 8000;
        return 1;
    }

    public static void render(DrawContext context) {
        if (!FeatureManager.find("World Lyrics").map(Feature::isEnabled).orElse(false)
                || line.isEmpty() || System.currentTimeMillis() > expiresAt) return;
        MinecraftClient client = MinecraftClient.getInstance();
        int width = Math.min(context.getScaledWindowWidth() - 32, client.textRenderer.getWidth(line) + 28);
        int x = (context.getScaledWindowWidth() - width) / 2;
        int y = context.getScaledWindowHeight() - 58;
        context.fill(x, y, x + width, y + 28, 0xD91D1533);
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(line),
                context.getScaledWindowWidth() / 2, y + 9, 0xFFE9D7FF);
    }
}
