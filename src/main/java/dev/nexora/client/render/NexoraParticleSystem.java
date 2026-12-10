package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.impl.WeatherFeature;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** NEXORA-owned particle simulation: jump FX, rain, snow, splashes and local snow cover. */
public final class NexoraParticleSystem {
    private static final List<WorldParticle> PARTICLES = new ArrayList<>();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();
    private static final Map<SnowCell, Float> SNOW_COVER = new HashMap<>();
    private static final DrawStyle[] ACCENT_STYLES = {
            DrawStyle.stroked(0xEFB7A5FF, 1.15f),
            DrawStyle.stroked(0xEFFFFFFF, 0.8f),
            DrawStyle.stroked(0xE971D6C2, 1.0f)
    };
    private static final DrawStyle SNOW_STYLE = DrawStyle.filledAndStroked(0xBFFFFFFF, 0.45f, 0xA8EAF4FF);
    private static long seed = 0x4E45584F52414CL;
    private static net.minecraft.client.world.ClientWorld activeWorld;
    private static int weatherClock;

    private NexoraParticleSystem() {}
    public static void register() { WorldRenderEvents.AFTER_ENTITIES.register(context -> render()); }

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != activeWorld) {
            PARTICLES.clear();
            JUMP_RINGS.clear();
            SNOW_COVER.clear();
            activeWorld = mc.world;
        }
        if (mc.world == null || mc.player == null) return;

        Iterator<JumpRing> rings = JUMP_RINGS.iterator();
        while (rings.hasNext()) {
            JumpRing ring = rings.next();
            ring.age++;
            ring.radius += 0.105;
            if (ring.age >= ring.maxAge) rings.remove();
        }

        // Never append to PARTICLES while its iterator is active: rain impacts
        // are collected and their splash particles are spawned after iteration.
        List<Vec3d> rainImpacts = new ArrayList<>();
        Iterator<WorldParticle> it = PARTICLES.iterator();
        while (it.hasNext()) {
            WorldParticle p = it.next();
            p.position = p.position.add(p.velocity);
            p.life--;

            if (p.kind == Kind.RAIN) {
                BlockPos particlePos = BlockPos.ofFloored(p.position);
                int ground = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                        particlePos.getX(), particlePos.getZ());
                if (p.position.y <= ground + 0.04) {
                    rainImpacts.add(p.position);
                    it.remove();
                    continue;
                }
            }
            if (p.life <= 0) it.remove();
        }
        for (Vec3d impact : rainImpacts) splash(impact);

        WeatherFeature.Weather weather = FeatureWeatherEnabled()
                ? WeatherFeature.getWeather() : WeatherFeature.Weather.CLEAR;
        if (weather == WeatherFeature.Weather.CLEAR) {
            if (++weatherClock % 30 == 0) fadeSnow();
            trimSnowCover(mc.player.getBlockX(), mc.player.getBlockZ());
            return;
        }

        weatherClock++;
        boolean storm = weather == WeatherFeature.Weather.STORM || weather == WeatherFeature.Weather.BLIZZARD;
        boolean snow = weather == WeatherFeature.Weather.SNOW || weather == WeatherFeature.Weather.BLIZZARD;
        int density = Math.max(20, ClientConfig.particleDensity);
        int spawn = Math.max(2, density / (snow ? 16 : 9));
        if (storm) spawn = (int)(spawn * 1.55);
        for (int i = 0; i < spawn; i++) spawnWeather(snow, storm);

        if (snow && weatherClock % 12 == 0) accumulateSnow();
        if (!snow && weatherClock % 30 == 0) fadeSnow();
        trimSnowCover(mc.player.getBlockX(), mc.player.getBlockZ());
    }

    private static boolean FeatureWeatherEnabled() {
        return dev.nexora.client.feature.FeatureManager.find("Weather")
                .map(dev.nexora.client.feature.Feature::isEnabled).orElse(false);
    }

    public static void jumpBurst() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        PlayerEntity player = mc.player;
        Vec3d origin = new Vec3d(player.getX(), player.getY(), player.getZ()).add(0, 0.055, 0);
        JUMP_RINGS.add(new JumpRing(origin, 0.22, 0, 16));
        int count = ClientConfig.customParticles ? Math.max(12, ClientConfig.particleDensity * 32 / 100) : 0;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0 * i / count;
            double speed = 0.045 + random() * 0.055;
            Vec3d velocity = new Vec3d(Math.cos(angle) * speed, 0.025 + random() * 0.045,
                    Math.sin(angle) * speed);
            add(new WorldParticle(origin.add(0, random() * 0.12, 0), velocity,
                    26 + (int)(random() * 18), 0.035 + random() * 0.025,
                    (int)(random() * ACCENT_STYLES.length), Kind.ACCENT));
        }
    }

    public static void ambientAccent() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || !ClientConfig.customParticles) return;
        Vec3d base = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()).add(0, 0.4, 0);
        double a = random() * Math.PI * 2, r = 0.6 + random() * 1.2;
        add(new WorldParticle(base.add(Math.cos(a) * r, random() * 1.5, Math.sin(a) * r),
                new Vec3d(Math.cos(a) * 0.003, 0.012, Math.sin(a) * 0.003),
                50, 0.025, (int)(random() * ACCENT_STYLES.length), Kind.ACCENT));
    }

    private static void spawnWeather(boolean snow, boolean storm) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity player = mc.player;
        double radius = storm ? 18.0 : 14.0;
        double x = player.getX() + (random() - 0.5) * radius * 2;
        double z = player.getZ() + (random() - 0.5) * radius * 2;
        double y = player.getY() + 9.0 + random() * 9.0;
        double wind = storm ? 0.11 : 0.035;
        Vec3d velocity = snow
                ? new Vec3d((random() - 0.5) * wind, -(0.035 + random() * 0.045), (random() - 0.5) * wind)
                : new Vec3d((random() - 0.5) * wind - wind * 0.35, -(0.72 + random() * 0.35),
                        (random() - 0.5) * wind);
        add(new WorldParticle(new Vec3d(x, y, z), velocity, snow ? 260 : 36,
                snow ? 0.035 + random() * 0.025 : 0.0, 0, snow ? Kind.SNOW : Kind.RAIN));
    }

    private static void splash(Vec3d at) {
        for (int i = 0; i < 3; i++) {
            double a = random() * Math.PI * 2;
            Vec3d v = new Vec3d(Math.cos(a) * 0.045, 0.025 + random() * 0.035, Math.sin(a) * 0.045);
            add(new WorldParticle(at, v, 5 + (int)(random() * 4), 0, 0, Kind.SPLASH));
        }
    }

    private static void accumulateSnow() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        for (int i = 0; i < 5; i++) {
            int x = px + (int)(random() * 25) - 12;
            int z = pz + (int)(random() * 25) - 12;
            SnowCell cell = new SnowCell(x, z);
            SNOW_COVER.put(cell, Math.min(0.24f, SNOW_COVER.getOrDefault(cell, 0f) + 0.012f));
        }
    }

    private static void fadeSnow() {
        SNOW_COVER.replaceAll((cell, amount) -> Math.max(0, amount - 0.0025f));
        SNOW_COVER.entrySet().removeIf(entry -> entry.getValue() <= 0.001f);
    }

    private static void trimSnowCover(int playerX, int playerZ) {
        SNOW_COVER.keySet().removeIf(cell -> {
            int dx = cell.x - playerX, dz = cell.z - playerZ;
            return dx * dx + dz * dz > 64 * 64;
        });
    }

    private static void add(WorldParticle p) {
        int max = Math.max(80, ClientConfig.particleDensity * 12);
        PARTICLES.add(p);
        while (PARTICLES.size() > max) PARTICLES.remove(0);
    }

    private static double random() {
        seed ^= seed << 13; seed ^= seed >>> 7; seed ^= seed << 17;
        return (seed >>> 11) * 0x1.0p-53;
    }

    private static void render() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null || mc.world != activeWorld) return;
        Vec3d eye = new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getStandingEyeHeight(), mc.player.getZ());
        for (JumpRing ring : JUMP_RINGS) {
            double fade = 1.0 - (double) ring.age / ring.maxAge;
            int alpha = (int)(235 * Math.max(0.0, fade));
            int color = (alpha << 24) | 0x00B7A5FF;
            int segments = 48;
            for (int i = 0; i < segments; i++) {
                double a0 = Math.PI * 2.0 * i / segments;
                double a1 = Math.PI * 2.0 * (i + 1) / segments;
                Vec3d p0 = ring.center.add(Math.cos(a0) * ring.radius, 0, Math.sin(a0) * ring.radius);
                Vec3d p1 = ring.center.add(Math.cos(a1) * ring.radius, 0, Math.sin(a1) * ring.radius);
                GizmoDrawing.line(p0, p1, color, 1.7f);
            }
        }
        for (WorldParticle p : PARTICLES) {
            if (p.position.squaredDistanceTo(eye) > 34 * 34) continue;
            switch (p.kind) {
                case ACCENT -> {
                    double s = p.size;
                    GizmoDrawing.box(new Box(p.position.x-s,p.position.y-s,p.position.z-s,
                            p.position.x+s,p.position.y+s,p.position.z+s), ACCENT_STYLES[p.style]);
                }
                case RAIN -> GizmoDrawing.line(p.position, p.position.add(p.velocity.multiply(-0.8)), 0xB8CDEEFF, 1.25f);
                case SNOW -> GizmoDrawing.point(p.position, 0xDDEFFFFF, (float)(0.035 + p.size));
                case SPLASH -> GizmoDrawing.line(p.position, p.position.add(p.velocity.multiply(2.0)), 0xB8CDEEFF, 0.9f);
            }
        }
        WeatherFeature.Weather weather = WeatherFeature.getWeather();
        if (FeatureWeatherEnabled() && (weather == WeatherFeature.Weather.SNOW
                || weather == WeatherFeature.Weather.BLIZZARD)) renderSnowCover(mc);
    }

    private static void renderSnowCover(MinecraftClient mc) {
        for (Map.Entry<SnowCell, Float> entry : SNOW_COVER.entrySet()) {
            SnowCell cell = entry.getKey();
            if (mc.player.squaredDistanceTo(cell.x + 0.5, mc.player.getY(), cell.z + 0.5) > 28 * 28) continue;
            int y = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING, cell.x, cell.z);
            double h = entry.getValue();
            Vec3d center = new Vec3d(cell.x + 0.5, y + h, cell.z + 0.5);
            Vec3d n = new Vec3d(cell.x + 0.5, y + 0.015, cell.z + 0.05);
            Vec3d e = new Vec3d(cell.x + 0.95, y + 0.015, cell.z + 0.5);
            Vec3d s = new Vec3d(cell.x + 0.5, y + 0.015, cell.z + 0.95);
            Vec3d w = new Vec3d(cell.x + 0.05, y + 0.015, cell.z + 0.5);
            GizmoDrawing.quad(n, e, center, center, SNOW_STYLE);
            GizmoDrawing.quad(e, s, center, center, SNOW_STYLE);
            GizmoDrawing.quad(s, w, center, center, SNOW_STYLE);
            GizmoDrawing.quad(w, n, center, center, SNOW_STYLE);
        }
    }

    private static final class JumpRing {
        final Vec3d center; final int maxAge; double radius; int age;
        JumpRing(Vec3d center, double radius, int age, int maxAge) { this.center=center; this.radius=radius; this.age=age; this.maxAge=maxAge; }
    }
    private enum Kind { ACCENT, RAIN, SNOW, SPLASH }
    private record SnowCell(int x, int z) {}
    private static final class WorldParticle {
        Vec3d position, velocity;
        int life, style;
        double size;
        Kind kind;
        WorldParticle(Vec3d position, Vec3d velocity, int life, double size, int style, Kind kind) {
            this.position=position; this.velocity=velocity; this.life=life;
            this.size=size; this.style=style; this.kind=kind;
        }
    }
}
