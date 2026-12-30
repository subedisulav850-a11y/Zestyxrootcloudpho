/**
 * Zesty Cloud Phone — minimal mock API
 * Run: node server.js
 * Points client API base to http://<host>:3847/v1
 * Made by https://t.me/zestyji
 */
const http = require('http');
const { randomUUID } = require('crypto');

const PORT = process.env.PORT || 3847;
const devices = new Map();

function json(res, code, body) {
  res.writeHead(code, {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Headers': 'Authorization, Content-Type',
    'Access-Control-Allow-Methods': 'GET,POST,DELETE,OPTIONS'
  });
  res.end(JSON.stringify(body));
}

const server = http.createServer((req, res) => {
  if (req.method === 'OPTIONS') return json(res, 204, {});

  const url = new URL(req.url, `http://localhost:${PORT}`);
  const path = url.pathname.replace(/\/$/, '');

  if (path === '/v1/devices' && req.method === 'GET') {
    return json(res, 200, { devices: [...devices.values()] });
  }

  if (path === '/v1/devices' && req.method === 'POST') {
    let body = '';
    req.on('data', c => body += c);
    req.on('end', () => {
      const reqBody = body ? JSON.parse(body) : {};
      const id = 'zc_' + randomUUID().slice(0, 8);
      const device = {
        id,
        name: reqBody.name || `Zesty-${id.slice(-4)}`,
        country: reqBody.countryCode || 'IN',
        countryCode: reqBody.countryCode || 'IN',
        androidVersion: reqBody.androidVersion || '13',
        cpuCores: reqBody.cores || 8,
        ramMb: reqBody.ramMb || 4096,
        storageGb: reqBody.storageGb || 32,
        rooted: reqBody.rooted !== false,
        status: 'RUNNING',
        streamUrl: `wss://stream.zesty.cloud/session/${id}`,
        adbPort: 5555 + devices.size,
        createdAt: Date.now(),
        autoInstallFreeFire: reqBody.autoInstallFreeFire !== false
      };
      devices.set(id, device);
      if (device.autoInstallFreeFire) {
        device.status = 'INSTALLING';
        setTimeout(() => {
          device.status = 'RUNNING';
        }, 1500);
      }
      json(res, 201, { success: true, data: device });
    });
    return;
  }

  const m = path.match(/^\/v1\/devices\/([^/]+)(?:\/(start|stop|shell|install))?$/);
  if (m) {
    const id = m[1];
    const action = m[2];
    const d = devices.get(id);
    if (!d) return json(res, 404, { success: false, message: 'not found' });

    if (req.method === 'DELETE') {
      devices.delete(id);
      return json(res, 200, { success: true });
    }
    if (action === 'start') {
      d.status = 'RUNNING';
      d.streamUrl = `wss://stream.zesty.cloud/session/${id}`;
      return json(res, 200, { success: true, data: d });
    }
    if (action === 'stop') {
      d.status = 'STOPPED';
      d.streamUrl = null;
      return json(res, 200, { success: true, data: d });
    }
    if (action === 'shell' && req.method === 'POST') {
      let body = '';
      req.on('data', c => body += c);
      req.on('end', () => {
        const cmd = (body ? JSON.parse(body) : {}).command || 'id';
        json(res, 200, { success: true, data: `root@${id}:/ # ${cmd}\n[zesty mock] ok` });
      });
      return;
    }
    if (action === 'install' && req.method === 'POST') {
      d.status = 'INSTALLING';
      setTimeout(() => { d.status = 'RUNNING'; }, 1200);
      return json(res, 200, { success: true, message: 'Free Fire install queued' });
    }
    return json(res, 200, { success: true, data: d });
  }

  if (path === '/v1/health') return json(res, 200, { ok: true, service: 'zesty-cloud-mock' });

  json(res, 404, { success: false, message: 'not found' });
});

server.listen(PORT, () => {
  console.log(`Zesty Cloud mock API on http://0.0.0.0:${PORT}/v1`);
  console.log('Made by https://t.me/zestyji');
});
