package dev.cjber.phaseghost.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads config/phaseghost.json and creates it with defaults on first run. */
public final class ConfigFile {
  public static final String FILE_NAME = "phaseghost.json";

  private ConfigFile() {}

  public static GhostConfig load(Path configDir) throws IOException {
    Path file = configDir.resolve(FILE_NAME);
    if (!Files.isRegularFile(file)) {
      Files.createDirectories(configDir);
      GhostConfig defaults = GhostConfig.defaults();
      Files.writeString(file, ConfigJson.toJson(defaults));
      return defaults;
    }
    return ConfigJson.parse(Files.readString(file));
  }
}
