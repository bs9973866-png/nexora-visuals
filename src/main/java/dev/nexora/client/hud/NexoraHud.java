package dev.nexora.client.hud;

import dev.nexora.client.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class NexoraHud {
    private NexoraHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> render(drawContext));
    }

    private static void render(DrawContext context) {
        if (!ClientConfig.hudEnabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null) return;

        int x = 12;
        int y = 12;

        if (ClientConfig.watermarkEnabled) {
            panel(context, x, y, 112, 27);
            context.drawText(client.textRenderer, "NEXORA", x + 10, y + 9, 0xFFFFFFFF, false);
            context.fill(x + 79, y + 10, x + 81, y + 17, 0xFFFFFFFF);
        }

        if (ClientConfig.islandEnabled) {
            String status = ClientConfig.showFps ? client.getCurrentFps() + " FPS" : "VISUAL CLIENT";
            int width = client.textRenderer.getWidth(status) + 24;
            int center = context.getScaledWindowWidth() / 2;
            panel(context, center - width / 2, 12, width, 27);
            context.fill(center - width / 2 + 10, 23, center - width / 2 + 15, 28, 0xFFFFFFFF);
            context.drawText(client.textRenderer, status, center - width / 2 + 21, 21, 0xFFECECEF, false);
        }

        if (ClientConfig.showCoordinates) {
            String coordinates = MathHelper.floor(client.player.getX()) + "  "
                    + MathHelper.floor(client.player.getY()) + "  "
                    + MathHelper.floor(client.player.getZ());
            int width = client.textRenderer.getWidth(coordinates) + 18;
            int right = context.getScaledWindowWidth() - width - 12;
            panel(context, right, 12, width, 27);
            context.drawText(client.textRenderer, coordinates, right + 9, 21, 0xFFECECEF, false);
        }
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        // Two-pass surface: dark translucent body and a subtle top highlight.
        context.fill(x, y, x + width, y + height, 0xD90B0B0D);
        context.fill(x, y, x + width, y + 1, 0x55FFFFFF);
        context.fill(x, y + height - 1, x + width, y + height, 0x332FFFFFF);
    }
}
