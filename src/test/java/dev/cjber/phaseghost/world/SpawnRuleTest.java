package dev.cjber.phaseghost.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SpawnRuleTest {
  @Test
  void nightNeedsDarkness() {
    assertTrue(SpawnRule.allowed(true, false, 0));
    assertTrue(SpawnRule.allowed(true, false, 7));
    assertFalse(SpawnRule.allowed(true, false, 8));
  }

  @Test
  void daylightNeedsAHauntedStructure() {
    assertFalse(SpawnRule.allowed(false, false, 0));
    assertTrue(SpawnRule.allowed(false, true, 0));
  }

  @Test
  void hauntedStructuresStillNeedDarkness() {
    assertFalse(SpawnRule.allowed(false, true, 12));
    assertFalse(SpawnRule.allowed(true, true, 12));
  }
}
