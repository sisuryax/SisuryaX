const rateLimit = require('express-rate-limit');
const config = require('../config/security');

// HTTP Request Rate Limiter (Proteksi Anti-BruteForce / Anti-DDoS)
const httpRateLimiter = rateLimit({
  windowMs: 15 * 60 * 1000, // 15 menit
  max: 5000, // Maksimal 5000 request per IP per 15 menit agar tidak memblokir device sync / SMS realtime
  standardHeaders: true,
  legacyHeaders: false,
  message: {
    status: 429,
    error: 'Too many requests from this IP, please try again later.'
  }
});

// Socket Event Anti-Flooding Tracker
const socketEventCounts = new Map();

/**
 * Socket.IO Middleware untuk mencegah event flooding / DoS dari attacker
 */
function socketAntiFlood(socket, next) {
  const socketId = socket.id;

  socket.use(([event, ...args], nextEvent) => {
    const now = Date.now();
    let record = socketEventCounts.get(socketId);

    if (!record || now - record.resetTime > 1000) {
      record = { count: 1, resetTime: now };
      socketEventCounts.set(socketId, record);
    } else {
      record.count += 1;
      if (record.count > config.maxSocketEventsPerSec) {
        console.warn(`[SECURITY ALERT] Socket ${socketId} exceeded event rate limit: ${record.count}/s. Dropping event: ${event}`);
        return nextEvent(new Error('Rate limit exceeded: Please slow down'));
      }
    }

    // Sanitasi payload: cek ukuran dan cegah Prototype Pollution
    for (const arg of args) {
      if (typeof arg === 'object' && arg !== null) {
        if ('__proto__' in arg || 'constructor' in arg || 'prototype' in arg) {
          console.warn(`[SECURITY ALERT] Prototype pollution attempt blocked from socket ${socketId}`);
          return nextEvent(new Error('Invalid payload detected'));
        }
      }
    }

    nextEvent();
  });

  socket.on('disconnect', () => {
    socketEventCounts.delete(socketId);
  });

  next();
}

module.exports = {
  httpRateLimiter,
  socketAntiFlood
};
