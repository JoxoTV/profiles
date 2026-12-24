package net.crossprofiles.backend;

import java.io.IOException;
import java.nio.file.Path;
import java.time.InstantSource;

/** Starts the backend that all players of one community share. */
public final class Main {

  private Main() {
  }

  public static void main(String[] args) throws IOException {
    Settings settings = Settings.load(System.getenv(), Path.of("profiles.properties"));
    Database database = Database.open(settings.databasePath());
    PlayerDirectory directory = new MojangDirectory(settings.labyNetToken());
    ProfileService service = new ProfileService(database, settings, directory, InstantSource.system());
    ApiServer server = new ApiServer(service, settings, InstantSource.system());
    server.start();
    System.out.println("Profiles backend is running on port " + server.port());
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      server.stop();
      database.close();
    }));
  }
}
