package dev.nexora.client.feature.impl;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.particle.ParticleTypes;
public final class ChamParticlesFeature extends Feature {
 private int ticks;
 public ChamParticlesFeature(){super("ChamParticles","Subtle client-side particle accents around the player",FeatureCategory.VISUALS,false);}
 public void tick(){
  if(!isEnabled()||++ticks%8!=0)return;
  var client=net.minecraft.client.MinecraftClient.getInstance();
  if(client.world==null||client.player==null)return;
  var player=client.player;
  double angle=client.world.random.nextDouble()*Math.PI*2.0;
  double radius=0.65+client.world.random.nextDouble()*0.55;
  client.particleManager.addParticle(ParticleTypes.END_ROD,
   player.getX()+Math.cos(angle)*radius,
   player.getY()+0.15+client.world.random.nextDouble()*1.5,
   player.getZ()+Math.sin(angle)*radius,0.0,0.012,0.0);
 }
}
