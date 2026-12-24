package net.crossprofiles.updater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class UpdaterTest {

  @TempDir
  Path root;
  private HttpServer server;
  private Path oldFolder;
  private Path instanceFolder;

  @BeforeEach
  void start() throws IOException {
    this.oldFolder = Files.createDirectories(this.root.resolve("app data/.minecraft/labymod-neo/addons"));
    this.instanceFolder = Files.createDirectories(this.root.resolve("app data/LabyMod/instances/1111-2222/addons"));
    Files.createDirectories(this.root.resolve("app data/LabyMod/instances/without-addons"));
    byte[] release = Files.readAllBytes(jar(this.root.resolve("release.jar"), "profiles", "2.0.0"));
    this.server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    this.server.createContext("/ok/" + Installer.JAR_NAME, exchange -> {
      try (exchange) {
        exchange.sendResponseHeaders(200, release.length);
        exchange.getResponseBody().write(release);
      }
    });
    this.server.start();
  }

  @AfterEach
  void stop() {
    this.server.stop(0);
  }

  private static Path jar(Path file, String namespace, String version) throws IOException {
    try (OutputStream out = Files.newOutputStream(file); ZipOutputStream zip = new ZipOutputStream(out)) {
      zip.putNextEntry(new ZipEntry("addon.json"));
      zip.write(("{\"namespace\":\"" + namespace + "\",\"version\":\"" + version + "\"}").getBytes());
    }
    return file;
  }

  private Updater updater(String path) {
    String address = "http://127.0.0.1:" + this.server.getAddress().getPort() + path;
    return new Updater(new Installer(this.root.resolve("home"), this.root.resolve("app data")), address, Mode.INSTALL, Duration.ofMillis(50));
  }

  @Test
  void everyAddonsFolderGetsTheNewVersion() throws Exception {
    jar(this.instanceFolder.resolve(Installer.JAR_NAME), "profiles", "1.0.0");
    assertTrue(this.updater("/ok/").update());
    for (Path folder : List.of(this.oldFolder, this.instanceFolder)) {
      assertEquals("2.0.0", Installer.version(folder.resolve(Installer.JAR_NAME)));
      assertFalse(Files.exists(folder.resolve(Installer.JAR_NAME + ".new")));
    }
    assertFalse(Files.exists(this.root.resolve("app data/LabyMod/instances/without-addons/addons")));
  }

  @Test
  void anOldJarWithAnotherNameIsPutAside() throws Exception {
    jar(this.instanceFolder.resolve("Profiles (1).jar"), "profiles", "1.1.8");
    jar(this.instanceFolder.resolve("other.jar"), "globaltags", "3.0.0");
    assertTrue(this.updater("/ok/").update());
    assertTrue(Files.exists(this.instanceFolder.resolve("Profiles (1).jar.old")));
    assertFalse(Files.exists(this.instanceFolder.resolve("Profiles (1).jar")));
    assertTrue(Files.exists(this.instanceFolder.resolve("other.jar")), "other addons stay");
  }

  @Test
  void aFailedDownloadChangesNothing() throws Exception {
    jar(this.oldFolder.resolve(Installer.JAR_NAME), "profiles", "1.0.0");
    assertFalse(this.updater("/missing/").update());
    assertEquals("1.0.0", Installer.version(this.oldFolder.resolve(Installer.JAR_NAME)));
  }

  @Test
  void withoutLabyModThereIsNothingToDo() throws Exception {
    Installer nothing = new Installer(this.root.resolve("home"), this.root.resolve("empty"));
    assertTrue(nothing.addonFolders().isEmpty());
    assertFalse(new Updater(nothing, "http://127.0.0.1:1/", Mode.INSTALL, Duration.ZERO).update());
  }

  @Test
  void linuxAndMacHaveTheirOwnFolders() throws Exception {
    Path linux = Files.createDirectories(this.root.resolve("home/.minecraft/labymod-neo/addons"));
    assertEquals(List.of(linux), new Installer(this.root.resolve("home"), null).addonFolders());
  }

  @Test
  void onlyTheMissingFoldersAreTriedAgain() throws Exception {
    Path release = this.root.resolve("release.jar");
    Path gone = this.root.resolve("not there");
    assertEquals(List.of(gone), Installer.install(release, List.of(this.oldFolder, gone, this.instanceFolder)));
    Files.delete(this.oldFolder.resolve(Installer.JAR_NAME));
    Files.createDirectories(gone);
    assertEquals(List.of(), Installer.install(release, List.of(gone)));
    assertEquals("2.0.0", Installer.version(gone.resolve(Installer.JAR_NAME)));
    assertFalse(Files.exists(this.oldFolder.resolve(Installer.JAR_NAME)), "finished folders are left alone");
  }

  /** Windows does not let anybody replace a jar that the game has open. */
  @Test
  @EnabledOnOs(OS.WINDOWS)
  void theUpdateWaitsUntilTheGameIsClosed() throws Exception {
    Path inUse = jar(this.oldFolder.resolve(Installer.JAR_NAME), "profiles", "1.0.0");
    CompletableFuture<Boolean> update;
    try (RandomAccessFile game = new RandomAccessFile(inUse.toFile(), "r")) {
      update = CompletableFuture.supplyAsync(() -> {
        try {
          return this.updater("/ok/").update();
        } catch (IOException | InterruptedException exception) {
          throw new IllegalStateException(exception);
        }
      });
      Thread.sleep(1500);
      assertFalse(update.isDone());
      assertTrue(game.length() > 0);
      assertEquals("2.0.0", Installer.version(this.instanceFolder.resolve(Installer.JAR_NAME)), "the other folder is updated at once");
    }
    assertTrue(update.get(20, TimeUnit.SECONDS));
    assertEquals("2.0.0", Installer.version(inUse));
  }

  @Test
  void bothCopiesKnowTheirJob() throws Exception {
    Path appData = this.root.resolve("app data");
    Autostart autostart = new Autostart(appData, this.root.resolve("home/Desktop"));
    Path updater = jar(this.root.resolve("Profiles-Update.jar"), "updater", "1");
    Files.createDirectories(autostart.desktopCopy().getParent());
    Path oldStarter = Files.writeString(autostart.desktopCopy().resolveSibling("LabyMod mit Profiles.cmd"), "old");
    autostart.setUp(updater);
    autostart.setUp(autostart.desktopCopy());
    assertFalse(Files.exists(oldStarter));
    assertEquals(Mode.START, Mode.of(autostart.desktopCopy()));
    assertEquals(Mode.QUIET, Mode.of(autostart.autostartCopy()));
    assertEquals(Mode.ASK, Mode.of(updater));
    assertEquals(Mode.INSTALL, Mode.of(updater, "--install"));
    assertEquals(-1, Files.mismatch(updater, autostart.autostartCopy()));
  }

  @Test
  void theStarterFindsLabyMod() throws Exception {
    Path menu = Files.createDirectories(this.root.resolve("app data/Microsoft/Windows/Start Menu/Programs/LabyMod"));
    Autostart autostart = new Autostart(this.root.resolve("app data"), this.root.resolve("home/Desktop"));
    Files.createFile(menu.resolve("Uninstall LabyMod.lnk"));
    assertNull(autostart.labyModShortcut(this.root.resolve("program data")));
    Path launcher = Files.createFile(menu.resolve("LabyMod Launcher.lnk"));
    assertEquals(launcher, autostart.labyModShortcut(this.root.resolve("program data")));
  }
}
