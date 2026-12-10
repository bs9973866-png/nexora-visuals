package dev.nexora.client.theme;

import net.minecraft.client.gui.DrawContext;

/** Small, resolution-independent NEXRA monogram used by every first-party surface. */
public final class NexraBrand {
    private NexraBrand() {
        throw new AssertionError("No instances");
    }

    public static void drawMark(DrawContext context, int x, int y, int size, int color) {
        if (size < 4) return;
        int unit = Math.max(1, size / 7);
        context.fill(x, y, x + unit, y + size, color);
        context.fill(x + size - unit, y, x + size, y + size, color);
        for (int row = 0; row < size; row++) {
            int diagonalX = x + unit + (int) ((size - unit * 2.0) * row / Math.max(1, size - 1));
            context.fill(diagonalX, y + row, diagonalX + unit, y + row + 1, color);
        }
    }
}
