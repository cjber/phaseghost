package dev.cjber.phaseghost.world;

import dev.cjber.phaseghost.entity.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.entity.MobCategory;

public final class ModSpawns {
  private ModSpawns() {}

  public static void register() {
    BiomeModifications.addSpawn(
        BiomeSelectors.foundInOverworld(), MobCategory.AMBIENT, ModEntities.GHOST, 8, 1, 1);
  }
}
