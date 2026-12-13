const express = require('express');
const { requireUser, hashPassword, verifyPassword, sanitizeUser } = require('../auth');
const { getSettings, getLeaderboard, getUserRank } = require('../db');

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function createUserRoutes(db) {
  const router = express.Router();
  const auth = requireUser(db);

  router.get('/me', auth, (req, res) => {
    return res.json({
      user: sanitizeUser(req.user),
      settings: getSettings(db),
      myRank: getUserRank(db, req.user.id),
    });
  });

  router.put('/profile', auth, (req, res) => {
    const fullName = String(req.body.fullName || '').trim();
    const defaultRedeemEmail = String(req.body.defaultRedeemEmail || '').trim();

    if (!fullName) {
      return res.status(400).json({ error: 'Full Name cannot be empty' });
    }
    if (defaultRedeemEmail && !EMAIL_REGEX.test(defaultRedeemEmail)) {
      return res.status(400).json({ error: 'Please enter a valid Default Redeem Email Address' });
    }

    db.prepare('UPDATE users SET full_name = ?, default_redeem_email = ? WHERE id = ?').run(
      fullName,
      defaultRedeemEmail,
      req.user.id
    );

    const updated = db.prepare('SELECT * FROM users WHERE id = ?').get(req.user.id);
    return res.json({
      user: sanitizeUser(updated),
      message: 'Profile updated successfully',
    });
  });

  router.put('/change-password', auth, (req, res) => {
    const currentPassword = String(req.body.currentPassword || '');
    const newPassword = String(req.body.newPassword || '');

    if (!currentPassword || !newPassword) {
      return res.status(400).json({ error: 'Both current and new password are required' });
    }
    if (newPassword.length < 4) {
      return res.status(400).json({ error: 'New password must be at least 4 characters' });
    }
    if (!verifyPassword(currentPassword, req.user.password_hash)) {
      return res.status(400).json({ error: 'Current password is incorrect' });
    }

    const nextHash = hashPassword(newPassword);
    db.prepare('UPDATE users SET password_hash = ? WHERE id = ?').run(nextHash, req.user.id);
    return res.json({ message: 'Password changed successfully' });
  });

  router.get('/transactions', auth, (req, res) => {
    const rows = db
      .prepare(
        `SELECT id, title, amount, status, type, reference_id, created_at
         FROM transactions
         WHERE user_id = ?
         ORDER BY id DESC
         LIMIT 200`
      )
      .all(req.user.id);

    return res.json({
      transactions: rows.map((r) => ({
        id: r.id,
        title: r.title,
        amount: r.amount,
        status: r.status,
        type: r.type,
        referenceId: r.reference_id,
        createdAt: r.created_at,
      })),
    });
  });

  router.get('/leaderboard', auth, (req, res) => {
    return res.json({
      entries: getLeaderboard(db, 100),
      myRank: getUserRank(db, req.user.id),
    });
  });

  return router;
}

module.exports = {
  createUserRoutes,
};
