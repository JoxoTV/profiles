package net.crossprofiles.backend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/** SQLite file with all profiles. Only one request at a time works with it. */
final class Database implements AutoCloseable {

  /** Turns one row into an object. */
  interface RowReader<T> {
    T read(ResultSet row) throws SQLException;
  }

  private static final String[] SCHEMA = {
      """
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
        rank TEXT NOT NULL DEFAULT 'MEMBER',
        last_active_date TEXT,
        equipped_frame TEXT NOT NULL DEFAULT 'default_gray',
        equipped_decoration TEXT NOT NULL DEFAULT 'none',
        total_playtime_seconds INTEGER NOT NULL DEFAULT 0,
        uncredited_seconds INTEGER NOT NULL DEFAULT 0,
        last_heartbeat_at INTEGER,
        bugs INTEGER NOT NULL DEFAULT 0,
        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL
      )""",
      "CREATE INDEX IF NOT EXISTS idx_players_username_lower ON players(username_lower)",
      """
      CREATE TABLE IF NOT EXISTS comments (
        id TEXT PRIMARY KEY,
        profile_uuid TEXT NOT NULL REFERENCES players(uuid),
        author_uuid TEXT NOT NULL,
        author_name TEXT NOT NULL,
        message TEXT NOT NULL,
        created_at INTEGER NOT NULL,
        coin_cost INTEGER NOT NULL,
        rep_granted INTEGER NOT NULL
      )""",
      "CREATE INDEX IF NOT EXISTS idx_comments_profile ON comments(profile_uuid, created_at DESC)",
      "CREATE UNIQUE INDEX IF NOT EXISTS idx_comments_one_per_author ON comments(profile_uuid, author_uuid)",
      """
      CREATE TABLE IF NOT EXISTS owned_frames (
        uuid TEXT NOT NULL REFERENCES players(uuid),
        frame_id TEXT NOT NULL,
        purchased_at INTEGER NOT NULL,
        PRIMARY KEY(uuid, frame_id)
      )""",
      """
      CREATE TABLE IF NOT EXISTS owned_decorations (
        uuid TEXT NOT NULL REFERENCES players(uuid),
        decoration_id TEXT NOT NULL,
        purchased_at INTEGER NOT NULL,
        PRIMARY KEY(uuid, decoration_id)
      )""",
      """
      CREATE TABLE IF NOT EXISTS player_badges (
        uuid TEXT NOT NULL REFERENCES players(uuid),
        badge_id TEXT NOT NULL,
        given_at INTEGER NOT NULL,
        taken INTEGER NOT NULL DEFAULT 0,
        PRIMARY KEY(uuid, badge_id)
      )""",
      """
      CREATE TABLE IF NOT EXISTS coin_ledger (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        uuid TEXT NOT NULL,
        delta INTEGER NOT NULL,
        reason TEXT NOT NULL,
        created_at INTEGER NOT NULL
      )"""
  };

  private final Connection connection;
  private final ReentrantLock lock = new ReentrantLock();

  private Database(Connection connection) {
    this.connection = connection;
  }

  /** @param path file of the database, or :memory: for one that disappears afterwards */
  static Database open(String path) {
    try {
      Path folder = path.equals(":memory:") ? null : Path.of(path).toAbsolutePath().getParent();
      if (folder != null) {
        Files.createDirectories(folder);
      }
      Connection connection = DriverManager.getConnection("jdbc:sqlite:" + path);
      try (Statement statement = connection.createStatement()) {
        statement.execute("PRAGMA journal_mode = WAL");
        statement.execute("PRAGMA synchronous = NORMAL");
        statement.execute("PRAGMA foreign_keys = ON");
        statement.execute("PRAGMA busy_timeout = 5000");
        for (String part : SCHEMA) {
          statement.execute(part);
        }
        // Databases from before the bug hunter badge do not count bugs yet.
        if (!hasColumn(statement, "bugs")) {
          statement.execute("ALTER TABLE players ADD COLUMN bugs INTEGER NOT NULL DEFAULT 0");
        }
      }
      return new Database(connection);
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    } catch (SQLException exception) {
      throw new IllegalStateException("Could not open the database " + path, exception);
    }
  }

  private static boolean hasColumn(Statement statement, String column) throws SQLException {
    try (ResultSet columns = statement.executeQuery("PRAGMA table_info(players)")) {
      while (columns.next()) {
        if (columns.getString("name").equals(column)) {
          return true;
        }
      }
      return false;
    }
  }

  @Override
  public void close() {
    this.lock.lock();
    try {
      this.connection.close();
    } catch (SQLException exception) {
      throw new IllegalStateException(exception);
    } finally {
      this.lock.unlock();
    }
  }

  /** Does everything or nothing: if the work fails, the database stays as it was. */
  <T> T transaction(Supplier<T> work) {
    this.lock.lock();
    try {
      if (this.lock.getHoldCount() > 1) {
        return work.get();
      }
      this.connection.setAutoCommit(false);
      try {
        T result = work.get();
        this.connection.commit();
        return result;
      } catch (RuntimeException | Error failure) {
        this.connection.rollback();
        throw failure;
      } finally {
        this.connection.setAutoCommit(true);
      }
    } catch (SQLException exception) {
      throw new IllegalStateException(exception);
    } finally {
      this.lock.unlock();
    }
  }

  <T> List<T> all(String sql, RowReader<T> reader, Object... values) {
    return this.transaction(() -> {
      try (PreparedStatement statement = this.prepare(sql, values); ResultSet rows = statement.executeQuery()) {
        List<T> result = new ArrayList<>();
        while (rows.next()) {
          result.add(reader.read(rows));
        }
        return result;
      } catch (SQLException exception) {
        throw new IllegalStateException(sql, exception);
      }
    });
  }

  <T> Optional<T> first(String sql, RowReader<T> reader, Object... values) {
    return this.all(sql, reader, values).stream().findFirst();
  }

  void update(String sql, Object... values) {
    this.transaction(() -> {
      try (PreparedStatement statement = this.prepare(sql, values)) {
        return statement.executeUpdate();
      } catch (SQLException exception) {
        throw new IllegalStateException(sql, exception);
      }
    });
  }

  private PreparedStatement prepare(String sql, Object... values) throws SQLException {
    PreparedStatement statement = this.connection.prepareStatement(sql);
    for (int i = 0; i < values.length; i++) {
      statement.setObject(i + 1, values[i]);
    }
    return statement;
  }
}
