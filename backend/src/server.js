const http = require('node:http');
const path = require('node:path');
const express = require('express');
const cors = require('cors');

const { createDatabase, getSettings } = require('./db');
const { createRealtimeHub } = require('./realtime');
const { createAuthRoutes } = require('./routes/authRoutes');
const { createUserRoutes } = require('./routes/userRoutes');
const { createQuizRoutes } = require('./routes/quizRoutes');
const { createRedeemRoutes } = require('./routes/redeemRoutes');
const { createAdminRoutes } = require('./routes/adminRoutes');

function createApp(options = {}) {
  const dbPath =
    options.dbPath ||
    process.env.DB_PATH ||
    path.join(__dirname, '..', 'data', 'math_quiz_rewards.db');

  const db = createDatabase(dbPath);
  const app = express();
  const server = http.createServer(app);
  const realtime = createRealtimeHub(server);

  app.use(cors());
  app.use(express.json({ limit: '1mb' }));

  app.get('/api/health', (req, res) => {
    res.json({ ok: true, service: 'math-quiz-rewards-backend' });
  });

  app.get('/api/config', (req, res) => {
    const settings = getSettings(db);
    const tiers = db
      .prepare('SELECT id, coins_required, amount_inr, button_text FROM redeem_tiers ORDER BY sort_order ASC, id ASC')
      .all()
      .map((r) => ({
        id: r.id,
        coinsRequired: r.coins_required,
        amountInr: r.amount_inr,
        buttonText: r.button_text,
      }));
    res.json({ settings, tiers });
  });

  app.use('/api/auth', createAuthRoutes(db, realtime));
  app.use('/api/user', createUserRoutes(db));
  app.use('/api/quiz', createQuizRoutes(db, realtime));
  app.use('/api/redeem', createRedeemRoutes(db, realtime));
  app.use('/api/admin', createAdminRoutes(db, realtime));

  app.use((err, req, res, next) => {
    console.error(err);
    res.status(500).json({ error: 'Internal server error' });
  });

  return { app, server, db, realtime };
}

if (require.main === module) {
  const port = Number(process.env.PORT || 3000);
  const host = process.env.HOST || '0.0.0.0';
  const { server } = createApp();
  server.listen(port, host, () => {
    console.log(`Math Quiz & Rewards backend listening on http://${host}:${port}`);
  });
}

module.exports = {
  createApp,
};
