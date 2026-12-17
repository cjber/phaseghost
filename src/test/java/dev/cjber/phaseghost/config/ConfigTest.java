package dev.cjber.phaseghost.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigTest {
  @Test
  void defaultsRoundTripThroughJson() {
    GhostConfig defaults = GhostConfig.defaults();
    GhostConfig parsed = ConfigJson.parse(ConfigJson.toJson(defaults));
    assertEquals(defaults.naturalSpawns, parsed.naturalSpawns);
    assertEquals(defaults.spawnWeight, parsed.spawnWeight);
    assertEquals(defaults.prankRadius, parsed.prankRadius);
    assertEquals(defaults.prankIntervalTicks, parsed.prankIntervalTicks);
    assertEquals(defaults.minMoodTicks, parsed.minMoodTicks);
    assertEquals(defaults.maxMoodTicks, parsed.maxMoodTicks);
    assertEquals(defaults.pranksEnabled, parsed.pranksEnabled);
    assertEquals(defaults.hauntedStructures, parsed.hauntedStructures);
    assertEquals(defaults.treatsToBefriend, parsed.treatsToBefriend);
    assertEquals(defaults.warnRadius, parsed.warnRadius);
  }

  @Test
  void friendshipAndPrankOptionsHaveSafeDefaultsAndLimits() {
    GhostConfig defaults = GhostConfig.defaults();
    assertTrue(defaults.pranksEnabled);
    assertTrue(defaults.hauntedStructures);
    assertEquals(3, defaults.treatsToBefriend);
    assertEquals(12, defaults.warnRadius);

    GhostConfig parsed =
        ConfigJson.parse(
            "{\"pranksEnabled\": false, \"treatsToBefriend\": 0, \"warnRadius\": 500}");
    assertFalse(parsed.pranksEnabled);
    assertEquals(1, parsed.treatsToBefriend);
    assertEquals(32, parsed.warnRadius);

    parsed = ConfigJson.parse("{\"treatsToBefriend\": 99, \"warnRadius\": -4}");
    assertEquals(20, parsed.treatsToBefriend);
    assertEquals(0, parsed.warnRadius);
  }

  @Test
  void partialJsonKeepsDefaults() {
    GhostConfig parsed = ConfigJson.parse("{\"prankRadius\": 6, \"naturalSpawns\": false}");
    assertEquals(6, parsed.prankRadius);
    assertFalse(parsed.naturalSpawns);
    assertEquals(8, parsed.spawnWeight);
    assertEquals(70, parsed.prankIntervalTicks);
    assertEquals(400, parsed.minMoodTicks);
    assertEquals(800, parsed.maxMoodTicks);
  }

  @Test
  void normalizeClampsOutOfRangeValues() {
    GhostConfig config = new GhostConfig();
    config.spawnWeight = 500;
    config.prankRadius = 0;
    config.prankIntervalTicks = 1;
    config.minMoodTicks = 9000;
    config.maxMoodTicks = 10;
    config.normalize();
    assertEquals(100, config.spawnWeight);
    assertEquals(1, config.prankRadius);
    assertEquals(10, config.prankIntervalTicks);
    assertEquals(9000, config.minMoodTicks);
    assertEquals(9000, config.maxMoodTicks);

    config = new GhostConfig();
    config.spawnWeight = -3;
    config.prankRadius = 99;
    config.prankIntervalTicks = 99999;
    config.minMoodTicks = 1;
    config.maxMoodTicks = 99999;
    config.normalize();
    assertEquals(0, config.spawnWeight);
    assertEquals(8, config.prankRadius);
    assertEquals(600, config.prankIntervalTicks);
    assertEquals(40, config.minMoodTicks);
    assertEquals(24000, config.maxMoodTicks);
  }

  @Test
  void rejectsEmptyJson() {
    assertThrows(JsonParseException.class, () -> ConfigJson.parse(""));
    assertThrows(JsonParseException.class, () -> ConfigJson.parse("null"));
  }

  @Test
  void loadCreatesDefaultFileOnFirstRun(@TempDir Path tempDir) throws Exception {
    Path dir = tempDir.resolve("config");
    GhostConfig loaded = ConfigFile.load(dir);
    Path file = dir.resolve(ConfigFile.FILE_NAME);
    assertTrue(Files.isRegularFile(file));
    assertEquals(8, loaded.spawnWeight);
    assertTrue(Files.readString(file).contains("\"prankRadius\": 4"));
  }

  @Test
  void loadReadsEditedFile(@TempDir Path tempDir) throws Exception {
    Path dir = tempDir.resolve("config");
    Files.createDirectories(dir);
    Files.writeString(
        dir.resolve(ConfigFile.FILE_NAME),
        "{\"naturalSpawns\": false, \"spawnWeight\": 3, \"prankRadius\": 7}");
    GhostConfig loaded = ConfigFile.load(dir);
    assertFalse(loaded.naturalSpawns);
    assertEquals(3, loaded.spawnWeight);
    assertEquals(7, loaded.prankRadius);
  }
}
