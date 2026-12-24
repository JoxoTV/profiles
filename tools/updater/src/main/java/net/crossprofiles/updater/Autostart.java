package net.crossprofiles.updater;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Two copies of the updater on Windows: one runs at every start of the computer, and one on the desktop updates
 * Profiles right before it opens LabyMod. They know their job by their place.
 */
final class Autostart {

  static final String STARTER_NAME = "LabyMod mit Profiles.jar";
  private static final String START_MENU = "Microsoft/Windows/Start Menu/Programs";

  private final Path appData;
  private final Path desktop;

  Autostart(Path appData, Path desktop) {
    this.appData = appData;
    this.desktop = desktop;
  }

  Path autostartCopy() {
    return this.appData.resolve(START_MENU).resolve("Startup/Profiles-Update.jar");
  }

  Path desktopCopy() {
    return this.desktop.resolve(STARTER_NAME);
  }

  void setUp(Path updater) throws IOException {
    for (Path copy : List.of(this.autostartCopy(), this.desktopCopy())) {
      Files.createDirectories(copy.getParent());
      if (!Files.exists(copy) || !Files.isSameFile(updater, copy)) {
        Files.copy(updater, copy, StandardCopyOption.REPLACE_EXISTING);
      }
      // The first version of the updater was a batch file. Both together would do everything twice.
      Files.deleteIfExists(copy.resolveSibling(copy.getFileName().toString().replace(".jar", ".cmd")));
    }
  }

  /** Shortcut to LabyMod from the start menu or the desktop, or null if there is none. */
  Path labyModShortcut(Path programData) throws IOException {
    for (Path folder : List.of(this.appData.resolve(START_MENU), programData.resolve(START_MENU), this.desktop)) {
      if (!Files.isDirectory(folder)) {
        continue;
      }
      try (Stream<Path> files = Files.walk(folder, 4)) {
        Path found = files.filter(Autostart::opensLabyMod).findFirst().orElse(null);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static boolean opensLabyMod(Path file) {
    String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
    return name.endsWith(".lnk") && name.contains("laby") && !name.contains("uninstall") && !name.contains("deinstall");
  }
}
