package dev.cjber.phaseghost.world;

import dev.cjber.phaseghost.PhaseGhostMod;
import dev.cjber.phaseghost.config.GhostConfig;
import dev.cjber.phaseghost.entity.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.entity.MobCategory;

public final class ModSpawns {
  private ModSpawns() {}

  public static void register() {
    GhostConfig config = PhaseGhostMod.config();
    if (!config.naturalSpawns || config.spawnWeight <= 0) {
      return;
    }
    BiomeModifications.addSpawn(
        BiomeSelectors.foundInOverworld(),
        MobCategory.AMBIENT,
        ModEntities.GHOST,
        config.spawnWeight,
        1,
        1);
  }
}
