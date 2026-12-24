package net.crossprofiles.updater;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Finds every place from which LabyMod loads addons and puts the new version there. */
final class Installer {

  static final String JAR_NAME = "profiles-release.jar";
  private static final Pattern NAMESPACE = Pattern.compile("\"namespace\"\\s*:\\s*\"profiles\"");
  private static final Pattern VERSION = Pattern.compile("\"version\"\\s*:\\s*\"([^\"]*)\"");

  /** @param busy folders whose jar the running game does not let go */
  record Result(List<Path> updated, List<Path> busy) {
  }

  private final Path home;
  private final Path appData;

  /** @param appData the Windows folder of that name, or null on other systems */
  Installer(Path home, Path appData) {
    this.home = home;
    this.appData = appData;
  }

  static Installer forThisComputer() {
    String appData = System.getenv("APPDATA");
    return new Installer(Path.of(System.getProperty("user.home")), appData == null ? null : Path.of(appData));
  }

  /** The Laby Launcher gives every instance its own addons folder. Older setups share one. */
  List<Path> addonFolders() throws IOException {
    List<Path> folders = new ArrayList<>();
    if (this.appData == null) {
      addFolder(folders, this.home.resolve(".minecraft/labymod-neo/addons"));
      addFolder(folders, this.home.resolve("Library/Application Support/minecraft/labymod-neo/addons"));
      return folders;
    }
    addFolder(folders, this.appData.resolve(".minecraft/labymod-neo/addons"));
    Path instances = this.appData.resolve("LabyMod/instances");
    if (Files.isDirectory(instances)) {
      try (DirectoryStream<Path> entries = Files.newDirectoryStream(instances)) {
        for (Path instance : entries) {
          addFolder(folders, instance.resolve("addons"));
        }
      }
    }
    return folders;
  }

  private static void addFolder(List<Path> folders, Path folder) {
    if (Files.isDirectory(folder)) {
      folders.add(folder);
    }
  }

  Result install(Path newJar) throws IOException {
    List<Path> updated = new ArrayList<>();
    List<Path> busy = new ArrayList<>();
    for (Path folder : this.addonFolders()) {
      try {
        installInto(folder, newJar);
        updated.add(folder);
      } catch (IOException inUse) {
        busy.add(folder);
      }
    }
    return new Result(updated, busy);
  }

  private static void installInto(Path folder, Path newJar) throws IOException {
    Path target = folder.resolve(JAR_NAME);
    Path temporary = folder.resolve(JAR_NAME + ".new");
    try {
      Files.copy(newJar, temporary, StandardCopyOption.REPLACE_EXISTING);
      Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(temporary);
    }
    // LabyMod loads only one jar of an addon. A second one under another name could hide the new version.
    try (DirectoryStream<Path> jars = Files.newDirectoryStream(folder, "*.jar")) {
      for (Path jar : jars) {
        if (!Files.isSameFile(jar, target) && version(jar) != null) {
          Files.move(jar, jar.resolveSibling(jar.getFileName() + ".old"), StandardCopyOption.REPLACE_EXISTING);
        }
      }
    }
  }

  /** Version of a Profiles jar, or null if the file is something else. */
  static String version(Path jar) {
    try (ZipFile zip = new ZipFile(jar.toFile())) {
      ZipEntry entry = zip.getEntry("addon.json");
      if (entry == null) {
        return null;
      }
      String info = new String(zip.getInputStream(entry).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
      Matcher version = VERSION.matcher(info);
      return NAMESPACE.matcher(info).find() && version.find() ? version.group(1) : null;
    } catch (IOException broken) {
      return null;
    }
  }
}
