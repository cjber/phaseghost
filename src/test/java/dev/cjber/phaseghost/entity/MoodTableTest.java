package dev.cjber.phaseghost.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoodTableTest {
  @Test
  void nightStartsAt13000AndEndsAt23000() {
    assertFalse(MoodTable.isNight(0));
    assertFalse(MoodTable.isNight(12999));
    assertTrue(MoodTable.isNight(13000));
    assertTrue(MoodTable.isNight(18000));
    assertTrue(MoodTable.isNight(23000));
    assertFalse(MoodTable.isNight(23001));
    assertFalse(MoodTable.isNight(24000));
    assertFalse(MoodTable.isNight(-1));
  }

  @Test
  void nightFavoursPlayfulAndGrumpy() {
    int dayCheer = count(GhostEmotion.PLAYFUL, false) + count(GhostEmotion.GRUMPY, false);
    int nightCheer = count(GhostEmotion.PLAYFUL, true) + count(GhostEmotion.GRUMPY, true);
    assertTrue(nightCheer * MoodTable.totalWeight(false) > dayCheer * MoodTable.totalWeight(true));

    assertEquals(5, MoodTable.totalWeight(false));
    assertEquals(6, MoodTable.totalWeight(true));
  }

  @Test
  void poolsContainEveryMoodAndWrapRolls() {
    for (boolean night : new boolean[] {false, true}) {
      int total = MoodTable.totalWeight(night);
      for (GhostEmotion emotion : GhostEmotion.values()) {
        assertTrue(count(emotion, night) > 0, emotion + " should be in the pool");
      }
      for (int roll = 0; roll < total; roll++) {
        assertEquals(MoodTable.choose(night, roll), MoodTable.choose(night, roll + total));
        assertEquals(MoodTable.choose(night, roll), MoodTable.choose(night, roll - total));
      }
    }
  }

  @Test
  void friendsOnlyChooseCheerfulMoods() {
    for (int roll = -5; roll < 20; roll++) {
      GhostEmotion mood = MoodTable.chooseFriend(roll);
      assertTrue(mood == GhostEmotion.PLAYFUL || mood == GhostEmotion.CURIOUS, mood.toString());
    }
    assertEquals(MoodTable.chooseFriend(1), MoodTable.chooseFriend(1 + MoodTable.friendWeight()));
  }

  @Test
  void emotionIdsRoundTripAndUnknownFallsBackToCurious() {
    for (GhostEmotion emotion : GhostEmotion.values()) {
      assertEquals(emotion, GhostEmotion.byId(emotion.id()));
    }
    assertEquals(GhostEmotion.CURIOUS, GhostEmotion.byId("unknown"));
  }

  private static int count(GhostEmotion emotion, boolean night) {
    int total = 0;
    for (int roll = 0; roll < MoodTable.totalWeight(night); roll++) {
      if (MoodTable.choose(night, roll) == emotion) {
        total++;
      }
    }
    return total;
  }
}
