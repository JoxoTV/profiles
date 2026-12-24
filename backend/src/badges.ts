import { isFounderAccount } from "./ranks.js";

/** Badges below the player head. BadgeCatalog.java in the addon has the same list. */
export const BADGE_IDS = ["og"];

/** Everybody who uses Profiles up to and including March 1, 2027 (German time) gets OG. Later nobody can get it. */
export const OG_ENDS = Date.parse("2027-03-01T23:00:00Z");

/** False once a badge can no longer be given to anybody. Players who already have it keep it. */
export function isBadgeAvailable(badge: string, now: number): boolean {
  return badge !== "og" || now < OG_ENDS;
}

/** Id in its stored form, or undefined for an unknown badge. */
export function canonicalBadgeId(id: string): string | undefined {
  const wanted = id.trim().toLowerCase();
  return BADGE_IDS.find((badge) => badge === wanted);
}

/** Known badges in catalog order. The founder account always has OG. */
export function shownBadges(stored: string[], username: string): string[] {
  return BADGE_IDS.filter((badge) => stored.includes(badge) || (badge === "og" && isFounderAccount(username)));
}
