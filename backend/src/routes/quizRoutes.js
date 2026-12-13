const express = require('express');
const { requireUser } = require('../auth');
const { generateQuestion } = require('../quiz');
const { withTransaction, getSettings, getLeaderboard } = require('../db');

function createQuizRoutes(db, realtime) {
  const router = express.Router();
  const auth = requireUser(db);

  router.post('/question', auth, (req, res) => {
    const mode = req.body.mode === 'double' ? 'double' : 'normal';
    const q = generateQuestion();
    const now = new Date().toISOString();

    // Keep table tidy by deleting older answered questions for this user
    db.prepare('DELETE FROM quiz_questions WHERE user_id = ? AND answered = 1').run(req.user.id);

    db.prepare(
      `INSERT INTO quiz_questions (id, user_id, mode, prompt, options_json, correct_answer, answered, created_at)
       VALUES (?, ?, ?, ?, ?, ?, 0, ?)`
    ).run(q.id, req.user.id, mode, q.prompt, JSON.stringify(q.options), q.correctAnswer, now);

    const settings = getSettings(db);
    const rewardPreview =
      mode === 'double' ? settings.normal_coin_reward * 2 : settings.normal_coin_reward;

    return res.json({
      questionId: q.id,
      mode,
      prompt: q.prompt,
      options: q.options,
      rewardPreview,
    });
  });

  router.post('/answer', auth, (req, res) => {
    const questionId = String(req.body.questionId || '').trim();
    const selectedAnswer = Number(req.body.selectedAnswer);

    if (!questionId || Number.isNaN(selectedAnswer)) {
      return res.status(400).json({ error: 'questionId and numeric selectedAnswer are required' });
    }

    const result = withTransaction(db, () => {
      const q = db
        .prepare('SELECT * FROM quiz_questions WHERE id = ? AND user_id = ?')
        .get(questionId, req.user.id);

      if (!q) {
        return { error: 'Question not found', status: 404 };
      }
      if (q.answered) {
        return { error: 'Question already answered', status: 409 };
      }

      db.prepare('UPDATE quiz_questions SET answered = 1 WHERE id = ?').run(q.id);

      const isCorrect = selectedAnswer === q.correct_answer;
      const settings = getSettings(db);
      let coinsAwarded = 0;

      if (isCorrect) {
        coinsAwarded =
          q.mode === 'double' ? settings.normal_coin_reward * 2 : settings.normal_coin_reward;
        const title =
          q.mode === 'double' ? '2x Double Coin Quiz Reward' : 'Normal Math Quiz Reward';
        const txType = q.mode === 'double' ? 'quiz_double' : 'quiz_normal';
        const now = new Date().toISOString();

        db.prepare(
          'UPDATE users SET coins = coins + ?, total_coins_earned = total_coins_earned + ? WHERE id = ?'
        ).run(coinsAwarded, coinsAwarded, req.user.id);

        db.prepare(
          `INSERT INTO transactions (user_id, title, amount, status, type, created_at)
           VALUES (?, ?, ?, 'Completed', ?, ?)`
        ).run(req.user.id, title, coinsAwarded, txType, now);
      }

      const updatedUser = db
        .prepare('SELECT coins, total_coins_earned FROM users WHERE id = ?')
        .get(req.user.id);

      return {
        status: 200,
        correct: isCorrect,
        correctAnswer: q.correct_answer,
        coinsAwarded,
        coins: updatedUser.coins,
        totalCoinsEarned: updatedUser.total_coins_earned,
      };
    });

    if (result.error) {
      return res.status(result.status).json({ error: result.error });
    }

    if (result.correct && realtime) {
      realtime.broadcastAll('leaderboard_updated', getLeaderboard(db));
      realtime.sendToUser(req.user.id, 'wallet_updated', {
        coins: result.coins,
        totalCoinsEarned: result.totalCoinsEarned,
      });
    }

    return res.json({
      correct: result.correct,
      correctAnswer: result.correctAnswer,
      coinsAwarded: result.coinsAwarded,
      coins: result.coins,
      totalCoinsEarned: result.totalCoinsEarned,
    });
  });

  return router;
}

module.exports = {
  createQuizRoutes,
};
