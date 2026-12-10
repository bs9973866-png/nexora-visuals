package dev.nexora.client.render;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.speech.NexraSpeechBubbleManager;
import dev.nexora.client.lyrics.NexraLyricsManager;
import dev.nexora.client.events.NexraEventManager;
import dev.nexora.client.feature.impl.WeatherFeature;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import java.util.ArrayDeque;
import java.util.Deque;
/** Compact, independently toggleable NEXRA HUD utilities. */
public final class NexoraOverlayModules {
 private static final Deque<Integer> FPS_HISTORY=new ArrayDeque<>();private static int historyClock;
 private NexoraOverlayModules(){}
 public static void register(){HudRenderCallback.EVENT.register((ctx,tick)->render(ctx));}
 private static boolean on(String n){return FeatureManager.find(n).map(Feature::isEnabled).orElse(false);}
 private static void render(DrawContext c){
  MinecraftClient mc=MinecraftClient.getInstance();if(mc.player==null||mc.world==null||mc.options.hudHidden)return;
  int sw=c.getScaledWindowWidth(),sh=c.getScaledWindowHeight();
  if(on("Custom Crosshair")){int x=sw/2,y=sh/2,col=on("Hit Color")&&mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult?0xFFFF6B8D:0xFFE7DFFF;c.fill(x-7,y-1,x-3,y+1,col);c.fill(x+3,y-1,x+7,y+1,col);c.fill(x-1,y-7,x+1,y-3,col);c.fill(x-1,y+3,x+1,y+7,col);}
  int y=sh-112;
  if(on("Keystrokes")){int x=sw/2-38;key(c,"W",x+26,y,mc.options.forwardKey.isPressed());key(c,"A",x,y+27,mc.options.leftKey.isPressed());key(c,"S",x+26,y+27,mc.options.backKey.isPressed());key(c,"D",x+52,y+27,mc.options.rightKey.isPressed());key(c,"JUMP",x,y+54,mc.options.jumpKey.isPressed(),78);}
  if(on("Armor Status"))panel(c,12,sh-37,"ARMOR  "+mc.player.getArmor());
  if(on("Saturation")){float sat=mc.player.getHungerManager().getSaturationLevel();float food=mc.player.getHungerManager().getFoodLevel();panel(c,12,sh-133,String.format(java.util.Locale.ROOT,"SATURATION  %.1f  ·  FOOD %d",sat,(int)food));}
  if(on("Potion Status"))panel(c,12,sh-61,"EFFECTS  "+mc.player.getStatusEffects().size());
  if(on("Direction HUD")){float yaw=MathHelper.wrapDegrees(mc.player.getYaw());String dir=yaw>=-45&&yaw<45?"SOUTH":yaw>=45&&yaw<135?"WEST":yaw>=-135&&yaw< -45?"EAST":"NORTH";panel(c,sw/2-43,sh-29,dir+"  "+Math.round(yaw)+"°");}
  if(on("Ping HUD")&&mc.getNetworkHandler()!=null){var e=mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());if(e!=null)panel(c,12,sh-85,"PING  "+e.getLatency()+" ms");}
  if(on("Clock HUD")){long t=Math.floorMod(mc.world.getTimeOfDay(),24000L);int h=(int)(t/1000+6)%24,m=(int)((t%1000)*60/1000);panel(c,sw-112,12,String.format("%02d:%02d  DAY %d",h,m,mc.world.getTimeOfDay()/24000+1));}
  if(on("Biome HUD")){String b=mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k->k.getValue().getPath().replace('_',' ').toUpperCase()).orElse("UNKNOWN");panel(c,12,12,"BIOME  "+b);}
  if(on("Totem Counter")){int n=0;for(int i=0;i<mc.player.getInventory().size();i++){var st=mc.player.getInventory().getStack(i);if(st.isOf(Items.TOTEM_OF_UNDYING))n+=st.getCount();}panel(c,12,sh-109,"TOTEMS  "+n);}
  if(on("Item Durability")){var st=mc.player.getMainHandStack();if(st.isDamageable()){int p=Math.round((st.getMaxDamage()-st.getDamage())*100f/st.getMaxDamage());panel(c,sw-145,sh-36,"DURABILITY  "+p+"%");}}
  if(on("Weather HUD"))panel(c,sw-150,38,"NEXRA  "+WeatherFeature.getWeather().name());
  if(on("Entity Distance")){
   var nearby=mc.world.getOtherEntities(mc.player,mc.player.getBoundingBox().expand(20),
      e->e instanceof net.minecraft.entity.LivingEntity living&&living.isAlive()).stream()
      .sorted(java.util.Comparator.comparingDouble(e->e.squaredDistanceTo(mc.player))).limit(3).toList();
   int row=62;
   for(var entity:nearby){String label=on("Streamer Mode")&&entity instanceof net.minecraft.entity.player.PlayerEntity?"PLAYER":entity.getName().getString();panel(c,sw-142,row,label+"  "+String.format("%.1fm",Math.sqrt(entity.squaredDistanceTo(mc.player))));row+=23;}
  }
  if(on("Low Health Alert")&&mc.player.getHealth()<=6f){c.fill(0,0,sw,3,0xDFFF465F);c.fill(0,sh-3,sw,sh,0xDFFF465F);c.fill(0,0,3,sh,0xDFFF465F);c.fill(sw-3,0,sw,sh,0xDFFF465F);panel(c,sw/2-53,sh/2+25,"LOW HEALTH");}
  if(on("FPS Graph"))fpsGraph(c,sw-112,sh-66,100,48,mc);
  if(on("Heal Helper")&&mc.player.getHealth()<=8f){int healing=0;for(int i=0;i<mc.player.getInventory().size();i++){var st=mc.player.getInventory().getStack(i);if(st.isOf(Items.GOLDEN_APPLE)||st.isOf(Items.ENCHANTED_GOLDEN_APPLE))healing+=st.getCount();}panel(c,sw/2-82,sh-54,"LOW HP  ·  GOLDEN APPLES "+healing);}
  if(on("TNT Timer")){var tnts=mc.world.getOtherEntities(mc.player,mc.player.getBoundingBox().expand(32),e->e instanceof net.minecraft.entity.TntEntity).stream().filter(net.minecraft.entity.TntEntity.class::isInstance).map(net.minecraft.entity.TntEntity.class::cast).sorted(java.util.Comparator.comparingDouble(e->e.squaredDistanceTo(mc.player))).limit(3).toList();int row=sh-94;for(var tnt:tnts){panel(c,sw-132,row,"TNT  "+String.format(java.util.Locale.ROOT,"%.1fs",Math.max(0,tnt.getFuse())/20.0)+"  ·  "+String.format(java.util.Locale.ROOT,"%.1fm",Math.sqrt(tnt.squaredDistanceTo(mc.player))));row+=23;}}
  if(on("Hit Range")&&mc.crosshairTarget!=null){double range=mc.player.getEyePos().distanceTo(mc.crosshairTarget.getPos());panel(c,sw/2-48,sh-31,"RANGE  "+String.format(java.util.Locale.ROOT,"%.2fm",range));}
  if(on("Block Overlay")&&mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult blockHit){var pos=blockHit.getBlockPos();var state=mc.world.getBlockState(pos);panel(c,sw/2-105,sh-58,state.getBlock().getName().getString()+"  ·  "+pos.getX()+" "+pos.getY()+" "+pos.getZ());}
  if(on("Potion Highlight")){int row=46;for(var effect:mc.player.getStatusEffects().stream().limit(5).toList()){int ticks=Math.max(0,effect.getDuration());String name=effect.getEffectType().value().getName().getString();String level=effect.getAmplifier()>0?" "+(effect.getAmplifier()+1):"";panel(c,sw-170,row,name+level+"  ·  "+String.format(java.util.Locale.ROOT,"%d:%02d",ticks/1200,(ticks/20)%60));row+=23;}}
  if(on("Armor Durability Tag")){net.minecraft.entity.EquipmentSlot[] slots={net.minecraft.entity.EquipmentSlot.HEAD,net.minecraft.entity.EquipmentSlot.CHEST,net.minecraft.entity.EquipmentSlot.LEGS,net.minecraft.entity.EquipmentSlot.FEET};String[] labels={"H","C","L","B"};StringBuilder armor=new StringBuilder("ARMOR  ");for(int i=0;i<slots.length;i++){var st=mc.player.getEquippedStack(slots[i]);String value=st.isEmpty()||!st.isDamageable()?"—":Math.round(100f*(st.getMaxDamage()-st.getDamage())/st.getMaxDamage())+"%";armor.append(labels[i]).append(" ").append(value).append(i==slots.length-1?"":"   ");}panel(c,sw/2-95,sh-56,armor.toString());}
  if(on("Cooldowns")){int percent=Math.round(mc.player.getAttackCooldownProgress(0.0f)*100f);panel(c,sw/2-48,sh-82,"ATTACK  "+percent+"%");}
  if(on("Hit Counter"))panel(c,sw/2-44,sh-108,"HITS  "+dev.nexora.client.feature.impl.HitCounterFeature.getCount());
  if(on("PvP Safe")&&mc.player.getHealth()<=10f){long nearby=mc.world.getPlayers().stream().filter(p->p!=mc.player&&p.isAlive()&&p.squaredDistanceTo(mc.player)<=256.0).count();if(nearby>0)panel(c,sw/2-105,sh-132,"PVP ALERT  ·  "+nearby+" PLAYER(S) NEARBY");}
  if(on("Trap Timer")&&dev.nexora.client.feature.impl.TrapTimerFeature.getTrappedTicks()>0){int ticks=dev.nexora.client.feature.impl.TrapTimerFeature.getTrappedTicks();panel(c,sw/2-60,sh/2+48,"TRAPPED  "+String.format(java.util.Locale.ROOT,"%.1fs",ticks/20.0));}
  if(on("Globals")){String dimension=mc.world.getRegistryKey().getValue().getPath().toUpperCase(java.util.Locale.ROOT);String biome=mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k->k.getValue().getPath().replace("_"," ").toUpperCase(java.util.Locale.ROOT)).orElse("UNKNOWN");int players=mc.world.getPlayers().size();panel(c,12,sh-190,"GLOBALS  ·  "+dimension);panel(c,12,sh-166,"XYZ  "+mc.player.getBlockX()+" / "+mc.player.getBlockY()+" / "+mc.player.getBlockZ());panel(c,12,sh-142,"BIOME  "+biome+"  ·  PLAYERS  "+players);}
  if(on("Scoreboard")){int x=sw-154,sy=12;String user=mc.player.getName().getString();String dim=mc.world.getRegistryKey().getValue().getPath().toUpperCase(java.util.Locale.ROOT);String coords=mc.player.getBlockX()+" "+mc.player.getBlockY()+" "+mc.player.getBlockZ();int ping=mc.getCurrentServerEntry()==null?-1:(int)mc.getCurrentServerEntry().ping;panel(c,x,sy,"NEXRA  ·  STATUS");panel(c,x,sy+24,"PLAYER  "+user);panel(c,x,sy+48,"WORLD  "+dim);panel(c,x,sy+72,"POS  "+coords);panel(c,x,sy+96,"FPS  "+mc.getCurrentFps()+"  ·  PING  "+(ping<0?"—":ping+"ms"));}
  if(on("Item Helper")){var stack=mc.player.getMainHandStack();if(!stack.isEmpty()){String durability=stack.isDamageable()?Math.round(100f*(stack.getMaxDamage()-stack.getDamage())/stack.getMaxDamage())+"% DURABILITY":"NO DURABILITY";panel(c,12,sh-62,stack.getName().getString()+"  ×"+stack.getCount()+"  ·  "+durability);}}
  if(on("Shulker Preview")){var container=mc.player.getMainHandStack().get(net.minecraft.component.DataComponentTypes.CONTAINER);if(container!=null){panel(c,12,sh-162,"CONTAINER PREVIEW");int row=sh-136;int shown=0;for(var item:container.iterateNonEmptyCopy()){if(shown++>=5)break;panel(c,12,row,item.getName().getString()+"  ×"+item.getCount());row+=23;}}}
  if(on("Fast EXP")){int level=mc.player.experienceLevel;int progress=Math.round(mc.player.experienceProgress*100f);panel(c,sw/2-55,sh-30,"XP  "+level+"  ·  "+progress+"%");}
  if(on("Aspect Ratio")){float current=(float)sw/sh;float target=16f/9f;if(current>target){int visible=(int)(sh*target);int bar=(sw-visible)/2;c.fill(0,0,bar,sh,0xFF000000);c.fill(sw-bar,0,sw,sh,0xFF000000);}else if(current<target){int visible=(int)(sw/target);int bar=(sh-visible)/2;c.fill(0,0,sw,bar,0xFF000000);c.fill(0,sh-bar,sw,sh,0xFF000000);}}
  NexraSpeechBubbleManager.render(c);
  NexraLyricsManager.render(c);
  NexraEventManager.render(c);
  if(on("Protect")){int totems=0;for(int i=0;i<mc.player.getInventory().size();i++){var st=mc.player.getInventory().getStack(i);if(st.isOf(Items.TOTEM_OF_UNDYING))totems+=st.getCount();}float hp=mc.player.getHealth();String alert=hp<=8f?"  ·  LOW HP":" ";panel(c,12,12,"PROTECT  ·  HP "+Math.round(hp)+"  ·  ARMOR "+mc.player.getArmor()+"  ·  TOTEMS "+totems+alert);}
  if(on("Inventory Manager")){int empty=0,stacks=0;for(int i=0;i<mc.player.getInventory().size();i++){var st=mc.player.getInventory().getStack(i);if(st.isEmpty())empty++;else stacks++;}String off=mc.player.getOffHandStack().isEmpty()?"EMPTY":mc.player.getOffHandStack().getName().getString();panel(c,12,sh-88,"INVENTORY  ·  "+stacks+" STACKS  ·  "+empty+" FREE SLOTS");panel(c,12,sh-64,"OFFHAND  ·  "+off);}
 }
 private static void fpsGraph(DrawContext c,int x,int y,int w,int h,MinecraftClient mc){if(++historyClock%3==0){FPS_HISTORY.addLast(mc.getCurrentFps());while(FPS_HISTORY.size()>w/2)FPS_HISTORY.removeFirst();}UiDraw.rounded(c,x-6,y-6,w+12,h+12,7,0xB9211438);int i=0;for(int fps:FPS_HISTORY){int bh=Math.max(2,Math.min(h,(int)(fps/240f*h)));c.fill(x+i*2,y+h-bh,x+i*2+1,y+h,0xFFB7A5FF);i++;}c.drawText(mc.textRenderer,NexoraText.of("FPS "+mc.getCurrentFps()),x,y-3,0xFFFFFFFF,false);}
 private static void panel(DrawContext c,int x,int y,String s){int w=MinecraftClient.getInstance().textRenderer.getWidth(s)+18;UiDraw.rounded(c,x,y,w,20,7,0xD9211438);c.drawText(MinecraftClient.getInstance().textRenderer,NexoraText.of(s),x+9,y+6,0xFFF0EEFA,false);}
 private static void key(DrawContext c,String s,int x,int y,boolean down){key(c,s,x,y,down,24);}
 private static void key(DrawContext c,String s,int x,int y,boolean down,int w){UiDraw.rounded(c,x,y,w,23,6,down?0xFFB7A5FF:0xD92B1D46);int tw=MinecraftClient.getInstance().textRenderer.getWidth(s);c.drawText(MinecraftClient.getInstance().textRenderer,NexoraText.of(s),x+(w-tw)/2,y+7,down?0xFF21113F:0xFFE8E8F0,false);}
}
