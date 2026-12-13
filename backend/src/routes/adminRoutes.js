const express = require('express');
const { requireAdmin } = require('../auth');
const { withTransaction, getSettings } = require('../db');

function createAdminRoutes(db, realtime) {
  const router = express.Router();
  router.use(requireAdmin);

  function mapTier(r) {
    return {
      id: r.id,
      coinsRequired: r.coins_required,
      amountInr: r.amount_inr,
      buttonText: r.button_text,
    };
  }

  function mapRedemption(r) {
    return {
      id: r.id,
      userId: r.user_id,
      username: r.username,
      email: r.email,
      coinsDeducted: r.coins_deducted,
      amountInr: r.amount_inr,
      status: r.status,
      createdAt: r.created_at,
      updatedAt: r.updated_at,
    };
  }

  router.get('/overview', (req, res) => {
    const settings = getSettings(db);
    const tiers = db
      .prepare('SELECT id, coins_required, amount_inr, button_text FROM redeem_tiers ORDER BY sort_order ASC, id ASC')
      .all()
      .map(mapTier);
    const redemptions = db
      .prepare('SELECT * FROM redemption_requests ORDER BY id DESC LIMIT 200')
      .all()
      .map(mapRedemption);
    const userCount = db.prepare('SELECT COUNT(*) AS count FROM users').get().count;
    const pendingCount = db
      .prepare("SELECT COUNT(*) AS count FROM redemption_requests WHERE status = 'Pending'")
      .get().count;

    return res.json({
      settings,
      tiers,
      redemptions,
      stats: {
        totalUsers: userCount,
        pendingRedemptions: pendingCount,
      },
    });
  });

  router.put('/redeem-tiers', (req, res) => {
    const rows = Array.isArray(req.body.tiers) ? req.body.tiers : null;
    if (!rows) {
      return res.status(400).json({ error: 'tiers array is required' });
    }

    const sanitized = [];
    for (let i = 0; i < rows.length; i++) {
      const item = rows[i] || {};
      const coinsRequired = Number(item.coinsRequired);
      const amountInr = Number(item.amountInr);
      const buttonText = String(item.buttonText || 'Redeem').trim() || 'Redeem';

      if (!Number.isInteger(coinsRequired) || coinsRequired <= 0) {
        return res.status(400).json({ error: `Row ${i + 1}: Coins Required must be a positive integer` });
      }
      if (!Number.isInteger(amountInr) || amountInr <= 0) {
        return res.status(400).json({ error: `Row ${i + 1}: Amount (₹) must be a positive integer` });
      }
      sanitized.push({ coinsRequired, amountInr, buttonText, sortOrder: i });
    }

    const updatedTiers = withTransaction(db, () => {
      db.prepare('DELETE FROM redeem_tiers').run();
      const insert = db.prepare(
        'INSERT INTO redeem_tiers (coins_required, amount_inr, button_text, sort_order) VALUES (?, ?, ?, ?)'
      );
      for (const row of sanitized) {
        insert.run(row.coinsRequired, row.amountInr, row.buttonText, row.sortOrder);
      }
      return db
        .prepare('SELECT id, coins_required, amount_inr, button_text FROM redeem_tiers ORDER BY sort_order ASC, id ASC')
        .all()
        .map(mapTier);
    });

    if (realtime) {
      realtime.broadcastAll('redeem_tiers_updated', updatedTiers);
    }

    return res.json({ tiers: updatedTiers, message: 'Redeem tiers saved successfully' });
  });

  router.put('/settings', (req, res) => {
    const current = getSettings(db);
    const body = req.body || {};

    const toInt = (val, fallback, min = 0) => {
      if (val === undefined || val === null || val === '') return fallback;
      const n = Number(val);
      if (!Number.isFinite(n) || Math.floor(n) < min) {
        throw new Error(`Value must be an integer >= ${min}`);
      }
      return Math.floor(n);
    };

    const pickStr = (camel, snake, fallback) => {
      if (body[camel] !== undefined) return String(body[camel]).trim();
      if (body[snake] !== undefined) return String(body[snake]).trim();
      return fallback;
    };

    let next;
    try {
      next = {
        normal_coin_reward: toInt(body.normal_coin_reward, current.normal_coin_reward, 1),
        referral_new_user_bonus: toInt(body.referral_new_user_bonus, current.referral_new_user_bonus, 0),
        referral_referrer_bonus: toInt(body.referral_referrer_bonus, current.referral_referrer_bonus, 0),
        normal_ad_interval: toInt(body.normal_ad_interval, current.normal_ad_interval, 1),
        double_ad_interval: toInt(body.double_ad_interval, current.double_ad_interval, 1),
        double_ad_count: toInt(body.double_ad_count, current.double_ad_count, 1),
        ad_countdown_seconds: toInt(body.ad_countdown_seconds, current.ad_countdown_seconds, 0),
        banner_ad_script:
          body.banner_ad_script !== undefined ? String(body.banner_ad_script) : current.banner_ad_script,
        interstitial_ad_script:
          body.interstitial_ad_script !== undefined
            ? String(body.interstitial_ad_script)
            : current.interstitial_ad_script,
        admob_app_id: pickStr('admobAppId', 'admob_app_id', current.admob_app_id),
        admob_banner_unit_id: pickStr(
          'admobBannerUnitId',
          'admob_banner_unit_id',
          current.admob_banner_unit_id
        ),
        admob_interstitial_unit_id: pickStr(
          'admobInterstitialUnitId',
          'admob_interstitial_unit_id',
          current.admob_interstitial_unit_id
        ),
        admob_rewarded_unit_id: pickStr(
          'admobRewardedUnitId',
          'admob_rewarded_unit_id',
          current.admob_rewarded_unit_id
        ),
        ads_enabled:
          body.ads_enabled !== undefined ? (body.ads_enabled ? 1 : 0) : current.ads_enabled ? 1 : 0,
        support_whatsapp:
          body.support_whatsapp !== undefined
            ? String(body.support_whatsapp).trim()
            : current.support_whatsapp,
        support_email:
          body.support_email !== undefined ? String(body.support_email).trim() : current.support_email,
        support_telegram:
          body.support_telegram !== undefined
            ? String(body.support_telegram).trim()
            : current.support_telegram,
      };
    } catch (err) {
      return res.status(400).json({ error: err.message });
    }

    db.prepare(`
      UPDATE app_settings SET
        normal_coin_reward = ?,
        referral_new_user_bonus = ?,
        referral_referrer_bonus = ?,
        normal_ad_interval = ?,
        double_ad_interval = ?,
        double_ad_count = ?,
        ad_countdown_seconds = ?,
        banner_ad_script = ?,
        interstitial_ad_script = ?,
        admob_app_id = ?,
        admob_banner_unit_id = ?,
        admob_interstitial_unit_id = ?,
        admob_rewarded_unit_id = ?,
        ads_enabled = ?,
        support_whatsapp = ?,
        support_email = ?,
        support_telegram = ?
      WHERE id = 1
    `).run(
      next.normal_coin_reward,
      next.referral_new_user_bonus,
      next.referral_referrer_bonus,
      next.normal_ad_interval,
      next.double_ad_interval,
      next.double_ad_count,
      next.ad_countdown_seconds,
      next.banner_ad_script,
      next.interstitial_ad_script,
      next.admob_app_id,
      next.admob_banner_unit_id,
      next.admob_interstitial_unit_id,
      next.admob_rewarded_unit_id,
      next.ads_enabled,
      next.support_whatsapp,
      next.support_email,
      next.support_telegram
    );

    const updated = getSettings(db);
    if (realtime) {
      realtime.broadcastAll('settings_updated', updated);
    }

    return res.json({ settings: updated, message: 'Settings saved successfully' });
  });

  router.get('/redemptions', (req, res) => {
    const redemptions = db
      .prepare('SELECT * FROM redemption_requests ORDER BY id DESC LIMIT 200')
      .all()
      .map(mapRedemption);
    return res.json({ redemptions });
  });

  router.post('/redemptions/:id/approve', (req, res) => {
    const id = Number(req.params.id);
    if (!id || Number.isNaN(id)) {
      return res.status(400).json({ error: 'Invalid redemption ID' });
    }
    const now = new Date().toISOString();

    const result = withTransaction(db, () => {
      const existing = db.prepare('SELECT * FROM redemption_requests WHERE id = ?').get(id);
      if (!existing) {
        return { error: 'Redemption request not found', status: 404 };
      }
      if (existing.status !== 'Pending') {
        return { error: `Request is already ${existing.status}`, status: 409 };
      }

      db.prepare("UPDATE redemption_requests SET status = 'Approved', updated_at = ? WHERE id = ?").run(
        now,
        id
      );
      db.prepare(
        "UPDATE transactions SET status = 'Approved' WHERE reference_id = ? AND type = 'redeem'"
      ).run(id);

      const updated = db.prepare('SELECT * FROM redemption_requests WHERE id = ?').get(id);
      return { status: 200, request: mapRedemption(updated) };
    });

    if (result.error) {
      return res.status(result.status).json({ error: result.error });
    }

    if (realtime) {
      realtime.sendToUser(result.request.userId, 'redemption_updated', result.request);
      realtime.sendToAdmins('redemption_updated', result.request);
    }

    return res.json({ request: result.request, message: 'Redemption approved' });
  });

  router.post('/redemptions/:id/reject', (req, res) => {
    const id = Number(req.params.id);
    if (!id || Number.isNaN(id)) {
      return res.status(400).json({ error: 'Invalid redemption ID' });
    }
    const now = new Date().toISOString();

    const result = withTransaction(db, () => {
      const existing = db.prepare('SELECT * FROM redemption_requests WHERE id = ?').get(id);
      if (!existing) {
        return { error: 'Redemption request not found', status: 404 };
      }
      if (existing.status !== 'Pending') {
        return { error: `Request is already ${existing.status}`, status: 409 };
      }

      db.prepare("UPDATE redemption_requests SET status = 'Rejected', updated_at = ? WHERE id = ?").run(
        now,
        id
      );
      db.prepare(
        "UPDATE transactions SET status = 'Rejected' WHERE reference_id = ? AND type = 'redeem'"
      ).run(id);

      db.prepare('UPDATE users SET coins = coins + ? WHERE id = ?').run(
        existing.coins_deducted,
        existing.user_id
      );

      db.prepare(
        `INSERT INTO transactions (user_id, title, amount, status, type, reference_id, created_at)
         VALUES (?, ?, ?, 'Completed', 'refund', ?, ?)`
      ).run(
        existing.user_id,
        `Refund: Rejected Request (₹${existing.amount_inr})`,
        existing.coins_deducted,
        id,
        now
      );

      const updatedReq = db.prepare('SELECT * FROM redemption_requests WHERE id = ?').get(id);
      const user = db
        .prepare('SELECT coins, total_coins_earned FROM users WHERE id = ?')
        .get(existing.user_id);

      return {
        status: 200,
        request: mapRedemption(updatedReq),
        coins: user.coins,
        totalCoinsEarned: user.total_coins_earned,
      };
    });

    if (result.error) {
      return res.status(result.status).json({ error: result.error });
    }

    if (realtime) {
      realtime.sendToUser(result.request.userId, 'wallet_updated', {
        coins: result.coins,
        totalCoinsEarned: result.totalCoinsEarned,
      });
      realtime.sendToUser(result.request.userId, 'redemption_updated', result.request);
      realtime.sendToAdmins('redemption_updated', result.request);
    }

    return res.json({
      request: result.request,
      message: 'Redemption rejected and coins refunded',
    });
  });

  return router;
}

module.exports = {
  createAdminRoutes,
};
