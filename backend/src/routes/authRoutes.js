const express = require('express');
const {
  hashPassword,
  verifyPassword,
  signToken,
  generatePromoCode,
  verifyAdminCredentials,
  sanitizeUser,
} = require('../auth');
const { withTransaction, getSettings, getLeaderboard } = require('../db');

function createAuthRoutes(db, realtime) {
  const router = express.Router();

  router.get('/check-username', (req, res) => {
    const raw = String(req.query.username || '').trim();
    if (raw.length < 3 || raw.length > 24 || !/^[a-zA-Z0-9_]+$/.test(raw)) {
      return res.json({
        available: false,
        valid: false,
        message: 'Username must be 3–24 characters (letters, numbers, underscores)',
      });
    }
    const existing = db.prepare('SELECT id FROM users WHERE username = ?').get(raw);
    if (existing) {
      return res.json({
        available: false,
        valid: true,
        message: 'Username already taken',
      });
    }
    return res.json({
      available: true,
      valid: true,
      message: 'Username available',
    });
  });

  router.post('/signup', (req, res) => {
    const fullName = String(req.body.fullName || '').trim();
    const username = String(req.body.username || '').trim();
    const password = String(req.body.password || '');
    const referralCode = String(req.body.referralCode || '').trim().toUpperCase();

    if (!fullName) {
      return res.status(400).json({ error: 'Full Name is required' });
    }
    if (username.length < 3 || username.length > 24 || !/^[a-zA-Z0-9_]+$/.test(username)) {
      return res
        .status(400)
        .json({ error: 'Username must be 3–24 characters (letters, numbers, underscores)' });
    }
    if (password.length < 4) {
      return res.status(400).json({ error: 'Password must be at least 4 characters' });
    }

    const existingUser = db.prepare('SELECT id FROM users WHERE username = ?').get(username);
    if (existingUser) {
      return res.status(409).json({ error: 'Username already taken' });
    }

    let referrer = null;
    if (referralCode) {
      referrer = db.prepare('SELECT * FROM users WHERE promo_code = ?').get(referralCode);
      if (!referrer) {
        return res.status(400).json({ error: 'Invalid referral / promo code. Please check and try again.' });
      }
      if (referrer.username.toLowerCase() === username.toLowerCase()) {
        return res.status(400).json({ error: 'Self-referral is not allowed.' });
      }
    }

    const now = new Date().toISOString();
    const passwordHash = hashPassword(password);
    const newPromoCode = generatePromoCode(db, username);

    const result = withTransaction(db, () => {
      const settings = getSettings(db);
      const newUserBonus = referrer ? settings.referral_new_user_bonus : 0;
      const referrerBonus = referrer ? settings.referral_referrer_bonus : 0;

      const insertUser = db.prepare(`
        INSERT INTO users (
          full_name, username, password_hash, promo_code,
          referred_by_user_id, coins, total_coins_earned, created_at
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
      `);
      const info = insertUser.run(
        fullName,
        username,
        passwordHash,
        newPromoCode,
        referrer ? referrer.id : null,
        newUserBonus,
        newUserBonus,
        now
      );
      const newUserId = Number(info.lastInsertRowid);

      if (referrer) {
        const insertTx = db.prepare(`
          INSERT INTO transactions (user_id, title, amount, status, type, reference_id, created_at)
          VALUES (?, ?, ?, 'Completed', 'referral', ?, ?)
        `);

        if (newUserBonus > 0) {
          insertTx.run(
            newUserId,
            `Referral Bonus (Used ${referrer.promo_code})`,
            newUserBonus,
            referrer.id,
            now
          );
        }

        if (referrerBonus > 0) {
          db.prepare(
            'UPDATE users SET coins = coins + ?, total_coins_earned = total_coins_earned + ? WHERE id = ?'
          ).run(referrerBonus, referrerBonus, referrer.id);

          insertTx.run(
            referrer.id,
            `Referral Bonus (Referred ${username})`,
            referrerBonus,
            newUserId,
            now
          );
        }
      }

      const createdUser = db.prepare('SELECT * FROM users WHERE id = ?').get(newUserId);
      const updatedReferrer = referrer
        ? db.prepare('SELECT * FROM users WHERE id = ?').get(referrer.id)
        : null;
      return { createdUser, updatedReferrer, settings };
    });

    const token = signToken({ role: 'user', userId: result.createdUser.id });

    if (realtime) {
      realtime.broadcastAll('leaderboard_updated', getLeaderboard(db));
      if (result.updatedReferrer) {
        realtime.sendToUser(result.updatedReferrer.id, 'wallet_updated', {
          coins: result.updatedReferrer.coins,
          totalCoinsEarned: result.updatedReferrer.total_coins_earned,
        });
      }
    }

    return res.status(201).json({
      token,
      user: sanitizeUser(result.createdUser),
      settings: result.settings,
    });
  });

  router.post('/login', (req, res) => {
    const username = String(req.body.username || '').trim();
    const password = String(req.body.password || '');

    if (!username || !password) {
      return res.status(400).json({ error: 'Username and password are required' });
    }

    const user = db.prepare('SELECT * FROM users WHERE username = ?').get(username);
    if (!user || !verifyPassword(password, user.password_hash)) {
      return res.status(401).json({ error: 'Invalid username or password' });
    }

    const token = signToken({ role: 'user', userId: user.id });
    return res.json({
      token,
      user: sanitizeUser(user),
      settings: getSettings(db),
    });
  });

  router.post('/admin-login', (req, res) => {
    const username = String(req.body.username || '').trim();
    const password = String(req.body.password || '');

    if (!verifyAdminCredentials(username, password)) {
      return res.status(401).json({ error: 'Invalid admin credentials' });
    }

    const token = signToken({ role: 'admin', username });
    return res.json({
      token,
      admin: { username },
    });
  });

  return router;
}

module.exports = {
  createAuthRoutes,
};
