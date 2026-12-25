package net.crossprofiles.core.shared;

/** Notices when a player stands still. After five minutes without a step or a look around, they count as away. */
public final class IdleTimer {

  public static final long AWAY_AFTER_MS = 5L * 60L * 1000L;

  private double x;
  private double y;
  private double z;
  private float yaw;
  private float pitch;
  private long movedAt;

  /** Call it about once a second with the place and the view of the player. */
  public void update(double newX, double newY, double newZ, float newYaw, float newPitch, long now) {
    if (newX != this.x || newY != this.y || newZ != this.z || newYaw != this.yaw || newPitch != this.pitch) {
      this.x = newX;
      this.y = newY;
      this.z = newZ;
      this.yaw = newYaw;
      this.pitch = newPitch;
      this.movedAt = now;
    }
  }

  /** Starts to count from the beginning, for example on a new server. */
  public void reset(long now) {
    this.movedAt = now;
  }

  public boolean away(long now) {
    return now - this.movedAt >= AWAY_AFTER_MS;
  }
}
