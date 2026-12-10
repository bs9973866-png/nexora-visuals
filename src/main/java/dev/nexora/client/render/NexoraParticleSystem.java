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
            DrawStyle.stroked(0xDDE6E8ED, 1.0f),
            DrawStyle.stroked(0xEFFFFFFF, 0.8f),
            DrawStyle.stroked(0xDDB8BDC8, 0.9f)
    };
    private static final DrawStyle SNOW_STYLE = DrawStyle.filledAndStroked(0xFFFDFEFF, 0.0f, 0xFFFDFEFF);
    private static final DrawStyle SNOW_SIDE_STYLE = DrawStyle.filledAndStroked(0xFFF7FAFF, 0.0f, 0xFFF7FAFF);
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
        trimWetness(mc.player.getBlockX(), mc.player.getBlockZ());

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
        int clusters = ClientConfig.weatherLite ? 3 : 6;
        for (int cluster = 0; cluster < clusters; cluster++) {
            int centerX = (int)Math.floor((px + (random() - 0.5) * 13.0) * 2.0);
            int centerZ = (int)Math.floor((pz + (random() - 0.5) * 13.0) * 2.0);
            float intensity = 0.012f + (float)random() * 0.009f;
            int reach = 4 + (int)(random() * 3.0);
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
                    float falloff = (float)Math.exp(-(distance * distance) / (reach * reach * 0.42));
                    float growth = intensity * falloff * (0.92f + (float)random() * 0.16f);
                    SnowCell cell = new SnowCell(gx, gz);
                    SNOW_COVER.merge(cell, growth,
                            (oldDepth, add) -> Math.min(0.72f, oldDepth + add));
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

    private static void trimWetness(int playerX, int playerZ) {
        WET_COVER.keySet().removeIf(cell -> {
            int dx = Math.floorDiv(cell.x, 2) - playerX;
            int dz = Math.floorDiv(cell.z, 2) - playerZ;
            return dx * dx + dz * dz > 64 * 64;
        });
    }

    private static void renderWetGround(MinecraftClient mc) {
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        // Iterate only wet cells; never scan a large empty square every rendered frame.
        for (var entry : WET_COVER.entrySet()) {
            SnowCell cell = entry.getKey();
            int bx = Math.floorDiv(cell.x, 2), bz = Math.floorDiv(cell.z, 2);
            if (Math.abs(bx - px) > 24 || Math.abs(bz - pz) > 24) continue;
            float wet = entry.getValue();
            if (wet < 0.035f) continue;
            double x = cell.x * 0.5, z = cell.z * 0.5;
            int baseY = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                    (int)Math.floor(x), (int)Math.floor(z));
            double y = baseY + 0.024;
            float north = WET_COVER.getOrDefault(new SnowCell(cell.x, cell.z - 1), 0f);
            float south = WET_COVER.getOrDefault(new SnowCell(cell.x, cell.z + 1), 0f);
            float west = WET_COVER.getOrDefault(new SnowCell(cell.x - 1, cell.z), 0f);
            float east = WET_COVER.getOrDefault(new SnowCell(cell.x + 1, cell.z), 0f);
            double inset = 0.012 + (1.0 - wet) * 0.035;
            double rx = Math.max(0.10, 0.25 - inset - Math.max(0, 0.10 - Math.min(north, south) * 0.10));
            double rz = Math.max(0.10, 0.25 - inset - Math.max(0, 0.10 - Math.min(west, east) * 0.10));
            double cx = x + 0.25, cz = z + 0.25;
            Vec3d center = new Vec3d(cx, y, cz);
            Vec3d[] rim = new Vec3d[12];
            for (int i = 0; i < rim.length; i++) {
                double angle = Math.PI * 2.0 * i / rim.length;
                double organic = 0.94 + 0.06 * Math.sin(angle * 3.0 + cell.x * 0.37 + cell.z * 0.19);
                rim[i] = new Vec3d(cx + Math.cos(angle) * rx * organic, y,
                        cz + Math.sin(angle) * rz * organic);
            }
            int alpha = (int)(34 + wet * 96);
            DrawStyle water = DrawStyle.filledAndStroked((alpha << 24) | 0x002B5268, 0.0f, 0x00FFFFFF);
            for (int i = 0; i < rim.length; i++) {
                GizmoDrawing.quad(center, rim[i], rim[(i + 1) % rim.length], center, water);
            }

            // Broken, moving specular glints read as reflections without a costly full-screen pass.
            double phase = weatherClock * 0.045 + cell.x * 0.31 + cell.z * 0.23;
            double wave = Math.sin(phase) * 0.008;
            Vec3d glintA = new Vec3d(x + 0.07, y + 0.003, z + 0.18 + wave);
            Vec3d glintB = new Vec3d(x + 0.43, y + 0.003, z + 0.18 - wave);
            int glintAlpha = (int)(wet * 90);
            if (glintAlpha > 8)
                GizmoDrawing.line(glintA, glintB, (glintAlpha << 24) | 0x00DDF7FF, 0.75f);
            long hash = (long)cell.x * 0x9E3779B97F4A7C15L
                    ^ (long)cell.z * 0xC2B2AE3D27D4EB4FL;
            if ((hash & 1L) == 0L && wet > 0.12f) {
                double u = ((hash >>> 8) & 255) / 255.0;
                double v = ((hash >>> 16) & 255) / 255.0;
                Vec3d p0 = new Vec3d(x + 0.06 + u * 0.20, y + 0.002,
                        z + 0.08 + v * 0.24);
                Vec3d p1 = p0.add(0.12 + wet * 0.08, 0.0, 0.012);
                int shine = (int)(55 + wet * 130) << 24 | 0x00F4FCFF;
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
        if (mc.world == null || !mc.isInSingleplayer() || !world.getRegistryKey().equals(mc.world.getRegistryKey()) || !FeatureWeatherEnabled()) return;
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
            double surface = (smoothedSnowCorner(mc, gx, gz)
                    + smoothedSnowCorner(mc, gx + 1, gz)
                    + smoothedSnowCorner(mc, gx + 1, gz + 1)
                    + smoothedSnowCorner(mc, gx, gz + 1)) * 0.25;
            double collisionHeight = Math.max(0.012, surface - baseY);
            Box snowBox = new Box(x, baseY, z, x + 0.5, baseY + collisionHeight, z + 0.5);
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
        // Smooth only across the same support surface; never interpolate snow through cliffs.
        double x = gx * 0.5, z = gz * 0.5;
        int base = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                (int)Math.floor(x), (int)Math.floor(z));
        double center = snowDepth(gx, gz) * 4.0;
        double cardinal = 0.0, diagonal = 0.0;
        int cardinalWeight = 0, diagonalWeight = 0;
        int[][] cardinals = {{-1,0},{1,0},{0,-1},{0,1}};
        for (int[] offset : cardinals) {
            int nx = gx + offset[0], nz = gz + offset[1];
            int neighborBase = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                    Math.floorDiv(nx, 2), Math.floorDiv(nz, 2));
            if (neighborBase == base) {
                cardinal += snowDepth(nx, nz);
                cardinalWeight++;
            }
        }
        int[][] diagonals = {{-1,-1},{1,-1},{-1,1},{1,1}};
        for (int[] offset : diagonals) {
            int nx = gx + offset[0], nz = gz + offset[1];
            int neighborBase = mc.world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                    Math.floorDiv(nx, 2), Math.floorDiv(nz, 2));
            if (neighborBase == base) {
                diagonal += snowDepth(nx, nz);
                diagonalWeight++;
            }
        }
        double weighted = center;
        double weights = 4.0;
        if (cardinalWeight > 0) { weighted += cardinal * (2.0 / cardinalWeight); weights += 2.0; }
        if (diagonalWeight > 0) { weighted += diagonal * (1.0 / diagonalWeight); weights += 1.0; }
        return base + weighted / weights;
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
            int color = (alpha << 24) | 0x00E6E8ED;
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
                case RAIN -> renderRainDrop(p, eye);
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
        // Wet ground remains visible after the rain stops and dries gradually.
        if (!WET_COVER.isEmpty()) renderWetGround(mc);
        if (!SNOW_COVER.isEmpty()) renderSnowCover(mc);
    }

    /** Draws rain as a translucent tapered water ribbon rather than a bright line particle. */
    private static void renderRainDrop(WorldParticle particle, Vec3d eye) {
        Vec3d fall = particle.velocity.normalize();
        Vec3d view = eye.subtract(particle.position).normalize();
        Vec3d side = fall.crossProduct(view);
        if (side.lengthSquared() < 1.0E-7) side = new Vec3d(1, 0, 0);
        side = side.normalize().multiply(0.0038);
        Vec3d tail = particle.position.subtract(fall.multiply(0.19));
        Vec3d head = particle.position.add(fall.multiply(0.018));
        Vec3d a = tail.subtract(side);
        Vec3d b = tail.add(side);
        Vec3d c = head.add(side.multiply(0.52));
        Vec3d d = head.subtract(side.multiply(0.52));
        DrawStyle water = DrawStyle.filledAndStroked(0x789BD9EC, 0.0f, 0x00FFFFFF);
        GizmoDrawing.quad(a, b, c, d, water);
        GizmoDrawing.line(head, tail.add(side.multiply(0.18)), 0x9EDDF7FF, 0.65f);
    }

    private static void renderSnowCover(MinecraftClient mc) {
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        int radius = ClientConfig.weatherLite ? 18 : 28;
        // Visit actual deposits only. A square scan here used to perform thousands of
        // empty lookups and repeated heightmap queries every rendered frame.
        for (var entry : SNOW_COVER.entrySet()) {
            SnowCell cell = entry.getKey();
            int gx = cell.x, gz = cell.z;
            if (Math.abs(Math.floorDiv(gx, 2) - px) > radius
                    || Math.abs(Math.floorDiv(gz, 2) - pz) > radius) continue;
            float depth = entry.getValue();
            if (depth < 0.008f) continue;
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
            double crown = Math.min(0.075, depth * 0.12);
            long moundSeed = (long)gx * 0x9E3779B97F4A7C15L
                    ^ (long)gz * 0xC2B2AE3D27D4EB4FL;
            crown *= 0.88 + ((moundSeed >>> 12) & 255) / 637.5;
            Vec3d center = new Vec3d(x0 + 0.25,
                    (y00 + y10 + y11 + y01) * 0.25 + crown, z0 + 0.25);
            Vec3d ab = new Vec3d(x0 + 0.25, (y00 + y10) * 0.5 + crown * 0.42, z0);
            Vec3d bc = new Vec3d(x0 + 0.5, (y10 + y11) * 0.5 + crown * 0.42, z0 + 0.25);
            Vec3d cd = new Vec3d(x0 + 0.25, (y01 + y11) * 0.5 + crown * 0.42, z0 + 0.5);
            Vec3d da = new Vec3d(x0, (y00 + y01) * 0.5 + crown * 0.42, z0 + 0.25);
            GizmoDrawing.quad(a, ab, center, da, SNOW_STYLE);
            GizmoDrawing.quad(ab, b, bc, center, SNOW_STYLE);
            GizmoDrawing.quad(center, bc, c, cd, SNOW_STYLE);
            GizmoDrawing.quad(da, center, cd, d, SNOW_STYLE);
            // Soft, sparse crystalline highlights add volume without a tiled checkerboard.
            if ((moundSeed & 15L) == 0L) {
                double fx = ((moundSeed >>> 9) & 255) / 255.0;
                double fz = ((moundSeed >>> 17) & 255) / 255.0;
                Vec3d glint = new Vec3d(x0 + 0.08 + fx * 0.25,
                        (y00 + y10 + y11 + y01) * 0.25 + crown * 0.72, z0 + 0.08 + fz * 0.25);
                GizmoDrawing.line(glint, glint.add(0.035, 0.002, 0.018), 0x44FFFFFF, 0.45f);
            }
            if (snowDepth(gx - 1, gz) < 0.008f)
                GizmoDrawing.quad(new Vec3d(x0, baseY, z0), new Vec3d(x0, baseY, z0 + 0.5), d, a, SNOW_SIDE_STYLE);
            if (snowDepth(gx + 1, gz) < 0.008f)
                GizmoDrawing.quad(new Vec3d(x0 + 0.5, baseY, z0 + 0.5), new Vec3d(x0 + 0.5, baseY, z0), b, c, SNOW_SIDE_STYLE);
            if (snowDepth(gx, gz - 1) < 0.008f)
                GizmoDrawing.quad(new Vec3d(x0, baseY, z0), new Vec3d(x0 + 0.5, baseY, z0), b, a, SNOW_SIDE_STYLE);
            if (snowDepth(gx, gz + 1) < 0.008f)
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
