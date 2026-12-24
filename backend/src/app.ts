import express, { type NextFunction, type Request, type Response } from "express";
import type { Clock } from "./clock.js";
import { systemClock } from "./clock.js";
import type { AppConfig } from "./config.js";
import { openDatabase, type SqliteDatabase } from "./db.js";
import { RateLimiter } from "./rateLimit.js";
import { ProfileService } from "./service.js";
import { HttpError } from "./types.js";
import { readAuth } from "./auth.js";

export interface AppContext {
  app: express.Express;
  db: SqliteDatabase;
  service: ProfileService;
  config: AppConfig;
}

export function createApp(
  config: AppConfig,
  clock: Clock = systemClock,
  db: SqliteDatabase = openDatabase(config.databasePath),
): AppContext {
  const service = new ProfileService(db, config, clock);
  const limiter = new RateLimiter(() => clock.now());
  const app = express();

  app.disable("x-powered-by");
  app.use(express.json({ limit: "32kb" }));
  app.use((req, res, next) => {
    res.setHeader("Access-Control-Allow-Origin", "*");
    res.setHeader(
      "Access-Control-Allow-Headers",
      "Content-Type, X-Player-UUID, X-Player-Name, X-Api-Token",
    );
    res.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
    if (req.method === "OPTIONS") {
      res.status(204).end();
      return;
    }
    next();
  });

  app.get("/health", (_req, res) => {
    res.json({ ok: true, service: "crossprofiles-backend" });
  });

  app.get("/v1/config", (_req, res) => {
    res.json(service.publicConfig());
  });

  app.get("/v1/frames", (_req, res) => {
    res.json({ frames: service.listFrames() });
  });

  app.get("/v1/decorations", (_req, res) => {
    res.json({ decorations: service.listDecorations() });
  });

  app.get("/v1/profiles/:id", async (req, res, next) => {
    try {
      const viewer = readAuth(req, config, false);
      if (viewer) {
        service.ensurePlayer(viewer.uuid, viewer.username);
      }
      const profile = await service.resolveProfile(req.params.id);
      res.json(service.getProfilePayload(profile, viewer));
    } catch (error) {
      next(error);
    }
  });

  app.post("/v1/playtime/heartbeat", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`hb:${auth.uuid}`, 8, 60_000)) {
        throw new HttpError(429, "Too many heartbeats", "rate_limited");
      }
      const seconds = Number(req.body?.seconds ?? 0);
      res.json(service.heartbeat(auth, seconds));
    } catch (error) {
      next(error);
    }
  });

  app.post("/v1/profiles/:id/rep", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`rep:${auth.uuid}`, 20, 60_000)) {
        throw new HttpError(429, "Too many reputation requests", "rate_limited");
      }
      const amount = Number(req.body?.amount ?? 0);
      res.json(service.giveRep(auth, req.params.id, amount));
    } catch (error) {
      next(error);
    }
  });

  app.post("/v1/profiles/:id/comments", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`cmt:${auth.uuid}`, 10, 60_000)) {
        throw new HttpError(429, "Too many comments", "rate_limited");
      }
      const message = String(req.body?.message ?? "");
      const repDelta = req.body?.repDelta === undefined ? undefined : Number(req.body.repDelta);
      let coinCost = req.body?.coinCost === undefined ? undefined : Number(req.body.coinCost);
      if (coinCost === undefined && repDelta !== undefined && Number.isFinite(repDelta)) {
        coinCost = Math.abs(repDelta) * 5;
      }
      const negative = req.body?.negative === true || (repDelta !== undefined && repDelta < 0);
      res.status(201).json(service.postComment(auth, req.params.id, message, coinCost, negative));
    } catch (error) {
      next(error);
    }
  });

  app.delete("/v1/comments/:commentId", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`del:${auth.uuid}`, 20, 60_000)) {
        throw new HttpError(429, "Too many comment deletions", "rate_limited");
      }
      res.json(service.deleteComment(auth, req.params.commentId));
    } catch (error) {
      next(error);
    }
  });

  const updateMe = async (req: Request, res: Response, next: NextFunction) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`me:${auth.uuid}`, 20, 60_000)) {
        throw new HttpError(429, "Too many profile updates", "rate_limited");
      }
      const bio = req.body?.bio;
      const favoriteName = req.body?.favoriteName;
      res.json(
        await service.updateSelf(
          auth,
          bio === undefined ? undefined : String(bio),
          favoriteName === undefined ? undefined : favoriteName === null ? null : String(favoriteName),
        ),
      );
    } catch (error) {
      next(error);
    }
  };
  app.patch("/v1/me", updateMe);
  app.put("/v1/me", updateMe);
  app.post("/v1/me", updateMe);

  app.post("/v1/me/coins", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      res.json(service.setCoins(auth, Number(req.body?.coins)));
    } catch (error) {
      next(error);
    }
  });

  const assignRank = (req: Request, res: Response, next: NextFunction) => {
    try {
      const auth = readAuth(req, config, true)!;
      const rank = String(req.body?.rank ?? "");
      res.json(service.setRank(auth, String(req.params.id ?? req.params.uuid), rank));
    } catch (error) {
      next(error);
    }
  };
  app.post("/v1/profiles/:id/rank", assignRank);
  app.post("/api/profile/:uuid/rank", assignRank);

  const setBadge = (given: boolean) => (req: Request, res: Response, next: NextFunction) => {
    try {
      const auth = readAuth(req, config, true)!;
      res.json(service.setBadge(auth, String(req.params.id ?? ""), String(req.params.badgeId ?? ""), given));
    } catch (error) {
      next(error);
    }
  };
  app.put("/v1/profiles/:id/badges/:badgeId", setBadge(true));
  app.delete("/v1/profiles/:id/badges/:badgeId", setBadge(false));

  app.post("/v1/frames/:frameId/buy", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`buy:${auth.uuid}`, 10, 60_000)) {
        throw new HttpError(429, "Too many frame purchases", "rate_limited");
      }
      res.json(service.buyFrame(auth, String(req.params.frameId ?? "")));
    } catch (error) {
      next(error);
    }
  });

  app.post("/v1/frames/:frameId/equip", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`eq:${auth.uuid}`, 20, 60_000)) {
        throw new HttpError(429, "Too many frame equips", "rate_limited");
      }
      res.json(service.equipFrame(auth, String(req.params.frameId ?? "")));
    } catch (error) {
      next(error);
    }
  });

  app.post("/v1/decorations/:decorationId/buy", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`buy:${auth.uuid}`, 10, 60_000)) {
        throw new HttpError(429, "Too many purchases", "rate_limited");
      }
      res.json(service.buyDecoration(auth, String(req.params.decorationId ?? "")));
    } catch (error) {
      next(error);
    }
  });

  app.post("/v1/decorations/:decorationId/equip", (req, res, next) => {
    try {
      const auth = readAuth(req, config, true)!;
      if (!limiter.allow(`eq:${auth.uuid}`, 20, 60_000)) {
        throw new HttpError(429, "Too many changes", "rate_limited");
      }
      res.json(service.equipDecoration(auth, String(req.params.decorationId ?? "")));
    } catch (error) {
      next(error);
    }
  });

  app.use((error: unknown, _req: Request, res: Response, _next: NextFunction) => {
    if (error instanceof HttpError) {
      res.status(error.status).json({ error: error.message, code: error.code });
      return;
    }
    if (error instanceof SyntaxError) {
      res.status(400).json({ error: "Invalid JSON body", code: "invalid_json" });
      return;
    }
    console.error(error);
    res.status(500).json({ error: "Internal server error", code: "internal" });
  });

  return { app, db, service, config };
}
