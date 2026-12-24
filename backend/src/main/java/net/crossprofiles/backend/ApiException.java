package net.crossprofiles.backend;

/** Refuses a request. The addon translates the code and shows it to the player. */
final class ApiException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final int status;
  private final String code;

  ApiException(int status, String code, String message) {
    super(message);
    this.status = status;
    this.code = code;
  }

  int status() {
    return this.status;
  }

  String code() {
    return this.code;
  }

  static ApiException profileNotFound() {
    return new ApiException(404, "not_found", "Player profile not found");
  }
}
