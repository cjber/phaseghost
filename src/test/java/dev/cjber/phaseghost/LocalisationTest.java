package dev.cjber.phaseghost;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class LocalisationTest {
  private static final List<String> KEYS =
      List.of(
          "entity.phaseghost.ghost",
          "item.phaseghost.ghost_spawn_egg",
          "message.phaseghost.treats",
          "message.phaseghost.befriended",
          "advancements.phaseghost.befriend_ghost.title",
          "advancements.phaseghost.befriend_ghost.description",
          "advancements.phaseghost.ruffled_ghost.title",
          "advancements.phaseghost.ruffled_ghost.description");

  @Test
  void everyGameStringHasEnglishText() throws Exception {
    try (InputStream stream =
        LocalisationTest.class.getResourceAsStream("/assets/phaseghost/lang/en_us.json")) {
      assertNotNull(stream, "en_us.json is on the classpath");
      JsonObject lang =
          JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
              .getAsJsonObject();
      for (String key : KEYS) {
        assertTrue(lang.has(key), "en_us.json has " + key);
        String value = lang.get(key).getAsString();
        assertFalse(value.isBlank(), key + " is not empty");
        assertFalse(value.contains("\u2014") || value.contains("\u2013"), key + " has no dashes");
      }
    }
  }

  @Test
  void advancementFilesAreOnTheClasspath() {
    for (String name : List.of("befriend_ghost", "ruffled_ghost")) {
      assertNotNull(
          LocalisationTest.class.getResourceAsStream(
              "/data/phaseghost/advancement/" + name + ".json"),
          name + " advancement is packaged");
    }
  }
}
