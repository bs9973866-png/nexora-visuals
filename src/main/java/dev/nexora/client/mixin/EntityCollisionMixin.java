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

/** Adds the local accumulated snow to the normal entity collision solver. */
@Mixin(Entity.class)
public abstract class EntityCollisionMixin {
    @Inject(method = "findCollisions", at = @At("RETURN"), cancellable = true)
    private static void nexora$addSnowCollision(Entity entity, World world, Box box,
                                                CallbackInfoReturnable<List<VoxelShape>> cir) {
        if (world.isClient()() && !cir.getReturnValue().isEmpty()) {
            List<VoxelShape> shapes = new ArrayList<>(cir.getReturnValue());
            NexoraParticleSystem.appendSnowCollisions(world, box, shapes);
            cir.setReturnValue(shapes);
        } else if (world.isClient()) {
            List<VoxelShape> shapes = new ArrayList<>();
            NexoraParticleSystem.appendSnowCollisions(world, box, shapes);
            if (!shapes.isEmpty()) cir.setReturnValue(shapes);
        }
    }
}
