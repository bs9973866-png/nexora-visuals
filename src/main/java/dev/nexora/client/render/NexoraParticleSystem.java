package dev.nexora.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * NEXORA-owned 2D particle layer. It never calls Minecraft's ParticleManager
 * or ParticleTypes; particles are simulated and drawn by NEXORA itself.
 */
public final class NexoraParticleSystem {
    private static final List<Dot> DOTS = new ArrayList<>();
    private static long seed = 0x4E45584F52414CL;

    private NexoraParticleSystem() {}

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    public static void tick() {
        Iterator<Dot> it = DOTS.iterator();
        while (it.hasNext()) {
            Dot p = it.next();
            p.x += p.vx;
            p.y += p.vy;
            p.vy += 0.035;
            p.vx *= 0.985;
            p.life--;
            if (p.life <= 0) it.remove();
        }
    }

    /** Emits a NEXORA ring burst around the lower-center HUD anchor. */
    public static void jumpBurst() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        double cx = mc.getWindow().getScaledWidth() * 0.5;
        double cy = mc.getWindow().getScaledHeight() * 0.72;
        for (int i = 0; i < 36; i++) {
            double a = Math.PI * 2.0 * i / 36.0;
            double speed = 0.8 + random() * 1.35;
            DOTS.add(new Dot(cx + Math.cos(a) * 5, cy + Math.sin(a) * 2,
                    Math.cos(a) * speed, Math.sin(a) * speed - 0.35,
                    28 + (int)(random() * 16), 2 + (int)(random() * 2)));
        }
        while (DOTS.size() > 240) DOTS.remove(0);
    }

    public static void ambientAccent() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        double cx = mc.getWindow().getScaledWidth() * 0.5;
        double cy = mc.getWindow().getScaledHeight() * 0.72;
        double a = random() * Math.PI * 2.0;
        double radius = 24 + random() * 30;
        DOTS.add(new Dot(cx + Math.cos(a) * radius, cy + Math.sin(a) * radius,
                Math.cos(a) * 0.18, Math.sin(a) * 0.18 - 0.08, 42, 2));
    }

    private static double random() {
        seed ^= seed << 13; seed ^= seed >>> 7; seed ^= seed << 17;
        return (seed >>> 11) * 0x1.0p-53;
    }

    private static void render(DrawContext ctx) {
        for (Dot p : DOTS) {
            float fade = Math.min(1f, p.life / 12f);
            int alpha = Math.max(0, Math.min(210, (int)(fade * 210)));
            int color = (alpha << 24) | 0xB7A5FF;
            int r = p.size;
            UiDraw.rounded(ctx, (int)p.x-r, (int)p.y-r, r*2, r*2, r, color);
        }
    }

    private static final class Dot {
        double x, y, vx, vy;
        int life, size;
        Dot(double x, double y, double vx, double vy, int life, int size) {
            this.x=x; this.y=y; this.vx=vx; this.vy=vy; this.life=life; this.size=size;
        }
    }
}
