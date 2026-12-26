package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import net.crossprofiles.core.shared.Moderation.Page;
import net.crossprofiles.core.shared.Moderation.People;
import net.crossprofiles.core.shared.Moderation.Person;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.ui.ModScreen;

/** Requests of moderators. Everybody else gets the answer that this does not exist. */
final class ModerationClient implements ModScreen.Link {

  private static final Gson GSON = new Gson();
  private final ServerConnection connection;

  ModerationClient(ServerConnection connection) {
    this.connection = connection;
  }

  @Override
  public void comments(String player, boolean deleted, int page, Consumer<Page> found, Consumer<String> problem) {
    this.read("/v1/mod/comments?player=" + encode(player) + "&deleted=" + deleted + "&page=" + page, Page.class, found, problem);
  }

  @Override
  public void person(String name, Consumer<Person> found, Consumer<String> problem) {
    this.read("/v1/mod/players/" + encode(name), Person.class, found, problem);
  }

  @Override
  public void people(String name, int page, Consumer<People> found, Consumer<String> problem) {
    this.read("/v1/mod/players?player=" + encode(name) + "&page=" + page, People.class, found, problem);
  }

  @Override
  public void lock(String uuid, String kind, int hours, Consumer<ActionResult> done) {
    JsonObject body = new JsonObject();
    body.addProperty("kind", kind);
    body.addProperty("hours", hours);
    this.change("PUT", "/v1/mod/players/" + encode(uuid) + "/lock", body, done);
  }

  @Override
  public void setVisible(String comment, boolean visible, Consumer<ActionResult> done) {
    this.change(visible ? "PUT" : "DELETE", "/v1/mod/comments/" + encode(comment), null, done);
  }

  @Override
  public void setBio(String uuid, String bio, Consumer<ActionResult> done) {
    JsonObject body = new JsonObject();
    body.addProperty("bio", bio);
    this.change("PUT", "/v1/mod/players/" + encode(uuid) + "/bio", body, done);
  }

  private <T> void read(String path, Class<T> type, Consumer<T> found, Consumer<String> problem) {
    this.connection.request("GET", path, null, (status, body) -> {
      T answer = status < 300 ? parse(body, type) : null;
      if (answer == null) {
        problem.accept(ModScreen.problem(result(status, body)));
      } else {
        found.accept(answer);
      }
    }, gone -> problem.accept("profiles.error.offline"));
  }

  private void change(String method, String path, JsonObject body, Consumer<ActionResult> done) {
    this.connection.request(method, path, body, (status, answer) -> done.accept(result(status, answer)), gone -> {
      ActionResult result = new ActionResult();
      result.unreachable = true;
      done.accept(result);
    });
  }

  private static ActionResult result(int status, String body) {
    ActionResult result = parse(body, ActionResult.class);
    if (result == null) {
      result = new ActionResult();
    }
    result.ok = status < 300;
    return result;
  }

  private static <T> T parse(String body, Class<T> type) {
    try {
      return GSON.fromJson(body, type);
    } catch (JsonParseException exception) {
      return null;
    }
  }

  private static String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
  }
}
