package com.logandhillon.fptgame;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class GameLauncher {
    private GameLauncher() {}

    public static void main(String[] args) throws IOException {
        String configuredPath = System.getProperty("LGL_BASE_PATH");
        Path basePath = configuredPath == null || configuredPath.isBlank()
                        ? defaultBasePath()
                        : Path.of(configuredPath);
        basePath = basePath.toAbsolutePath().normalize();
        Files.createDirectories(basePath);
        System.setProperty("LGL_BASE_PATH", basePath.toString());

        GameHandler.main(args);
    }

    private static Path defaultBasePath() {
        String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        Path home = Path.of(System.getProperty("user.home"));

        if (osName.contains("mac")) {
            return home.resolve("Library/Application Support/logangamelib/crossing-paths");
        }
        if (osName.contains("win")) {
            String appData = System.getenv("APPDATA");
            Path roaming = appData == null || appData.isBlank()
                           ? home.resolve("AppData/Roaming")
                           : Path.of(appData);
            return roaming.resolve("logangamelib/crossing-paths");
        }

        String stateHome = System.getenv("XDG_STATE_HOME");
        Path stateDirectory = stateHome == null || stateHome.isBlank() || !Path.of(stateHome).isAbsolute()
                              ? home.resolve(".local/state")
                              : Path.of(stateHome);
        return stateDirectory.resolve("logangamelib/crossing-paths");
    }
}
