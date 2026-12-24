export class RateLimiter {
  private readonly hits = new Map<string, number[]>();

  constructor(private readonly clockNow: () => number) {}

  allow(key: string, max: number, windowMs: number): boolean {
    const now = this.clockNow();
    const windowStart = now - windowMs;
    const existing = this.hits.get(key) ?? [];
    const recent: number[] = [];
    for (const stamp of existing) {
      if (stamp >= windowStart) {
        recent.push(stamp);
      }
    }
    if (recent.length >= max) {
      this.hits.set(key, recent);
      return false;
    }
    recent.push(now);
    this.hits.set(key, recent);
    return true;
  }
}
