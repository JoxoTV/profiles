package net.crossprofiles.site;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.RankCatalog;

/** Everybody in team.json who has a rank of the team or is a designer, from the highest to the lowest rank. */
final class Team {

  /** @param rank in its stored form, so OWNER for the founder */
  record Member(String name, String rank) {
  }

  private static final Pattern ENTRY = Pattern.compile("\\{\\s*\"name\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"rank\"\\s*:\\s*\"([^\"]*)\"\\s*}");

  /** Designer is a badge and not a rank, but designers belong to the team. */
  static final String DESIGNER = "DESIGNER";
  static final List<String> RANKS = List.of(RankCatalog.OWNER, "MOD", "TEAM", DESIGNER);

  private Team() {
  }

  static List<Member> read(Path file) throws IOException {
    List<Member> members = new ArrayList<>();
    Matcher entry = ENTRY.matcher(Files.readString(file));
    while (entry.find()) {
      String rank = entry.group(2).equalsIgnoreCase(DESIGNER) ? DESIGNER : RankCatalog.parse(entry.group(2));
      if (!PlayerNames.isValid(entry.group(1)) || !RANKS.contains(rank == null ? "" : rank)) {
        throw new IOException("team.json has a wrong entry: " + entry.group());
      }
      members.add(new Member(entry.group(1), rank));
    }
    members.sort(Comparator.comparingInt((Member member) -> RANKS.indexOf(member.rank())).thenComparing(Member::name, String.CASE_INSENSITIVE_ORDER));
    return members;
  }
}
