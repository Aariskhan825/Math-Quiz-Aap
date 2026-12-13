const fs = require('node:fs');
const path = require('node:path');
const { DatabaseSync } = require('node:sqlite');

function createDatabase(dbPath) {
  if (dbPath !== ':memory:') {
    fs.mkdirSync(path.dirname(dbPath), { recursive: true });
  }

  const db = new DatabaseSync(dbPath);
  db.exec('PRAGMA journal_mode = WAL;');
  db.exec('PRAGMA foreign_keys = ON;');

  db.exec(`
    CREATE TABLE IF NOT EXISTS users (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      full_name TEXT NOT NULL,
      username TEXT NOT NULL UNIQUE COLLATE NOCASE,
      password_hash TEXT NOT NULL,
      promo_code TEXT NOT NULL UNIQUE COLLATE NOCASE,
      referred_by_user_id INTEGER REFERENCES users(id),
      default_redeem_email TEXT NOT NULL DEFAULT '',
      coins INTEGER NOT NULL DEFAULT 0 CHECK (coins >= 0),
      total_coins_earned INTEGER NOT NULL DEFAULT 0 CHECK (total_coins_earned >= 0),
      created_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS transactions (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
      title TEXT NOT NULL,
      amount INTEGER NOT NULL,
      status TEXT NOT NULL CHECK (status IN ('Completed', 'Pending', 'Approved', 'Rejected')),
      type TEXT NOT NULL,
      reference_id INTEGER,
      created_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS redeem_tiers (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      coins_required INTEGER NOT NULL CHECK (coins_required > 0),
      amount_inr INTEGER NOT NULL CHECK (amount_inr > 0),
      button_text TEXT NOT NULL DEFAULT 'Redeem',
      sort_order INTEGER NOT NULL DEFAULT 0
    );

    CREATE TABLE IF NOT EXISTS redemption_requests (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
      username TEXT NOT NULL,
      email TEXT NOT NULL,
      coins_deducted INTEGER NOT NULL CHECK (coins_deducted > 0),
      amount_inr INTEGER NOT NULL CHECK (amount_inr > 0),
      status TEXT NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Approved', 'Rejected')),
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS app_settings (
      id INTEGER PRIMARY KEY CHECK (id = 1),
      normal_coin_reward INTEGER NOT NULL DEFAULT 10,
      referral_new_user_bonus INTEGER NOT NULL DEFAULT 50,
      referral_referrer_bonus INTEGER NOT NULL DEFAULT 50,
      normal_ad_interval INTEGER NOT NULL DEFAULT 3,
      double_ad_interval INTEGER NOT NULL DEFAULT 1,
      double_ad_count INTEGER NOT NULL DEFAULT 2,
      ad_countdown_seconds INTEGER NOT NULL DEFAULT 15,
      banner_ad_script TEXT NOT NULL DEFAULT '',
      interstitial_ad_script TEXT NOT NULL DEFAULT '',
      admob_app_id TEXT NOT NULL DEFAULT 'ca-app-pub-3940256099942544~3347511713',
      admob_banner_unit_id TEXT NOT NULL DEFAULT 'ca-app-pub-3940256099942544/6300978111',
      admob_interstitial_unit_id TEXT NOT NULL DEFAULT 'ca-app-pub-3940256099942544/1033173712',
      admob_rewarded_unit_id TEXT NOT NULL DEFAULT 'ca-app-pub-3940256099942544/5224354917',
      ads_enabled INTEGER NOT NULL DEFAULT 1,
      support_whatsapp TEXT NOT NULL DEFAULT '',
      support_email TEXT NOT NULL DEFAULT '',
      support_telegram TEXT NOT NULL DEFAULT ''
    );

    CREATE TABLE IF NOT EXISTS quiz_questions (
      id TEXT PRIMARY KEY,
      user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
      mode TEXT NOT NULL CHECK (mode IN ('normal', 'double')),
      prompt TEXT NOT NULL,
      options_json TEXT NOT NULL,
      correct_answer INTEGER NOT NULL,
      answered INTEGER NOT NULL DEFAULT 0,
      created_at TEXT NOT NULL
    );

    CREATE INDEX IF NOT EXISTS idx_users_total_coins ON users(total_coins_earned DESC, id ASC);
    CREATE INDEX IF NOT EXISTS idx_transactions_user ON transactions(user_id, id DESC);
    CREATE INDEX IF NOT EXISTS idx_redemptions_status ON redemption_requests(status, id DESC);
  `);

  // Safe migration for existing SQLite databases created before AdMob columns
  const existingCols = new Set(
    db.prepare('PRAGMA table_info(app_settings)').all().map((c) => c.name)
  );
  const admobMigrations = [
    ['admob_app_id', "'ca-app-pub-3940256099942544~3347511713'"],
    ['admob_banner_unit_id', "'ca-app-pub-3940256099942544/6300978111'"],
    ['admob_interstitial_unit_id', "'ca-app-pub-3940256099942544/1033173712'"],
    ['admob_rewarded_unit_id', "'ca-app-pub-3940256099942544/5224354917'"],
  ];
  for (const [col, defVal] of admobMigrations) {
    if (!existingCols.has(col)) {
      db.exec(`ALTER TABLE app_settings ADD COLUMN ${col} TEXT NOT NULL DEFAULT ${defVal};`);
    }
  }

  // Seed default singleton settings row if absent
  db.exec(`INSERT OR IGNORE INTO app_settings (id) VALUES (1);`);

  // Seed default redeem tiers if table is empty
  const tierCount = db.prepare('SELECT COUNT(*) AS count FROM redeem_tiers').get().count;
  if (tierCount === 0) {
    const insertTier = db.prepare(
      'INSERT INTO redeem_tiers (coins_required, amount_inr, button_text, sort_order) VALUES (?, ?, ?, ?)'
    );
    insertTier.run(100, 10, 'Redeem', 0);
    insertTier.run(250, 25, 'Redeem', 1);
    insertTier.run(500, 50, 'Redeem', 2);
    insertTier.run(1000, 100, 'Redeem', 3);
  }

  return db;
}

