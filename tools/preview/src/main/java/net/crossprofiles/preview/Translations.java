package net.crossprofiles.preview;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Texts of the addon by their full key, for example profiles.badge.og.name. */
public final class Translations {

  private static final Pattern PART = Pattern.compile("\"([^\"]*)\"\\s*:\\s*(\\{|\"((?:[^\"\\\\]|\\\\.)*)\")|}");

  private Translations() {
  }

  /** @param folder assets folder of the addon */
  public static Map<String, String> load(Path folder, String language) throws IOException {
    Map<String, String> result = new HashMap<>();
    Deque<String> path = new ArrayDeque<>();
    Matcher matcher = PART.matcher(Files.readString(folder.resolve("i18n/" + language + ".json")));
    while (matcher.find()) {
      if (matcher.group(1) == null) {
        path.pollLast();
      } else if (matcher.group(3) == null) {
        path.addLast(matcher.group(1));
      } else {
        result.put(String.join(".", path) + "." + matcher.group(1), matcher.group(3));
      }
    }
    return result;
  }
}
