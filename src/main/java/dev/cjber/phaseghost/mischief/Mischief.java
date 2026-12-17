package dev.cjber.phaseghost.mischief;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

/** The harmless pranks a Ghost plays. Which blocks count is decided by {@link MischiefTags}. */
public final class Mischief {
  private static final int VERTICAL_RADIUS = 3;

  private Mischief() {}

  public static boolean playful(
      ServerLevel level, BlockPos center, RandomSource random, int radius) {
    List<Runnable> pranks = new ArrayList<>();
    for (BlockPos pos : surroundings(center, radius)) {
      BlockPos found = pos.immutable();
      BlockState state = level.getBlockState(found);
      if (state.is(MischiefTags.OFF_LIMITS) || isUpperHalf(state)) {
        continue;
      }
      if (state.is(MischiefTags.BELLS) && state.getBlock() instanceof BellBlock bell) {
        pranks.add(() -> bell.attemptToRing(level, found, Direction.UP));
      } else if (state.is(MischiefTags.OPENABLES) && state.hasProperty(BlockStateProperties.OPEN)) {
        pranks.add(() -> toggleOpen(level, found, state));
      } else if (state.is(MischiefTags.LEVERS) && state.hasProperty(BlockStateProperties.POWERED)) {
        pranks.add(() -> toggleLever(level, found, state));
      } else if (state.is(MischiefTags.NOTE_BLOCKS) && canPlayNote(level, found, state)) {
        pranks.add(() -> playNote(level, found, state));
      }
    }
    AABB box = new AABB(center).inflate(radius, VERTICAL_RADIUS, radius);
    for (ItemFrame frame : level.getEntitiesOfClass(ItemFrame.class, box)) {
      if (!frame.getItem().isEmpty()) {
        pranks.add(() -> turnItem(frame));
      }
    }
    if (pranks.isEmpty()) {
      return false;
    }
    pranks.get(random.nextInt(pranks.size())).run();
    return true;
  }

  public static boolean grumpy(
      ServerLevel level, BlockPos center, RandomSource random, int radius) {
    List<Runnable> pranks = new ArrayList<>();
    for (BlockPos pos : surroundings(center, radius)) {
      BlockPos found = pos.immutable();
      BlockState state = level.getBlockState(found);
      if (state.is(MischiefTags.OFF_LIMITS) || isUpperHalf(state)) {
        continue;
      }
      if (state.is(MischiefTags.SNUFFABLES)
          && state.hasProperty(BlockStateProperties.LIT)
          && state.getValue(BlockStateProperties.LIT)) {
        pranks.add(() -> extinguish(level, found, state));
      } else if (state.is(MischiefTags.OPENABLES)
          && state.hasProperty(BlockStateProperties.OPEN)
          && state.getValue(BlockStateProperties.OPEN)) {
        pranks.add(() -> toggleOpen(level, found, state));
      }
    }
    if (pranks.isEmpty()) {
      return false;
    }
    pranks.get(random.nextInt(pranks.size())).run();
    return true;
  }

  private static Iterable<BlockPos> surroundings(BlockPos center, int radius) {
    return BlockPos.betweenClosed(
        center.offset(-radius, -VERTICAL_RADIUS, -radius),
        center.offset(radius, VERTICAL_RADIUS, radius));
  }

  /** A door is one prank, not two: its upper half follows the lower half. */
  private static boolean isUpperHalf(BlockState state) {
    return state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
        && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER;
  }

  private static void toggleOpen(ServerLevel level, BlockPos pos, BlockState state) {
    boolean open = !state.getValue(BlockStateProperties.OPEN);
    level.setBlock(pos, state.setValue(BlockStateProperties.OPEN, open), Block.UPDATE_ALL);
    playOpenableSound(level, pos, state.getBlock(), open);
  }

  private static void toggleLever(ServerLevel level, BlockPos pos, BlockState state) {
    boolean powered = !state.getValue(BlockStateProperties.POWERED);
    level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), Block.UPDATE_ALL);
    level.updateNeighborsAt(pos, state.getBlock());
    level.playSound(
        null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, powered ? 0.6F : 0.5F);
  }

  /** Mirrors a player punching the block: most instruments need open air above. */
  private static boolean canPlayNote(ServerLevel level, BlockPos pos, BlockState state) {
    return state.hasProperty(BlockStateProperties.NOTEBLOCK_INSTRUMENT)
        && (state.getValue(BlockStateProperties.NOTEBLOCK_INSTRUMENT).worksAboveNoteBlock()
            || level.getBlockState(pos.above()).isAir());
  }

  private static void playNote(ServerLevel level, BlockPos pos, BlockState state) {
    level.blockEvent(pos, state.getBlock(), 0, 0);
  }

  private static void turnItem(ItemFrame frame) {
    frame.setRotation(frame.getRotation() + 1);
    frame.playSound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 1.0F, 1.0F);
  }

  private static void playOpenableSound(
      ServerLevel level, BlockPos pos, Block block, boolean open) {
    SoundEvent sound;
    if (block instanceof TrapDoorBlock) {
      sound = open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE;
    } else if (block instanceof FenceGateBlock) {
      sound = open ? SoundEvents.FENCE_GATE_OPEN : SoundEvents.FENCE_GATE_CLOSE;
    } else {
      sound = open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE;
    }
    level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8F, 1.05F);
  }

  private static void extinguish(ServerLevel level, BlockPos pos, BlockState state) {
    level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), Block.UPDATE_ALL);
    level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.0F);
    level.sendParticles(
        ParticleTypes.SMOKE,
        pos.getX() + 0.5,
        pos.getY() + 0.7,
        pos.getZ() + 0.5,
        4,
        0.1,
        0.15,
        0.1,
        0.01);
  }
}
