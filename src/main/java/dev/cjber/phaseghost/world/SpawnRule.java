package dev.cjber.phaseghost.world;

/** When a Ghost may appear on its own, free of game types. */
public final class SpawnRule {
  public static final int MAX_LIGHT = 7;

  private SpawnRule() {}

  /** Dark places at night, or dark places inside a haunted structure at any hour. */
  public static boolean allowed(boolean night, boolean hauntedStructure, int light) {
    return light <= MAX_LIGHT && (night || hauntedStructure);
  }
}
