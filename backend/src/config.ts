export interface AppConfig {
  port: number;
  host: string;
  databasePath: string;
  apiToken: string;
  startingCoins: number;
  coinsPerInterval: number;
  playtimeIntervalSeconds: number;
  commentCost: number;
  repCoinsPerPoint: number;
  maxRepPerRequest: number;
  bioMaxLength: number;
  commentMaxLength: number;
  minHeartbeatMs: number;
  maxHeartbeatCreditSeconds: number;
  disableMojangLookup: boolean;
}

function intEnv(name: string, fallback: number): number {
  const raw = process.env[name];
  if (raw === undefined || raw === "") {
    return fallback;
  }
  const value = Number.parseInt(raw, 10);
  return Number.isFinite(value) ? value : fallback;
}

function boolEnv(name: string, fallback: boolean): boolean {
  const raw = process.env[name];
  if (raw === undefined || raw === "") {
    return fallback;
  }
  return raw === "1" || raw.toLowerCase() === "true";
}

export function loadConfig(overrides: Partial<AppConfig> = {}): AppConfig {
  return {
    port: overrides.port ?? intEnv("PORT", 3000),
    host: overrides.host ?? (process.env.HOST || "0.0.0.0"),
    databasePath: overrides.databasePath ?? (process.env.DATABASE_PATH || "./data/profiles.db"),
    apiToken: overrides.apiToken ?? (process.env.API_TOKEN || ""),
    startingCoins: overrides.startingCoins ?? intEnv("STARTING_COINS", 500),
    coinsPerInterval: overrides.coinsPerInterval ?? intEnv("COINS_PER_INTERVAL", 10),
    playtimeIntervalSeconds:
      overrides.playtimeIntervalSeconds ?? intEnv("PLAYTIME_INTERVAL_SECONDS", 600),
    commentCost: overrides.commentCost ?? intEnv("COMMENT_COST", 5),
    repCoinsPerPoint: overrides.repCoinsPerPoint ?? intEnv("REP_COINS_PER_POINT", 1),
    maxRepPerRequest: overrides.maxRepPerRequest ?? intEnv("MAX_REP_PER_REQUEST", 100),
    bioMaxLength: overrides.bioMaxLength ?? intEnv("BIO_MAX_LENGTH", 100),
    commentMaxLength: overrides.commentMaxLength ?? intEnv("COMMENT_MAX_LENGTH", 180),
    minHeartbeatMs: overrides.minHeartbeatMs ?? intEnv("MIN_HEARTBEAT_MS", 10_000),
    maxHeartbeatCreditSeconds:
      overrides.maxHeartbeatCreditSeconds ?? intEnv("MAX_HEARTBEAT_CREDIT_SECONDS", 90),
    disableMojangLookup:
      overrides.disableMojangLookup ?? boolEnv("DISABLE_MOJANG_LOOKUP", false),
  };
}
