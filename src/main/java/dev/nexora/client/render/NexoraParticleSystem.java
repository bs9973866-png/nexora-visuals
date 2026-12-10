package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.FogFeature;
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
    private static final DrawStyle SNOW_STYLE = DrawStyle.filledAndStroked(0xDDEFFFFF, 0.35f, 0xB8FFFFFF);
    private static final DrawStyle FOG_STYLE = DrawStyle.filledAndStroked(0x18E2EAF2, 0.0f, 0x00FFFFFF);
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
            if (p.kind == Kind.SPLASH) p.velocity = p.velocity.add(0, -0.0065, 0);
            if (p.kind == Kind.SNOW) p.velocity = p.velocity.add(Math.sin((weatherClock + p.life) * 0.075) * 0.0008, 0, Math.cos((weatherClock + p.life) * 0.061) * 0.0008);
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
        JUMP_RINGS.add(new JumpRing(origin, 0.20, 0, 19));
        JUMP_RINGS.add(new JumpRing(origin.add(0, 0.012, 0), 0.34, 4, 16));
        JUMP_RINGS.add(new JumpRing(origin.add(0, 0.022, 0), 0.48, 8, 13));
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
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0 * i / 8.0 + random() * 0.22;
            double speed = 0.035 + random() * 0.045;
            Vec3d v = new Vec3d(Math.cos(a) * speed, 0.035 + random() * 0.055, Math.sin(a) * speed);
            add(new WorldParticle(at, v, 8 + (int)(random() * 5), 0.018 + random() * 0.018, 0, Kind.SPLASH));
        }
    }

    private static void accumulateSnow() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        for (int i = 0; i < 22; i++) {
            int x = px + (int)(random() * 25) - 12;
            int z = pz + (int)(random() * 25) - 12;
            SnowCell cell = new SnowCell(x, z);
            float growth = 0.0035f + (float)random() * 0.003f;
            SNOW_COVER.put(cell, Math.min(0.34f, SNOW_COVER.getOrDefault(cell, 0f) + growth));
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
                GizmoDrawing.line(p0, p1, color, 2.2f);
                if (ring.age < 7) {
                    int glint = (int)(Math.max(0, 190 * (1.0 - ring.age / 7.0))) << 24 | 0x00FFFFFF;
                    if (i % 6 == 0) GizmoDrawing.line(p0.add(0,0.018,0), p1.add(0,0.018,0), glint, 0.8f);
                }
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
                case RAIN -> {
                    Vec3d tail = p.position.add(p.velocity.multiply(-0.92));
                    GizmoDrawing.line(p.position, tail, 0xC9D8F5FF, 1.45f);
                    GizmoDrawing.line(p.position.add(0.012,0,0), tail.add(0.012,0,0), 0x65FFFFFF, 0.55f);
                }
                case SNOW -> {
                    double r = 0.025 + p.size;
                    GizmoDrawing.line(p.position.add(-r,0,0), p.position.add(r,0,0), 0xDDEFFFFF, 1.0f);
                    GizmoDrawing.line(p.position.add(0,0,-r), p.position.add(0,0,r), 0xBFFFFFFF, 0.8f);
                }
                case SPLASH -> {
                    Vec3d tip = p.position.add(p.velocity.multiply(1.65));
                    GizmoDrawing.line(p.position, tip, 0xDFFFFFFF, 1.15f);
                    GizmoDrawing.line(p.position.add(0.006,0,0), tip.add(0.006,0,0), 0x8BCDEEFF, 0.55f);
                }
            }
        }
        if (dev.nexora.client.feature.FeatureManager.find("Fog").map(dev.nexora.client.feature.Feature::isEnabled).orElse(false)) renderFog(mc);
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
            double yTop = y + 0.018 + h;
            Vec3d a = new Vec3d(cell.x + 0.025, yTop, cell.z + 0.025);
            Vec3d b = new Vec3d(cell.x + 0.975, yTop, cell.z + 0.025);
            Vec3d c = new Vec3d(cell.x + 0.975, yTop, cell.z + 0.975);
            Vec3d d = new Vec3d(cell.x + 0.025, yTop, cell.z + 0.975);
            GizmoDrawing.quad(a, b, c, d, SNOW_STYLE);
        }
    }

    /** Soft, drifting world-space mist banks; sparse to keep iGPU cost low. */
    private static void renderFog(MinecraftClient mc) {
        double t = System.nanoTime() / 1_000_000_000.0;
        float density = FogFeature.density();
        int color = switch (FogFeature.getPreset()) {
            case SOFT -> 0x1CE5EDF4;
            case DENSE -> 0x28DCE5EF;
            case COLD -> 0x22D8EFF5;
            case DREAM -> 0x20EADFF5;
        };
        DrawStyle style = DrawStyle.filledAndStroked(color, 0.0f, 0x00FFFFFF);
        double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();
        for (int i = 0; i < 9; i++) {
            double phase = t * (0.12 + i * 0.009) + i * 1.73;
            double x = px + Math.cos(phase) * (5.0 + (i % 3) * 3.0);
            double z = pz + Math.sin(phase * 0.83) * (5.0 + (i % 4) * 2.4);
            double y = py - 1.2 + (i % 4) * 1.25 + Math.sin(phase * 0.6) * 0.32;
            double half = (3.2 + (i % 3) * 1.1) * density;
            GizmoDrawing.box(new Box(x-half, y-0.42, z-half, x+half, y+0.42, z+half), style);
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
