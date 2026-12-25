package net.crossprofiles.discord;

import java.util.List;

/** How the Discord server of Profiles looks: its roles, channels, and texts. */
final class ServerPlan {

  // Permissions, see https://docs.discord.com/developers/topics/permissions
  static final long ADMINISTRATOR = 1L << 3;
  static final long VIEW = 1L << 10;
  static final long SEND = 1L << 11;
  static final long CONNECT = 1L << 20;
  static final long THREADS = 1L << 35 | 1L << 36 | 1L << 38;
  /** Kick, ban, audit log, messages, mute, move, nicknames, threads, and time-outs. */
  static final long MODERATE = 1L << 1 | 1L << 2 | 1L << 7 | 1L << 13 | 1L << 22 | 1L << 24 | 1L << 27 | 1L << 34 | 1L << 40;

  /** @param own true for a role that stands on its own in the list of members */
  record Role(String name, int color, long permissions, boolean own) {
  }

  /** Who can use a channel. */
  enum Access {
    /** Everybody can write. */
    OPEN,
    /** Everybody can read, but only the team can write. */
    READ,
    /** Only the team can see it. */
    TEAM
  }

  enum Kind {
    TEXT(0), VOICE(2), NEWS(5), FORUM(15);

    final int number;

    Kind(int number) {
      this.number = number;
    }
  }

  /** @param message text that the bot writes into the channel, or an empty text */
  record Channel(String name, Kind kind, Access access, String topic, String message) {

    Channel(String name, Kind kind, Access access, String topic) {
      this(name, kind, access, topic, "");
    }
  }

  record Category(String name, List<Channel> channels) {
  }

  static final String FOUNDER = "Founder";
  static final List<String> TEAM = List.of(FOUNDER, "Mod", "Team");
  static final String UPDATES = "Updates";
  static final String EVENTS = "Events";

  static final String WELCOME = "👋・willkommen";
  static final String RULES = "📜・regeln";
  static final String NEWS = "📢・ankündigungen";
  static final String CHAT = "💬・chat";
  static final String TEAM_CHAT = "🔒・team-chat";

  /** From the highest to the lowest one. The ranks and badges are the ones from the addon. */
  static final List<Role> ROLES = List.of(
      new Role(FOUNDER, 0xE04848, ADMINISTRATOR, true),
      new Role("Mod", 0x4C8CF0, MODERATE, true),
      new Role("Team", 0xFF7C90, 1L << 13 | 1L << 34 | 1L << 40, true),
      new Role("Legend", 0xA860F0, 0, true),
      new Role("VIP+", 0xF89030, 0, true),
      new Role("VIP", 0x40C060, 0, true),
      new Role("Champion", 0xFFC840, 0, false),
      new Role("Designer", 0xD8A060, 0, false),
      new Role("Creator", 0x9C9CB4, 0, false),
      new Role("Beta-Tester", 0x60D050, 0, false),
      new Role("Bug Hunter", 0x3CB048, 0, false),
      new Role("Member", 0xC09060, 0, false),
      new Role(UPDATES, 0, 0, false),
      new Role(EVENTS, 0, 0, false)
  );

