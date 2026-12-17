package dev.cjber.phaseghost.entity;

/** Weighted mood choices by day and night, free of game types. */
public final class MoodTable {
  private static final GhostEmotion[] DAY_POOL = {
    GhostEmotion.CURIOUS,
    GhostEmotion.CURIOUS,
    GhostEmotion.PLAYFUL,
    GhostEmotion.SHY,
    GhostEmotion.GRUMPY
  };
  private static final GhostEmotion[] NIGHT_POOL = {
    GhostEmotion.PLAYFUL,
    GhostEmotion.PLAYFUL,
    GhostEmotion.GRUMPY,
    GhostEmotion.GRUMPY,
    GhostEmotion.CURIOUS,
    GhostEmotion.SHY
  };

  /** A befriended Ghost keeps to the cheerful moods around its owner. */
  private static final GhostEmotion[] FRIEND_POOL = {
    GhostEmotion.PLAYFUL, GhostEmotion.CURIOUS, GhostEmotion.CURIOUS
  };

  private MoodTable() {}

  public static boolean isNight(long dayTime) {
    long time = Math.floorMod(dayTime, 24000L);
    return time >= 13000L && time <= 23000L;
  }

  public static int totalWeight(boolean night) {
    return night ? NIGHT_POOL.length : DAY_POOL.length;
  }

  public static int friendWeight() {
    return FRIEND_POOL.length;
  }

  public static GhostEmotion chooseFriend(int roll) {
    return FRIEND_POOL[Math.floorMod(roll, FRIEND_POOL.length)];
  }

  public static GhostEmotion choose(boolean night, int roll) {
    GhostEmotion[] pool = night ? NIGHT_POOL : DAY_POOL;
    return pool[Math.floorMod(roll, pool.length)];
  }
}
