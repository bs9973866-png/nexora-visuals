package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class DynamicIslandFeature extends Feature {
 public DynamicIslandFeature(){super("Dynamic Island","Compact iPhone-inspired live status pill",FeatureCategory.HUD,ClientConfig.islandEnabled);}
 @Override protected void onEnable(){ClientConfig.islandEnabled=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.islandEnabled=false;ClientConfig.save();}
}
