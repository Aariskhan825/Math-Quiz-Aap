const { WebSocketServer } = require('ws');
const { verifyToken } = require('./auth');

function createRealtimeHub(server) {
  const wss = new WebSocketServer({ server, path: '/ws' });
  const clients = new Set();

  wss.on('connection', (ws, req) => {
    let auth = null;
    try {
      const url = new URL(req.url, 'http://localhost');
      const token = url.searchParams.get('token');
      if (token) {
        auth = verifyToken(token);
      }
    } catch {
      auth = null;
    }

    const client = { ws, auth };
    clients.add(client);

    ws.on('message', (raw) => {
      try {
        const msg = JSON.parse(String(raw));
        if (msg.type === 'auth' && msg.token) {
          client.auth = verifyToken(msg.token);
        }
      } catch {
        // ignore malformed client messages
      }
    });

    ws.on('close', () => {
      clients.delete(client);
    });

    ws.on('error', () => {
      clients.delete(client);
    });

    ws.send(JSON.stringify({ type: 'connected', timestamp: new Date().toISOString() }));
  });

  function sendJson(ws, payload) {
    if (ws.readyState === 1) {
      ws.send(JSON.stringify(payload));
    }
  }

  function broadcastAll(type, data) {
    const payload = { type, data, timestamp: new Date().toISOString() };
    for (const client of clients) {
      sendJson(client.ws, payload);
    }
  }

  function sendToUser(userId, type, data) {
    const payload = { type, data, timestamp: new Date().toISOString() };
    for (const client of clients) {
      if (client.auth && client.auth.role === 'user' && client.auth.userId === userId) {
        sendJson(client.ws, payload);
      }
    }
  }

  function sendToAdmins(type, data) {
    const payload = { type, data, timestamp: new Date().toISOString() };
    for (const client of clients) {
      if (client.auth && client.auth.role === 'admin') {
        sendJson(client.ws, payload);
      }
    }
  }

  return {
    wss,
    broadcastAll,
    sendToUser,
    sendToAdmins,
  };
}

module.exports = {
  createRealtimeHub,
};
