package dev.nexora.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import java.util.LinkedHashMap;
import java.util.Map;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("nexra.json");
    private static final Path LEGACY_FILE=FabricLoader.getInstance().getConfigDir().resolve("nexora.json");
    private static final Map<String, Boolean> SAVED_FEATURE_STATES = new LinkedHashMap<>();
    public static boolean hudEnabled=true,clickGuiBlur=true,showFps=true,showCoordinates=false;
    public static float clickGuiScale=1.0f;
    public static int clickGuiAccent=0xFFB7A5FF;
    public static int appearanceRoundness=12,particleDensity=100;
    public static boolean customParticles=true;
    public static boolean fpsBoost=false, particleOptimizer=false, espOptimizer=false, premiumWeather=true, weatherLite=false, hudMotionReduction=false;
    public static boolean watermarkEnabled=true,islandEnabled=true,targetInfoEnabled=true;
    public static boolean targetEspEnabled=true,weatherEnabled=false;
    public static int hudAccent=0xFFB7A5FF;
    public static float hudScale=1.0f,hudOpacity=0.88f;
    public static int hudX=0,hudY=0;
    public static final Element watermark=new Element(-0,0,1,0.88f,0xFFFFFFFF,true);
    public static final Element island=new Element(0,0,1,0.88f,0xFFFFFFFF,true);
    public static final Element targetInfo=new Element(0,0,1,0.88f,0xFFFFFFFF,true);
    public static final Element coordinates=new Element(0,0,1,0.88f,0xFFFFFFFF,false);

    private ClientConfig(){}
    public static void load(){
        Path source = Files.exists(FILE) ? FILE : LEGACY_FILE;
        if(!Files.exists(source)){save();return;}
        try{
            Data d=GSON.fromJson(Files.readString(source),Data.class); if(d==null)return;
            SAVED_FEATURE_STATES.clear();
            if(d.featureStates!=null) SAVED_FEATURE_STATES.putAll(d.featureStates);
            hudEnabled=d.hudEnabled;clickGuiBlur=d.clickGuiBlur;showFps=d.showFps;showCoordinates=d.showCoordinates;
            watermarkEnabled=d.watermarkEnabled;islandEnabled=d.islandEnabled;targetInfoEnabled=d.targetInfoEnabled;
            targetEspEnabled=d.targetEspEnabled;weatherEnabled=d.weatherEnabled;fpsBoost=d.fpsBoost;particleOptimizer=d.particleOptimizer;espOptimizer=d.espOptimizer;premiumWeather=d.premiumWeather;weatherLite=d.weatherLite;hudMotionReduction=d.hudMotionReduction;hudAccent=d.hudAccent;clickGuiScale=clamp(d.clickGuiScale,.75f,1.35f);clickGuiAccent=d.clickGuiAccent;appearanceRoundness=Math.max(2,Math.min(22,d.appearanceRoundness));particleDensity=Math.max(20,Math.min(200,d.particleDensity));customParticles=d.customParticles;
            hudScale=clamp(d.hudScale,.65f,1.6f);hudOpacity=clamp(d.hudOpacity,.15f,1f);hudX=d.hudX;hudY=d.hudY;
            copy(d.watermark,watermark);copy(d.island,island);copy(d.targetInfo,targetInfo);copy(d.coordinates,coordinates);
            ViewModelFeature.setCustom(d.vmX,d.vmY,d.vmZ,d.vmScale,d.vmRotX,d.vmRotY,d.vmRotZ);
            if(source.equals(LEGACY_FILE)) save();
        }catch(IOException|JsonParseException e){System.err.println("[NEXRA] Config load failed: "+e.getMessage());}
    }
    public static void restoreFeatureStates(){
        for (Feature feature : FeatureManager.all()) {
            Boolean saved = SAVED_FEATURE_STATES.get(feature.getName());
            if (saved != null) feature.setEnabled(saved);
        }
    }
    public static void save(){
        Data d=new Data();
        if (FeatureManager.isInitialized()) {
            SAVED_FEATURE_STATES.clear();
            for (Feature feature : FeatureManager.all()) SAVED_FEATURE_STATES.put(feature.getName(), feature.isEnabled());
        }
        d.featureStates = new LinkedHashMap<>(SAVED_FEATURE_STATES);d.hudEnabled=hudEnabled;d.clickGuiBlur=clickGuiBlur;d.showFps=showFps;d.showCoordinates=showCoordinates;
        d.watermarkEnabled=watermarkEnabled;d.islandEnabled=islandEnabled;d.targetInfoEnabled=targetInfoEnabled;
        d.targetEspEnabled=targetEspEnabled;d.weatherEnabled=weatherEnabled;d.fpsBoost=fpsBoost;d.particleOptimizer=particleOptimizer;d.espOptimizer=espOptimizer;d.premiumWeather=premiumWeather;d.weatherLite=weatherLite;d.hudMotionReduction=hudMotionReduction;d.hudAccent=hudAccent;d.clickGuiScale=clickGuiScale;d.clickGuiAccent=clickGuiAccent;d.appearanceRoundness=appearanceRoundness;d.particleDensity=particleDensity;d.customParticles=customParticles;
        d.hudScale=hudScale;d.hudOpacity=hudOpacity;d.hudX=hudX;d.hudY=hudY;
        d.watermark=watermark.copy();d.island=island.copy();d.targetInfo=targetInfo.copy();d.coordinates=coordinates.copy();
        d.vmX=ViewModelFeature.offsetX;d.vmY=ViewModelFeature.offsetY;d.vmZ=ViewModelFeature.offsetZ;d.vmScale=ViewModelFeature.scale;
        d.vmRotX=ViewModelFeature.rotationX;d.vmRotY=ViewModelFeature.rotationY;d.vmRotZ=ViewModelFeature.rotationZ;
        try{Files.createDirectories(FILE.getParent());Files.writeString(FILE,GSON.toJson(d));}
        catch(IOException e){System.err.println("[NEXRA] Config save failed: "+e.getMessage());}
    }
    private static void copy(Element a,Element b){if(a==null)return;b.x=a.x;b.y=a.y;b.scale=clamp(a.scale,.5f,2f);b.opacity=clamp(a.opacity,.1f,1f);b.color=a.color;b.visible=a.visible;b.widthScale=clamp(a.widthScale,.65f,1.8f);b.heightScale=clamp(a.heightScale,.65f,1.8f);}
    public static float clamp(float v,float min,float max){return Math.max(min,Math.min(max,v));}
    public static final class Element{
        public int x,y,color;public float scale,opacity,widthScale=1f,heightScale=1f;public boolean visible;
        public Element(int x,int y,float scale,float opacity,int color,boolean visible){this.x=x;this.y=y;this.scale=scale;this.opacity=opacity;this.color=color;this.visible=visible;}
        public Element copy(){Element e=new Element(x,y,scale,opacity,color,visible);e.widthScale=widthScale;e.heightScale=heightScale;return e;}
    }
    private static final class Data{
        Map<String, Boolean> featureStates = new LinkedHashMap<>();
        boolean hudEnabled=true,clickGuiBlur=true,showFps=true,showCoordinates=false,targetEspEnabled=true,weatherEnabled=false;
        boolean fpsBoost=false,particleOptimizer=false,espOptimizer=false,premiumWeather=true,weatherLite=false,hudMotionReduction=false;
        boolean watermarkEnabled=true,islandEnabled=true,targetInfoEnabled=true;
        int hudAccent=0xFFB7A5FF,hudX=0,hudY=0,clickGuiAccent=0xFFB7A5FF,appearanceRoundness=12,particleDensity=100;boolean customParticles=true;float clickGuiScale=1.0f,hudScale=1f,hudOpacity=.88f;
        Element watermark=new Element(0,0,1,.88f,0xFFFFFFFF,true),island=new Element(0,0,1,.88f,0xFFFFFFFF,true);
        Element targetInfo=new Element(0,0,1,.88f,0xFFFFFFFF,true),coordinates=new Element(0,0,1,.88f,0xFFFFFFFF,false);
        float vmX=0,vmY=0,vmZ=0,vmScale=1,vmRotX=0,vmRotY=0,vmRotZ=0;
    }
}