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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class Mischief {
  private static final int VERTICAL_RADIUS = 3;

  private Mischief() {}

  public static boolean playful(
      ServerLevel level, BlockPos center, RandomSource random, int radius) {
    List<BlockPos> bells = new ArrayList<>();
    List<BlockPos> openables = new ArrayList<>();
    List<BlockPos> levers = new ArrayList<>();
    for (BlockPos pos :
        BlockPos.betweenClosed(
            center.offset(-radius, -VERTICAL_RADIUS, -radius),
            center.offset(radius, VERTICAL_RADIUS, radius))) {
      BlockPos found = pos.immutable();
      BlockState state = level.getBlockState(found);
      Block block = state.getBlock();
      if (block instanceof BellBlock) {
        bells.add(found);
      } else if (isOpenable(state)) {
        openables.add(found);
      } else if (block instanceof LeverBlock) {
        levers.add(found);
      }
    }
    int total = bells.size() + openables.size() + levers.size();
    if (total == 0) {
      return false;
    }
    int pick = random.nextInt(total);
    if (pick < bells.size()) {
      BlockPos bellPos = bells.get(pick);
      BlockState bellState = level.getBlockState(bellPos);
      if (bellState.getBlock() instanceof BellBlock bell) {
        return bell.attemptToRing(level, bellPos, Direction.UP);
      }
      return false;
    }
    pick -= bells.size();
    if (pick < openables.size()) {
      BlockPos pos = openables.get(pick);
      return toggleOpen(level, pos, level.getBlockState(pos));
    }
    BlockPos pos = levers.get(pick - openables.size());
    return toggleLever(level, pos, level.getBlockState(pos));
  }

  public static boolean grumpy(
      ServerLevel level, BlockPos center, RandomSource random, int radius) {
    List<BlockPos> lights = new ArrayList<>();
    List<BlockPos> openables = new ArrayList<>();
    for (BlockPos pos :
        BlockPos.betweenClosed(
            center.offset(-radius, -VERTICAL_RADIUS, -radius),
            center.offset(radius, VERTICAL_RADIUS, radius))) {
      BlockPos found = pos.immutable();
      BlockState state = level.getBlockState(found);
      Block block = state.getBlock();
      if ((block instanceof CampfireBlock
              || block instanceof CandleBlock
              || block instanceof CandleCakeBlock)
          && state.hasProperty(BlockStateProperties.LIT)
          && state.getValue(BlockStateProperties.LIT)) {
        lights.add(found);
      } else if (isOpenable(state)
          && state.hasProperty(BlockStateProperties.OPEN)
          && state.getValue(BlockStateProperties.OPEN)) {
        openables.add(found);
      }
    }
    int total = lights.size() + openables.size();
    if (total == 0) {
      return false;
    }
    int pick = random.nextInt(total);
    if (pick < lights.size()) {
      return extinguish(level, lights.get(pick), level.getBlockState(lights.get(pick)));
    }
    BlockPos pos = openables.get(pick - lights.size());
    return closeOpenable(level, pos, level.getBlockState(pos));
  }

  private static boolean isOpenable(BlockState state) {
    Block block = state.getBlock();
    if (block instanceof DoorBlock) {
      return state.is(BlockTags.WOODEN_DOORS);
    }
    if (block instanceof TrapDoorBlock) {
      return state.is(BlockTags.WOODEN_TRAPDOORS);
    }
    return block instanceof FenceGateBlock;
  }

  private static boolean toggleOpen(ServerLevel level, BlockPos pos, BlockState state) {
    if (!state.hasProperty(BlockStateProperties.OPEN)) {
      return false;
    }
    boolean open = !state.getValue(BlockStateProperties.OPEN);
    level.setBlock(pos, state.setValue(BlockStateProperties.OPEN, open), Block.UPDATE_ALL);
    playOpenableSound(level, pos, state.getBlock(), open);
    return true;
  }

  private static boolean toggleLever(ServerLevel level, BlockPos pos, BlockState state) {
    if (!(state.getBlock() instanceof LeverBlock)
        || !state.hasProperty(BlockStateProperties.POWERED)) {
      return false;
    }
    boolean powered = !state.getValue(BlockStateProperties.POWERED);
    level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), Block.UPDATE_ALL);
    level.updateNeighborsAt(pos, state.getBlock());
    level.playSound(
        null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, powered ? 0.6F : 0.5F);
    return true;
  }

  private static boolean closeOpenable(ServerLevel level, BlockPos pos, BlockState state) {
    if (!state.hasProperty(BlockStateProperties.OPEN)
        || !state.getValue(BlockStateProperties.OPEN)) {
      return false;
    }
    level.setBlock(pos, state.setValue(BlockStateProperties.OPEN, false), Block.UPDATE_ALL);
    playOpenableSound(level, pos, state.getBlock(), false);
    return true;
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

  private static boolean extinguish(ServerLevel level, BlockPos pos, BlockState state) {
    if (!state.hasProperty(BlockStateProperties.LIT) || !state.getValue(BlockStateProperties.LIT)) {
      return false;
    }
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
    return true;
  }
}
