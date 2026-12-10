package dev.nexora.client.speech;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Local-only timed speech bubble overlay. */
public final class NexraSpeechBubbleManager {
    private static String message = "";
    private static long expiresAt;

    private NexraSpeechBubbleManager() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("bubble")
                                .then(ClientCommandManager.argument("text", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                        .executes(context -> show(
                                                com.mojang.brigadier.arguments.StringArgumentType.getString(context, "text")))))));
    }

    private static int show(String text) {
        if (!FeatureManager.find("Speech Bubbles").map(Feature::isEnabled).orElse(false)) return 0;
        String clean = text == null ? "" : text.trim();
        if (clean.isEmpty()) return 0;
        message = clean.length() > 80 ? clean.substring(0, 80) : clean;
        expiresAt = System.currentTimeMillis() + 5000;
        return 1;
    }

    public static void render(DrawContext context) {
        if (!FeatureManager.find("Speech Bubbles").map(Feature::isEnabled).orElse(false)
                || message.isEmpty() || System.currentTimeMillis() > expiresAt) return;
        MinecraftClient client = MinecraftClient.getInstance();
        int width = Math.min(360, client.textRenderer.getWidth(message) + 28);
        int x = (context.getScaledWindowWidth() - width) / 2;
        int y = 34;
        context.fill(x, y, x + width, y + 30, 0xE9231738);
        context.fill(x + 8, y + 1, x + width - 8, y + 2, 0xAA9B6CFF);
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(message),
                context.getScaledWindowWidth() / 2, y + 11, 0xFFF5EFFF);
        context.fill(context.getScaledWindowWidth() / 2 - 4, y + 30,
                context.getScaledWindowWidth() / 2 + 4, y + 34, 0xE9231738);
    }
}
