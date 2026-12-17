package dev.cjber.phaseghost.client;

import dev.cjber.phaseghost.PhaseGhostMod;
import dev.cjber.phaseghost.entity.GhostEmotion;
import dev.cjber.phaseghost.entity.ModEntities;
import dev.cjber.phaseghost.entity.PhaseGhost;
import java.io.File;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Captures the screenshots in docs/screenshots from a fresh fixed-seed world when
 * PHASEGHOST_SCREENSHOT is set. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
  private static final int WORLD_SEED = 4242;
  private static final double EYE_HEIGHT = 1.62;
  private static final int AREA = 12;

  private record Shot(String name, GhostEmotion emotion, boolean showGui, int time, Scene scene) {}

  private enum Scene {
    PHASES_WALL,
    PLAYFUL_LEVER,
    GRUMPY_LIGHTS,
    SHY_HIDES,
    CURIOUS_FOLLOWS,
    ADVANCEMENT,
    FRIEND_WARNS
  }

  private static final List<Shot> SHOTS =
      List.of(
          new Shot("ghost-phases-blocks", GhostEmotion.PLAYFUL, false, 1000, Scene.PHASES_WALL),
          new Shot("ghost-playful-lever", GhostEmotion.PLAYFUL, false, 1000, Scene.PLAYFUL_LEVER),
          new Shot("ghost-grumpy-lights", GhostEmotion.GRUMPY, false, 1000, Scene.GRUMPY_LIGHTS),
          new Shot("ghost-shy-hides", GhostEmotion.SHY, false, 1000, Scene.SHY_HIDES),
          new Shot(
              "ghost-curious-follows", GhostEmotion.CURIOUS, false, 1000, Scene.CURIOUS_FOLLOWS),
          new Shot("ghost-advancement", GhostEmotion.PLAYFUL, true, 1000, Scene.ADVANCEMENT),
          new Shot("ghost-friend-warns", GhostEmotion.CURIOUS, false, 1000, Scene.FRIEND_WARNS));

  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int shotIndex;
  private static int stage;
  private static int groundY;
  private static BlockPos leverPos;
  private static BlockPos campfirePos;
  private static BlockPos candleCakePos;

  private ScreenshotMode() {}

  public static void init() {
    enabled = System.getenv("PHASEGHOST_SCREENSHOT") != null;
    if (enabled) {
      Minecraft client = Minecraft.getInstance();
      new File(client.gameDirectory, "screenshots").mkdirs();
      ClientTickEvents.END_CLIENT_TICK.register(ScreenshotMode::tick);
    }
  }

  private static void tick(Minecraft client) {
    ticks++;
    switch (state) {
      case 0 -> {
        if (ticks == 30) {
          client.options.tutorialStep = TutorialSteps.NONE;
          client.getWindow().setWindowed(1280, 720);
        }
        if (ticks > 60
            && client.screen != null
            && client.getOverlay() == null
            && client.level == null) {
          try {
            client
                .createWorldOpenFlows()
                .createFreshLevel(
                    "phaseghost-demo",
                    new LevelSettings(
                        "phaseghost-demo",
                        GameType.CREATIVE,
                        false,
                        Difficulty.PEACEFUL,
                        true,
                        new GameRules(),
                        WorldDataConfiguration.DEFAULT),
                    new WorldOptions(WORLD_SEED, false, false),
                    ScreenshotMode::flatDimensions,
                    null);
          } catch (RuntimeException exception) {
            PhaseGhostMod.LOGGER.error("Screenshot world could not be created", exception);
            client.stop();
          }
          state = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (client.player != null && client.level != null) {
          state = 2;
          ticks = 0;
          shotIndex = 0;
          stage = 0;
        }
      }
      case 2 -> tickScene(client);
      default -> {}
    }
  }

  private static WorldDimensions flatDimensions(RegistryAccess registryAccess) {
    return registryAccess
        .registryOrThrow(Registries.WORLD_PRESET)
        .getOrThrow(WorldPresets.FLAT)
        .createWorldDimensions();
  }

  private static void tickScene(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    if (server == null || client.player == null) {
      return;
    }
    if (shotIndex >= SHOTS.size()) {
      PhaseGhostMod.LOGGER.info("Screenshots captured");
      client.stop();
      return;
    }
    Shot shot = SHOTS.get(shotIndex);
    if (stage == 0) {
      if (ticks >= 20) {
        client.options.hideGui = !shot.showGui;
        runSetup(server, shot);
        stage = 1;
        ticks = 0;
      }
    } else if (stage == 1 && ticks >= 80) {
      runFrame(server, shot);
      stage = 2;
      ticks = 0;
    } else if (stage == 2) {
      int delay = shot.scene == Scene.ADVANCEMENT ? 20 : 8;
      if (shot.scene == Scene.ADVANCEMENT) {
        client.gui.getChat().clearMessages(true);
        if (ticks == 6) {
          runLateParticles(server, shot);
        }
      }
      if (ticks >= delay) {
        Screenshot.grab(
            client.gameDirectory, shot.name + ".png", client.getMainRenderTarget(), message -> {});
        stage = 3;
        ticks = 0;
      }
    } else if (stage == 3 && ticks >= 10) {
      shotIndex++;
      stage = 0;
      ticks = 0;
    }
  }

  private static void runSetup(IntegratedServer server, Shot shot) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      for (int cx = -2; cx <= 2; cx++) {
        for (int cz = -2; cz <= 2; cz++) {
          level.getChunk(cx, cz);
        }
      }
      groundY = findGround(level, 0, 0);
      int surface = groundY + 1;
      String[] commands = {
        "gamemode spectator @a",
        "difficulty peaceful",
        "weather clear",
        "time set " + shot.time,
        "gamerule doDaylightCycle false",
        "gamerule doWeatherCycle false",
        "gamerule doMobSpawning false",
        "kill @e[type=!player]",
        "fill -"
            + AREA
            + " "
            + (surface)
            + " -"
            + AREA
            + " "
            + AREA
            + " "
            + (surface + 14)
            + " "
            + AREA
            + " minecraft:air",
        "fill -"
            + AREA
            + " "
            + groundY
            + " -"
            + AREA
            + " "
            + AREA
            + " "
            + groundY
            + " "
            + AREA
            + " minecraft:grass_block"
      };
      for (String command : commands) {
        runCommand(server, level, command);
      }
      AABB clearArea =
          new AABB(
              -AREA - 8,
              level.getMinBuildHeight(),
              -AREA - 8,
              AREA + 8,
              level.getMaxBuildHeight(),
              AREA + 8);
      for (Entity entity : level.getEntitiesOfClass(Entity.class, clearArea)) {
        if (!(entity instanceof Player)) {
          entity.discard();
        }
      }
      leverPos = null;
      campfirePos = null;
      candleCakePos = null;
      switch (shot.scene) {
        case PHASES_WALL -> setupPhasesWall(server, level, surface);
        case PLAYFUL_LEVER -> setupPlayfulLever(server, level, surface);
        case GRUMPY_LIGHTS -> setupGrumpyLights(server, level, surface);
        case SHY_HIDES -> setupShyHides(server, level, surface);
        case CURIOUS_FOLLOWS -> setupCuriousFollows(server, level, surface);
        case ADVANCEMENT -> setupAdvancement(server, level, surface);
        case FRIEND_WARNS -> setupFriendWarns(server, level, surface);
      }
    });
  }

  private static void setupPhasesWall(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(
        server,
        level,
        "fill -6 " + surface + " -1 6 " + (surface + 3) + " -1 minecraft:stone_bricks");
    runCommand(server, level, "setblock 3 " + (surface + 1) + " -1 minecraft:mossy_stone_bricks");
    runCommand(server, level, "setblock -4 " + surface + " -1 minecraft:chiseled_stone_bricks");
    decorateFlowers(server, level, surface);
    PhaseGhost ghost =
        spawnGhost(level, -0.4, surface - 0.6, 0.8, 0.0F, 0.0F, GhostEmotion.PLAYFUL);
    ghost.setNoAi(true);
  }

  private static void setupPlayfulLever(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(
        server,
        level,
        "fill -5 " + surface + " -2 5 " + (surface + 2) + " -2 minecraft:stone_bricks");
    runCommand(server, level, "setblock 0 " + surface + " 0 minecraft:cobblestone");
    runCommand(
        server,
        level,
        "setblock 0 " + (surface + 1) + " 0 minecraft:lever[face=floor,facing=north]");
    leverPos = new BlockPos(0, surface + 1, 0);
    PhaseGhost ghost =
        spawnGhost(level, -1.3, surface + 1.2, 1.2, 0.0F, 0.0F, GhostEmotion.PLAYFUL);
    if (!ghost.tryMischief(level)) {
      PhaseGhostMod.LOGGER.error("Playful ghost did not trigger the lever prank");
    }
    BlockState lever = level.getBlockState(leverPos);
    if (!lever.hasProperty(BlockStateProperties.POWERED)
        || !lever.getValue(BlockStateProperties.POWERED)) {
      PhaseGhostMod.LOGGER.error("Lever was not flipped");
    }
    ghost.setNoAi(true);
    decorateFlowers(server, level, surface);
  }

  private static void setupGrumpyLights(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(
        server,
        level,
        "fill -5 " + surface + " -2 5 " + (surface + 2) + " -2 minecraft:stone_bricks");
    runCommand(server, level, "setblock -1 " + surface + " 0 minecraft:soul_campfire[lit=true]");
    runCommand(server, level, "setblock 2 " + surface + " 0 minecraft:candle_cake[lit=true]");
    campfirePos = new BlockPos(-1, surface, 0);
    candleCakePos = new BlockPos(2, surface, 0);
    PhaseGhost ghost = spawnGhost(level, 0.5, surface + 1.0, 1.5, 0.0F, 0.0F, GhostEmotion.GRUMPY);
    ghost.tryMischief(level);
    ghost.tryMischief(level);
    BlockState campfire = level.getBlockState(campfirePos);
    BlockState candleCake = level.getBlockState(candleCakePos);
    if (campfire.hasProperty(CampfireBlock.LIT) && campfire.getValue(CampfireBlock.LIT)
        || candleCake.hasProperty(BlockStateProperties.LIT)
            && candleCake.getValue(BlockStateProperties.LIT)) {
      PhaseGhostMod.LOGGER.error("Grumpy ghost did not snuff both lights");
    }
    ghost.setNoAi(true);
    decorateFlowers(server, level, surface);
  }

  private static void setupShyHides(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(
        server, level, "fill -5 " + surface + " -1 5 " + (surface + 3) + " -1 minecraft:stone");
    runCommand(server, level, "setblock 2 " + (surface + 2) + " -1 minecraft:mossy_cobblestone");
    decorateFlowers(server, level, surface);
    PhaseGhost ghost = spawnGhost(level, 0.0, surface + 1.1, 0.08, 0.0F, 0.0F, GhostEmotion.SHY);
    ghost.setNoAi(true);
  }

  private static void setupCuriousFollows(MinecraftServer server, ServerLevel level, int surface) {
    Mob villager = EntityType.VILLAGER.create(level);
    if (villager != null) {
      villager.moveTo(0.5, surface, -1.0, 0.0F, 0.0F);
      villager.setNoAi(true);
      level.addFreshEntity(villager);
    }
    decorateFlowers(server, level, surface);
    PhaseGhost ghost =
        spawnGhost(level, -1.2, surface + 1.1, 0.8, 25.0F, 0.0F, GhostEmotion.CURIOUS);
    ghost.setNoAi(true);
  }

  private static void setupAdvancement(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(
        server,
        level,
        "fill -5 " + surface + " -2 5 " + (surface + 2) + " -2 minecraft:stone_bricks");
    decorateFlowers(server, level, surface);
    PhaseGhost ghost =
        spawnGhost(level, -1.3, surface + 1.2, 0.8, 10.0F, 0.0F, GhostEmotion.PLAYFUL);
    ghost.setNoAi(true);
  }

  private static void setupFriendWarns(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(server, level, "difficulty normal");
    runCommand(
        server,
        level,
        "fill -6 " + surface + " -2 6 " + (surface + 3) + " -2 minecraft:stone_bricks");
    decorateFlowers(server, level, surface);
    Zombie zombie = EntityType.ZOMBIE.create(level);
    if (zombie != null) {
      zombie.moveTo(1.5, surface, -4.5, 0.0F, 0.0F);
      zombie.setNoAi(true);
      zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
      level.addFreshEntity(zombie);
    }
    PhaseGhost ghost =
        spawnGhost(level, -1.0, surface + 1.2, 0.8, 10.0F, 0.0F, GhostEmotion.CURIOUS);
    ghost.befriend(level.getServer().getPlayerList().getPlayers().getFirst());
  }

  private static PhaseGhost spawnGhost(
      ServerLevel level,
      double x,
      double y,
      double z,
      float yaw,
      float pitch,
      GhostEmotion emotion) {
    PhaseGhost ghost = ModEntities.GHOST.create(level);
    if (ghost == null) {
      PhaseGhostMod.LOGGER.error("Could not create a ghost for screenshots");
      return null;
    }
    ghost.moveTo(x, y, z, yaw, pitch);
    ghost.setEmotion(emotion, 100000);
    ghost.setNoAi(true);
    level.addFreshEntity(ghost);
    return ghost;
  }

  private static void decorateFlowers(MinecraftServer server, ServerLevel level, int surface) {
    runCommand(server, level, "setblock -5 " + surface + " 1 minecraft:poppy");
    runCommand(server, level, "setblock 5 " + surface + " 1 minecraft:dandelion");
    runCommand(server, level, "setblock 5 " + surface + " 2 minecraft:short_grass");
    runCommand(server, level, "setblock -5 " + surface + " 2 minecraft:short_grass");
  }

  private static int findGround(ServerLevel level, int x, int z) {
    for (int y = 64; y >= level.getMinBuildHeight(); y--) {
      if (!level.getBlockState(new BlockPos(x, y, z)).isAir()) {
        return y;
      }
    }
    return 64;
  }

  private static void runFrame(IntegratedServer server, Shot shot) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      int surface = groundY + 1;
      AABB area = new AABB(-AREA, surface - 4, -AREA, AREA, surface + 20, AREA);
      List<PhaseGhost> ghosts = level.getEntitiesOfClass(PhaseGhost.class, area);
      PhaseGhost ghost = ghosts.isEmpty() ? null : ghosts.getFirst();
      if (ghost != null) {
        ghost.setNoAi(true);
        ghost.setDeltaMovement(Vec3.ZERO);
        ghost.setEmotion(shot.emotion, 100000);
      }
      switch (shot.scene) {
        case PHASES_WALL -> {
          runCommand(server, level, look(0.0, surface + 1.55, 4.0, -0.3, surface + 0.35, 0.8));
          sendMoodParticles(level, ghost, ParticleTypes.HEART, 4, 0.02);
        }
        case PLAYFUL_LEVER -> {
          runCommand(server, level, look(0.0, surface + 1.7, 4.1, -0.4, surface + 1.4, 0.5));
          sendMoodParticles(level, ghost, ParticleTypes.HEART, 4, 0.02);
        }
        case GRUMPY_LIGHTS -> {
          runCommand(server, level, look(0.4, surface + 1.8, 5.0, 0.4, surface + 1.5, 0.4));
          sendMoodParticles(level, ghost, ParticleTypes.ANGRY_VILLAGER, 2, 0.0);
          smoke(level, campfirePos);
          smoke(level, candleCakePos);
        }
        case SHY_HIDES -> {
          runCommand(server, level, look(0.0, surface + 1.6, 3.4, 0.0, surface + 1.4, 0.0));
          sendMoodParticles(level, ghost, ParticleTypes.CLOUD, 5, 0.01);
        }
        case CURIOUS_FOLLOWS -> {
          runCommand(server, level, look(0.2, surface + 1.6, 3.5, -0.1, surface + 1.0, -0.2));
          sendMoodParticles(level, ghost, ParticleTypes.HAPPY_VILLAGER, 4, 0.0);
          level.sendParticles(
              ParticleTypes.HAPPY_VILLAGER, 0.5, surface + 1.4, -1.0, 2, 0.3, 0.3, 0.3, 0.0);
        }
        case ADVANCEMENT -> {
          runCommand(server, level, look(0.0, surface + 1.65, 3.6, -0.7, surface + 1.3, 0.3));
          runCommand(server, level, "advancement grant @a only phaseghost:befriend_ghost");
        }
        case FRIEND_WARNS -> {
          runCommand(server, level, look(0.0, surface + 1.7, 4.2, 0.2, surface + 1.3, -1.0));
          sendMoodParticles(level, ghost, ParticleTypes.HEART, 3, 0.02);
          if (ghost != null) {
            ghost.warnOfHostiles(level);
          }
        }
      }
    });
  }

  private static void sendMoodParticles(
      ServerLevel level,
      PhaseGhost ghost,
      net.minecraft.core.particles.SimpleParticleType type,
      int count,
      double speed) {
    if (ghost == null) {
      return;
    }
    level.sendParticles(
        type, ghost.getX(), ghost.getY() + 1.0, ghost.getZ(), count, 0.25, 0.2, 0.25, speed);
  }

  private static void runLateParticles(IntegratedServer server, Shot shot) {
    if (shot.scene != Scene.ADVANCEMENT) {
      return;
    }
    server.execute(() -> {
      ServerLevel level = server.overworld();
      int surface = groundY + 1;
      List<PhaseGhost> ghosts =
          level.getEntitiesOfClass(
              PhaseGhost.class, new AABB(-AREA, surface - 4, -AREA, AREA, surface + 20, AREA));
      PhaseGhost ghost = ghosts.isEmpty() ? null : ghosts.getFirst();
      sendMoodParticles(level, ghost, ParticleTypes.HEART, 4, 0.02);
    });
  }

  private static void smoke(ServerLevel level, BlockPos pos) {
    if (pos == null) {
      return;
    }
    level.sendParticles(
        ParticleTypes.LARGE_SMOKE,
        pos.getX() + 0.5,
        pos.getY() + 0.7,
        pos.getZ() + 0.5,
        6,
        0.1,
        0.15,
        0.1,
        0.01);
  }

  /** Teleports the player so the camera eye sits at the first point, looking at the second. */
  private static String look(
      double x, double y, double z, double lookX, double lookY, double lookZ) {
    double dx = lookX - x;
    double dy = lookY - y;
    double dz = lookZ - z;
    double yaw = Math.toDegrees(Math.atan2(-dx, dz));
    double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    return String.format(
        Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f", x, y - EYE_HEIGHT, z, yaw, pitch);
  }

  private static void runCommand(MinecraftServer server, ServerLevel level, String command) {
    server
        .getCommands()
        .performPrefixedCommand(
            server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
  }
}
