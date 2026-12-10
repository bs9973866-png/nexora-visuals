package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class CoordinatesFeature extends Feature {
 public CoordinatesFeature(){super("Coordinates","Show player position in the HUD",FeatureCategory.HUD,ClientConfig.showCoordinates);}
 @Override protected void onEnable(){ClientConfig.showCoordinates=true;ClientConfig.coordinates.visible=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.showCoordinates=false;ClientConfig.coordinates.visible=false;ClientConfig.save();}
}