package dev.cjber.phaseghost.mischief;

import dev.cjber.phaseghost.PhaseGhostMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Tags that let datapacks and other mods choose what Ghosts touch, notice and haunt. */
public final class MischiefTags {
  public static final TagKey<Block> OPENABLES = block("ghost_openables");
  public static final TagKey<Block> LEVERS = block("ghost_levers");
  public static final TagKey<Block> BELLS = block("ghost_bells");
  public static final TagKey<Block> NOTE_BLOCKS = block("ghost_note_blocks");
  public static final TagKey<Block> SNUFFABLES = block("ghost_snuffables");
  public static final TagKey<Block> OFF_LIMITS = block("ghost_off_limits");
  public static final TagKey<EntityType<?>> IGNORED_ENTITIES =
      TagKey.create(Registries.ENTITY_TYPE, PhaseGhostMod.id("ghost_ignores"));
  public static final TagKey<Structure> HAUNTED =
      TagKey.create(Registries.STRUCTURE, PhaseGhostMod.id("haunted"));

  private MischiefTags() {}

  private static TagKey<Block> block(String path) {
    return TagKey.create(Registries.BLOCK, PhaseGhostMod.id(path));
  }
}
