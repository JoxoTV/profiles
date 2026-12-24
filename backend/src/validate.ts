const UUID_DASHED_RE =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const UUID_PLAIN_RE = /^[0-9a-f]{32}$/i;
const USERNAME_RE = /^[A-Za-z0-9_]{1,16}$/;

export function isUuid(value: string): boolean {
  const trimmed = value.trim();
  return UUID_DASHED_RE.test(trimmed) || UUID_PLAIN_RE.test(trimmed);
}

export function isUsername(value: string): boolean {
  return USERNAME_RE.test(value);
}

/** Strip a leading @ and surrounding spaces before a username lookup. */
export function lookupName(value: string): string {
  let name = value.trim();
  while (name.startsWith("@")) {
    name = name.slice(1).trim();
  }
  return name;
}

export function normalizeUuid(value: string): string {
  const hex = value.trim().toLowerCase().replace(/-/g, "");
  if (hex.length !== 32) {
    return value.trim().toLowerCase();
  }
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
}

export function sanitizeText(value: string, maxLength: number): string {
  const withoutControls = value
    .replace(/\r\n/g, "\n")
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, "");
  const trimmed = withoutControls.trim();
  if (trimmed.length > maxLength) {
    return trimmed.slice(0, maxLength);
  }
  return trimmed;
}

export function cleanPlaceholderBio(value: string | null | undefined): string {
  if (value == null) {
    return "";
  }
  const trimmed = value.trim();
  if (!trimmed) {
    return "";
  }
  const lower = trimmed.toLowerCase();
  const markers = [
    "lokale " + "vor" + "schau",
    "starte das " + "back" + "end",
    "offline-" + "vor" + "schau",
    "noch keine " + "beschrei" + "bung",
    "no description yet",
  ];
  for (const marker of markers) {
    if (lower.includes(marker)) {
      return "";
    }
  }
  return value;
}

export function utcDateString(timestampMs: number): string {
  return new Date(timestampMs).toISOString().slice(0, 10);
}

export function previousUtcDateString(timestampMs: number): string {
  return utcDateString(timestampMs - 24 * 60 * 60 * 1000);
}
