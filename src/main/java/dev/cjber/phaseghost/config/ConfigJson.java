package dev.cjber.phaseghost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

/** Parses and writes the phaseghost config JSON. */
public final class ConfigJson {
  private static final Gson GSON =
      new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

  private ConfigJson() {}

  public static GhostConfig parse(String json) {
    if (json == null || json.isBlank()) {
      throw new JsonParseException("Config is empty");
    }
    GhostConfig config = GSON.fromJson(json, GhostConfig.class);
    if (config == null) {
      throw new JsonParseException("Config is empty");
    }
    config.normalize();
    return config;
  }

  public static String toJson(GhostConfig config) {
    return GSON.toJson(config) + System.lineSeparator();
  }
}
