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
import net.minecraft.world.World;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** NEXORA-owned particle simulation: jump FX, rain, snow, splashes and local snow cover. */
public final class NexoraParticleSystem {
    private static final List<WorldParticle> PARTICLES = new ArrayList<>();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();
    private static final List<RainRipple> RAIN_RIPPLES = new ArrayList<>();
    private static final Map<SnowCell, Float> SNOW_COVER = new ConcurrentHashMap<>();
    private static final Map<SnowCell, Float> WET_COVER = new ConcurrentHashMap<>();
    private static final DrawStyle[] ACCENT_STYLES = {
            DrawStyle.stroked(0xEFB7A5FF, 1.15f),
            DrawStyle.stroked(0xEFFFFFFF, 0.8f),
            DrawStyle.stroked(0xE971D6C2, 1.0f)
    };
    private static final DrawStyle SNOW_STYLE = DrawStyle.filledAndStroked(0xDDEFFFFF, 0.35f, 0xB8FFFFFF);
    private static final DrawStyle SNOW_SIDE_STYLE = DrawStyle.filledAndStroked(0xB8DDEBFA, 0.0f, 0x00FFFFFF);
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
            RAIN_RIPPLES.clear();
            SNOW_COVER.clear();
            WET_COVER.clear();
            activeWorld = mc.world;
        }
        if (mc.world == null || mc.player == null) return;

        Iterator<RainRipple> rippleIt = RAIN_RIPPLES.iterator();
        while (rippleIt.hasNext()) {
            RainRipple ripple = rippleIt.next();
            ripple.age++;
            ripple.radius += 0.018;
            if (ripple.age >= ripple.maxAge) rippleIt.remove();
        }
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
            if (p.kind == Kind.SPLASH) {
                p.velocity = p.velocity.multiply(0.965).add(0, -0.009, 0);
            }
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
        for (Vec3d impact : rainImpacts) {
            addWetness(impact);
            splash(impact);
            RAIN_RIPPLES.add(new RainRipple(impact.add(0, 0.012, 0), 0.035, 0, 24));
            if (RAIN_RIPPLES.size() > 40) RAIN_RIPPLES.remove(0);
        }
        compactSnowUnderPlayer(mc);
        if (weatherClock % 24 == 0) decayWetness();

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
        if (ClientConfig.fpsBoost) density = Math.min(density, 65);
        if (ClientConfig.particleOptimizer) density = Math.min(density, 42);
        int spawn = Math.max(2, density / (snow ? 16 : 9));
        if (storm) spawn = (int)(spawn * 1.55);
        if (ClientConfig.weatherLite) spawn = Math.max(1, (int)(spawn * 0.48));
        for (int i = 0; i < spawn; i++) spawnWeather(snow, storm);

        if (snow && weatherClock % 8 == 0) accumulateSnow();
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

    public static void fireflyPulse() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        double angle = random() * Math.PI * 2.0;
        double radius = 0.7 + random() * 1.5;
        Vec3d position = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()).add(Math.cos(angle) * radius, 0.35 + random() * 1.7, Math.sin(angle) * radius);
        Vec3d velocity = new Vec3d(-Math.sin(angle) * 0.004, 0.004 + random() * 0.004, Math.cos(angle) * 0.004);
        add(new WorldParticle(position, velocity, 70 + (int)(random() * 35), 0.03 + random() * 0.02,
                (int)(random() * ACCENT_STYLES.length), Kind.ACCENT));
    }

    public static void hitBurst(Vec3d origin) {
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI * 2.0 * i / 10.0;
            double speed = 0.025 + random() * 0.02;
            Vec3d velocity = new Vec3d(Math.cos(angle) * speed, 0.018 + random() * 0.025, Math.sin(angle) * speed);
            add(new WorldParticle(origin, velocity, 18 + (int)(random() * 10), 0.018 + random() * 0.012,
                    (int)(random() * ACCENT_STYLES.length), Kind.ACCENT));
        }
    }

    public static void cubePulse() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        double angle = random() * Math.PI * 2.0;
        double radius = 0.8 + random() * 1.6;
        Vec3d position = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()).add(Math.cos(angle) * radius, 0.25 + random() * 1.9, Math.sin(angle) * radius);
        Vec3d velocity = new Vec3d(-Math.sin(angle) * 0.006, 0.002 + random() * 0.004, Math.cos(angle) * 0.006);
        add(new WorldParticle(position, velocity, 90 + (int)(random() * 35), 0.055 + random() * 0.045,
                (int)(random() * ACCENT_STYLES.length), Kind.ACCENT));
    }

    public static void ambientWave() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        Vec3d origin = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()).add(0, 0.055, 0);
        JUMP_RINGS.add(new JumpRing(origin, 0.16, 0, 30));
        if (JUMP_RINGS.size() > 48) JUMP_RINGS.remove(0);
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
        // A short crown of ballistic droplets, plus a few low outward-running beads.
        int count = 7 + (int)(random() * 4);
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2.0 * i / count + random() * 0.18;
            double speed = 0.035 + random() * 0.055;
            Vec3d v = new Vec3d(Math.cos(a) * speed, 0.055 + random() * 0.075, Math.sin(a) * speed);
            add(new WorldParticle(at, v, 10 + (int)(random() * 7), 0.012 + random() * 0.012, 0, Kind.SPLASH));
        }
        for (int i = 0; i < 3; i++) {
            double a = random() * Math.PI * 2.0;
            Vec3d v = new Vec3d(Math.cos(a) * (0.045 + random() * 0.025), 0.012,
                    Math.sin(a) * (0.045 + random() * 0.025));
            add(new WorldParticle(at, v, 7 + (int)(random() * 4), 0.009, 0, Kind.SPLASH));
        }
    }

    private static void accumulateSnow() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();

        // Deposit compact drifting banks instead of unrelated half-block decals.
        // Overlapping radial deposits blend into one continuous, softly rolling blanket.
        int clusters = ClientConfig.weatherLite ? 2 : 4;
        for (int cluster = 0; cluster < clusters; cluster++) {
            int centerX = (int)Math.floor((px + (random() - 0.5) * 13.0) * 2.0);
            int centerZ = (int)Math.floor((pz + (random() - 0.5) * 13.0) * 2.0);
            float intensity = 0.018f + (float)random() * 0.014f;
            int reach = 2 + (int)(random() * 2.0);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double distance = Math.sqrt(dx * dx + dz * dz);
                    if (distance > reach + 0.25) continue;
                    int gx = centerX + dx, gz = centerZ + dz;
                    int bx = Math.floorDiv(gx, 2), bz = Math.floorDiv(gz, 2);
                    int top = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING, bx, bz);
                    BlockPos support = new BlockPos(bx, top - 1, bz);
                    var state = mc.world.getBlockState(support);
                    if (state.isAir() || !state.getFluidState().isEmpty()
                            || state.getCollisionShape(mc.world, support).isEmpty()) continue;
                    float falloff = (float)Math.max(0.12, 1.0 - distance / (reach + 0.65));
                    float growth = intensity * falloff * (0.78f + (float)random() * 0.44f);
                    SnowCell cell = new SnowCell(gx, gz);
                    SNOW_COVER.merge(cell, growth,
                            (oldDepth, add) -> Math.min(0.82f, oldDepth + add));
                }
            }
        }
    }

    private static void compactSnowUnderPlayer(MinecraftClient mc) {
        if (mc.player == null || !mc.player.isOnGround() || weatherClock % 4 != 0) return;
        int gx = (int)Math.floor(mc.player.getX() * 2.0);
        int gz = (int)Math.floor(mc.player.getZ() * 2.0);
        SnowCell cell = new SnowCell(gx, gz);
        Float depth = SNOW_COVER.get(cell);
        if (depth == null || depth <= 0.015f) return;
        int bx = (int)Math.floor(gx * 0.5), bz = (int)Math.floor(gz * 0.5);
        int baseY = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING, bx, bz);
        if (mc.player.getY() - baseY > depth + 0.18) return;
        // Foot pressure compresses the snow layer over time instead of leaving a rigid decal.
        float compressed = Math.max(0.012f, depth - 0.018f);
        SNOW_COVER.put(cell, compressed);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (dx == 0 && dz == 0) continue;
            SnowCell neighbor = new SnowCell(gx + dx, gz + dz);
            Float h = SNOW_COVER.get(neighbor);
            if (h != null && h > compressed + 0.035f)
                SNOW_COVER.put(neighbor, Math.max(compressed + 0.02f, h - 0.0025f));
        }
    }

    private static void addWetness(Vec3d impact) {
        int gx = (int)Math.floor(impact.x * 2.0);
        int gz = (int)Math.floor(impact.z * 2.0);
        SnowCell cell = new SnowCell(gx, gz);
        WET_COVER.merge(cell, 0.22f, (oldValue, add) -> Math.min(1.0f, oldValue + add));
        // Water spreads into nearby low spots, giving impacts a connected wet sheen.
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (dx == 0 && dz == 0) continue;
            SnowCell neighbor = new SnowCell(gx + dx, gz + dz);
            WET_COVER.merge(neighbor, 0.035f, (oldValue, add) -> Math.min(0.72f, oldValue + add));
        }
    }

    private static void decayWetness() {
        WET_COVER.replaceAll((cell, amount) -> Math.max(0.0f, amount - 0.0035f));
        WET_COVER.entrySet().removeIf(entry -> entry.getValue() <= 0.015f);
    }

    private static void renderWetGround(MinecraftClient mc) {
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        int minX = (px - 24) * 2, maxX = (px + 24) * 2;
        int minZ = (pz - 24) * 2, maxZ = (pz + 24) * 2;
        for (int gx = minX; gx <= maxX; gx++) for (int gz = minZ; gz <= maxZ; gz++) {
            Float wet = WET_COVER.get(new SnowCell(gx, gz));
            if (wet == null || wet < 0.035f) continue;
            double x = gx * 0.5, z = gz * 0.5;
            int baseY = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING, (int)Math.floor(x), (int)Math.floor(z));
            double y = baseY + 0.018;
            double inset = 0.025 + (1.0 - wet) * 0.07;
            float north = WET_COVER.getOrDefault(new SnowCell(gx, gz - 1), 0f);
            float south = WET_COVER.getOrDefault(new SnowCell(gx, gz + 1), 0f);
            float west = WET_COVER.getOrDefault(new SnowCell(gx - 1, gz), 0f);
            float east = WET_COVER.getOrDefault(new SnowCell(gx + 1, gz), 0f);
            double nInset = inset + Math.max(0, 0.12 - north * 0.12);
            double sInset = inset + Math.max(0, 0.12 - south * 0.12);
            double wInset = inset + Math.max(0, 0.12 - west * 0.12);
            double eInset = inset + Math.max(0, 0.12 - east * 0.12);
            // An octagonal pool silhouette avoids the checkerboard look of square wet decals.
            double cx = x + 0.25, cz = z + 0.25;
            double rx = Math.max(0.07, 0.25 - (wInset + eInset) * 0.5);
            double rz = Math.max(0.07, 0.25 - (nInset + sInset) * 0.5);
            Vec3d center = new Vec3d(cx, y, cz);
            Vec3d[] rim = new Vec3d[8];
            for (int i = 0; i < rim.length; i++) {
                double angle = Math.PI * 2.0 * i / rim.length;
                rim[i] = new Vec3d(cx + Math.cos(angle) * rx, y, cz + Math.sin(angle) * rz);
            }
            int alpha = (int)(24 + wet * 82);
            DrawStyle glass = DrawStyle.filledAndStroked((alpha << 24) | 0x003C7892, 0.0f, 0x00FFFFFF);
            for (int i = 0; i < rim.length; i++) {
                Vec3d next = rim[(i + 1) % rim.length];
                GizmoDrawing.quad(center, rim[i], next, center, glass);
            }
            // Layered, low-amplitude highlights make the wet film read as a reflective surface.
            double wave = Math.sin((weatherClock * 0.08) + gx * 0.71 + gz * 0.39) * 0.012;
            Vec3d waveA = new Vec3d(x + 0.08, y + 0.003, z + 0.18 + wave);
            Vec3d waveB = new Vec3d(x + 0.42, y + 0.003, z + 0.18 - wave);
            int waveAlpha = (int)(wet * 90);
            if (waveAlpha > 8) GizmoDrawing.line(waveA, waveB, (waveAlpha << 24) | 0x00C9F4FF, 0.8f);
            // Sparse moving specular streaks suggest a glossy water film without expensive shaders.
            long hash = (long)gx * 0x9E3779B97F4A7C15L ^ (long)gz * 0xC2B2AE3D27D4EB4FL;
            if ((hash & 3L) == 0L && wet > 0.16f) {
                double u = ((hash >>> 8) & 255) / 255.0;
                double v = ((hash >>> 16) & 255) / 255.0;
                Vec3d p0 = new Vec3d(x + 0.06 + u * 0.20, y + 0.002, z + 0.08 + v * 0.24);
                Vec3d p1 = p0.add(0.12 + wet * 0.08, 0.0, 0.012);
                int shine = (int)(45 + wet * 115) << 24 | 0x00E9FAFF;
                GizmoDrawing.line(p0, p1, shine, 1.1f);
            }
        }
    }

    private static void fadeSnow() {
        SNOW_COVER.replaceAll((cell, amount) -> Math.max(0.0f, amount - 0.0025f));
        SNOW_COVER.entrySet().removeIf(entry -> entry.getValue() <= 0.001f);
    }

    private static void trimSnowCover(int playerX, int playerZ) {
        SNOW_COVER.keySet().removeIf(cell -> {
            int dx = cell.x / 2 - playerX;
            int dz = cell.z / 2 - playerZ;
            return dx * dx + dz * dz > 64 * 64;
        });
    }

    /** Adds client-only snow slabs to vanilla's movement collision list. */
    public static void appendSnowCollisions(World world, Box sweptBox, List<VoxelShape> shapes) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || !world.getRegistryKey().equals(mc.world.getRegistryKey()) || !FeatureWeatherEnabled()) return;
        WeatherFeature.Weather weather = WeatherFeature.getWeather();
        if (weather != WeatherFeature.Weather.SNOW && weather != WeatherFeature.Weather.BLIZZARD) return;
        int minX = (int)Math.floor(sweptBox.minX * 2.0) - 1;
        int maxX = (int)Math.floor(sweptBox.maxX * 2.0) + 1;
        int minZ = (int)Math.floor(sweptBox.minZ * 2.0) - 1;
        int maxZ = (int)Math.floor(sweptBox.maxZ * 2.0) + 1;
        for (int gx = minX; gx <= maxX; gx++) for (int gz = minZ; gz <= maxZ; gz++) {
            Float depth = SNOW_COVER.get(new SnowCell(gx, gz));
            if (depth == null || depth < 0.012f) continue;
            double x = gx * 0.5, z = gz * 0.5;
            int baseY = world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                    (int)Math.floor(x), (int)Math.floor(z));
            Box snowBox = new Box(x, baseY, z, x + 0.5, baseY + depth, z + 0.5);
            if (sweptBox.intersects(snowBox)) shapes.add(VoxelShapes.cuboid(snowBox));
        }
    }

    private static float snowDepth(int gx, int gz) {
        return SNOW_COVER.getOrDefault(new SnowCell(gx, gz), 0.0f);
    }

    private static double snowTopY(MinecraftClient mc, int gx, int gz) {
        double x = gx * 0.5, z = gz * 0.5;
        int base = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                (int)Math.floor(x), (int)Math.floor(z));
        return base + snowDepth(gx, gz);
    }

    private static double smoothedSnowCorner(MinecraftClient mc, int gx, int gz) {
        // A wider weighted neighborhood removes hard half-block steps while retaining broad drifts.
        double center = snowTopY(mc, gx, gz) * 4.0;
        double cardinal = snowTopY(mc, gx - 1, gz) + snowTopY(mc, gx + 1, gz)
                + snowTopY(mc, gx, gz - 1) + snowTopY(mc, gx, gz + 1);
        double diagonal = snowTopY(mc, gx - 1, gz - 1) + snowTopY(mc, gx + 1, gz - 1)
                + snowTopY(mc, gx - 1, gz + 1) + snowTopY(mc, gx + 1, gz + 1);
        return (center + cardinal * 0.5 + diagonal * 0.25) / 7.0;
    }

    private static void add(WorldParticle p) {
        int max = Math.max(80, ClientConfig.particleDensity * 12);
        if (ClientConfig.fpsBoost) max = Math.min(max, 560);
        if (ClientConfig.particleOptimizer) max = Math.min(max, 320);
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
        for (RainRipple ripple : RAIN_RIPPLES) {
            double fade = 1.0 - (double)ripple.age / ripple.maxAge;
            int alpha = (int)(175 * Math.max(0.0, fade));
            for (int ring = 0; ring < 2; ring++) {
                double radius = ripple.radius * (ring == 0 ? 1.0 : 0.62);
                int ringAlpha = (int)(alpha * (ring == 0 ? 1.0 : 0.72));
                int color = (ringAlpha << 24) | (ring == 0 ? 0x00D9F5FF : 0x00FFFFFF);
                for (int i = 0; i < 18; i++) {
                    double a0 = Math.PI * 2.0 * i / 18.0;
                    double a1 = Math.PI * 2.0 * (i + 1) / 18.0;
                    Vec3d p0 = ripple.center.add(Math.cos(a0) * radius, 0, Math.sin(a0) * radius);
                    Vec3d p1 = ripple.center.add(Math.cos(a1) * radius, 0, Math.sin(a1) * radius);
                    GizmoDrawing.line(p0, p1, color, ring == 0 ? 1.0f : 0.65f);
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
                    Vec3d tail = p.position.add(p.velocity.multiply(-1.35));
                    GizmoDrawing.line(p.position, tail, 0xEAF4FFFF, 2.2f);
                    GizmoDrawing.line(p.position.add(0.012,0,0), tail.add(0.012,0,0), 0xA6D9F2FF, 1.0f);
                    GizmoDrawing.line(p.position.add(-0.010,0,0.004), tail.add(-0.010,0,0.004), 0x55FFFFFF, 0.65f);
                    double r = 0.009;
                    GizmoDrawing.box(new Box(p.position.x-r,p.position.y-r,p.position.z-r,
                            p.position.x+r,p.position.y+r,p.position.z+r), DrawStyle.filledAndStroked(0xDFFFFFFF,0.0f,0x00FFFFFF));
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
        WeatherFeature.Weather weather = WeatherFeature.getWeather();
        if (FeatureWeatherEnabled() && (weather == WeatherFeature.Weather.RAIN
                || weather == WeatherFeature.Weather.STORM)) renderWetGround(mc);
        if (FeatureWeatherEnabled() && (weather == WeatherFeature.Weather.SNOW
                || weather == WeatherFeature.Weather.BLIZZARD)) renderSnowCover(mc);
    }

    private static void renderSnowCover(MinecraftClient mc) {
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        int radius = ClientConfig.weatherLite ? 18 : 28;
        int minX = (px - radius) * 2, maxX = (px + radius) * 2;
        int minZ = (pz - radius) * 2, maxZ = (pz + radius) * 2;
        for (int gx = minX; gx <= maxX; gx++) for (int gz = minZ; gz <= maxZ; gz++) {
            Float depth = SNOW_COVER.get(new SnowCell(gx, gz));
            if (depth == null || depth < 0.008f) continue;
            double x0 = gx * 0.5, z0 = gz * 0.5;
            int baseY = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                    (int)Math.floor(x0), (int)Math.floor(z0));
            double y00 = smoothedSnowCorner(mc, gx, gz) + 0.012;
            double y10 = smoothedSnowCorner(mc, gx + 1, gz) + 0.012;
            double y11 = smoothedSnowCorner(mc, gx + 1, gz + 1) + 0.012;
            double y01 = smoothedSnowCorner(mc, gx, gz + 1) + 0.012;
            Vec3d a = new Vec3d(x0, y00, z0);
            Vec3d b = new Vec3d(x0 + 0.5, y10, z0);
            Vec3d c = new Vec3d(x0 + 0.5, y11, z0 + 0.5);
            Vec3d d = new Vec3d(x0, y01, z0 + 0.5);
            double crown = Math.min(0.14, depth * 0.24);
            long moundSeed = (long)gx * 0x9E3779B97F4A7C15L ^ (long)gz * 0xC2B2AE3D27D4EB4FL;
            crown *= 0.72 + ((moundSeed >>> 12) & 255) / 455.0;
            Vec3d center = new Vec3d(x0 + 0.25, (y00 + y10 + y11 + y01) * 0.25 + crown, z0 + 0.25);
            Vec3d ab = new Vec3d(x0 + 0.25, (y00 + y10) * 0.5 + crown * 0.42, z0);
            Vec3d bc = new Vec3d(x0 + 0.5, (y10 + y11) * 0.5 + crown * 0.42, z0 + 0.25);
            Vec3d cd = new Vec3d(x0 + 0.25, (y01 + y11) * 0.5 + crown * 0.42, z0 + 0.5);
            Vec3d da = new Vec3d(x0, (y00 + y01) * 0.5 + crown * 0.42, z0 + 0.25);
            GizmoDrawing.quad(a, ab, center, da, SNOW_STYLE);
            GizmoDrawing.quad(ab, b, bc, center, SNOW_STYLE);
            GizmoDrawing.quad(center, bc, c, cd, SNOW_STYLE);
            GizmoDrawing.quad(da, center, cd, d, SNOW_STYLE);
            // Fine crystalline ridges break up the otherwise uniform snow surface.
            long grain = (long)gx * 0x9E3779B97F4A7C15L ^ (long)gz * 0xC2B2AE3D27D4EB4FL;
            if ((grain & 7L) == 0L) {
                double fx = ((grain >>> 9) & 255) / 255.0;
                double fz = ((grain >>> 17) & 255) / 255.0;
                Vec3d glint = new Vec3d(x0 + 0.08 + fx * 0.25, (y00 + y10 + y11 + y01) * 0.25 + 0.006, z0 + 0.08 + fz * 0.25);
                GizmoDrawing.line(glint, glint.add(0.035, 0.002, 0.018), 0x66FFFFFF, 0.55f);
            }
            if (snowDepth(gx - 1, gz) + 0.015f < depth)
                GizmoDrawing.quad(new Vec3d(x0, baseY, z0), new Vec3d(x0, baseY, z0 + 0.5), d, a, SNOW_SIDE_STYLE);
            if (snowDepth(gx + 1, gz) + 0.015f < depth)
                GizmoDrawing.quad(new Vec3d(x0 + 0.5, baseY, z0 + 0.5), new Vec3d(x0 + 0.5, baseY, z0), b, c, SNOW_SIDE_STYLE);
            if (snowDepth(gx, gz - 1) + 0.015f < depth)
                GizmoDrawing.quad(new Vec3d(x0, baseY, z0), new Vec3d(x0 + 0.5, baseY, z0), b, a, SNOW_SIDE_STYLE);
            if (snowDepth(gx, gz + 1) + 0.015f < depth)
                GizmoDrawing.quad(new Vec3d(x0 + 0.5, baseY, z0 + 0.5), new Vec3d(x0, baseY, z0 + 0.5), d, c, SNOW_SIDE_STYLE);
        }
    }

    private static final class RainRipple {
        final Vec3d center; final int maxAge; double radius; int age;
        RainRipple(Vec3d center, double radius, int age, int maxAge) { this.center=center; this.radius=radius; this.age=age; this.maxAge=maxAge; }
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
