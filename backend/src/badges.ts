import { isFounderAccount } from "./ranks.js";

/** Badges below the player head. BadgeCatalog.java in the addon has the same list. */
export const BADGE_IDS = ["og"];

/** Id in its stored form, or undefined for an unknown badge. */
export function canonicalBadgeId(id: string): string | undefined {
  const wanted = id.trim().toLowerCase();
  return BADGE_IDS.find((badge) => badge === wanted);
}

/** Known badges in catalog order. The founder account always has OG. */
export function shownBadges(stored: string[], username: string): string[] {
  return BADGE_IDS.filter((badge) => stored.includes(badge) || (badge === "og" && isFounderAccount(username)));
}
