const test = require('node:test');
const assert = require('node:assert/strict');
const { WebSocket } = require('ws');
const { createApp } = require('../src/server');
const { ADMIN_USERNAME } = require('../src/auth');

function parseAnswerFromPrompt(prompt) {
  const match = prompt.match(/^(\d+)\s*([+\-×÷])\s*(\d+)\s*=\s*\?$/);
  assert.ok(match, `Unexpected prompt format: ${prompt}`);
  const a = Number(match[1]);
  const op = match[2];
  const b = Number(match[3]);
  switch (op) {
    case '+':
      return a + b;
    case '-':
      return a - b;
    case '×':
      return a * b;
    case '÷':
      return a / b;
    default:
      throw new Error(`Unknown operator ${op}`);
  }
}

test('Math Quiz & Rewards end-to-end backend flow', async (t) => {
  const { server, db } = createApp({ dbPath: ':memory:' });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  const { port } = server.address();
  const baseUrl = `http://127.0.0.1:${port}`;

  t.after(() => {
    db.close();
    server.close();
  });

  async function api(path, options = {}) {
    const res = await fetch(`${baseUrl}${path}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {}),
      },
    });
    const data = await res.json();
    return { status: res.status, data };
  }

  // 1. Check username availability
  const check1 = await api('/api/auth/check-username?username=alice_1');
  assert.equal(check1.status, 200);
  assert.equal(check1.data.available, true);

  // 2. Signup first user (Alice)
  const aliceSignup = await api('/api/auth/signup', {
    method: 'POST',
    body: JSON.stringify({
      fullName: 'Alice Johnson',
      username: 'alice_1',
      password: 'password123',
    }),
  });
  assert.equal(aliceSignup.status, 201);
  assert.ok(aliceSignup.data.token);
  assert.ok(aliceSignup.data.user.promoCode);
  const aliceToken = aliceSignup.data.token;
  const alicePromo = aliceSignup.data.user.promoCode;

  // Username is now taken
  const checkTaken = await api('/api/auth/check-username?username=ALICE_1');
  assert.equal(checkTaken.data.available, false);

  // 3. Invalid referral code rejected cleanly
  const badRef = await api('/api/auth/signup', {
    method: 'POST',
    body: JSON.stringify({
      fullName: 'Bob Smith',
      username: 'bob_1',
      password: 'password123',
      referralCode: 'INVALID999',
    }),
  });
  assert.equal(badRef.status, 400);

  // 4. Valid referral code credits both Bob and Alice
  const bobSignup = await api('/api/auth/signup', {
    method: 'POST',
    body: JSON.stringify({
      fullName: 'Bob Smith',
      username: 'bob_1',
      password: 'password123',
      referralCode: alicePromo,
    }),
  });
  assert.equal(bobSignup.status, 201);
  assert.equal(bobSignup.data.user.coins, 50);

  const aliceMe = await api('/api/user/me', {
    headers: { Authorization: `Bearer ${aliceToken}` },
  });
  assert.equal(aliceMe.data.user.coins, 50);

  const bobToken = bobSignup.data.token;

  // 5. Real-time WebSocket check on quiz answer
  const wsEvents = [];
  const ws = new WebSocket(`ws://127.0.0.1:${port}/ws?token=${aliceToken}`);
  await new Promise((resolve) => ws.once('open', resolve));
  ws.on('message', (raw) => wsEvents.push(JSON.parse(String(raw))));

  // Normal mode correct answer (+10)
  const q1 = await api('/api/quiz/question', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ mode: 'normal' }),
  });
  assert.equal(q1.status, 200);
  const ans1 = parseAnswerFromPrompt(q1.data.prompt);
  const a1 = await api('/api/quiz/answer', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ questionId: q1.data.questionId, selectedAnswer: ans1 }),
  });
  assert.equal(a1.status, 200);
  assert.equal(a1.data.correct, true);
  assert.equal(a1.data.coinsAwarded, 10);
  assert.equal(a1.data.coins, 60);

  // Replay prevented
  const replay = await api('/api/quiz/answer', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ questionId: q1.data.questionId, selectedAnswer: ans1 }),
  });
  assert.equal(replay.status, 409);

  // Double mode correct answer (+20) and wrong answer (+0)
  const q2 = await api('/api/quiz/question', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ mode: 'double' }),
  });
  const ans2 = parseAnswerFromPrompt(q2.data.prompt);
  const a2 = await api('/api/quiz/answer', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ questionId: q2.data.questionId, selectedAnswer: ans2 }),
  });
  assert.equal(a2.data.coinsAwarded, 20);
  assert.equal(a2.data.coins, 80);

  const q3 = await api('/api/quiz/question', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ mode: 'double' }),
  });
  const ans3 = parseAnswerFromPrompt(q3.data.prompt);
  const a3 = await api('/api/quiz/answer', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ questionId: q3.data.questionId, selectedAnswer: ans3 + 1 }),
  });
  assert.equal(a3.data.correct, false);
  assert.equal(a3.data.coinsAwarded, 0);
  assert.equal(a3.data.coins, 80);

  await new Promise((r) => setTimeout(r, 50));
  assert.ok(wsEvents.some((e) => e.type === 'wallet_updated'));
  assert.ok(wsEvents.some((e) => e.type === 'leaderboard_updated'));
  ws.close();

  // 6. Leaderboard ranks Alice #1 (80) above Bob #2 (50)
  const lb = await api('/api/user/leaderboard', {
    headers: { Authorization: `Bearer ${bobToken}` },
  });
  assert.equal(lb.data.entries[0].username, 'alice_1');
  assert.equal(lb.data.entries[0].totalCoinsEarned, 80);
  assert.equal(lb.data.myRank.rank, 2);

  // 7. Profile update & password change
  const prof = await api('/api/user/profile', {
    method: 'PUT',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ fullName: 'Alice J.', defaultRedeemEmail: 'alice@example.com' }),
  });
  assert.equal(prof.status, 200);
  assert.equal(prof.data.user.defaultRedeemEmail, 'alice@example.com');

  const chPass = await api('/api/user/change-password', {
    method: 'PUT',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ currentPassword: 'password123', newPassword: 'newpassword456' }),
  });
  assert.equal(chPass.status, 200);

  const relogin = await api('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username: 'alice_1', password: 'newpassword456' }),
  });
  assert.equal(relogin.status, 200);

  // 8. Admin login + dynamic tier + settings + redemption approve/reject
  const adminLogin = await api('/api/auth/admin-login', {
    method: 'POST',
    body: JSON.stringify({ username: ADMIN_USERNAME, password: '#FFHUDT6O3jDiEywJPo7eN' }),
  });
  assert.equal(adminLogin.status, 200);
  const adminToken = adminLogin.data.token;

  // Save custom tier (50 coins -> ₹5)
  const saveTiers = await api('/api/admin/redeem-tiers', {
    method: 'PUT',
    headers: { Authorization: `Bearer ${adminToken}` },
    body: JSON.stringify({
      tiers: [
        { coinsRequired: 50, amountInr: 5, buttonText: 'Redeem ₹5' },
        { coinsRequired: 100, amountInr: 10, buttonText: 'Redeem' },
      ],
    }),
  });
  assert.equal(saveTiers.status, 200);
  const tier50 = saveTiers.data.tiers[0];
  const tier100 = saveTiers.data.tiers[1];

  // Insufficient balance check (Alice has 80, tries 100)
  const failRedeem = await api('/api/redeem/request', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ tierId: tier100.id, email: 'alice@example.com' }),
  });
  assert.equal(failRedeem.status, 400);

  // Valid redeem (Alice 80 -> 30)
  const okRedeem = await api('/api/redeem/request', {
    method: 'POST',
    headers: { Authorization: `Bearer ${aliceToken}` },
    body: JSON.stringify({ tierId: tier50.id, email: 'alice@example.com' }),
  });
  assert.equal(okRedeem.status, 201);
  assert.equal(okRedeem.data.coins, 30);

  // Bob redeems 50 (50 -> 0) and Admin rejects -> refunds 50
  const bobRedeem = await api('/api/redeem/request', {
    method: 'POST',
    headers: { Authorization: `Bearer ${bobToken}` },
    body: JSON.stringify({ tierId: tier50.id, email: 'bob@example.com' }),
  });
  assert.equal(bobRedeem.status, 201);
  assert.equal(bobRedeem.data.coins, 0);

  const approveRes = await api(`/api/admin/redemptions/${okRedeem.data.request.id}/approve`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${adminToken}` },
  });
  assert.equal(approveRes.data.request.status, 'Approved');

  const rejectRes = await api(`/api/admin/redemptions/${bobRedeem.data.request.id}/reject`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${adminToken}` },
  });
  assert.equal(rejectRes.data.request.status, 'Rejected');

  const bobAfterReject = await api('/api/user/me', {
    headers: { Authorization: `Bearer ${bobToken}` },
  });
  assert.equal(bobAfterReject.data.user.coins, 50);

  const bobTx = await api('/api/user/transactions', {
    headers: { Authorization: `Bearer ${bobToken}` },
  });
  assert.equal(bobTx.data.transactions[0].type, 'refund');
  assert.equal(bobTx.data.transactions[1].status, 'Rejected');

  // 9. AdMob defaults & Admin AdMob/interval settings update
  const cfg = await api('/api/config');
  assert.equal(cfg.status, 200);
  assert.equal(cfg.data.settings.admobAppId, 'ca-app-pub-3940256099942544~3347511713');
  assert.equal(cfg.data.settings.admobBannerUnitId, 'ca-app-pub-3940256099942544/6300978111');
  assert.equal(cfg.data.settings.admobInterstitialUnitId, 'ca-app-pub-3940256099942544/1033173712');
  assert.equal(cfg.data.settings.admobRewardedUnitId, 'ca-app-pub-3940256099942544/5224354917');

  const updateAdMob = await api('/api/admin/settings', {
    method: 'PUT',
    headers: { Authorization: `Bearer ${adminToken}` },
    body: JSON.stringify({
      admobAppId: 'ca-app-pub-1111111111111111~2222222222',
      admobBannerUnitId: 'ca-app-pub-1111111111111111/3333333333',
      admobInterstitialUnitId: '',
      admobRewardedUnitId: 'ca-app-pub-1111111111111111/4444444444',
      normal_ad_interval: 5,
      double_ad_interval: 2,
      double_ad_count: 3,
    }),
  });
  assert.equal(updateAdMob.status, 200);
  assert.equal(updateAdMob.data.settings.admobAppId, 'ca-app-pub-1111111111111111~2222222222');
  assert.equal(updateAdMob.data.settings.admobBannerUnitId, 'ca-app-pub-1111111111111111/3333333333');
  assert.equal(updateAdMob.data.settings.admobInterstitialUnitId, '');
  assert.equal(updateAdMob.data.settings.admobRewardedUnitId, 'ca-app-pub-1111111111111111/4444444444');
  assert.equal(updateAdMob.data.settings.normal_ad_interval, 5);
  assert.equal(updateAdMob.data.settings.double_ad_interval, 2);
  assert.equal(updateAdMob.data.settings.double_ad_count, 3);
});
