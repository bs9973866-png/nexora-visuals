package dev.nexora.client.hud;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.render.UiDraw;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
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

        if (ClientConfig.targetEspEnabled && client.crosshairTarget instanceof EntityHitResult espHit
                && espHit.getEntity() instanceof LivingEntity espTarget && espTarget.isAlive()) {
            double distance = client.player.distanceTo(espTarget);
            float scale = (float) (42.0 / Math.max(1.0, distance));
            int boxHeight = Math.max(24, Math.min(150, Math.round(espTarget.getHeight() * scale)));
            int boxWidth = Math.max(16, Math.min(100, Math.round(espTarget.getWidth() * scale * 1.65f)));
            int centerX = context.getScaledWindowWidth() / 2;
            int centerY = context.getScaledWindowHeight() / 2;
            int left = centerX - boxWidth / 2;
            int top = centerY - boxHeight / 2;
            drawCornerBox(context, left, top, boxWidth, boxHeight, 0xFFF4F4F6);
        }

        if (ClientConfig.targetInfoEnabled && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            String name = target.getName().getString();
            String health = String.format(java.util.Locale.ROOT, "%.1f / %.1f HP",
                    target.getHealth(), target.getMaxHealth());
            int cardWidth = Math.max(client.textRenderer.getWidth(name),
                    client.textRenderer.getWidth(health)) + 24;
            int cardX = 12;
            int cardY = context.getScaledWindowHeight() - 58;
            panel(context, cardX, cardY, cardWidth, 46);
            context.drawText(client.textRenderer, name, cardX + 10, cardY + 8, 0xFFFFFFFF, false);
            context.drawText(client.textRenderer, health, cardX + 10, cardY + 23, 0xFFB8B8BE, false);
            float ratio = target.getMaxHealth() <= 0 ? 0 : target.getHealth() / target.getMaxHealth();
            int barWidth = cardWidth - 20;
            context.fill(cardX + 10, cardY + 39, cardX + 10 + barWidth, cardY + 42, 0xFF343439);
            context.fill(cardX + 10, cardY + 39,
                    cardX + 10 + Math.round(barWidth * Math.max(0, Math.min(1, ratio))),
                    cardY + 42, 0xFFFFFFFF);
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

    private static void drawCornerBox(DrawContext context, int x, int y, int width, int height, int color) {
        int corner = Math.max(5, Math.min(12, Math.min(width, height) / 4));
        int thickness = 2;
        context.fill(x, y, x + corner, y + thickness, color);
        context.fill(x, y, x + thickness, y + corner, color);
        context.fill(x + width - corner, y, x + width, y + thickness, color);
        context.fill(x + width - thickness, y, x + width, y + corner, color);
        context.fill(x, y + height - thickness, x + corner, y + height, color);
        context.fill(x, y + height - corner, x + thickness, y + height, color);
        context.fill(x + width - corner, y + height - thickness, x + width, y + height, color);
        context.fill(x + width - thickness, y + height - corner, x + width, y + height, color);
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        // Two-pass surface: dark translucent body and a subtle top highlight.
        UiDraw.rounded(context, x, y, width, height, Math.min(9, height / 2), 0xD90B0B0D);
        context.fill(x + 8, y, x + width - 8, y + 1, 0x55FFFFFF);
        context.fill(x + 8, y + height - 1, x + width - 8, y + height, 0x33FFFFFF);
    }
}
