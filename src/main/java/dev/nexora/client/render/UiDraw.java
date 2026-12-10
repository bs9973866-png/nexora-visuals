package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;

/** Shared restrained liquid-glass primitives for every NEXORA interface surface. */
public final class UiDraw {
    private UiDraw() {}

    public static void rounded(DrawContext ctx, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(Math.min(radius, ClientConfig.appearanceRoundness), Math.min(width / 2, height / 2)));
        if (r == 0) { ctx.fill(x, y, x + width, y + height, color); return; }
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (row < r) { double dy = r - row - 0.5; inset = (int)Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy))); }
            else if (row >= height - r) { double dy = row - (height - r) + 0.5; inset = (int)Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy))); }
            ctx.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 5, y, x + w - 5, y + 1, color);
        ctx.fill(x + 5, y + h - 1, x + w - 5, y + h, color);
        ctx.fill(x, y + 5, x + 1, y + h - 5, color);
        ctx.fill(x + w - 1, y + 5, x + w, y + h - 5, color);
    }

    /** Layered translucent surface: dark glass body, soft top reflection and silver rim. */
    public static void glass(DrawContext ctx, int x, int y, int w, int h, int radius, float opacity, boolean active) {
        float a = ClientConfig.clamp(opacity, 0f, 1f);
        rounded(ctx, x, y, w, h, radius, alpha(0xE90C1018, a));
        rounded(ctx, x + 1, y + 1, w - 2, Math.max(1, h / 2), Math.max(1, radius - 1), alpha(0x18FFFFFF, a));
        ctx.fill(x + radius, y + 1, x + w - radius, y + 2, alpha(0x72FFFFFF, a));
        outline(ctx, x, y, w, h, alpha(active ? 0xA8E6E8ED : 0x48FFFFFF, a));
        ctx.fill(x + radius, y + h - 2, x + w - radius, y + h - 1, alpha(0x20FFFFFF, a));
    }

    public static void badge(DrawContext ctx, int x, int y, int w, String label, int color, int textColor) {
        rounded(ctx, x, y, w, 16, 8, color);
        ctx.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                NexoraText.of(label), x + 6, y + 4, textColor, false);
    }

    public static void toggle(DrawContext ctx, int x, int y, boolean enabled, int accent) {
        rounded(ctx, x, y, 30, 17, 9, enabled ? alpha(accent, 0.92f) : 0xFF343A45);
        rounded(ctx, x + (enabled ? 15 : 2), y + 2, 13, 13, 7, 0xFFF5F6F8);
    }

    public static int alpha(int color, float opacity) {
        int a = Math.max(0, Math.min(255, Math.round(((color >>> 24) & 255) * opacity)));
        return (a << 24) | (color & 0xFFFFFF);
    }
}