package dev.cjber.phaseghost.gametest;

import dev.cjber.phaseghost.entity.GhostEmotion;
import dev.cjber.phaseghost.entity.ModEntities;
import dev.cjber.phaseghost.entity.PhaseGhost;
import dev.cjber.phaseghost.item.ModItems;
import dev.cjber.phaseghost.mischief.Mischief;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class PhaseGhostGameTest implements FabricGameTest {
  private static final String EMPTY_STRUCTURE = "fabric-gametest-api-v1:empty";

  @GameTest(template = EMPTY_STRUCTURE)
  public void ghostPhasesThroughBlocks(GameTestHelper helper) {
    helper.setBlock(2, 2, 3, Blocks.STONE);
    helper.setBlock(2, 3, 3, Blocks.STONE);
    helper.setBlock(2, 4, 3, Blocks.STONE);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    double startX = ghost.getX();
    ghost.move(MoverType.SELF, new Vec3(3.0, 0.0, 0.0));
    helper.assertTrue(
        ghost.getX() > startX + 2.9,
        "Ghost should move straight through a stone wall, moved " + (ghost.getX() - startX));
    helper.assertTrue(!ghost.isInWall(), "Ghost inside blocks should not count as in a wall");
    helper.assertBlockPresent(Blocks.STONE, 2, 3, 3);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void ghostMoodsAndTreats(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    helper.assertTrue(ghost.getEmotion() == GhostEmotion.CURIOUS, "Ghost should start Curious");

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLOW_BERRIES, 2));
    InteractionResult result = ghost.interact(player, InteractionHand.MAIN_HAND);
    helper.assertTrue(result.consumesAction(), "Feeding the Ghost should interact");
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.PLAYFUL, "A treat should make the Ghost Playful");
    helper.assertTrue(player.getMainHandItem().getCount() == 1, "Feeding should use one treat");

    float healthBefore = ghost.getHealth();
    helper.assertTrue(
        !ghost.hurt(helper.getLevel().damageSources().drown(), 4.0F),
        "Drowning should not hurt the Ghost");
    helper.assertTrue(
        !ghost.hurt(helper.getLevel().damageSources().generic(), 4.0F),
        "Environmental damage should not hurt the Ghost");
    helper.assertTrue(
        !ghost.hurt(helper.getLevel().damageSources().onFire(), 4.0F),
        "Fire should not hurt the Ghost");
    helper.assertTrue(
        !ghost.hurt(helper.getLevel().damageSources().freeze(), 4.0F),
        "Freezing should not hurt the Ghost");
    helper.assertTrue(
        !ghost.hurt(helper.getLevel().damageSources().lava(), 4.0F),
        "Lava should not hurt the Ghost");
    helper.assertTrue(
        ghost.getHealth() == healthBefore, "Environment should leave the Ghost at full health");
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.PLAYFUL,
        "Environmental damage should not make the Ghost Grumpy");
    helper.assertTrue(
        ghost.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F),
        "A player hit should hurt the Ghost");
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.GRUMPY, "A player hit should make the Ghost Grumpy");

    CompoundTag tag = new CompoundTag();
    ghost.saveWithoutId(tag);
    helper.assertTrue("grumpy".equals(tag.getString("Emotion")), "Saved emotion should be grumpy");
    PhaseGhost copy = helper.spawn(ModEntities.GHOST, 4.0F, 2.0F, 4.0F);
    copy.readAdditionalSaveData(tag);
    helper.assertTrue(
        copy.getEmotion() == GhostEmotion.GRUMPY, "Loaded emotion should match the saved one");

    ghost.setEmotion(GhostEmotion.SHY, 200);
    helper.assertTrue(ghost.getEmotion() == GhostEmotion.SHY, "Ghost should be able to become Shy");
    helper.assertTrue(PhaseGhost.isTreat(new ItemStack(Items.COOKIE)), "Cookies should be treats");
    helper.assertTrue(
        PhaseGhost.isTreat(new ItemStack(Items.SWEET_BERRIES)), "Sweet berries should be treats");
    helper.assertTrue(
        PhaseGhost.isTreat(new ItemStack(Items.AMETHYST_SHARD)), "Amethyst should be treats");
    helper.assertTrue(
        !PhaseGhost.isTreat(new ItemStack(Items.STONE)), "Stone should not be a treat");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void playfulGhostTogglesDoorAndRingsBell(GameTestHelper helper) {
    helper.setBlock(3, 2, 3, Blocks.OAK_DOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 1000);
    BlockPos doorPos = new BlockPos(3, 2, 3);
    helper.assertTrue(
        !helper.getBlockState(doorPos).getValue(BlockStateProperties.OPEN), "Door starts closed");
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Playful Ghost should find a prank");
    helper.assertTrue(
        helper.getBlockState(doorPos).getValue(BlockStateProperties.OPEN), "Door should open");
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Playful Ghost should find another prank");
    helper.assertTrue(
        !helper.getBlockState(doorPos).getValue(BlockStateProperties.OPEN), "Door should close");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(3, 3, 3, Blocks.BELL);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Playful Ghost should ring the bell");
    helper.assertBlockPresent(Blocks.BELL, 3, 3, 3);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void grumpyGhostExtinguishesCampfireAndClosesDoor(GameTestHelper helper) {
    BlockPos pos = new BlockPos(3, 2, 3);
    helper.setBlock(
        3, 2, 3, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, Boolean.TRUE));
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.GRUMPY, 1000);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should find a prank");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(CampfireBlock.LIT), "Campfire should go out");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(
        3,
        2,
        3,
        Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.OPEN, Boolean.TRUE));
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should find the open door");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Door should close");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(
        3,
        2,
        3,
        Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, Boolean.TRUE));
    ghost.setEmotion(GhostEmotion.GRUMPY, 1000);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should snuff soul fire");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(CampfireBlock.LIT), "Soul campfire should go out");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(
        3,
        2,
        3,
        Blocks.CANDLE_CAKE.defaultBlockState().setValue(BlockStateProperties.LIT, Boolean.TRUE));
    ghost.setEmotion(GhostEmotion.GRUMPY, 1000);
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should snuff the candle cake");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.LIT), "Candle cake should go out");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void playfulGhostFlipsLeverAndHonoursRadius(GameTestHelper helper) {
    BlockPos leverPos = new BlockPos(3, 2, 3);
    helper.setBlock(3, 2, 3, Blocks.LEVER);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 1000);
    helper.assertTrue(
        !helper.getBlockState(leverPos).getValue(BlockStateProperties.POWERED), "Lever starts off");
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Playful Ghost should flip the lever");
    helper.assertTrue(
        helper.getBlockState(leverPos).getValue(BlockStateProperties.POWERED),
        "Lever should flip on");
    helper.assertBlockPresent(Blocks.LEVER, 3, 2, 3);

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(6, 2, 3, Blocks.LEVER);
    BlockPos worldCenter = helper.absolutePos(new BlockPos(3, 2, 3));
    helper.assertTrue(
        !Mischief.playful(helper.getLevel(), worldCenter, RandomSource.create(1L), 2),
        "A lever outside the prank radius should be ignored");
    helper.assertTrue(
        Mischief.playful(helper.getLevel(), worldCenter, RandomSource.create(1L), 3),
        "A lever inside the prank radius should be toggled");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
  public void shyGhostHidesInsideWall(GameTestHelper helper) {
    for (int y = 1; y <= 4; y++) {
      for (int z = 1; z <= 6; z++) {
        helper.setBlock(3, y, z, Blocks.STONE);
      }
    }
    helper.setBlock(0, 1, 3, Blocks.STONE);
    helper.spawnWithNoFreeWill(EntityType.VILLAGER, 0.5F, 2.0F, 3.5F);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.SHY, 2000);
    helper.runAfterDelay(
        100,
        () -> {
          BlockPos pos = ghost.blockPosition();
          helper.assertTrue(
              helper.getLevel().getBlockState(pos).isSolidRender(helper.getLevel(), pos),
              "Shy Ghost should hide inside a solid block, ended at " + pos);
          helper.succeed();
        });
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
  public void curiousGhostFollowsThroughWall(GameTestHelper helper) {
    for (int y = 1; y <= 4; y++) {
      for (int z = 0; z <= 7; z++) {
        helper.setBlock(3, y, z, Blocks.STONE);
      }
    }
    helper.setBlock(6, 1, 3, Blocks.STONE);
    helper.spawnWithNoFreeWill(EntityType.VILLAGER, 6.5F, 2.0F, 3.5F);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.CURIOUS, 2000);
    int wallExitX = helper.absolutePos(new BlockPos(4, 2, 3)).getX();
    helper.runAfterDelay(
        100,
        () -> {
          helper.assertTrue(
              ghost.getX() >= wallExitX,
              "Curious Ghost should follow through the wall, x="
                  + ghost.getX()
                  + " want >= "
                  + wallExitX);
          helper.assertBlockPresent(Blocks.STONE, 3, 2, 3);
          helper.succeed();
        });
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void pranksCoverWoodenBlocksOnly(GameTestHelper helper) {
    BlockPos pos = new BlockPos(2, 2, 3);
    helper.setBlock(2, 2, 3, Blocks.OAK_TRAPDOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 2000);
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Playful Ghost should toggle the trapdoor");
    helper.assertTrue(
        helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Trapdoor should open");

    helper.setBlock(2, 2, 3, Blocks.OAK_FENCE_GATE);
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Playful Ghost should toggle the fence gate");
    helper.assertTrue(
        helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Fence gate should open");

    helper.setBlock(2, 2, 3, Blocks.AIR);
    helper.setBlock(3, 2, 3, Blocks.IRON_DOOR);
    helper.assertTrue(
        !ghost.tryMischief(helper.getLevel()), "Playful Ghost should ignore iron doors");
    helper.assertTrue(
        !helper.getBlockState(new BlockPos(3, 2, 3)).getValue(BlockStateProperties.OPEN),
        "Iron door should stay closed");
    helper.setBlock(3, 2, 3, Blocks.AIR);

    helper.setBlock(
        2, 2, 3, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, Boolean.TRUE));
    ghost.setEmotion(GhostEmotion.GRUMPY, 2000);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should snuff the candle");
    helper.assertTrue(!helper.getBlockState(pos).getValue(CandleBlock.LIT), "Candle should go out");

    helper.setBlock(2, 2, 3, Blocks.AIR);
    helper.setBlock(
        2,
        2,
        3,
        Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.OPEN, Boolean.TRUE));
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should close the open trapdoor");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Trapdoor should close");

    helper.setBlock(2, 2, 3, Blocks.AIR);
    helper.setBlock(
        2,
        2,
        3,
        Blocks.OAK_FENCE_GATE
            .defaultBlockState()
            .setValue(BlockStateProperties.OPEN, Boolean.TRUE));
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should close the open fence gate");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Fence gate should close");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void ghostDropsPhantomMembrane(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 3.0F, 2.0F, 3.0F);
    helper.assertTrue(
        ghost.hurt(helper.getLevel().damageSources().genericKill(), 100.0F),
        "The kill command damage should hurt the Ghost");
    helper.assertTrue(!ghost.isAlive(), "Ghost should die from a lethal hit");
    List<ItemEntity> drops =
        helper
            .getLevel()
            .getEntitiesOfClass(
                ItemEntity.class,
                ghost.getBoundingBox().inflate(2.0),
                item -> item.getItem().is(Items.PHANTOM_MEMBRANE));
    helper.assertTrue(!drops.isEmpty(), "Ghost should drop a phantom membrane");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void advancementsAreLoaded(GameTestHelper helper) {
    MinecraftServer server = helper.getLevel().getServer();
    List<String> ids =
        server.getAdvancements().getAllAdvancements().stream()
            .map(holder -> holder.id().toString())
            .toList();
    helper.assertTrue(ids.contains("phaseghost:befriend_ghost"), "Befriending advancement loads");
    helper.assertTrue(ids.contains("phaseghost:ruffled_ghost"), "Ruffled advancement loads");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 120)
  @SuppressWarnings("removal")
  public void ghostBecomesShyWhenStaredAt(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawnWithNoFreeWill(ModEntities.GHOST, 3.0F, 2.0F, 3.0F);
    ghost.setEmotion(GhostEmotion.CURIOUS, 2000);
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    Vec3 ghostPos = ghost.position();
    player.moveTo(ghostPos.x, ghostPos.y, ghostPos.z - 4.0, 0.0F, 0.0F);
    player.lookAt(EntityAnchorArgument.Anchor.EYES, ghost.getEyePosition());
    helper.runAfterDelay(
        30,
        () -> {
          helper.assertTrue(
              ghost.getEmotion() == GhostEmotion.SHY,
              "Staring should make the Ghost Shy, got " + ghost.getEmotion());
          helper.succeed();
        });
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void moodExpiresOnItsOwn(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawnWithNoFreeWill(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 1);
    helper.runAfterDelay(
        5,
        () -> {
          helper.assertTrue(
              ghost.getEmotionTicks() >= 400,
              "An expired mood should choose a new duration, got " + ghost.getEmotionTicks());
          helper.succeed();
        });
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void ghostNaturalSpawnRules(GameTestHelper helper) {
    for (int x = 2; x <= 4; x++) {
      for (int y = 2; y <= 4; y++) {
        for (int z = 2; z <= 4; z++) {
          if (x == 3 && y == 3 && z == 3) {
            continue;
          }
          helper.setBlock(x, y, z, Blocks.STONE);
        }
      }
    }
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 3.0F, 3.0F, 3.0F);
    helper.setDayTime(6000);
    helper.assertTrue(
        ghost.checkSpawnRules(helper.getLevel(), MobSpawnType.SPAWN_EGG),
        "Spawn eggs should always spawn a Ghost");
    helper.assertTrue(
        !ghost.checkSpawnRules(helper.getLevel(), MobSpawnType.NATURAL),
        "Ghosts should not spawn naturally by day");
    helper.setDayTime(18000);
    helper.runAfterDelay(
        5,
        () -> {
          helper.assertTrue(helper.getLevel().isNight(), "Test time should be night");
          helper.assertTrue(
              ghost.checkSpawnRules(helper.getLevel(), MobSpawnType.NATURAL),
              "Ghosts should spawn naturally at night in the dark");
          helper.succeed();
        });
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void ghostEntityAndSpawnEggRegistered(GameTestHelper helper) {
    helper.assertTrue(
        "phaseghost:ghost"
            .equals(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.GHOST).toString()),
        "Ghost entity should be registered");
    helper.assertTrue(
        ModItems.GHOST_SPAWN_EGG instanceof SpawnEggItem, "Spawn egg should be registered");
    helper.succeed();
  }
}
