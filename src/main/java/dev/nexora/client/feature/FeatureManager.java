package dev.nexora.client.feature;
import dev.nexora.client.feature.impl.*;
import java.util.*;
import dev.nexora.client.config.ClientConfig;
public final class FeatureManager {
 private static final List<Feature> FEATURES=new ArrayList<>();
 private static boolean initialized;
 private FeatureManager(){}
 public static void initialize(){
  if(initialized)return;
  FEATURES.add(new HudFeature());FEATURES.add(new TargetInfoFeature());FEATURES.add(new TargetEspFeature());
  FEATURES.add(new CoordinatesFeature());FEATURES.add(new FpsFeature());FEATURES.add(new WatermarkFeature());
  FEATURES.add(new DynamicIslandFeature());FEATURES.add(new ChamParticlesFeature());FEATURES.add(new JumpCirclesFeature());
  FEATURES.add(new SwingAnimationFeature());FEATURES.add(new FogFeature());FEATURES.add(new WeatherFeature());FEATURES.add(new WorldTweaksFeature());
  FEATURES.add(new ViewModelFeature());FEATURES.add(new PostFxFeature());FEATURES.add(new SyncAnimationsFeature());
  FEATURES.add(new KeystrokesFeature());FEATURES.add(new PotionStatusFeature());FEATURES.add(new ArmorStatusFeature());
  FEATURES.add(new DirectionFeature());FEATURES.add(new CustomCrosshairFeature());
  FEATURES.add(new UtilityFeature("Ping HUD","Live server latency display",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("FPS Graph","Rolling frame-rate history graph",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Clock HUD","In-game time and day counter",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Biome HUD","Current biome name",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Totem Counter","Count totems in inventory",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Item Durability","Held item durability percentage",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Low Health Alert","Screen-edge warning at critical health",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Weather HUD","NEXRA weather mode indicator",FeatureCategory.HUD));
  FEATURES.add(new UtilityFeature("Tracers","Depth-aware lines to nearby living entities",FeatureCategory.RENDER));
  FEATURES.add(new UtilityFeature("Entity Distance","Distance labels for nearby entities",FeatureCategory.RENDER));
  FEATURES.add(new NexraNameTagFeature());
  FEATURES.add(new NexraMarkersFeature());
  FEATURES.add(new UtilityFeature("World Lines","Lines from the player to saved NEXRA waypoints",FeatureCategory.RENDER));
  FEATURES.add(new NexraCapeFeature());
  FEATURES.add(new UtilityFeature("Target Highlight","Emphasize entity under crosshair",FeatureCategory.COMBAT));
  FEATURES.add(new OptimizationFeature("FPS Boost","Снижает внутреннюю нагрузку NEXRA и частоту тяжёлых обновлений",OptimizationFeature.Mode.FPS));
  FEATURES.add(new OptimizationFeature("Particle Optimizer","Адаптивный лимит погоды, снега и визуальных частиц",OptimizationFeature.Mode.PARTICLES));
  FEATURES.add(new OptimizationFeature("ESP Optimizer","Кэширование и уменьшение радиуса ESP для стабильного FPS",OptimizationFeature.Mode.ESP));
  FEATURES.add(new OptimizationFeature("Weather Lite","Снижает плотность осадков и детализацию снежного покрова",OptimizationFeature.Mode.WEATHER));
  FEATURES.add(new OptimizationFeature("HUD Motion Reduction","Убирает необязательную анимацию интерфейса",OptimizationFeature.Mode.HUD));
  FEATURES.add(new AutoSprintFeature());
  FEATURES.add(new GammaFeature());
  FEATURES.add(new ZoomFeature());
  FEATURES.add(new ArmorNotifierFeature());
  FEATURES.add(new QuickRespawnFeature());
  FEATURES.add(new AutoEatFeature());
  FEATURES.add(new AutoSwapFeature());
  FEATURES.add(new HealHelperFeature());
  FEATURES.add(new TntTimerFeature());
  FEATURES.add(new HitRangeFeature());
  FEATURES.add(new PotionHighlightFeature());
  FEATURES.add(new ArmorDurabilityTagFeature());
  FEATURES.add(new EffectRemindFeature());
  FEATURES.add(new CooldownsFeature());
  FEATURES.add(new HitCounterFeature());
  FEATURES.add(new NoFluidsFeature());
  FEATURES.add(new HitColorFeature());
  FEATURES.add(new BlockOverlayFeature());
  FEATURES.add(new FreeFpsFeature());
  FEATURES.add(new FrameEspFeature());
  FEATURES.add(new NoParticlesFeature());
  FEATURES.add(new NoHurtCamFeature());
  FEATURES.add(new NoBobFeature());
  FEATURES.add(new NoFireOverlayFeature());
  FEATURES.add(new NoVignetteFeature());
  FEATURES.add(new NoUnderwaterOverlayFeature());
  FEATURES.add(new NoInWallOverlayFeature());
  FEATURES.add(new NoNauseaFeature());
  FEATURES.add(new NoDarknessFeature());
  FEATURES.add(new NoFovEffectFeature());
  FEATURES.add(new NoBossBarFeature());
  FEATURES.add(new NoScoreboardFeature());
  FEATURES.add(new NoPortalOverlayFeature());
  FEATURES.add(new NoPlayerListFeature());
  FEATURES.add(new PvPSafeFeature());
  FEATURES.add(new StreamerModeFeature());
  FEATURES.add(new LockSlotFeature());
  FEATURES.add(new ChangeHandFeature());
  FEATURES.add(new PickUpLoggerFeature());
  FEATURES.add(new AutoReconnectFeature());
  FEATURES.add(new PingMarkerFeature());
  FEATURES.add(new WorldLinesFeature());
  FEATURES.add(new KillEffectFeature());
  FEATURES.add(new TrailsFeature());
  FEATURES.add(new FireflyFeature());
  FEATURES.add(new CubesFeature());
  FEATURES.add(new WaveFeature());
  FEATURES.add(new HitBubblesFeature());
  FEATURES.add(new SaturationFeature());
  initialized=true;
  ClientConfig.restoreFeatureStates();
 }
 public static boolean isInitialized(){return initialized;}
 public static List<Feature> all(){return Collections.unmodifiableList(FEATURES);}
 public static List<Feature> byCategory(FeatureCategory category){return FEATURES.stream().filter(f->f.getCategory()==category).toList();}
 public static Optional<Feature> find(String name){return FEATURES.stream().filter(f->f.getName().equalsIgnoreCase(name)).findFirst();}
 public static void tick(){
  find("Auto Sprint").filter(AutoSprintFeature.class::isInstance).map(AutoSprintFeature.class::cast).filter(Feature::isEnabled).ifPresent(AutoSprintFeature::tick);
  find("ChamParticles").filter(ChamParticlesFeature.class::isInstance).map(ChamParticlesFeature.class::cast).ifPresent(ChamParticlesFeature::tick);
  find("Jump Circles").filter(JumpCirclesFeature.class::isInstance).map(JumpCirclesFeature.class::cast).ifPresent(JumpCirclesFeature::tick);
  if(find("World Tweaks").map(Feature::isEnabled).orElse(false))WorldTweaksFeature.apply();
  find("Gamma").filter(GammaFeature.class::isInstance).map(GammaFeature.class::cast).filter(Feature::isEnabled).ifPresent(GammaFeature::tick);
  find("Zoom").filter(ZoomFeature.class::isInstance).map(ZoomFeature.class::cast).filter(Feature::isEnabled).ifPresent(ZoomFeature::tick);
  find("Armor Notifier").filter(ArmorNotifierFeature.class::isInstance).map(ArmorNotifierFeature.class::cast).filter(Feature::isEnabled).ifPresent(ArmorNotifierFeature::tick);
  find("Free FPS").filter(FreeFpsFeature.class::isInstance).map(FreeFpsFeature.class::cast).filter(Feature::isEnabled).ifPresent(FreeFpsFeature::tick);
  find("No Vignette").filter(NoVignetteFeature.class::isInstance).map(NoVignetteFeature.class::cast).filter(Feature::isEnabled).ifPresent(NoVignetteFeature::tick);
  find("No Nausea").filter(NoNauseaFeature.class::isInstance).map(NoNauseaFeature.class::cast).filter(Feature::isEnabled).ifPresent(NoNauseaFeature::tick);
  find("No Darkness").filter(NoDarknessFeature.class::isInstance).map(NoDarknessFeature.class::cast).filter(Feature::isEnabled).ifPresent(NoDarknessFeature::tick);
  find("No FOV Effect").filter(NoFovEffectFeature.class::isInstance).map(NoFovEffectFeature.class::cast).filter(Feature::isEnabled).ifPresent(NoFovEffectFeature::tick);
  find("Change Hand").filter(ChangeHandFeature.class::isInstance).map(ChangeHandFeature.class::cast).filter(Feature::isEnabled).ifPresent(ChangeHandFeature::tick);
  find("Trails").filter(TrailsFeature.class::isInstance).map(TrailsFeature.class::cast).filter(Feature::isEnabled).ifPresent(TrailsFeature::tick);
  find("Firefly").filter(FireflyFeature.class::isInstance).map(FireflyFeature.class::cast).filter(Feature::isEnabled).ifPresent(FireflyFeature::tick);
  find("Cubes").filter(CubesFeature.class::isInstance).map(CubesFeature.class::cast).filter(Feature::isEnabled).ifPresent(CubesFeature::tick);
  find("Wave").filter(WaveFeature.class::isInstance).map(WaveFeature.class::cast).filter(Feature::isEnabled).ifPresent(WaveFeature::tick);
  find("Effect Remind").filter(EffectRemindFeature.class::isInstance).map(EffectRemindFeature.class::cast).filter(Feature::isEnabled).ifPresent(EffectRemindFeature::tick);
  find("Quick Respawn").filter(QuickRespawnFeature.class::isInstance).map(QuickRespawnFeature.class::cast).filter(Feature::isEnabled).ifPresent(QuickRespawnFeature::tick);
  find("Auto Reconnect").filter(AutoReconnectFeature.class::isInstance).map(AutoReconnectFeature.class::cast).filter(Feature::isEnabled).ifPresent(AutoReconnectFeature::tick);
  find("Auto Eat").filter(AutoEatFeature.class::isInstance).map(AutoEatFeature.class::cast).filter(Feature::isEnabled).ifPresent(AutoEatFeature::tick);
  find("Auto Swap").filter(AutoSwapFeature.class::isInstance).map(AutoSwapFeature.class::cast).filter(Feature::isEnabled).ifPresent(AutoSwapFeature::tick);
  find("Lock Slot").filter(LockSlotFeature.class::isInstance).map(LockSlotFeature.class::cast).filter(Feature::isEnabled).ifPresent(LockSlotFeature::tick);
 }
}
