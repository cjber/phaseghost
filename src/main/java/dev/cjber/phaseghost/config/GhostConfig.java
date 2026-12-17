package dev.cjber.phaseghost.config;

/** Player settings written to config/phaseghost.json. */
public final class GhostConfig {
  public static final int MAX_SPAWN_WEIGHT = 100;
  public static final int MIN_PRANK_RADIUS = 1;
  public static final int MAX_PRANK_RADIUS = 8;
  public static final int MIN_PRANK_INTERVAL_TICKS = 10;
  public static final int MAX_PRANK_INTERVAL_TICKS = 600;
  public static final int MIN_MOOD_TICKS = 40;
  public static final int MAX_MOOD_TICKS = 24000;
  public static final int MAX_TREATS_TO_BEFRIEND = 20;
  public static final int MAX_WARN_RADIUS = 32;

  public boolean naturalSpawns = true;
  public int spawnWeight = 8;
  public int prankRadius = 4;
  public int prankIntervalTicks = 70;
  public int minMoodTicks = 400;
  public int maxMoodTicks = 800;
  public boolean pranksEnabled = true;
  public boolean hauntedStructures = true;
  public int treatsToBefriend = 3;
  public int warnRadius = 12;

  public static GhostConfig defaults() {
    return new GhostConfig();
  }

  public void normalize() {
    this.spawnWeight = clamp(this.spawnWeight, 0, MAX_SPAWN_WEIGHT);
    this.prankRadius = clamp(this.prankRadius, MIN_PRANK_RADIUS, MAX_PRANK_RADIUS);
    this.prankIntervalTicks =
        clamp(this.prankIntervalTicks, MIN_PRANK_INTERVAL_TICKS, MAX_PRANK_INTERVAL_TICKS);
    this.minMoodTicks = clamp(this.minMoodTicks, MIN_MOOD_TICKS, MAX_MOOD_TICKS);
    this.maxMoodTicks = clamp(this.maxMoodTicks, MIN_MOOD_TICKS, MAX_MOOD_TICKS);
    this.treatsToBefriend = clamp(this.treatsToBefriend, 1, MAX_TREATS_TO_BEFRIEND);
    this.warnRadius = clamp(this.warnRadius, 0, MAX_WARN_RADIUS);
    if (this.maxMoodTicks < this.minMoodTicks) {
      this.maxMoodTicks = this.minMoodTicks;
    }
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }
}