  static final List<Category> CATEGORIES = List.of(
      new Category("📌 INFOS", List.of(
          new Channel(WELCOME, Kind.TEXT, Access.READ, "Hier fängst du an.", """
              # Willkommen bei Profiles! :wave:
              Profiles ist ein Addon für LabyMod 4 mit deinem eigenen Profil in Pixel-Art: Frames, animierte Dekos, Badges, Ränge und Emojis.

              :rocket: **Herunterladen:** <https://github.com/JoxoTV/profiles/releases/latest>
              :star: **Alles auf GitHub:** <https://github.com/JoxoTV/profiles>

              **So geht es los**
              1. Lies kurz die Regeln in {regeln}.
              2. Sag Hallo in {chat}.
              3. Brauchst du Hilfe? Dann öffne ein Ticket in {ticket}."""),
          new Channel(RULES, Kind.TEXT, Access.READ, "Kurz und wichtig.", """
              # Regeln
              **1.** Sei nett. Beleidigungen, Hass und Mobbing haben hier keinen Platz.
              **2.** Kein Spam und keine Werbung, auch nicht per Direktnachricht.
              **3.** Keine Inhalte ab 18, nichts Verbotenes, keine Cheats.
              **4.** Gib niemandem dein Passwort oder deine Adresse. Das Team fragt dich nie danach.
              **5.** Schreib in den passenden Kanal.
              **6.** Hör auf das Team. Bei Problemen öffne ein Ticket in {ticket}.

              Es gelten auch die [Regeln von Discord](<https://discord.com/guidelines>)."""),
          new Channel(NEWS, Kind.NEWS, Access.READ, "Neue Versionen und Events."),
          new Channel("🏅・ränge-und-badges", Kind.TEXT, Access.READ, "Was die Rollen bedeuten.", """
              # Ränge und Badges
              Die Rollen hier sind dieselben wie in Profiles.

              :crown: **Founder, Mod und Team** kümmern sich um Profiles.
              :trophy: **Champion:** hat ein Event von JoxoTV gewonnen
              :sparkles: **Designer:** hatte eine Idee für einen Frame oder eine Deko, die ins Addon kam
              :music: **Creator:** zeigt Profiles in Videos oder Streams
              :rocket: **Beta-Tester:** hat in der Beta geholfen
              :fire: **Bug Hunter:** hat Fehler gefunden und gemeldet

              Du hast eine davon verdient? Öffne ein Ticket in {ticket}.""")
      )),
      new Category("💬 COMMUNITY", List.of(
          new Channel(CHAT, Kind.TEXT, Access.OPEN, "Für alles, was Spaß macht."),
          new Channel("🖼️・zeig-dein-profil", Kind.TEXT, Access.OPEN, "Screenshots von deinem Profil."),
          new Channel("💡・ideen", Kind.FORUM, Access.OPEN, "Eine Idee für einen Frame, eine Deko oder ein Badge? Mach einen Beitrag auf."),
          new Channel("🌍・english-chat", Kind.TEXT, Access.OPEN, "For everybody who does not speak German.")
      )),
      new Category("🛟 HILFE", List.of(
          new Channel("🎫・ticket", Kind.TEXT, Access.READ, "Nur du und das Team sehen dein Ticket.", """
              # Brauchst du Hilfe?
              Öffne hier ein Ticket. Nur du und das Team können es lesen.

              **Gut für ein Ticket:** Fragen zum Addon, Bewerbungen, Probleme mit anderen Spielern, ein verdientes Badge.
              **Einen Fehler im Addon** meldest du am besten mit `/profile bug` im Spiel. Dann steigt auch dein Bug-Hunter-Badge."""),
          new Channel("❓・fragen", Kind.FORUM, Access.OPEN, "Fragen, bei denen dir alle helfen können."),
          new Channel("🐞・fehler", Kind.TEXT, Access.OPEN, "Kurz über Fehler reden. Richtig melden kannst du sie mit /profile bug.")
      )),
      new Category("🔊 SPRACHE", List.of(
          new Channel("Lounge", Kind.VOICE, Access.OPEN, ""),
          new Channel("Zocken 1", Kind.VOICE, Access.OPEN, ""),
          new Channel("Zocken 2", Kind.VOICE, Access.OPEN, "")
      )),
      new Category("🔒 TEAM", List.of(
          new Channel(TEAM_CHAT, Kind.TEXT, Access.TEAM, "Nur für das Team."),
          new Channel("📋・team-log", Kind.TEXT, Access.TEAM, "Meldungen von Discord und den Bots."),
          new Channel("Team-Besprechung", Kind.VOICE, Access.TEAM, "")
      ))
  );

  private ServerPlan() {
  }
}
