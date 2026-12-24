import { isUsername, isUuid, lookupName, normalizeUuid } from "./validate.js";

export interface ResolvedProfile {
  uuid: string;
  username: string;
}

const cache = new Map<string, { profile: ResolvedProfile | null; expiresAt: number }>();
const LABY_CACHE_MS = 60_000;
const LOOKUP_TIMEOUT_MS = 5_000;
const MAX_CACHE_ENTRIES = 512;

function dashedUuid(raw: string): string {
  return normalizeUuid(raw);
}

function labyHeaders(): Record<string, string> {
  const headers: Record<string, string> = {
    Accept: "application/json",
    "User-Agent": "CrossProfiles/1.0 (LabyMod addon backend)",
  };
  const token = process.env.LABY_NET_TOKEN;
  if (token && token.trim().length > 0) {
    headers.Authorization = `Bearer ${token.trim()}`;
  }
  return headers;
}

/**
 * Resolves a Minecraft name or UUID through the official Laby.net REST endpoint
 * GET /api/v3/user/{nameOrUuid}/uuid. The route accepts both names and UUIDs.
 */
async function lookupLabyNetProfile(nameOrUuid: string): Promise<ResolvedProfile | null> {
  try {
    const response = await fetch(
      `https://laby.net/api/v3/user/${encodeURIComponent(nameOrUuid)}/uuid`,
      { headers: labyHeaders(), signal: AbortSignal.timeout(LOOKUP_TIMEOUT_MS) },
    );
    if (response.status === 429) {
      return null;
    }
    if (!response.ok) {
      return null;
    }
    const body = (await response.json()) as { uuid?: string; name?: string };
    if (!body.uuid || !body.name) {
      return null;
    }
    return { uuid: normalizeUuid(body.uuid), username: body.name };
  } catch {
    return null;
  }
}

async function lookupMojangByName(username: string): Promise<ResolvedProfile | null> {
  try {
    const response = await fetch(
      `https://api.minecraftservices.com/minecraft/profile/lookup/name/${encodeURIComponent(username)}`,
      { headers: { Accept: "application/json" }, signal: AbortSignal.timeout(LOOKUP_TIMEOUT_MS) },
    );
    if (!response.ok) {
      return null;
    }
    const body = (await response.json()) as { id?: string; name?: string };
    if (!body.id || !body.name) {
      return null;
    }
    return { uuid: dashedUuid(body.id), username: body.name };
  } catch {
    return null;
  }
}

async function lookupMojangByUuid(uuid: string): Promise<ResolvedProfile | null> {
  try {
    const plain = uuid.replace(/-/g, "");
    const response = await fetch(
      `https://sessionserver.mojang.com/session/minecraft/profile/${encodeURIComponent(plain)}`,
      { headers: { Accept: "application/json" }, signal: AbortSignal.timeout(LOOKUP_TIMEOUT_MS) },
    );
    if (!response.ok) {
      return null;
    }
    const body = (await response.json()) as { id?: string; name?: string };
    if (!body.id || !body.name) {
      return null;
    }
    return { uuid: dashedUuid(body.id), username: body.name };
  } catch {
    return null;
  }
}

export async function lookupPlayerProfile(
  nameOrUuid: string,
  disabled: boolean,
): Promise<ResolvedProfile | null> {
  const raw = lookupName(nameOrUuid);
  if (disabled || (!isUsername(raw) && !isUuid(raw))) {
    return null;
  }

  const key = raw.toLowerCase();
  const cached = cache.get(key);
  if (cached && cached.expiresAt > Date.now()) {
    return cached.profile;
  }

  const laby = await lookupLabyNetProfile(raw);
  if (laby) {
    remember(key, laby, LABY_CACHE_MS);
    remember(laby.uuid, laby, LABY_CACHE_MS);
    remember(laby.username.toLowerCase(), laby, LABY_CACHE_MS);
    return laby;
  }

  const mojang = isUuid(raw) ? await lookupMojangByUuid(raw) : await lookupMojangByName(raw);
  remember(key, mojang, mojang ? LABY_CACHE_MS : 60_000);
  return mojang;
}

function remember(key: string, profile: ResolvedProfile | null, ttlMs: number): void {
  if (cache.size >= MAX_CACHE_ENTRIES) {
    const oldest = cache.keys().next().value;
    if (oldest) {
      cache.delete(oldest);
    }
  }
  cache.set(key, { profile, expiresAt: Date.now() + ttlMs });
}

/** @deprecated Use lookupPlayerProfile. Kept so older imports keep compiling. */
export async function lookupMojangProfile(
  username: string,
  disabled: boolean,
): Promise<ResolvedProfile | null> {
  return lookupPlayerProfile(username, disabled);
}
