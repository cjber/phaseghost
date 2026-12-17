package dev.cjber.phaseghost;

import dev.cjber.phaseghost.config.ConfigFile;
import dev.cjber.phaseghost.config.GhostConfig;
import dev.cjber.phaseghost.entity.ModEntities;
import dev.cjber.phaseghost.entity.PhaseGhost;
import dev.cjber.phaseghost.item.ModItems;
import dev.cjber.phaseghost.world.ModSpawns;
import java.io.IOException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PhaseGhostMod implements ModInitializer {
  public static final String MOD_ID = "phaseghost";
  public static final Logger LOGGER = LoggerFactory.getLogger("phaseghost");
  private static volatile GhostConfig config = GhostConfig.defaults();

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
  }

  public static GhostConfig config() {
    return config;
  }

  @Override
  public void onInitialize() {
    try {
      config = ConfigFile.load(FabricLoader.getInstance().getConfigDir());
    } catch (IOException | RuntimeException exception) {
      LOGGER.warn("Could not read config/phaseghost.json, using defaults", exception);
      config = GhostConfig.defaults();
    }
    ModItems.register();
    ModSpawns.register();
    FabricDefaultAttributeRegistry.register(ModEntities.GHOST, PhaseGhost.createAttributes());
  }
}
