package dev.cjber.phaseghost.entity.goal;

import dev.cjber.phaseghost.PhaseGhostMod;
import dev.cjber.phaseghost.entity.PhaseGhost;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GhostMoodGoal extends Goal {
  private static final double TARGET_RANGE = 16.0;
  private static final int IDLE_PRANK_INTERVAL_TICKS = 20;
  private static final int ACTION_INTERVAL_TICKS = 90;

  private final PhaseGhost ghost;
  private int prankCooldown;
  private int actionCooldown;
  private int hideSpotCooldown;
  private BlockPos hideSpot;
  private Vec3 wanderTarget;

  public GhostMoodGoal(PhaseGhost ghost) {
    this.ghost = ghost;
  }

  @Override
  public boolean canUse() {
    return true;
  }

  @Override
  public boolean canContinueToUse() {
    return true;
  }

  @Override
  public boolean requiresUpdateEveryTick() {
    return true;
  }

  @Override
  public void tick() {
    if (!(this.ghost.level() instanceof ServerLevel serverLevel)) {
      return;
    }
    if (this.prankCooldown > 0) {
      this.prankCooldown--;
    }
    if (this.actionCooldown > 0) {
      this.actionCooldown--;
    }
    if (this.hideSpotCooldown > 0) {
      this.hideSpotCooldown--;
    }
    LivingEntity target = this.ghost.findNearestTarget(TARGET_RANGE);
    switch (this.ghost.getEmotion()) {
      case PLAYFUL -> this.tickPlayful(serverLevel, target);
      case CURIOUS -> this.tickCurious(serverLevel, target);
      case SHY -> this.tickShy(serverLevel, target);
      case GRUMPY -> this.tickGrumpy(serverLevel, target);
    }
  }

  private void tickPlayful(ServerLevel level, LivingEntity target) {
    if (target != null) {
      double distanceSqr = this.ghost.distanceToSqr(target);
      if (distanceSqr > 36.0) {
        this.steer(target.position().add(0.0, 1.0, 0.0), 1.0);
      } else {
        double angle = this.ghost.tickCount * 0.05 + this.ghost.getId();
        Vec3 orbit =
            target
                .position()
                .add(
                    Math.cos(angle) * 3.0,
                    1.0 + Math.sin(this.ghost.tickCount * 0.08) * 0.5,
                    Math.sin(angle) * 3.0);
        this.steer(orbit, 0.9);
      }
      this.ghost.getLookControl().setLookAt(target, 30.0F, 30.0F);
    } else {
      this.steerWander(0.7);
    }
    if (this.prankCooldown == 0) {
      boolean pranked = this.ghost.tryMischief(level);
      int interval = PhaseGhostMod.config().prankIntervalTicks;
      this.prankCooldown = pranked ? interval : IDLE_PRANK_INTERVAL_TICKS;
    }
  }

  private void tickCurious(ServerLevel level, LivingEntity target) {
    if (target != null) {
      double distance = Math.sqrt(this.ghost.distanceToSqr(target));
      if (distance > 4.5) {
        this.steer(target.position().add(0.0, target.getBbHeight() + 0.5, 0.0), 0.85);
      } else if (distance < 2.5) {
        Vec3 away = this.ghost.position().subtract(target.position());
        if (away.lengthSqr() < 1.0E-4) {
          away = new Vec3(1.0, 0.0, 0.0);
        }
        this.steer(this.ghost.position().add(away.normalize().scale(3.0)), 0.7);
      } else {
        double angle = this.ghost.tickCount * 0.04 + this.ghost.getId();
        Vec3 orbit =
            target
                .position()
                .add(
                    Math.cos(angle) * 3.5,
                    target.getBbHeight() + 0.5 + Math.sin(this.ghost.tickCount * 0.1) * 0.4,
                    Math.sin(angle) * 3.5);
        this.steer(orbit, 0.6);
      }
      this.ghost.getLookControl().setLookAt(target, 30.0F, 30.0F);
      if (this.actionCooldown == 0) {
        level.sendParticles(
            ParticleTypes.HAPPY_VILLAGER,
            target.getX(),
            target.getEyeY() + 0.4,
            target.getZ(),
            2,
            0.3,
            0.2,
            0.3,
            0.0);
        this.actionCooldown = ACTION_INTERVAL_TICKS;
      }
    } else {
      this.steerWander(0.6);
    }
  }

  private void tickShy(ServerLevel level, LivingEntity target) {
    if (target != null && this.ghost.distanceToSqr(target) < 144.0) {
      BlockPos ghostPos = this.ghost.blockPosition();
      if (level.getBlockState(ghostPos).isSolidRender(level, ghostPos)) {
        this.ghost
            .getMoveControl()
            .setWantedPosition(this.ghost.getX(), this.ghost.getY(), this.ghost.getZ(), 0.0);
        this.ghost.getLookControl().setLookAt(target, 20.0F, 20.0F);
        return;
      }
      if (this.hideSpot == null
          || this.hideSpotCooldown == 0
          || !level.getBlockState(this.hideSpot).isSolidRender(level, this.hideSpot)) {
        this.hideSpot = this.findHideSpot(level, ghostPos, target.blockPosition());
        this.hideSpotCooldown = 20;
      }
      if (this.hideSpot != null) {
        this.steer(Vec3.atCenterOf(this.hideSpot), 1.2);
      } else {
        Vec3 away = this.ghost.position().subtract(target.position());
        if (away.lengthSqr() < 1.0E-4) {
          away = new Vec3(1.0, 0.0, 0.0);
        }
        this.steer(this.ghost.position().add(away.normalize().scale(8.0)), 1.1);
      }
      this.ghost.getLookControl().setLookAt(target, 30.0F, 30.0F);
    } else {
      this.hideSpot = null;
      this.steerWander(0.5);
    }
  }

  private BlockPos findHideSpot(ServerLevel level, BlockPos from, BlockPos threat) {
    Vec3 away = Vec3.atCenterOf(from).subtract(Vec3.atCenterOf(threat));
    if (away.lengthSqr() < 1.0E-4) {
      away = new Vec3(1.0, 0.0, 0.0);
    }
    away = away.normalize();
    BlockPos best = null;
    double bestScore = Double.MAX_VALUE;
    for (BlockPos pos : BlockPos.betweenClosed(from.offset(-5, -3, -5), from.offset(5, 3, 5))) {
      BlockState state = level.getBlockState(pos);
      if (!state.isSolidRender(level, pos)) {
        continue;
      }
      Vec3 offset = Vec3.atCenterOf(pos).subtract(Vec3.atCenterOf(from));
      double distance = offset.length();
      if (distance < 0.01) {
        continue;
      }
      double score = distance - offset.normalize().dot(away) * 2.0;
      if (score < bestScore) {
        bestScore = score;
        best = pos.immutable();
      }
    }
    return best;
  }

  private void tickGrumpy(ServerLevel level, LivingEntity target) {
    if (target != null && this.ghost.distanceToSqr(target) < 100.0) {
      Vec3 away = this.ghost.position().subtract(target.position());
      if (away.lengthSqr() < 1.0E-4) {
        away = new Vec3(1.0, 0.0, 0.0);
      }
      double distance = Math.sqrt(this.ghost.distanceToSqr(target));
      if (distance < 8.0) {
        this.steer(this.ghost.position().add(away.normalize().scale(4.0)), 0.7);
      } else {
        this.steerWander(0.5);
      }
      this.ghost.getLookControl().setLookAt(target, 30.0F, 30.0F);
    } else {
      this.steerWander(0.5);
    }
    if (this.prankCooldown == 0) {
      boolean pranked = this.ghost.tryMischief(level);
      int interval = PhaseGhostMod.config().prankIntervalTicks;
      this.prankCooldown = pranked ? interval : IDLE_PRANK_INTERVAL_TICKS;
    }
    if (this.actionCooldown == 0) {
      level.playSound(
          null,
          this.ghost.blockPosition(),
          SoundEvents.PHANTOM_HURT,
          SoundSource.HOSTILE,
          0.5F,
          0.6F);
      level.sendParticles(
          ParticleTypes.ANGRY_VILLAGER,
          this.ghost.getX(),
          this.ghost.getY() + this.ghost.getBbHeight() + 0.3,
          this.ghost.getZ(),
          2,
          0.2,
          0.1,
          0.2,
          0.0);
      this.actionCooldown = ACTION_INTERVAL_TICKS;
    }
  }

  private void steer(Vec3 target, double speed) {
    this.ghost.getMoveControl().setWantedPosition(target.x, target.y, target.z, speed);
  }

  private void steerWander(double speed) {
    if (this.wanderTarget == null
        || this.ghost.distanceToSqr(this.wanderTarget) < 2.0
        || this.ghost.tickCount % 100 == 0) {
      RandomSource random = this.ghost.getRandom();
      double dx = random.nextDouble() * 16.0 - 8.0;
      double dy = random.nextDouble() * 4.0 - 2.0;
      double dz = random.nextDouble() * 16.0 - 8.0;
      double minY = this.ghost.level().getMinBuildHeight() + 2.0;
      double maxY = this.ghost.level().getMaxBuildHeight() - 3.0;
      double targetY = Mth.clamp(this.ghost.getY() + dy, minY, maxY);
      this.wanderTarget = new Vec3(this.ghost.getX() + dx, targetY, this.ghost.getZ() + dz);
    }
    this.steer(this.wanderTarget, speed);
  }
}
