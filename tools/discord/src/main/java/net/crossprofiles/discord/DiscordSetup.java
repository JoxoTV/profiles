package net.crossprofiles.discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.discord.ServerPlan.Access;
import net.crossprofiles.discord.ServerPlan.Category;
import net.crossprofiles.discord.ServerPlan.Channel;
import net.crossprofiles.discord.ServerPlan.Kind;
import net.crossprofiles.discord.ServerPlan.Role;

/**
 * Builds the Discord server from {@link ServerPlan}. It can run again at any time: everything that is already there
 * stays or gets the current text, and nothing is ever deleted.
 */
public final class DiscordSetup {

  private static final String ADDRESS = "https://discord.com/api/v10";
  private static final int CATEGORY = 4;
  private static final Pattern EMOJI = Pattern.compile(":([a-z0-9]+):");
  private static final Pattern LINK = Pattern.compile("\\{([a-zäöüß-]+)}");

  private final DiscordApi api;
  private final Path pictures;
  private final Path textures;
  private final Map<String, String> roles = new HashMap<>();
  private final Map<String, String> channels = new HashMap<>();
  private final Map<String, String> emojis = new HashMap<>();
  private final List<String> open = new ArrayList<>();
  private String server;
  private String bot;

  DiscordSetup(DiscordApi api, Path pictures, Path textures) {
    this.api = api;
    this.pictures = pictures;
    this.textures = textures;
  }

  /** Arguments: pictures of the README and textures of the addon. */
  public static void main(String[] args) throws IOException, InterruptedException {
    String token = System.getenv().getOrDefault("DISCORD_TOKEN", "missing");
    DiscordSetup setup = new DiscordSetup(new DiscordApi(ADDRESS, token), Path.of(args[0]), Path.of(args[1]));
    System.out.println("Invitation: " + setup.run());
    for (String step : setup.open) {
      System.out.println("Not done: " + step);
    }
  }

  /** What did not work and has to be done by hand. */
  List<String> open() {
    return this.open;
  }

  /** @return invitation that never ends */
  String run() throws IOException, InterruptedException {
    this.bot = text(this.api.object("GET", "/users/@me", null), "id");
    JsonArray servers = this.api.list("/users/@me/guilds");
    if (servers.size() != 1) {
      throw new IOException("The bot has to be on exactly one server, but it is on " + servers.size());
    }
    this.server = "/guilds/" + text(servers.get(0), "id");
    this.makeRoles();
    this.makeEmojis();
    this.makeChannels(false);
    this.attempt("community", this::makeCommunity);
    this.makeChannels(true);
    this.writeMessages();
    this.attempt("automatic moderation", this::makeModeration);
    this.attempt("questions for new members", this::makeQuestions);
    JsonObject invitation = new JsonObject();
    invitation.addProperty("max_age", 0);
    invitation.addProperty("unique", false);
    return "https://discord.gg/" + text(this.api.object("POST", "/channels/" + this.channels.get(ServerPlan.WELCOME) + "/invites", invitation), "code");
  }

  private interface Step {
    void run() throws IOException, InterruptedException;
  }

  /** Extras must not stop the rest. */
  private void attempt(String name, Step step) throws IOException, InterruptedException {
    try {
      step.run();
      System.out.println("done: " + name);
    } catch (DiscordApi.Refused refused) {
      this.open.add(name + " (" + refused.getMessage() + ")");
    }
  }

  // --- roles and emojis ---

  private void makeRoles() throws IOException, InterruptedException {
    for (JsonElement role : this.api.list(this.server + "/roles")) {
      this.roles.put(text(role, "name"), text(role, "id"));
    }
    JsonArray order = new JsonArray();
    for (int i = 0; i < ServerPlan.ROLES.size(); i++) {
      Role role = ServerPlan.ROLES.get(i);
      JsonObject body = new JsonObject();
      body.addProperty("name", role.name());
      body.addProperty("color", role.color());
      body.addProperty("permissions", Long.toString(role.permissions()));
      body.addProperty("hoist", role.own());
      body.addProperty("mentionable", false);
      if (!this.roles.containsKey(role.name())) {
        this.roles.put(role.name(), text(this.api.object("POST", this.server + "/roles", body), "id"));
        System.out.println("role " + role.name());
      }
      JsonObject place = new JsonObject();
      place.addProperty("id", this.roles.get(role.name()));
      place.addProperty("position", ServerPlan.ROLES.size() - i);
      order.add(place);
    }
    this.attempt("order of the roles", () -> this.api.send("PATCH", this.server + "/roles", order));
  }

