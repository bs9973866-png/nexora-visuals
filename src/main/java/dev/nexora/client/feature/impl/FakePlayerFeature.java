package dev.nexora.client.feature.impl;

import com.mojang.authlib.GameProfile;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import java.util.UUID;

/** Spawns a local-only dummy player for testing NEXRA visual modules. */
public final class FakePlayerFeature extends Feature {
    private static final int FAKE_ID = -1_923_741;
    private OtherClientPlayerEntity fake;
    private ClientWorld lastWorld;

    public FakePlayerFeature() {
        super("Fake Player", "Spawns a local-only dummy player for visual testing", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        if (lastWorld != client.world) {
            removeFake();
            lastWorld = client.world;
        }
        if (fake == null) {
            GameProfile profile = new GameProfile(UUID.nameUUIDFromBytes("NEXRA_LOCAL_DUMMY".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "NEXRA_DUMMY");
            fake = new OtherClientPlayerEntity(client.world, profile);
            fake.setCustomName(Text.literal("NEXRA DUMMY"));
            fake.setCustomNameVisible(true);
            fake.setId(FAKE_ID);
            client.world.addEntity(fake);
        }
        var direction = client.player.getRotationVec(1.0f);
        double x = client.player.getX() + direction.x * 2.0;
        double y = client.player.getY();
        double z = client.player.getZ() + direction.z * 2.0;
        fake.refreshPositionAndAngles(x, y, z, client.player.getYaw(), client.player.getPitch());
    }

    private void removeFake() {
        if (fake != null) {
            fake.discard();
            fake = null;
        }
    }

    @Override protected void onDisable() {
        removeFake();
        lastWorld = null;
    }
}
