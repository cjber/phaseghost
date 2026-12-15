package dev.cjber.phaseghost.entity;

import java.util.Locale;

public enum GhostEmotion {
  PLAYFUL,
  CURIOUS,
  SHY,
  GRUMPY;

  public String id() {
    return this.name().toLowerCase(Locale.ROOT);
  }

  public static GhostEmotion byId(String id) {
    for (GhostEmotion emotion : values()) {
      if (emotion.id().equals(id)) {
        return emotion;
      }
    }
    return CURIOUS;
  }
}