  /** Uploads the emojis of the addon. Discord has 50 places for pictures and 50 for animations. */
  private void makeEmojis() throws IOException, InterruptedException {
    for (JsonElement emoji : this.api.list(this.server + "/emojis")) {
      this.remember(emoji);
    }
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      if (!this.emojis.containsKey(emoji.name())) {
        JsonObject body = new JsonObject();
        body.addProperty("name", emoji.name());
        body.addProperty("image", emoji.pictures() > 1
            ? data("gif", Files.readAllBytes(this.pictures.resolve("emoji-" + emoji.name() + ".gif")))
            : data("png", big(this.textures.resolve(emoji.file()))));
        this.attempt("emoji " + emoji.name(), () -> this.remember(this.api.object("POST", this.server + "/emojis", body)));
      }
    }
  }

  private void remember(JsonElement emoji) {
    boolean moves = emoji.getAsJsonObject().has("animated") && emoji.getAsJsonObject().get("animated").getAsBoolean();
    String name = text(emoji, "name");
    this.emojis.put(name, "<" + (moves ? "a" : "") + ":" + name + ":" + text(emoji, "id") + ">");
  }

  private static byte[] big(Path file) throws IOException {
    BufferedImage small = ImageIO.read(file.toFile());
    BufferedImage big = new BufferedImage(small.getWidth() * 4, small.getHeight() * 4, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = big.createGraphics();
    g.drawImage(small, 0, 0, big.getWidth(), big.getHeight(), null);
    g.dispose();
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(big, "png", bytes);
    return bytes.toByteArray();
  }

  private static String data(String type, byte[] bytes) {
    return "data:image/" + type + ";base64," + Base64.getEncoder().encodeToString(bytes);
  }

  // --- channels ---

  /** News channels and forums only exist on community servers, so they come in a second round. */
  private void makeChannels(boolean community) throws IOException, InterruptedException {
    for (JsonElement channel : this.api.list(this.server + "/channels")) {
      this.channels.put(text(channel, "name"), text(channel, "id"));
    }
    for (Category category : ServerPlan.CATEGORIES) {
      if (!this.channels.containsKey(category.name())) {
        JsonObject body = new JsonObject();
        body.addProperty("name", category.name());
        body.addProperty("type", CATEGORY);
        boolean team = category.channels().stream().allMatch(channel -> channel.access() == Access.TEAM);
        body.add("permission_overwrites", this.rules(team ? Access.TEAM : Access.OPEN));
        this.channels.put(category.name(), text(this.api.object("POST", this.server + "/channels", body), "id"));
      }
      for (int i = 0; i < category.channels().size(); i++) {
        Channel channel = category.channels().get(i);
        boolean special = channel.kind() == Kind.NEWS || channel.kind() == Kind.FORUM;
        if (special == community && !this.channels.containsKey(channel.name())) {
          this.attempt("channel " + channel.name(), () -> this.makeChannel(category, channel));
        }
      }
    }
  }

  private void makeChannel(Category category, Channel channel) throws IOException, InterruptedException {
    JsonObject body = new JsonObject();
    body.addProperty("name", channel.name());
    body.addProperty("type", channel.kind().number);
    body.addProperty("parent_id", this.channels.get(category.name()));
    body.addProperty("position", category.channels().indexOf(channel));
    if (!channel.topic().isEmpty()) {
      body.addProperty("topic", channel.topic());
    }
    body.add("permission_overwrites", this.rules(channel.access()));
    this.channels.put(channel.name(), text(this.api.object("POST", this.server + "/channels", body), "id"));
  }

  /** The role for everybody has the same id as the server. */
  private JsonArray rules(Access access) {
    JsonArray rules = new JsonArray();
    if (access == Access.OPEN) {
      return rules;
    }
    String everybody = this.server.substring("/guilds/".length());
    long closed = access == Access.TEAM ? ServerPlan.VIEW | ServerPlan.CONNECT : ServerPlan.SEND | ServerPlan.THREADS;
    rules.add(rule(everybody, 0, 0, closed));
    for (String name : ServerPlan.TEAM) {
      rules.add(rule(this.roles.get(name), 0, ServerPlan.VIEW | ServerPlan.SEND | ServerPlan.CONNECT, 0));
    }
    rules.add(rule(this.bot, 1, ServerPlan.VIEW | ServerPlan.SEND, 0));
    return rules;
  }

  /** @param type 0 for a role and 1 for a member */
  private static JsonObject rule(String id, int type, long allow, long deny) {
    JsonObject rule = new JsonObject();
    rule.addProperty("id", id);
    rule.addProperty("type", type);
    rule.addProperty("allow", Long.toString(allow));
    rule.addProperty("deny", Long.toString(deny));
    return rule;
  }

  // --- server ---

  private void makeCommunity() throws IOException, InterruptedException {
    JsonObject current = this.api.object("GET", this.server, null);
    JsonObject body = new JsonObject();
    if (!current.has("icon") || current.get("icon").isJsonNull()) {
      body.addProperty("icon", data("png", Files.readAllBytes(this.pictures.resolve("logo.png"))));
    }
    JsonArray features = current.has("features") ? current.getAsJsonArray("features").deepCopy() : new JsonArray();
    JsonElement community = new com.google.gson.JsonPrimitive("COMMUNITY");
    if (!features.contains(community)) {
      features.add(community);
    }
    body.add("features", features);
    // New members need a checked e-mail address, all pictures are scanned, and only mentions make a sound.
    body.addProperty("verification_level", 1);
    body.addProperty("explicit_content_filter", 2);
    body.addProperty("default_message_notifications", 1);
    body.addProperty("rules_channel_id", this.channels.get(ServerPlan.RULES));
    body.addProperty("public_updates_channel_id", this.channels.get(ServerPlan.TEAM_CHAT));
    body.addProperty("system_channel_id", this.channels.get(ServerPlan.CHAT));
    body.addProperty("preferred_locale", "de");
    body.addProperty("description", "Dein eigenes Profil in Minecraft: Addon für LabyMod 4 von JoxoTV.");
    this.api.send("PATCH", this.server, body);
  }

  private void makeModeration() throws IOException, InterruptedException {
    List<String> existing = new ArrayList<>();
    for (JsonElement rule : this.api.list(this.server + "/auto-moderation/rules")) {
      existing.add(text(rule, "name"));
    }
    JsonObject spam = new JsonObject();
    this.moderationRule(existing, "Spam", 3, spam);
    JsonObject words = new JsonObject();
    JsonArray presets = new JsonArray();
    presets.add(2);
    presets.add(3);
    words.add("presets", presets);
    this.moderationRule(existing, "Schlimme Wörter", 4, words);
    JsonObject mentions = new JsonObject();
    mentions.addProperty("mention_total_limit", 5);
    this.moderationRule(existing, "Zu viele Erwähnungen", 5, mentions);
    JsonObject invitations = new JsonObject();
    JsonArray links = new JsonArray();
    links.add("*discord.gg/*");
    links.add("*discord.com/invite/*");
    invitations.add("keyword_filter", links);
    this.moderationRule(existing, "Werbung für andere Server", 1, invitations);
  }

  private void moderationRule(List<String> existing, String name, int trigger, JsonObject settings) throws IOException, InterruptedException {
    if (existing.contains(name)) {
      return;
    }
    JsonObject rule = new JsonObject();
    rule.addProperty("name", name);
    rule.addProperty("event_type", 1);
    rule.addProperty("trigger_type", trigger);
    rule.add("trigger_metadata", settings);
    JsonObject block = new JsonObject();
    block.addProperty("type", 1);
    JsonArray actions = new JsonArray();
    actions.add(block);
    rule.add("actions", actions);
    JsonArray team = new JsonArray();
    for (String role : ServerPlan.TEAM) {
      team.add(this.roles.get(role));
    }
    rule.add("exempt_roles", team);
    rule.addProperty("enabled", true);
    this.api.send("POST", this.server + "/auto-moderation/rules", rule);
  }

  /** New members choose for what they want to be called. */
  private void makeQuestions() throws IOException, InterruptedException {
    JsonArray options = new JsonArray();
    options.add(this.option("Neue Versionen", "Wenn es etwas Neues in Profiles gibt", ServerPlan.UPDATES, 1));
    options.add(this.option("Events", "Wenn du etwas gewinnen kannst", ServerPlan.EVENTS, 2));
    JsonObject question = new JsonObject();
    question.addProperty("id", "1");
    question.addProperty("type", 0);
    question.addProperty("title", "Wofür sollen wir dich rufen?");
    question.addProperty("single_select", false);
    question.addProperty("required", false);
    question.addProperty("in_onboarding", true);
    question.add("options", options);
    JsonArray questions = new JsonArray();
    questions.add(question);
    JsonArray standard = new JsonArray();
    for (Category category : ServerPlan.CATEGORIES) {
      for (Channel channel : category.channels()) {
        if (channel.access() != Access.TEAM && channel.kind() != Kind.VOICE && this.channels.containsKey(channel.name())) {
          standard.add(this.channels.get(channel.name()));
        }
      }
    }
    JsonObject body = new JsonObject();
    body.add("prompts", questions);
    body.add("default_channel_ids", standard);
    body.addProperty("enabled", true);
    body.addProperty("mode", 0);
    this.api.send("PUT", this.server + "/onboarding", body);
  }

  private JsonObject option(String title, String description, String role, int id) {
    JsonObject option = new JsonObject();
    option.addProperty("id", Integer.toString(id));
    option.addProperty("title", title);
    option.addProperty("description", description);
    JsonArray given = new JsonArray();
    given.add(this.roles.get(role));
    option.add("role_ids", given);
    option.add("channel_ids", new JsonArray());
    return option;
  }

  // --- messages ---

  /** Every text exists once. If the bot already wrote it, it gets the current version. */
  private void writeMessages() throws IOException, InterruptedException {
    for (Category category : ServerPlan.CATEGORIES) {
      for (Channel channel : category.channels()) {
        if (!channel.message().isEmpty()) {
          String messages = "/channels/" + this.channels.get(channel.name()) + "/messages";
          String own = this.ownMessage(messages);
          JsonObject body = new JsonObject();
          body.addProperty("content", this.filled(channel.message()));
          this.api.send(own == null ? "POST" : "PATCH", own == null ? messages : messages + "/" + own, body);
        }
      }
    }
  }

  private String ownMessage(String messages) throws IOException, InterruptedException {
    String oldest = null;
    for (JsonElement message : this.api.list(messages + "?limit=50")) {
      if (text(message.getAsJsonObject().get("author"), "id").equals(this.bot)) {
        oldest = text(message, "id");
      }
    }
    return oldest;
  }

  /** Puts the emojis of the server and links to channels into a text. {ticket} becomes the channel that ends with it. */
  private String filled(String text) {
    String withEmojis = EMOJI.matcher(text).replaceAll(match -> Matcher.quoteReplacement(this.emojis.getOrDefault(match.group(1), "")));
    return LINK.matcher(withEmojis).replaceAll(match -> {
      for (Map.Entry<String, String> channel : this.channels.entrySet()) {
        if (channel.getKey().endsWith("・" + match.group(1))) {
          return "<#" + channel.getValue() + ">";
        }
      }
      return match.group(1);
    });
  }

  private static String text(JsonElement object, String key) {
    return object.getAsJsonObject().get(key).getAsString();
  }
}
