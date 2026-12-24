export const RANKS = ["OWNER", "MOD", "TEAM", "LEGEND", "VIP+", "VIP", "MEMBER"] as const;

export type RankName = (typeof RANKS)[number];

export function normalizeRankKey(username: string): string {
  return username.trim().toLowerCase().replace(/[\s_]+/g, "");
}

export function mapLegacyRank(rank: string | null | undefined): RankName | null {
  if (!rank) {
    return null;
  }
  const key = rank.trim().toUpperCase();
  if (key === "OWNER" || key === "FOUNDER" || key === "ADMIN") {
    return "OWNER";
  }
  if (key === "MOD") {
    return "MOD";
  }
  if (key === "TEAM") {
    return "TEAM";
  }
  if (key === "LEGEND") {
    return "LEGEND";
  }
  if (key === "VIP+" || key === "VIPPLUS") {
    return "VIP+";
  }
  if (key === "VIP" || key === "UNTERSTÜTZER" || key === "UNTERSTUETZER") {
    return "VIP";
  }
  if (key === "MEMBER" || key === "MITGLIED") {
    return "MEMBER";
  }
  return null;
}

export function isRank(value: string): boolean {
  return mapLegacyRank(value) !== null;
}

export function defaultRankFor(username: string): RankName {
  if (isFounderAccount(username)) {
    return "OWNER";
  }
  const key = normalizeRankKey(username);
  if (key === "donspero" || key === "donspettro") {
    return "VIP+";
  }
  return "MEMBER";
}

export function canonicalRank(rank: string | null | undefined, username: string): RankName {
  const mapped = mapLegacyRank(rank);
  if (mapped === null || mapped === "MEMBER") {
    return defaultRankFor(username);
  }
  return mapped;
}

/** Only this account gives out ranks. The name has to match exactly, because Joxo_TV would be somebody else. */
export function isFounderAccount(username: string): boolean {
  return username.trim().toLowerCase() === "joxotv";
}

export function canSetCoins(username: string, rank: string | null | undefined): boolean {
  return mapLegacyRank(rank) === "OWNER" || isFounderAccount(username);
}
