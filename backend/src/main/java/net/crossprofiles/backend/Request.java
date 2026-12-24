package net.crossprofiles.backend;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** One request with its address, its headers, and its JSON body. */
final class Request {

  private final HttpExchange exchange;
  private final JsonObject body;
  private final String[] path;

  Request(HttpExchange exchange, JsonObject body) {
    this.exchange = exchange;
    this.body = body == null ? new JsonObject() : body;
    this.path = exchange.getRequestURI().getRawPath().substring(1).split("/");
    for (int i = 0; i < this.path.length; i++) {
      this.path[i] = decode(this.path[i]);
    }
  }

  String[] path() {
    return this.path;
  }

  /** Part of the address, counted from 0. */
  String part(int index) {
    return this.path[index];
  }

  String header(String name) {
    String value = this.exchange.getRequestHeaders().getFirst(name);
    return value == null ? "" : value.trim();
  }

  boolean has(String name) {
    return this.body.has(name) && !this.body.get(name).isJsonNull();
  }

  String text(String name, String missing) {
    if (!this.has(name)) {
      return missing;
    }
    JsonElement value = this.body.get(name);
    if (!value.isJsonPrimitive()) {
      throw new ApiException(400, "invalid_json", name + " has to be a text");
    }
    return value.getAsString();
  }

  boolean flag(String name) {
    return Boolean.parseBoolean(this.text(name, "false"));
  }

  int number(String name, int missing) {
    String value = this.text(name, null);
    if (value == null) {
      return missing;
    }
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException exception) {
      throw new ApiException(400, "invalid_number", name + " has to be a whole number");
    }
  }

  private static String decode(String part) {
    try {
      return URLDecoder.decode(part.replace("+", "%2B"), StandardCharsets.UTF_8);
    } catch (IllegalArgumentException exception) {
      throw new ApiException(400, "invalid_address", "Invalid address");
    }
  }
}