function withTransaction(db, fn) {
  db.exec('BEGIN IMMEDIATE;');
  try {
    const result = fn();
    db.exec('COMMIT;');
    return result;
  } catch (err) {
    try {
      db.exec('ROLLBACK;');
    } catch (_) {
      // ignore rollback errors
    }
    throw err;
  }
}

function getSettings(db) {
  const row = db.prepare('SELECT * FROM app_settings WHERE id = 1').get();
  return {
    ...row,
    ads_enabled: Boolean(row.ads_enabled),
    admobAppId: row.admob_app_id,
    admobBannerUnitId: row.admob_banner_unit_id,
    admobInterstitialUnitId: row.admob_interstitial_unit_id,
    admobRewardedUnitId: row.admob_rewarded_unit_id,
  };
}

function getLeaderboard(db, limit = 50) {
  return db
    .prepare(
      `SELECT id, username, full_name, total_coins_earned, coins
       FROM users
       ORDER BY total_coins_earned DESC, id ASC
       LIMIT ?`
    )
    .all(limit)
    .map((row, idx) => ({
      rank: idx + 1,
      userId: row.id,
      username: row.username,
      fullName: row.full_name,
      totalCoinsEarned: row.total_coins_earned,
      coins: row.coins,
    }));
}

function getUserRank(db, userId) {
  const user = db.prepare('SELECT id, username, total_coins_earned FROM users WHERE id = ?').get(userId);
  if (!user) return null;
  const ahead = db
    .prepare(
      `SELECT COUNT(*) AS count FROM users
       WHERE total_coins_earned > ? OR (total_coins_earned = ? AND id < ?)`
    )
    .get(user.total_coins_earned, user.total_coins_earned, user.id).count;
  return {
    rank: ahead + 1,
    userId: user.id,
    username: user.username,
    totalCoinsEarned: user.total_coins_earned,
  };
}

module.exports = {
  createDatabase,
  withTransaction,
  getSettings,
  getLeaderboard,
  getUserRank,
};
