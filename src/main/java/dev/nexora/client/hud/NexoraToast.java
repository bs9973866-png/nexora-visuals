package dev.nexora.client.hud;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import dev.nexora.client.theme.NexraBrand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Small animated glass notifications for NEXORA actions. */
public final class NexoraToast {
    private static final ArrayDeque<Toast> QUEUE = new ArrayDeque<>();
    private NexoraToast() {}

    public static void show(String title, String detail) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (QUEUE.size() >= 3) QUEUE.removeFirst();
        QUEUE.addLast(new Toast(title, detail));
        mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 0.62f));
    }

    public static void tick() {
        Iterator<Toast> it = QUEUE.iterator();
        while (it.hasNext()) {
            Toast toast = it.next();
            toast.age++;
            if (toast.age >= 104) it.remove();
        }
    }

    public static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || QUEUE.isEmpty()) return;
        int y = 54;
        for (Toast toast : QUEUE) {
            float enter = Math.min(1f, toast.age / 9f);
            float leave = Math.min(1f, Math.max(0f, (104 - toast.age) / 12f));
            float alpha = Math.min(enter, leave) * ClientConfig.hudOpacity;
            int width = Math.max(mc.textRenderer.getWidth(toast.title), mc.textRenderer.getWidth(toast.detail)) + 38;
            int x = mc.getWindow().getScaledWidth() - width - 14;
            int offset = Math.round((1f - enter) * 22f);
            int panel = ((int)(226 * alpha) << 24) | 0x000C1018;
            int border = ((int)(92 * alpha) << 24) | 0x00FFFFFF;
            int accent = ((int)(255 * alpha) << 24) | (ClientConfig.hudAccent & 0x00FFFFFF);
            UiDraw.rounded(context, x + offset, y, width, 39, 9, panel);
            UiDraw.outline(context, x + offset, y, width, 39, border);
            NexraBrand.drawMark(context, x + offset + 9, y + 12, 13, accent);
            context.drawText(mc.textRenderer, NexoraText.of(toast.title), x + offset + 28, y + 7,
                    ((int)(245 * alpha) << 24) | 0x00F4F5FA, false);
            context.drawText(mc.textRenderer, NexoraText.of(toast.detail), x + offset + 28, y + 22,
                    ((int)(160 * alpha) << 24) | 0x00BFC5D1, false);
            y += 46;
        }
    }

    private static final class Toast {
        final String title, detail;
        int age;
        Toast(String title, String detail) { this.title = title; this.detail = detail; }
    }
}
