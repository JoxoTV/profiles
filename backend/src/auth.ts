import { timingSafeEqual } from "node:crypto";
import type { Request } from "express";
import type { AppConfig } from "./config.js";
import type { AuthPlayer } from "./types.js";
import { HttpError } from "./types.js";
import { isUsername, isUuid, normalizeUuid } from "./validate.js";

export function readAuth(req: Request, config: AppConfig, required: boolean): AuthPlayer | null {
  if (config.apiToken) {
    const token = header(req, "x-api-token");
    if (!tokensMatch(token, config.apiToken)) {
      throw new HttpError(401, "Invalid API token", "unauthorized");
    }
  }

  const uuidRaw = header(req, "x-player-uuid");
  const username = header(req, "x-player-name");
  if (!uuidRaw || !username) {
    if (required) {
      throw new HttpError(401, "Missing player identity headers", "unauthorized");
    }
    return null;
  }
  if (!isUuid(uuidRaw) || !isUsername(username)) {
    throw new HttpError(400, "Invalid player identity headers", "invalid_identity");
  }
  return { uuid: normalizeUuid(uuidRaw), username };
}

function header(req: Request, name: string): string {
  const value = req.header(name);
  return value ? value.trim() : "";
}

function tokensMatch(provided: string, expected: string): boolean {
  const left = Buffer.from(provided);
  const right = Buffer.from(expected);
  if (left.length !== right.length) {
    return false;
  }
  return timingSafeEqual(left, right);
}
