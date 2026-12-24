package net.crossprofiles.backend;

import java.util.Optional;

/** Finds Minecraft accounts by name or UUID. */
interface PlayerDirectory {

  Optional<Player> find(String nameOrUuid);
}
