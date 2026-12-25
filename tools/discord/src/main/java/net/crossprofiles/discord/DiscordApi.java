package net.crossprofiles.discord;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Sends requests to Discord and waits when Discord asks for a break. */
final class DiscordApi {

  /** Discord refused something. */
  static final class Refused extends IOException {
    private static final long serialVersionUID = 1L;

    Refused(String message) {
      super(message);
    }
  }

  private static final int ATTEMPTS = 6;

  private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
  private final Gson gson = new Gson();
  private final String address;
  private final String token;

  DiscordApi(String address, String token) {
    this.address = address;
    this.token = token;
  }

  JsonObject object(String method, String path, JsonElement body) throws IOException, InterruptedException {
    return this.send(method, path, body).getAsJsonObject();
  }

  JsonArray list(String path) throws IOException, InterruptedException {
    return this.send("GET", path, null).getAsJsonArray();
  }

  JsonElement send(String method, String path, JsonElement body) throws IOException, InterruptedException {
    HttpRequest.BodyPublisher content = body == null ? HttpRequest.BodyPublishers.noBody()
        : HttpRequest.BodyPublishers.ofString(this.gson.toJson(body), StandardCharsets.UTF_8);
    HttpRequest request = HttpRequest.newBuilder(URI.create(this.address + path))
        .timeout(Duration.ofSeconds(30))
        .header("Authorization", "Bot " + this.token)
        .header("Content-Type", "application/json")
        .header("User-Agent", "DiscordBot (https://github.com/JoxoTV/profiles, 1)")
        .method(method, content)
        .build();
    for (int attempt = 1; ; attempt++) {
      HttpResponse<String> answer = this.client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (answer.statusCode() == 429 && attempt < ATTEMPTS) {
        double seconds = JsonParser.parseString(answer.body()).getAsJsonObject().get("retry_after").getAsDouble();
        Thread.sleep((long) (seconds * 1000) + 100);
      } else if (answer.statusCode() >= 300) {
        throw new Refused(method + " " + path + " -> " + answer.statusCode() + " " + answer.body());
      } else {
        return answer.body().isEmpty() ? new JsonObject() : JsonParser.parseString(answer.body());
      }
    }
  }
}
