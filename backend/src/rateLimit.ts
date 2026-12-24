export class RateLimiter {
  private readonly hits = new Map<string, number[]>();
  private lastPrune = 0;

  constructor(private readonly clockNow: () => number) {}

  allow(key: string, max: number, windowMs: number): boolean {
    const now = this.clockNow();
    this.prune(now, windowMs);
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

  size(): number {
    return this.hits.size;
  }

  private prune(now: number, windowMs: number): void {
    if (now - this.lastPrune < windowMs && this.hits.size < 2048) {
      return;
    }
    this.lastPrune = now;
    const windowStart = now - windowMs;
    for (const [key, stamps] of this.hits) {
      const recent: number[] = [];
      for (const stamp of stamps) {
        if (stamp >= windowStart) {
          recent.push(stamp);
        }
      }
      if (recent.length === 0) {
        this.hits.delete(key);
      } else {
        this.hits.set(key, recent);
      }
    }
  }
}
