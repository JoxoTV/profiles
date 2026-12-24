package net.crossprofiles.backend;

import java.time.InstantSource;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/** Allows every player only a certain number of requests per minute. */
final class RateLimiter {

  private static final long WINDOW_MS = 60_000L;

  private final InstantSource clock;
  private final Map<String, Deque<Long>> requests = new HashMap<>();
  private long lastCleanup;

  RateLimiter(InstantSource clock) {
    this.clock = clock;
  }

  synchronized boolean allow(String key, int perMinute) {
    long now = this.clock.millis();
    this.forgetOld(now);
    Deque<Long> times = this.requests.computeIfAbsent(key, ignored -> new ArrayDeque<>());
    drop(times, now);
    if (times.size() >= perMinute) {
      return false;
    }
    times.add(now);
    return true;
  }

  synchronized int size() {
    return this.requests.size();
  }

  /** Removes players who have not sent anything for a while, so the memory does not fill up. */
  private void forgetOld(long now) {
    if (now - this.lastCleanup < WINDOW_MS) {
      return;
    }
    this.lastCleanup = now;
    this.requests.values().removeIf(times -> {
      drop(times, now);
      return times.isEmpty();
    });
  }

  private static void drop(Deque<Long> times, long now) {
    while (!times.isEmpty() && times.peek() < now - WINDOW_MS) {
      times.remove();
    }
  }
}
