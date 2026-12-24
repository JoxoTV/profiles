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

/** Installs the newest Profiles addon. {@link Mode} lists the ways to start it. */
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
  private final Mode mode;
  private final Duration gamePause;

  Updater(Installer installer, String release, Mode mode, Duration gamePause) {
    this.installer = installer;
    this.release = release;
    this.mode = mode;
    this.gamePause = gamePause;
  }

  public static void main(String[] args) throws IOException, InterruptedException, URISyntaxException {
    Path self = Path.of(Updater.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    Mode mode = Mode.of(self, args);
    Updater updater = new Updater(Installer.forThisComputer(), RELEASE, mode, GAME_PAUSE);
    boolean updated = updater.update();
    String appData = System.getenv("APPDATA");
    if (appData != null) {
      Autostart autostart = new Autostart(Path.of(appData), desktop());
      switch (mode) {
        case ASK -> {
          if (updated && ask("Soll Profiles ab jetzt von selbst aktuell bleiben?")) {
            setUp(autostart, self);
          }
        }
        case INSTALL -> setUp(autostart, self);
        case START -> updater.startLabyMod(autostart);
        case QUIET -> {
        }
      }
    }
    System.exit(updated ? 0 : 1);
  }

  /** Downloads the newest version and installs it everywhere. The old one stays if anything goes wrong. */
  boolean update() throws IOException, InterruptedException {
    List<Path> folders = this.installer.addonFolders();
    if (folders.isEmpty()) {
      this.problem("LabyMod wurde nicht gefunden. Starte es einmal und versuche es dann nochmal.");
      return false;
    }
    Path download = Files.createTempFile("profiles-release", ".jar");
    try {
      if (!this.download(Installer.JAR_NAME, download) || Installer.version(download) == null) {
        this.problem("Der Download hat nicht geklappt. Deine bisherige Version bleibt drin.");
        return false;
      }
      List<Path> busy = Installer.install(download, folders);
      if (!busy.isEmpty()) {
        this.problem(this.mode.waitsForGame
            ? "Minecraft läuft noch. Das Update kommt von selbst, sobald du es schließt."
            : "Minecraft läuft noch. Deshalb bleibt für heute die bisherige Version drin.");
        if (!this.mode.waitsForGame || !this.installAfterTheGame(download, busy)) {
          return false;
        }
      }
      if (this.mode.tellsSuccess) {
        show("Profiles " + Installer.version(download) + " ist installiert.");
      }
      return true;
    } finally {
      Files.deleteIfExists(download);
    }
  }

  /** The running game keeps its jar locked, so this tries the missing folders again until it is closed. */
  private boolean installAfterTheGame(Path download, List<Path> missing) throws InterruptedException {
    long end = System.nanoTime() + GAME_PATIENCE.toNanos();
    List<Path> busy = missing;
    while (!busy.isEmpty() && System.nanoTime() < end) {
      Thread.sleep(this.gamePause);
      busy = Installer.install(download, busy);
    }
    return busy.isEmpty();
  }

  private boolean download(String file, Path target) throws InterruptedException {
    HttpRequest request = HttpRequest.newBuilder(URI.create(this.release + file)).timeout(Duration.ofSeconds(60)).build();
    int tries = this.mode == Mode.QUIET ? QUIET_TRIES : 2;
    for (int i = 0; i < tries; i++) {
      try {
        if (this.client.send(request, HttpResponse.BodyHandlers.ofFile(target)).statusCode() == 200) {
          return true;
        }
      } catch (IOException offline) {
        // Try again below.
      }
      if (i < tries - 1) {
        Thread.sleep(this.mode == Mode.QUIET ? 10_000L : 1_000L);
      }
    }
    return false;
  }

  private static void setUp(Autostart autostart, Path self) throws IOException {
    autostart.setUp(self);
    show("Automatische Updates sind eingerichtet.\nZum Abschalten lösche diese beiden Dateien:\n"
        + autostart.autostartCopy() + "\n" + autostart.desktopCopy());
  }

  private void startLabyMod(Autostart autostart) throws IOException {
    String programData = System.getenv().getOrDefault("ProgramData", "C:/ProgramData");
    Path shortcut = autostart.labyModShortcut(Path.of(programData));
    if (shortcut == null) {
      this.problem("LabyMod wurde im Startmenü nicht gefunden. Bitte öffne es selbst, das Update ist schon drin.");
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

  private void problem(String message) {
    if (this.mode.tellsProblems) {
      show(message);
    }
  }

  private static void show(String message) {
    System.out.println(message);
    if (!GraphicsEnvironment.isHeadless()) {
      JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private static boolean ask(String question) {
    return !GraphicsEnvironment.isHeadless()
        && JOptionPane.showConfirmDialog(null, question, TITLE, JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
  }
}
