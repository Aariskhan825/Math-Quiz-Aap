const express = require('express');
const { requireUser } = require('../auth');
const { withTransaction } = require('../db');

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function createRedeemRoutes(db, realtime) {
  const router = express.Router();
  const auth = requireUser(db);

  router.get('/tiers', (req, res) => {
    const rows = db
      .prepare('SELECT id, coins_required, amount_inr, button_text, sort_order FROM redeem_tiers ORDER BY sort_order ASC, id ASC')
      .all();

    return res.json({
      tiers: rows.map((r) => ({
        id: r.id,
        coinsRequired: r.coins_required,
        amountInr: r.amount_inr,
        buttonText: r.button_text,
      })),
    });
  });

  router.post('/request', auth, (req, res) => {
    const tierId = Number(req.body.tierId);
    const email = String(req.body.email || '').trim();

    if (!tierId || Number.isNaN(tierId)) {
      return res.status(400).json({ error: 'Valid reward tier is required' });
    }
    if (!EMAIL_REGEX.test(email)) {
      return res.status(400).json({ error: 'Please enter a valid Email ID' });
    }

    const now = new Date().toISOString();

    const result = withTransaction(db, () => {
      const tier = db.prepare('SELECT * FROM redeem_tiers WHERE id = ?').get(tierId);
      if (!tier) {
        return { error: 'Reward pack no longer exists', status: 404 };
      }

      const freshUser = db.prepare('SELECT id, username, coins FROM users WHERE id = ?').get(req.user.id);
      if (freshUser.coins < tier.coins_required) {
        return {
          error: 'Insufficient Coins! Earn more coins to redeem this pack.',
          status: 400,
        };
      }

      db.prepare('UPDATE users SET coins = coins - ? WHERE id = ?').run(
        tier.coins_required,
        req.user.id
      );

      const reqInfo = db
        .prepare(
          `INSERT INTO redemption_requests (user_id, username, email, coins_deducted, amount_inr, status, created_at, updated_at)
           VALUES (?, ?, ?, ?, ?, 'Pending', ?, ?)`
        )
        .run(
          req.user.id,
          freshUser.username,
          email,
          tier.coins_required,
          tier.amount_inr,
          now,
          now
        );

      const requestId = Number(reqInfo.lastInsertRowid);

      db.prepare(
        `INSERT INTO transactions (user_id, title, amount, status, type, reference_id, created_at)
         VALUES (?, ?, ?, 'Pending', 'redeem', ?, ?)`
      ).run(
        req.user.id,
        `Redeem Request: ₹${tier.amount_inr} Play Store Code`,
        -tier.coins_required,
        requestId,
        now
      );

      const updatedUser = db
        .prepare('SELECT coins, total_coins_earned FROM users WHERE id = ?')
        .get(req.user.id);
      const createdRequest = db
        .prepare('SELECT * FROM redemption_requests WHERE id = ?')
        .get(requestId);

      return {
        status: 201,
        coins: updatedUser.coins,
        totalCoinsEarned: updatedUser.total_coins_earned,
        request: {
          id: createdRequest.id,
          userId: createdRequest.user_id,
          username: createdRequest.username,
          email: createdRequest.email,
          coinsDeducted: createdRequest.coins_deducted,
          amountInr: createdRequest.amount_inr,
          status: createdRequest.status,
          createdAt: createdRequest.created_at,
        },
      };
    });

    if (result.error) {
      return res.status(result.status).json({ error: result.error });
    }

    if (realtime) {
      realtime.sendToUser(req.user.id, 'wallet_updated', {
        coins: result.coins,
        totalCoinsEarned: result.totalCoinsEarned,
      });
      realtime.sendToAdmins('redemption_created', result.request);
    }

    return res.status(201).json({
      message:
        'Request Submitted Successfully! Your redemption request is under verification. Your Redeem Code will be sent to your email address within 5 to 10 minutes. You can track the status in your Transaction History.',
      coins: result.coins,
      request: result.request,
    });
  });

  return router;
}

module.exports = {
  createRedeemRoutes,
};
