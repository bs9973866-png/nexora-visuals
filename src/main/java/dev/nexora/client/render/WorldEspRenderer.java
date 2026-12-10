package dev.nexora.client.render;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.List;

/** Cached world-space ESP and tracers, updated outside the render loop. */
public final class WorldEspRenderer {
 private static final int MAX_TARGETS=32;
 
 private static final int REFRESH_INTERVAL_TICKS=5;
 private static final DrawStyle BOX_STYLE=DrawStyle.stroked(0xEFFFFFFF,1.35f);
 private static final DrawStyle TARGET_STYLE=DrawStyle.stroked(0xFFFF7D9B,1.8f);
 private static final List<LivingEntity> CACHED_ENTITIES=new ArrayList<>(MAX_TARGETS);
 private static ClientWorld cachedWorld;
 private static int ticksUntilRefresh;
 private WorldEspRenderer(){}
 public static void register(){ClientTickEvents.END_CLIENT_TICK.register(WorldEspRenderer::refreshCache);WorldRenderEvents.AFTER_ENTITIES.register(context->render());}
 private static boolean enabled(String name){return FeatureManager.find(name).map(Feature::isEnabled).orElse(false);}
 private static boolean isEnabled(){return FeatureManager.find("Target ESP").map(Feature::isEnabled).orElse(ClientConfig.targetEspEnabled);}
 private static void refreshCache(MinecraftClient client){
  if(client.world!=cachedWorld){cachedWorld=client.world;CACHED_ENTITIES.clear();ticksUntilRefresh=0;}
  if((!isEnabled()&&!enabled("Tracers")&&!enabled("Entity Distance"))||client.world==null||client.player==null){CACHED_ENTITIES.clear();ticksUntilRefresh=0;return;}
  int refreshInterval=dev.nexora.client.config.ClientConfig.espOptimizer?9:dev.nexora.client.config.ClientConfig.fpsBoost?7:REFRESH_INTERVAL_TICKS;
  if(++ticksUntilRefresh<refreshInterval)return;ticksUntilRefresh=0;CACHED_ENTITIES.clear();
  var player=client.player;double searchRadius=ClientConfig.targetEspRange;\n  if(ClientConfig.espOptimizer)searchRadius=Math.min(searchRadius,14.0);\n  var box=player.getBoundingBox().expand(searchRadius);\n  double searchRadiusSquared=searchRadius*searchRadius;
  int entityBudget=dev.nexora.client.config.ClientConfig.espOptimizer?8:dev.nexora.client.config.ClientConfig.fpsBoost?14:MAX_TARGETS;
  if(dev.nexora.client.config.ClientConfig.espOptimizer)box=player.getBoundingBox().expand(14);
  for(var entity:client.world.getOtherEntities(player,box,e->e instanceof LivingEntity l&&l.isAlive())){
   if(!(entity instanceof LivingEntity living)||living.squaredDistanceTo(player)>searchRadiusSquared)continue;
   CACHED_ENTITIES.add(living);if(CACHED_ENTITIES.size()>=entityBudget)break;
  }
 }
 private static void render(){
  MinecraftClient client=MinecraftClient.getInstance();
  if(client.world==null||client.player==null||CACHED_ENTITIES.isEmpty())return;
  boolean esp=isEnabled(),tracers=enabled("Tracers"),highlight=enabled("Target Highlight");
  if(!esp&&!tracers)return;
  Vec3d eye=client.player.getEyePos();\n  DrawStyle boxStyle=DrawStyle.stroked(0xEFFFFFFF,ClientConfig.targetEspThickness);
  var hit=client.crosshairTarget instanceof EntityHitResult entityHit?entityHit.getEntity():null;
  for(LivingEntity living:CACHED_ENTITIES){
   if(!living.isAlive())continue;
   boolean target=living==hit;
   if(esp)GizmoDrawing.box(living.getBoundingBox().expand(0.025),target&&highlight?TARGET_STYLE:boxStyle);
   if(tracers)GizmoDrawing.line(eye,living.getBoundingBox().getCenter(),target?0xFFFF7D9B:0xAAB7A5FF,target?ClientConfig.targetEspThickness+0.3f:ClientConfig.targetEspThickness);
  }
 }
}
