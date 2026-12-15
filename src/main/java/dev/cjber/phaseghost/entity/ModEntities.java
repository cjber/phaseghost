package dev.cjber.phaseghost.entity;

import dev.cjber.phaseghost.PhaseGhostMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static final EntityType<PhaseGhost> GHOST =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          PhaseGhostMod.id("ghost"),
          EntityType.Builder.of(PhaseGhost::new, MobCategory.AMBIENT)
              .sized(0.7F, 1.3F)
              .fireImmune()
              .clientTrackingRange(8)
              .build(PhaseGhostMod.id("ghost").toString()));

  private ModEntities() {}
}
