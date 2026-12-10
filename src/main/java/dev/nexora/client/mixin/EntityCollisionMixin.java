package dev.nexora.client.mixin;

import dev.nexora.client.render.NexoraParticleSystem;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** Adds local snow slabs to both client and integrated-server collision solving. */
@Mixin(Entity.class)
public abstract class EntityCollisionMixin {
    @Inject(method = "findCollisions", at = @At("RETURN"), cancellable = true)
    private static void nexora$addSnowCollision(Entity entity, World world, Box box,
                                                CallbackInfoReturnable<List<VoxelShape>> cir) {
        List<VoxelShape> shapes = new ArrayList<>(cir.getReturnValue());
        int originalSize = shapes.size();
        NexoraParticleSystem.appendSnowCollisions(world, box, shapes);
        if (shapes.size() != originalSize) cir.setReturnValue(shapes);
    }
}
