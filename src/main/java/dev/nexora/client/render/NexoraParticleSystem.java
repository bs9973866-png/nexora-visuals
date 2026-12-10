package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** NEXORA-owned world-space particle simulation and 3D gizmo renderer. */
public final class NexoraParticleSystem {
 private static final List<WorldParticle> PARTICLES=new ArrayList<>();
 private static final DrawStyle[] STYLES={
  DrawStyle.stroked(0xEFB7A5FF,1.15f),DrawStyle.stroked(0xEFFFFFFF,0.8f),
  DrawStyle.stroked(0xE971D6C2,1.0f)
 };
 private static long seed=0x4E45584F52414CL;
 private static World activeWorld;
 private NexoraParticleSystem(){}
 public static void register(){WorldRenderEvents.AFTER_ENTITIES.register(context->render());}
 public static void tick(){
  MinecraftClient mc=MinecraftClient.getInstance();
  if(mc.world!=activeWorld){PARTICLES.clear();activeWorld=mc.world;}
  Iterator<WorldParticle> it=PARTICLES.iterator();
  while(it.hasNext()){
   WorldParticle p=it.next();p.position=p.position.add(p.velocity);
   p.velocity=p.velocity.multiply(0.985,0.985,0.985).add(0,-0.012,0);
   p.life--;if(p.life<=0)it.remove();
  }
 }
 public static void jumpBurst(){
  MinecraftClient mc=MinecraftClient.getInstance();if(mc.player==null||mc.world==null||!ClientConfig.customParticles)return;
  PlayerEntity player=mc.player;Vec3d origin=new Vec3d(player.getX(),player.getY(),player.getZ()).add(0,0.08,0);
  int count=Math.max(8,ClientConfig.particleDensity*36/100);
  for(int i=0;i<count;i++){
   double angle=Math.PI*2*i/count;double speed=0.035+random()*0.045;
   Vec3d velocity=new Vec3d(Math.cos(angle)*speed,0.025+random()*0.035,Math.sin(angle)*speed);
   add(new WorldParticle(origin.add(0.0,random()*0.12,0.0),velocity,24+(int)(random()*16),0.035+random()*0.025,(int)(random()*STYLES.length)));
  }
 }
 public static void ambientAccent(){
  MinecraftClient mc=MinecraftClient.getInstance();if(mc.player==null||mc.world==null||!ClientConfig.customParticles)return;
  Vec3d base=new Vec3d(mc.player.getX(),mc.player.getY(),mc.player.getZ()).add(0,0.4,0);double a=random()*Math.PI*2,r=0.6+random()*1.2;
  add(new WorldParticle(base.add(Math.cos(a)*r,random()*1.5,Math.sin(a)*r),
   new Vec3d(Math.cos(a)*0.003,0.012,Math.sin(a)*0.003),50,0.025,(int)(random()*STYLES.length)));
 }
 private static void add(WorldParticle p){int max=Math.max(20,ClientConfig.particleDensity*3);PARTICLES.add(p);while(PARTICLES.size()>max)PARTICLES.remove(0);}
 private static double random(){seed^=seed<<13;seed^=seed>>>7;seed^=seed<<17;return(seed>>>11)*0x1.0p-53;}
 private static void render(){
  MinecraftClient mc=MinecraftClient.getInstance();if(mc.world==null||mc.player==null||mc.world!=activeWorld||!ClientConfig.customParticles)return;
  Vec3d eye=new Vec3d(mc.player.getX(),mc.player.getY(),mc.player.getZ()).add(0,mc.player.getStandingEyeHeight(),0);
  for(WorldParticle p:PARTICLES){
   if(p.position.squaredDistanceTo(eye)>32*32)continue;
   double s=p.size;Box box=new Box(p.position.x-s,p.position.y-s,p.position.z-s,p.position.x+s,p.position.y+s,p.position.z+s);
   GizmoDrawing.box(box,STYLES[p.style]);
  }
 }
 private static final class WorldParticle{
  Vec3d position,velocity;int life,style;double size;
  WorldParticle(Vec3d p,Vec3d v,int l,double s,int st){position=p;velocity=v;life=l;size=s;style=st;}
 }
}
