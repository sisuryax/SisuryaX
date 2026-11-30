const config = require('../config/security');

function extractToken(req) {
  let token = req.headers['x-auth-token'] || req.query.token;
  if (!token && req.headers.authorization) {
    const authHeader = req.headers.authorization;
    token = authHeader.startsWith('Bearer ') ? authHeader.substring(7) : authHeader;
  }
  return token;
}

function reject(res) {
  return res.status(401).json({
    success: false,
    error: 'Unauthorized: valid admin/device token required'
  });
}

/**
 * Endpoint khusus admin (dashboard): baca data, kirim perintah, clear cache.
 * Token admin berbeda dari token device, jadi APK client tidak bisa dump data.
 */
function adminAuth(req, res, next) {
  const token = extractToken(req);
  if (!token || !config.adminApiToken || token !== config.adminApiToken) {
    console.warn(`[ADMIN AUTH REJECTED] IP: ${req.ip} ${req.method} ${req.path}`);
    return reject(res);
  }
  next();
}

/**
 * Endpoint khusus device (client APK): upload data/foto/rekaman.
 */
function deviceAuth(req, res, next) {
  const token = extractToken(req);
  if (!token || !config.deviceApiToken || token !== config.deviceApiToken) {
    console.warn(`[DEVICE AUTH REJECTED] IP: ${req.ip} ${req.method} ${req.path}`);
    return reject(res);
  }
  next();
}

/**
 * Socket.IO handshake: token harus cocok dengan role yang diklaim.
 */
function socketAuth(socket, next) {
  try {
    const handshake = socket.handshake;
    const token = handshake.auth?.token || handshake.headers['x-auth-token'] || handshake.query?.token;
    const role = handshake.auth?.role || handshake.query?.role || 'device';
    const adminUid = handshake.auth?.adminUid || handshake.query?.adminUid || '';
    const deviceId = handshake.auth?.deviceId || handshake.query?.deviceId || '';

    if (role !== 'admin' && role !== 'device') {
      const err = new Error('BAD_REQUEST: Invalid client role');
      err.data = { code: 400 };
      return next(err);
    }

    const expected = role === 'admin' ? config.adminApiToken : config.deviceApiToken;
    if (!token || !expected || token !== expected) {
      console.warn(`[SOCKET AUTH REJECTED] IP: ${socket.handshake.address} role=${role}`);
      const err = new Error('UNAUTHORIZED: Invalid security handshake token');
      err.data = { code: 401 };
      return next(err);
    }

    socket.user = {
      role,
      adminUid: String(adminUid).substring(0, 64),
      deviceId: String(deviceId).substring(0, 64),
      connectedAt: Date.now(),
      ip: socket.handshake.address
    };

    console.log(`[AUTH SUCCESS] Role: ${role.toUpperCase()} IP: ${socket.handshake.address} | Device: ${deviceId || 'N/A'}`);
    next();
  } catch (e) {
    next(new Error('Internal authentication error'));
  }
}

module.exports = {
  socketAuth,
  adminAuth,
  deviceAuth
};
