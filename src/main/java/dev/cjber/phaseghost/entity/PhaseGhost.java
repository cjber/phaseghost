package dev.cjber.phaseghost.entity;

import dev.cjber.phaseghost.PhaseGhostMod;
import dev.cjber.phaseghost.config.GhostConfig;
import dev.cjber.phaseghost.entity.goal.GhostMoodGoal;
import dev.cjber.phaseghost.mischief.Mischief;
import dev.cjber.phaseghost.mischief.MischiefTags;
import dev.cjber.phaseghost.world.SpawnRule;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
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
  private static final double STARE_DISTANCE_SQR = 12.0 * 12.0;
  private static final double STARE_DOT = 0.97;
  private static final int WARN_INTERVAL_TICKS = 20;
  private static final int WARN_GLOW_TICKS = 60;
  private static final double OWNER_TARGET_RANGE = 64.0;

  private GhostEmotion emotion = GhostEmotion.CURIOUS;
  private int emotionTicks = GhostConfig.defaults().minMoodTicks;
  private int staredTicks;
  private UUID owner;
  private int treatsFed;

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
    if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
      return super.isInvulnerableTo(source);
    }
    if (this.isOwner(source.getEntity())) {
      return true;
    }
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
    ServerLevel world = serverLevel.getLevel();
    boolean haunted =
        PhaseGhostMod.config().hauntedStructures
            && world
                .structureManager()
                .getStructureWithPieceAt(this.blockPosition(), MischiefTags.HAUNTED)
                .isValid();
    return SpawnRule.allowed(
            world.isNight(), haunted, level.getMaxLocalRawBrightness(this.blockPosition()))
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
    if (this.tickCount % WARN_INTERVAL_TICKS == 0) {
      this.warnOfHostiles(level);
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
      if (player.isSpectator() || !player.isAlive() || this.isOwner(player)) {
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
        this.countTreat(player);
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

  private void countTreat(Player player) {
    if (this.owner != null) {
      return;
    }
    int needed = PhaseGhostMod.config().treatsToBefriend;
    this.treatsFed++;
    if (this.treatsFed >= needed) {
      this.befriend(player);
      player.displayClientMessage(Component.translatable("message.phaseghost.befriended"), true);
    } else {
      player.displayClientMessage(
          Component.translatable("message.phaseghost.treats", this.treatsFed, needed), true);
    }
  }

  /** Bonds this Ghost to a player: it follows them, stays cheerful and warns of hostile mobs. */
  public void befriend(Player player) {
    this.owner = player.getUUID();
    this.setPersistenceRequired();
    this.setEmotion(GhostEmotion.PLAYFUL, TREAT_MOOD_TICKS);
  }

  public boolean isBefriended() {
    return this.owner != null;
  }

  public int getTreatsFed() {
    return this.treatsFed;
  }

  private boolean isOwner(Entity entity) {
    return this.owner != null && entity != null && this.owner.equals(entity.getUUID());
  }

  private Player getOwner() {
    return this.owner == null ? null : this.level().getPlayerByUUID(this.owner);
  }

  /** Makes hostile mobs near a befriended Ghost glow, even through walls. Returns how many. */
  public int warnOfHostiles(ServerLevel level) {
    int radius = PhaseGhostMod.config().warnRadius;
    if (this.owner == null || radius <= 0) {
      return 0;
    }
    int warned = 0;
    for (LivingEntity mob :
        level.getEntitiesOfClass(
            LivingEntity.class,
            this.getBoundingBox().inflate(radius),
            candidate ->
                candidate instanceof Enemy
                    && candidate.isAlive()
                    && !candidate.getType().is(MischiefTags.IGNORED_ENTITIES))) {
      mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, WARN_GLOW_TICKS, 0, false, false));
      warned++;
    }
    return warned;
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
    boolean night = MoodTable.isNight(this.level().getDayTime());
    GhostEmotion chosen =
        this.owner != null
            ? MoodTable.chooseFriend(random.nextInt(MoodTable.friendWeight()))
            : MoodTable.choose(night, random.nextInt(MoodTable.totalWeight(night)));
    GhostConfig config = PhaseGhostMod.config();
    int min = config.minMoodTicks;
    int max = config.maxMoodTicks;
    this.setEmotion(chosen, min + random.nextInt(max - min + 1));
  }

  public LivingEntity findNearestTarget(double range) {
    Player friend = this.getOwner();
    if (friend != null
        && !friend.isSpectator()
        && friend.isAlive()
        && this.distanceToSqr(friend) <= OWNER_TARGET_RANGE * OWNER_TARGET_RANGE) {
      return friend;
    }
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
        && !candidate.getType().is(MischiefTags.IGNORED_ENTITIES)
        && !(candidate instanceof Player player && player.isSpectator());
  }

  public boolean tryMischief(ServerLevel level) {
    GhostConfig config = PhaseGhostMod.config();
    if (!config.pranksEnabled || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
      return false;
    }
    int radius = config.prankRadius;
    return switch (this.emotion) {
      case PLAYFUL -> Mischief.playful(level, this.blockPosition(), this.getRandom(), radius);
      case GRUMPY -> Mischief.grumpy(level, this.blockPosition(), this.getRandom(), radius);
      case CURIOUS, SHY -> false;
    };
  }

  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    tag.putString("Emotion", this.emotion.id());
    tag.putInt("EmotionTicks", this.emotionTicks);
    tag.putInt("TreatsFed", this.treatsFed);
    if (this.owner != null) {
      tag.put("Owner", NbtUtils.createUUID(this.owner));
    }
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    if (tag.contains("Emotion", Tag.TAG_STRING)) {
      this.emotion = GhostEmotion.byId(tag.getString("Emotion"));
    }
    this.treatsFed = tag.getInt("TreatsFed");
    this.owner = tag.contains("Owner") ? NbtUtils.loadUUID(tag.get("Owner")) : null;
    if (tag.contains("EmotionTicks", Tag.TAG_INT)) {
      this.emotionTicks = tag.getInt("EmotionTicks");
    }
    if (this.emotionTicks <= 0) {
      this.chooseNextEmotion();
    }
  }
}
