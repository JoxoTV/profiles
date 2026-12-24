package net.crossprofiles.updater;

import java.nio.file.Path;
import java.util.Locale;

/** Ways to start the updater. */
enum Mode {
  /** Double click: update, then offer automatic updates. */
  ASK(true, true, true),
  /** --install: update and set up automatic updates without a question. */
  INSTALL(true, true, true),
  /** --start: update, then open LabyMod. It only speaks up if something is wrong. */
  START(false, true, false),
  /** --quiet: update without any window. */
  QUIET(false, false, true);

  final boolean tellsSuccess;
  final boolean tellsProblems;
  /** Whether the update waits until the running game is closed. */
  final boolean waitsForGame;

  Mode(boolean tellsSuccess, boolean tellsProblems, boolean waitsForGame) {
    this.tellsSuccess = tellsSuccess;
    this.tellsProblems = tellsProblems;
    this.waitsForGame = waitsForGame;
  }

  /** The installed copies are opened without arguments, so their place tells them what to do. */
  static Mode of(Path updater, String... arguments) {
    for (Mode mode : values()) {
      if (arguments.length > 0 && arguments[0].equals("--" + mode.name().toLowerCase(Locale.ROOT))) {
        return mode;
      }
    }
    if (updater.getFileName().toString().equals(Autostart.STARTER_NAME)) {
      return START;
    }
    return updater.getParent() != null && updater.getParent().endsWith("Startup") ? QUIET : ASK;
  }
}
