package dev.cjber.phaseghost.gametest;

import dev.cjber.phaseghost.entity.GhostEmotion;
import dev.cjber.phaseghost.entity.ModEntities;
import dev.cjber.phaseghost.entity.PhaseGhost;
import dev.cjber.phaseghost.item.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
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

    ghost.hurt(helper.getLevel().damageSources().generic(), 1.0F);
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.GRUMPY, "Damage should make the Ghost Grumpy");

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
