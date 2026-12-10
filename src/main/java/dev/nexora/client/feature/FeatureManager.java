package dev.nexora.client.feature;

import dev.nexora.client.feature.impl.ChamParticlesFeature;
import dev.nexora.client.feature.impl.CoordinatesFeature;
import dev.nexora.client.feature.impl.DynamicIslandFeature;
import dev.nexora.client.feature.impl.FpsFeature;
import dev.nexora.client.feature.impl.HudFeature;
import dev.nexora.client.feature.impl.TargetInfoFeature;
import dev.nexora.client.feature.impl.TargetEspFeature;
import dev.nexora.client.feature.impl.WatermarkFeature;
import dev.nexora.client.feature.impl.WeatherFeature;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class FeatureManager {
 private static final List<Feature> FEATURES=new ArrayList<>();
 private static boolean initialized;
 private FeatureManager(){}
 public static void initialize(){
  if(initialized)return;
  FEATURES.add(new HudFeature());
  FEATURES.add(new TargetInfoFeature());
  FEATURES.add(new TargetEspFeature());
  FEATURES.add(new CoordinatesFeature());
  FEATURES.add(new FpsFeature());
  FEATURES.add(new WatermarkFeature());
  FEATURES.add(new DynamicIslandFeature());
  FEATURES.add(new ChamParticlesFeature());
  FEATURES.add(new WeatherFeature());
  initialized=true;
 }
 public static List<Feature> all(){return Collections.unmodifiableList(FEATURES);}
 public static List<Feature> byCategory(FeatureCategory category){return FEATURES.stream().filter(f->f.getCategory()==category).toList();}
 public static Optional<Feature> find(String name){return FEATURES.stream().filter(f->f.getName().equalsIgnoreCase(name)).findFirst();}
 public static void tick(){
  find("ChamParticles").filter(ChamParticlesFeature.class::isInstance)
   .map(ChamParticlesFeature.class::cast).ifPresent(ChamParticlesFeature::tick);
 }
}
