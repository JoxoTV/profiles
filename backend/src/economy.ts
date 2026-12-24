export const COMMENT_TIERS = [5, 20, 50, 100, 500] as const;

export function isCommentTier(coinCost: number): boolean {
  return COMMENT_TIERS.includes(coinCost as (typeof COMMENT_TIERS)[number]);
}

/** Each 5 coins grant 1 reputation, or remove 1 when the comment is negative. */
export function commentRepDelta(coinCost: number, negative: boolean): number {
  const magnitude = Math.trunc(Math.max(0, coinCost) / 5);
  return negative ? -magnitude : magnitude;
}
