package dev.cjber.phaseghost.entity;

import dev.cjber.phaseghost.entity.goal.GhostMoodGoal;
import dev.cjber.phaseghost.mischief.Mischief;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PhaseGhost extends FlyingMob {
  private static final int TREAT_MOOD_TICKS = 600;
  private static final int HURT_MOOD_TICKS = 600;
  private static final int SHY_MOOD_TICKS = 300;
  private static final int MIN_MOOD_TICKS = 400;
  private static final int MAX_MOOD_TICKS = 800;
  private static final double STARE_DISTANCE_SQR = 12.0 * 12.0;
  private static final double STARE_DOT = 0.97;

  private GhostEmotion emotion = GhostEmotion.CURIOUS;
  private int emotionTicks = MIN_MOOD_TICKS;
  private int staredTicks;

  @SuppressWarnings("this-escape")
  public PhaseGhost(EntityType<? extends PhaseGhost> entityType, Level level) {
    super(entityType, level);
    this.noPhysics = true;
    this.moveControl = new FlyingMoveControl(this, 20, true);
  }

  public static AttributeSupplier.Builder createAttributes() {
    return createMobAttributes()
        .add(Attributes.MAX_HEALTH, 20.0)
        .add(Attributes.MOVEMENT_SPEED, 0.25)
        .add(Attributes.FLYING_SPEED, 0.45)
        .add(Attributes.FOLLOW_RANGE, 24.0);
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(1, new GhostMoodGoal(this));
  }

  @Override
  public boolean isNoGravity() {
    return true;
  }

  @Override
  public boolean isPushable() {
    return false;
  }

  @Override
  public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
    return false;
  }

  @Override
  public boolean isInvulnerableTo(DamageSource source) {
    return !(source.getEntity() instanceof LivingEntity) || super.isInvulnerableTo(source);
  }

  @Override
  protected int decreaseAirSupply(int airSupply) {
    return airSupply;
  }

  @Override
  public boolean canFreeze() {
    return false;
  }

  @Override
  protected void checkFallDamage(
      double heightDifference, boolean onGround, BlockState state, BlockPos pos) {}

  @Override
  protected SoundEvent getAmbientSound() {
    return SoundEvents.PHANTOM_AMBIENT;
  }

  @Override
  public int getAmbientSoundInterval() {
    return 220;
  }

  @Override
  protected float getSoundVolume() {
    return 0.35F;
  }

  @Override
  protected SoundEvent getHurtSound(DamageSource source) {
    return SoundEvents.PHANTOM_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return SoundEvents.PHANTOM_DEATH;
  }

  @Override
  public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
    if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) {
      return super.checkSpawnRules(level, spawnType);
    }
    if (!(level instanceof ServerLevelAccessor serverLevel)) {
      return false;
    }
    return serverLevel.getLevel().isNight()
        && level.getMaxLocalRawBrightness(this.blockPosition()) <= 7
        && super.checkSpawnRules(level, spawnType);
  }

  @Override
  public void tick() {
    super.tick();
    if (this.level() instanceof ServerLevel serverLevel) {
      this.tickEmotion(serverLevel);
    }
  }

  private void tickEmotion(ServerLevel level) {
    if (this.emotionTicks > 0) {
      this.emotionTicks--;
    }
    if (this.emotionTicks <= 0) {
      this.chooseNextEmotion();
    }
    if (this.tickCount % 5 == 0) {
      this.updateStare();
    }
    if (this.tickCount % 25 == 0) {
      ParticleOptions particle = particleFor(this.emotion);
      level.sendParticles(
          particle,
          this.getX(),
          this.getY() + this.getBbHeight() + 0.25,
          this.getZ(),
          1,
          0.15,
          0.1,
          0.15,
          0.0);
    }
  }

  private static ParticleOptions particleFor(GhostEmotion emotion) {
    return switch (emotion) {
      case PLAYFUL -> ParticleTypes.HEART;
      case CURIOUS -> ParticleTypes.HAPPY_VILLAGER;
      case SHY -> ParticleTypes.CLOUD;
      case GRUMPY -> ParticleTypes.ANGRY_VILLAGER;
    };
  }

  private void updateStare() {
    boolean staredAt = false;
    for (Player player : this.level().players()) {
      if (player.isSpectator() || !player.isAlive()) {
        continue;
      }
      if (player.distanceToSqr(this) > STARE_DISTANCE_SQR) {
        continue;
      }
      Vec3 toGhost =
          new Vec3(
              this.getX() - player.getX(),
              this.getEyeY() - player.getEyeY(),
              this.getZ() - player.getZ());
      if (toGhost.lengthSqr() < 1.0E-6) {
        continue;
      }
      if (player.getViewVector(1.0F).dot(toGhost.normalize()) > STARE_DOT) {
        staredAt = true;
        break;
      }
    }
    if (staredAt) {
      this.staredTicks += 5;
      if (this.staredTicks >= 20 && this.emotion != GhostEmotion.SHY) {
        this.setEmotion(GhostEmotion.SHY, SHY_MOOD_TICKS);
      }
    } else {
      this.staredTicks = 0;
    }
  }

  @Override
  protected InteractionResult mobInteract(Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (isTreat(stack)) {
      if (!player.getAbilities().instabuild) {
        stack.shrink(1);
      }
      if (this.level() instanceof ServerLevel serverLevel) {
        this.setEmotion(GhostEmotion.PLAYFUL, TREAT_MOOD_TICKS);
        serverLevel.playSound(
            null,
            this.blockPosition(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.NEUTRAL,
            0.5F,
            1.6F);
        serverLevel.sendParticles(
            ParticleTypes.HEART,
            this.getX(),
            this.getY() + this.getBbHeight() + 0.3,
            this.getZ(),
            4,
            0.3,
            0.2,
            0.3,
            0.02);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
    }
    return super.mobInteract(player, hand);
  }

  public static boolean isTreat(ItemStack stack) {
    return stack.is(Items.GLOW_BERRIES)
        || stack.is(Items.SWEET_BERRIES)
        || stack.is(Items.COOKIE)
        || stack.is(Items.AMETHYST_SHARD);
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    boolean wasHurt = super.hurt(source, amount);
    if (wasHurt && this.level() instanceof ServerLevel && this.isAlive()) {
      this.setEmotion(GhostEmotion.GRUMPY, HURT_MOOD_TICKS);
    }
    return wasHurt;
  }

  public GhostEmotion getEmotion() {
    return this.emotion;
  }

  public int getEmotionTicks() {
    return this.emotionTicks;
  }

  public void setEmotion(GhostEmotion emotion, int ticks) {
    this.emotion = emotion;
    this.emotionTicks = ticks;
    this.staredTicks = 0;
  }

  public void chooseNextEmotion() {
    RandomSource random = this.getRandom();
    long dayTime = this.level().getDayTime() % 24000L;
    boolean night = dayTime >= 13000L && dayTime <= 23000L;
    GhostEmotion[] pool;
    if (night) {
      pool =
          new GhostEmotion[] {
            GhostEmotion.PLAYFUL,
            GhostEmotion.PLAYFUL,
            GhostEmotion.GRUMPY,
            GhostEmotion.GRUMPY,
            GhostEmotion.CURIOUS,
            GhostEmotion.SHY
          };
    } else {
      pool =
          new GhostEmotion[] {
            GhostEmotion.CURIOUS,
            GhostEmotion.CURIOUS,
            GhostEmotion.PLAYFUL,
            GhostEmotion.SHY,
            GhostEmotion.GRUMPY
          };
    }
    this.setEmotion(
        pool[random.nextInt(pool.length)],
        MIN_MOOD_TICKS + random.nextInt(MAX_MOOD_TICKS - MIN_MOOD_TICKS + 1));
  }

  public LivingEntity findNearestTarget(double range) {
    AABB box = this.getBoundingBox().inflate(range);
    LivingEntity best = null;
    double bestDistance = Double.MAX_VALUE;
    for (LivingEntity candidate :
        this.level().getEntitiesOfClass(LivingEntity.class, box, this::isTargetable)) {
      double distance = candidate.distanceToSqr(this);
      if (distance < bestDistance) {
        best = candidate;
        bestDistance = distance;
      }
    }
    return best;
  }

  private boolean isTargetable(LivingEntity candidate) {
    return candidate != this
        && candidate.isAlive()
        && !(candidate instanceof PhaseGhost)
        && !(candidate instanceof Player player && player.isSpectator());
  }

  public boolean tryMischief(ServerLevel level) {
    return switch (this.emotion) {
      case PLAYFUL -> Mischief.playful(level, this.blockPosition(), this.getRandom());
      case GRUMPY -> Mischief.grumpy(level, this.blockPosition(), this.getRandom());
      case CURIOUS, SHY -> false;
    };
  }

  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    tag.putString("Emotion", this.emotion.id());
    tag.putInt("EmotionTicks", this.emotionTicks);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    if (tag.contains("Emotion", Tag.TAG_STRING)) {
      this.emotion = GhostEmotion.byId(tag.getString("Emotion"));
    }
    if (tag.contains("EmotionTicks", Tag.TAG_INT)) {
      this.emotionTicks = tag.getInt("EmotionTicks");
    }
    if (this.emotionTicks <= 0) {
      this.chooseNextEmotion();
    }
  }
}
