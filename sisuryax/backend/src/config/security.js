require('dotenv').config();

const config = {
  port: parseInt(process.env.PORT, 10) || 3000,
  nodeEnv: process.env.NODE_ENV || 'development',
  // Token terpisah: admin tidak bisa dipakai dari APK client, dan sebaliknya.
  adminApiToken: process.env.ADMIN_API_TOKEN || '',
  deviceApiToken: process.env.DEVICE_API_TOKEN || '',
  maxSocketEventsPerSec: parseInt(process.env.MAX_SOCKET_EVENTS_PER_SEC, 10) || 40,
  corsOrigin: process.env.CORS_ORIGIN || '*'
};

module.exports = config;
