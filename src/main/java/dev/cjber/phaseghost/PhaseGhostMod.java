package dev.cjber.phaseghost;

import dev.cjber.phaseghost.entity.ModEntities;
import dev.cjber.phaseghost.entity.PhaseGhost;
import dev.cjber.phaseghost.item.ModItems;
import dev.cjber.phaseghost.world.ModSpawns;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.resources.ResourceLocation;

public class PhaseGhostMod implements ModInitializer {
  public static final String MOD_ID = "phaseghost";

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
  }

  @Override
  public void onInitialize() {
    ModItems.register();
    ModSpawns.register();
    FabricDefaultAttributeRegistry.register(ModEntities.GHOST, PhaseGhost.createAttributes());
  }
}
