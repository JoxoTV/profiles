import fs from "node:fs";
import path from "node:path";
import Database from "better-sqlite3";
import { canonicalRank, defaultRankFor } from "./ranks.js";

export type SqliteDatabase = Database.Database;

export function openDatabase(databasePath: string): SqliteDatabase {
  if (databasePath !== ":memory:") {
    fs.mkdirSync(path.dirname(path.resolve(databasePath)), { recursive: true });
  }

  const db = new Database(databasePath);
  db.pragma("journal_mode = WAL");
  db.pragma("foreign_keys = ON");
  db.pragma("busy_timeout = 5000");
  db.pragma("synchronous = NORMAL");
  migrate(db);
  return db;
}

function migrate(db: SqliteDatabase): void {
  db.exec(`
    CREATE TABLE IF NOT EXISTS players (
      uuid TEXT PRIMARY KEY,
      username TEXT NOT NULL,
      username_lower TEXT NOT NULL,
      bio TEXT NOT NULL DEFAULT '',
      favorite_uuid TEXT,
      favorite_name TEXT,
      coins INTEGER NOT NULL DEFAULT 0,
      rep INTEGER NOT NULL DEFAULT 0,
      streak INTEGER NOT NULL DEFAULT 0,
      rank TEXT NOT NULL DEFAULT 'Mitglied',
      last_active_date TEXT,
      equipped_frame TEXT NOT NULL DEFAULT 'default_gray',
      equipped_decoration TEXT NOT NULL DEFAULT 'none',
      total_playtime_seconds INTEGER NOT NULL DEFAULT 0,
      uncredited_seconds INTEGER NOT NULL DEFAULT 0,
      last_heartbeat_at INTEGER,
      created_at INTEGER NOT NULL,
      updated_at INTEGER NOT NULL
    );

    CREATE INDEX IF NOT EXISTS idx_players_username_lower ON players(username_lower);

    CREATE TABLE IF NOT EXISTS comments (
      id TEXT PRIMARY KEY,
      profile_uuid TEXT NOT NULL,
      author_uuid TEXT NOT NULL,
      author_name TEXT NOT NULL,
      message TEXT NOT NULL,
      created_at INTEGER NOT NULL,
      coin_cost INTEGER NOT NULL DEFAULT 5,
      rep_granted INTEGER NOT NULL DEFAULT 1,
      FOREIGN KEY(profile_uuid) REFERENCES players(uuid)
    );

    CREATE INDEX IF NOT EXISTS idx_comments_profile ON comments(profile_uuid, created_at DESC);

    CREATE TABLE IF NOT EXISTS owned_frames (
      uuid TEXT NOT NULL,
      frame_id TEXT NOT NULL,
      purchased_at INTEGER NOT NULL,
      PRIMARY KEY(uuid, frame_id),
      FOREIGN KEY(uuid) REFERENCES players(uuid)
    );

    CREATE TABLE IF NOT EXISTS owned_decorations (
      uuid TEXT NOT NULL,
      decoration_id TEXT NOT NULL,
      purchased_at INTEGER NOT NULL,
      PRIMARY KEY(uuid, decoration_id),
      FOREIGN KEY(uuid) REFERENCES players(uuid)
    );

    CREATE TABLE IF NOT EXISTS player_badges (
      uuid TEXT NOT NULL,
      badge_id TEXT NOT NULL,
      given_at INTEGER NOT NULL,
      taken INTEGER NOT NULL DEFAULT 0,
      PRIMARY KEY(uuid, badge_id),
      FOREIGN KEY(uuid) REFERENCES players(uuid)
    );

    CREATE TABLE IF NOT EXISTS coin_ledger (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      uuid TEXT NOT NULL,
      delta INTEGER NOT NULL,
      reason TEXT NOT NULL,
      created_at INTEGER NOT NULL
    );
  `);
  migrateColumns(db);
  db.exec(`
    DELETE FROM comments
    WHERE rowid NOT IN (
      SELECT MAX(rowid) FROM comments GROUP BY profile_uuid, author_uuid
    )
  `);
  db.exec(`
    CREATE UNIQUE INDEX IF NOT EXISTS idx_comments_one_per_author
      ON comments(profile_uuid, author_uuid)
  `);
}

function migrateColumns(db: SqliteDatabase): void {
  addColumn(db, "players", "rank", "rank TEXT NOT NULL DEFAULT 'Mitglied'");
  addColumn(db, "players", "equipped_decoration", "equipped_decoration TEXT NOT NULL DEFAULT 'none'");
  addColumn(db, "player_badges", "taken", "taken INTEGER NOT NULL DEFAULT 0");
  addColumn(db, "comments", "coin_cost", "coin_cost INTEGER NOT NULL DEFAULT 5");
  addColumn(db, "comments", "rep_granted", "rep_granted INTEGER NOT NULL DEFAULT 1");
  db.prepare("UPDATE players SET equipped_frame = 'default_gray' WHERE equipped_frame = 'default'").run();
  db.prepare(`
    INSERT OR IGNORE INTO owned_frames (uuid, frame_id, purchased_at)
    SELECT uuid, 'default_gray', purchased_at FROM owned_frames WHERE frame_id = 'default'
  `).run();
  db.prepare("DELETE FROM owned_frames WHERE frame_id = 'default'").run();
  const players = db.prepare("SELECT uuid, username, rank FROM players").all() as Array<{
    uuid: string;
    username: string;
    rank: string;
  }>;
  const update = db.prepare("UPDATE players SET rank = ? WHERE uuid = ?");
  for (const player of players) {
    const rank = canonicalRank(player.rank, player.username);
    if (rank !== player.rank) {
      update.run(rank, player.uuid);
    }
  }
}

function addColumn(db: SqliteDatabase, table: string, column: string, ddl: string): void {
  const columns = db.prepare(`PRAGMA table_info(${table})`).all() as Array<{ name: string }>;
  for (const entry of columns) {
    if (entry.name === column) {
      return;
    }
  }
  db.exec(`ALTER TABLE ${table} ADD COLUMN ${ddl}`);
}
