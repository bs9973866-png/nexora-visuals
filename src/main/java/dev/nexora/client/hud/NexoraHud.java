package dev.nexora.client.hud;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.config.ClientConfig.Element;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.SyncAnimationsFeature;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;

/** NEXORA's compact monochrome glass HUD composition. */
public final class NexoraHud {
    private NexoraHud() {}
    public static void register() { HudRenderCallback.EVENT.register((ctx, tick) -> render(ctx)); }

    private static void render(DrawContext c) {
        boolean sync = FeatureManager.find("Sync Animations").map(f -> f.isEnabled()).orElse(false);
        float pulse = sync && !ClientConfig.hudMotionReduction
                ? (float)(0.97 + 0.03 * Math.sin(SyncAnimationsFeature.phase(2.4f) * Math.PI * 2.0)) : 1f;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!ClientConfig.hudEnabled || mc.options.hudHidden || mc.player == null) return;
        float globalOpacity = ClientConfig.hudOpacity;

        if (ClientConfig.watermarkEnabled && ClientConfig.watermark.visible) {
            Element e = ClientConfig.watermark;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(12 + e.x, 12 + e.y);
            c.getMatrices().scale(e.scale * ClientConfig.hudScale * e.widthScale,
                    e.scale * ClientConfig.hudScale * e.heightScale);
            panel(c, 0, 0, 132, 36, e.opacity * globalOpacity * pulse, true);
            UiDraw.rounded(c, 7, 7, 22, 22, 7, UiDraw.alpha(ClientConfig.hudAccent, e.opacity * globalOpacity));
            c.drawText(mc.textRenderer, NexoraText.of("N"), 14, 13,
                    UiDraw.alpha(0xFF11141A, e.opacity * globalOpacity), false);
            c.drawText(mc.textRenderer, NexoraText.of("NEXORA"), 37, 8,
                    UiDraw.alpha(e.color, e.opacity * globalOpacity), false);
            c.drawText(mc.textRenderer, NexoraText.of("VISUAL CLIENT"), 37, 21,
                    UiDraw.alpha(0xFF9CA6B4, e.opacity * globalOpacity), false);
            UiDraw.badge(c, 91, 10, 32, "LIVE", 0x334C5968,
                    UiDraw.alpha(0xFFE6E8ED, e.opacity * globalOpacity));
            c.getMatrices().popMatrix();
        }

        if (ClientConfig.islandEnabled && ClientConfig.island.visible) {
            Element e = ClientConfig.island;
            int fps = mc.getCurrentFps();
            String ping = mc.getNetworkHandler() == null ? "LOCAL"
                    : java.util.Optional.ofNullable(mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()))
                    .map(entry -> entry.getLatency() + " MS").orElse("LOCAL");
            String left = ClientConfig.showFps ? fps + " FPS" : "NEXORA";
            int w = mc.textRenderer.getWidth(left) + mc.textRenderer.getWidth(ping) + 74;
            int center = c.getScaledWindowWidth() / 2;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(center - w / 2 + e.x, 12 + e.y);
            c.getMatrices().scale(e.scale * ClientConfig.hudScale * e.widthScale,
                    e.scale * ClientConfig.hudScale * e.heightScale);
            panel(c, 0, 0, w, 36, e.opacity * globalOpacity * pulse, true);
            UiDraw.rounded(c, 10, 14, 7, 7, 4, UiDraw.alpha(ClientConfig.hudAccent, e.opacity * globalOpacity));
            c.drawText(mc.textRenderer, NexoraText.of(left), 25, 13,
                    UiDraw.alpha(e.color, e.opacity * globalOpacity), false);
            UiDraw.rounded(c, w / 2, 9, 1, 18, 1, UiDraw.alpha(0x66FFFFFF, e.opacity));
            UiDraw.badge(c, w - mc.textRenderer.getWidth(ping) - 28, 10,
                    mc.textRenderer.getWidth(ping) + 17, ping, 0x33434D5A,
                    UiDraw.alpha(0xFFE1E5EA, e.opacity * globalOpacity));
            c.getMatrices().popMatrix();
        }

        if (ClientConfig.targetInfoEnabled && ClientConfig.targetInfo.visible
                && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            Element e = ClientConfig.targetInfo;
            String name = target.getName().getString();
            String health = String.format(java.util.Locale.ROOT, "%.1f HP", target.getHealth());
            int w = Math.max(mc.textRenderer.getWidth(name), mc.textRenderer.getWidth(health)) + 34;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(12 + e.x, c.getScaledWindowHeight() - 62 + e.y);
            c.getMatrices().scale(e.scale * ClientConfig.hudScale * e.widthScale,
                    e.scale * ClientConfig.hudScale * e.heightScale);
            panel(c, 0, 0, w, 49, e.opacity * globalOpacity, true);
            c.drawText(mc.textRenderer, NexoraText.of(name), 10, 8,
                    UiDraw.alpha(e.color, e.opacity * globalOpacity), false);
            UiDraw.badge(c, w - mc.textRenderer.getWidth(health) - 23, 7,
                    mc.textRenderer.getWidth(health) + 14, health, 0x33434D5A,
                    UiDraw.alpha(0xFFE6E8ED, e.opacity * globalOpacity));
            float ratio = target.getMaxHealth() <= 0 ? 0
                    : MathHelper.clamp(target.getHealth() / target.getMaxHealth(), 0, 1);
            int barW = w - 20;
            UiDraw.rounded(c, 10, 34, barW, 4, 2, UiDraw.alpha(0xFF343B45, e.opacity));
            UiDraw.rounded(c, 10, 34, Math.max(2, Math.round(barW * ratio)), 4, 2,
                    UiDraw.alpha(ClientConfig.hudAccent, e.opacity * globalOpacity));
            c.getMatrices().popMatrix();
        }

        if (ClientConfig.coordinates.visible && ClientConfig.showCoordinates) {
            Element e = ClientConfig.coordinates;
            String coords = MathHelper.floor(mc.player.getX()) + "  "
                    + MathHelper.floor(mc.player.getY()) + "  " + MathHelper.floor(mc.player.getZ());
            int w = mc.textRenderer.getWidth(coords) + 26;
            int x = c.getScaledWindowWidth() - w - 12;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(x + e.x, 12 + e.y);
            c.getMatrices().scale(e.scale * ClientConfig.hudScale * e.widthScale,
                    e.scale * ClientConfig.hudScale * e.heightScale);
            panel(c, 0, 0, w, 30, e.opacity * globalOpacity, false);
            UiDraw.badge(c, 7, 7, 29, "XYZ", 0x33434D5A,
                    UiDraw.alpha(0xFFE6E8ED, e.opacity * globalOpacity));
            c.drawText(mc.textRenderer, NexoraText.of(coords), 43, 10,
                    UiDraw.alpha(e.color, e.opacity * globalOpacity), false);
            c.getMatrices().popMatrix();
        }
        NexoraToast.render(c);
    }

    private static void panel(DrawContext c, int x, int y, int w, int h, float opacity, boolean accent) {
        UiDraw.glass(c, x, y, w, h, Math.min(11, h / 2), opacity, accent);
        if (accent) c.fill(x + 9, y + h - 2, x + w - 9, y + h - 1,
                UiDraw.alpha(ClientConfig.hudAccent, opacity * 0.55f));
    }
}