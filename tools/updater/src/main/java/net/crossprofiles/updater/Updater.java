package net.crossprofiles.updater;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Installs the newest Profiles addon. A double click updates and offers to do that automatically from then on.
 * <pre>
 *   java -jar Profiles-Update.jar            update, then offer automatic updates
 *   java -jar Profiles-Update.jar --install  update and set up automatic updates without a question
 *   java -jar Profiles-Update.jar --start    update, then open LabyMod
 *   java -jar Profiles-Update.jar --quiet    update without any window
 * </pre>
 */
public final class Updater {

  private static final String RELEASE = "https://github.com/JoxoTV/profiles/releases/latest/download/";
  private static final String TITLE = "Profiles";
  /** After the start of the computer it can take a while until the network is there. */
  private static final int QUIET_TRIES = 12;
  /** How often to look whether the game is closed, and for how long. */
  private static final Duration GAME_PAUSE = Duration.ofSeconds(5);
  private static final Duration GAME_PATIENCE = Duration.ofHours(12);

  private final HttpClient client = HttpClient.newBuilder()
      .followRedirects(HttpClient.Redirect.NORMAL)
      .connectTimeout(Duration.ofSeconds(5))
      .build();
  private final Installer installer;
  private final String release;
  private final boolean quiet;
  private final Duration gamePause;

  Updater(Installer installer, String release, boolean quiet, Duration gamePause) {
    this.installer = installer;
    this.release = release;
    this.quiet = quiet;
    this.gamePause = gamePause;
  }

  public static void main(String[] args) throws IOException, InterruptedException, URISyntaxException {
    Path self = Path.of(Updater.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    String mode = args.length > 0 ? args[0] : modeOf(self);
    Updater updater = new Updater(Installer.forThisComputer(), RELEASE, mode.equals("--quiet"), GAME_PAUSE);
    boolean updated = updater.update();
    String appData = System.getenv("APPDATA");
    if (appData != null) {
      Autostart autostart = new Autostart(Path.of(appData), desktop());
      switch (mode) {
        case "--install" -> updater.setUp(autostart, self);
        case "--start" -> updater.startLabyMod(autostart);
        case "" -> {
          if (updated && updater.ask("Soll Profiles ab jetzt von selbst aktuell bleiben?")) {
            updater.setUp(autostart, self);
          }
        }
        default -> {
        }
      }
    }
    System.exit(updated ? 0 : 1);
  }

  /** The installed copies are opened without arguments, so their place tells them what to do. */
  static String modeOf(Path self) {
    if (self.getFileName().toString().equals(Autostart.STARTER_NAME)) {
      return "--start";
    }
    return self.getParent() != null && self.getParent().endsWith("Startup") ? "--quiet" : "";
  }

  /** Downloads the newest version and installs it everywhere. The old one stays if anything goes wrong. */
  boolean update() throws IOException, InterruptedException {
    if (this.installer.addonFolders().isEmpty()) {
      this.tell("LabyMod wurde nicht gefunden. Starte es einmal und versuche es dann nochmal.");
      return false;
    }
    Path download = Files.createTempFile("profiles-release", ".jar");
    try {
      if (!this.download(Installer.JAR_NAME, download) || Installer.version(download) == null) {
        this.tell("Der Download hat nicht geklappt. Deine bisherige Version bleibt drin.");
        return false;
      }
      if (!this.installer.install(download).busy().isEmpty()) {
        this.tell("Minecraft läuft noch. Das Update kommt von selbst, sobald du es schließt.");
        if (!this.installAfterTheGame(download)) {
          return false;
        }
      }
      this.tell("Profiles " + Installer.version(download) + " ist installiert.");
      return true;
    } finally {
      Files.deleteIfExists(download);
    }
  }

  /** The running game keeps its jar locked, so this tries again until it is closed. */
  private boolean installAfterTheGame(Path download) throws IOException, InterruptedException {
    long end = System.nanoTime() + GAME_PATIENCE.toNanos();
    while (System.nanoTime() < end) {
      Thread.sleep(this.gamePause);
      if (this.installer.install(download).busy().isEmpty()) {
        return true;
      }
    }
    return false;
  }

  private boolean download(String file, Path target) throws InterruptedException {
    HttpRequest request = HttpRequest.newBuilder(URI.create(this.release + file)).timeout(Duration.ofSeconds(60)).build();
    int tries = this.quiet ? QUIET_TRIES : 2;
    for (int i = 0; i < tries; i++) {
      try {
        if (this.client.send(request, HttpResponse.BodyHandlers.ofFile(target)).statusCode() == 200) {
          return true;
        }
      } catch (IOException offline) {
        // Try again below.
      }
      if (i < tries - 1) {
        Thread.sleep(this.quiet ? 10_000L : 1_000L);
      }
    }
    return false;
  }

  private void setUp(Autostart autostart, Path self) throws IOException {
    autostart.setUp(self);
    this.tell("Automatische Updates sind eingerichtet.\nZum Abschalten lösche diese beiden Dateien:\n"
        + autostart.autostartCopy() + "\n" + autostart.desktopCopy());
  }

  private void startLabyMod(Autostart autostart) throws IOException {
    String programData = System.getenv().getOrDefault("ProgramData", "C:/ProgramData");
    Path shortcut = autostart.labyModShortcut(Path.of(programData));
    if (shortcut == null) {
      this.tell("LabyMod wurde im Startmenü nicht gefunden. Bitte öffne es selbst, das Update ist schon drin.");
    } else {
      Desktop.getDesktop().open(shortcut.toFile());
    }
  }

  /** Windows can move the desktop into OneDrive. The usual folder is only right if it is not there. */
  private static Path desktop() {
    Path home = Path.of(System.getProperty("user.home"));
    String oneDrive = System.getenv("OneDrive");
    for (Path folder : oneDrive == null ? List.<Path>of() : List.of(Path.of(oneDrive, "Desktop"))) {
      if (Files.isDirectory(folder)) {
        return folder;
      }
    }
    return home.resolve("Desktop");
  }

  // --- messages ---

  private boolean windows() {
    return !this.quiet && System.console() == null && !GraphicsEnvironment.isHeadless();
  }

  private void tell(String message) {
    System.out.println(message);
    if (this.windows()) {
      JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private boolean ask(String question) {
    return this.windows() && JOptionPane.showConfirmDialog(null, question, TITLE, JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
  }
}
