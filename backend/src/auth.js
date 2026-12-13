const crypto = require('node:crypto');

const ADMIN_USERNAME = process.env.ADMIN_USERNAME || 'superadmin';
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD || '#FFHUDT6O3jDiEywJPo7eN';
const TOKEN_SECRET = process.env.TOKEN_SECRET || 'math-quiz-rewards-dev-secret-change-in-prod';

function hashPassword(password) {
  const salt = crypto.randomBytes(16).toString('hex');
  const derived = crypto.scryptSync(password, salt, 64).toString('hex');
  return `${salt}:${derived}`;
}

function verifyPassword(password, storedHash) {
  const parts = String(storedHash || '').split(':');
  if (parts.length !== 2) return false;
  const [salt, keyHex] = parts;
  const derived = crypto.scryptSync(password, salt, 64);
  const keyBuf = Buffer.from(keyHex, 'hex');
  if (derived.length !== keyBuf.length) return false;
  return crypto.timingSafeEqual(derived, keyBuf);
}

function signToken(payload, ttlSeconds = 60 * 60 * 24 * 30) {
  const header = Buffer.from(JSON.stringify({ alg: 'HS256', typ: 'JWT' })).toString('base64url');
  const now = Math.floor(Date.now() / 1000);
  const body = Buffer.from(
    JSON.stringify({
      ...payload,
      iat: now,
      exp: now + ttlSeconds,
    })
  ).toString('base64url');
  const signature = crypto
    .createHmac('sha256', TOKEN_SECRET)
    .update(`${header}.${body}`)
    .digest('base64url');
  return `${header}.${body}.${signature}`;
}

function verifyToken(token) {
  if (!token || typeof token !== 'string') return null;
  const parts = token.split('.');
  if (parts.length !== 3) return null;
  const [header, body, signature] = parts;
  const expected = crypto
    .createHmac('sha256', TOKEN_SECRET)
    .update(`${header}.${body}`)
    .digest('base64url');
  const sigBuf = Buffer.from(signature);
  const expBuf = Buffer.from(expected);
  if (sigBuf.length !== expBuf.length || !crypto.timingSafeEqual(sigBuf, expBuf)) {
    return null;
  }
  try {
    const decoded = JSON.parse(Buffer.from(body, 'base64url').toString('utf8'));
    if (decoded.exp && decoded.exp < Math.floor(Date.now() / 1000)) {
      return null;
    }
    return decoded;
  } catch {
    return null;
  }
}

function generatePromoCode(db, username) {
  const cleanPrefix = (username || 'USER')
    .toUpperCase()
    .replace(/[^A-Z0-9]/g, '')
    .slice(0, 4)
    .padEnd(4, 'Q');

  const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  const checkStmt = db.prepare('SELECT id FROM users WHERE promo_code = ?');

  for (let attempt = 0; attempt < 20; attempt++) {
    let suffix = '';
    const bytes = crypto.randomBytes(4);
    for (let i = 0; i < 4; i++) {
      suffix += alphabet[bytes[i] % alphabet.length];
    }
    const candidate = `${cleanPrefix}${suffix}`;
    if (!checkStmt.get(candidate)) {
      return candidate;
    }
  }
  return `MQ${crypto.randomBytes(4).toString('hex').toUpperCase()}`;
}

function extractBearerToken(req) {
  const authHeader = req.headers.authorization || '';
  if (authHeader.startsWith('Bearer ')) {
    return authHeader.slice(7).trim();
  }
  return null;
}

function requireUser(db) {
  return (req, res, next) => {
    const token = extractBearerToken(req);
    const payload = verifyToken(token);
    if (!payload || payload.role !== 'user' || !payload.userId) {
      return res.status(401).json({ error: 'Unauthorized' });
    }
    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(payload.userId);
    if (!user) {
      return res.status(401).json({ error: 'User no longer exists' });
    }
    req.user = user;
    next();
  };
}

function requireAdmin(req, res, next) {
  const token = extractBearerToken(req);
  const payload = verifyToken(token);
  if (!payload || payload.role !== 'admin') {
    return res.status(403).json({ error: 'Admin access required' });
  }
  req.admin = payload;
  next();
}

function verifyAdminCredentials(username, password) {
  const userBuf = Buffer.from(String(username || ''));
  const expectedUserBuf = Buffer.from(ADMIN_USERNAME);
  const passBuf = Buffer.from(String(password || ''));
  const expectedPassBuf = Buffer.from(ADMIN_PASSWORD);

  const userOk =
    userBuf.length === expectedUserBuf.length &&
    crypto.timingSafeEqual(userBuf, expectedUserBuf);
  const passOk =
    passBuf.length === expectedPassBuf.length &&
    crypto.timingSafeEqual(passBuf, expectedPassBuf);

  return userOk && passOk;
}

function sanitizeUser(user) {
  return {
    id: user.id,
    fullName: user.full_name,
    username: user.username,
    promoCode: user.promo_code,
    defaultRedeemEmail: user.default_redeem_email,
    coins: user.coins,
    totalCoinsEarned: user.total_coins_earned,
    createdAt: user.created_at,
  };
}

module.exports = {
  ADMIN_USERNAME,
  hashPassword,
  verifyPassword,
  signToken,
  verifyToken,
  generatePromoCode,
  requireUser,
  requireAdmin,
  verifyAdminCredentials,
  sanitizeUser,
};
