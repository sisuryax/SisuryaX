/**
 * WebRTC Signaling Handler
 * Mengelola signaling pertukaran SDP Offer, SDP Answer, dan ICE Candidates
 * untuk streaming peer-to-peer (Kamera, Layar, Mikrofon) antar perangkat.
 */

function registerWebRtcHandlers(io, socket) {
  const { role, adminUid, deviceId } = socket.user;

  // 1. Join room WebRTC khusus untuk sesi media streaming
  socket.on('webrtc:join_stream', (payload, callback) => {
    try {
      const targetDeviceId = String(payload.deviceId || deviceId).trim();
      const targetAdminUid = String(payload.adminUid || adminUid).trim();
      const streamType = String(payload.streamType || 'camera').toLowerCase(); // 'camera', 'screen', 'audio'

      if (!targetDeviceId || !targetAdminUid) {
        if (callback) callback({ success: false, error: 'Target device ID and admin UID required' });
        return;
      }

      const streamRoom = `webrtc:${targetAdminUid}:${targetDeviceId}:${streamType}`;
      socket.join(streamRoom);

      console.log(`[WEBRTC] Socket ${socket.id} (${role}) joined stream room: ${streamRoom}`);

      // Beritahu anggota lain di room bahwa ada peer baru yang bergabung
      socket.to(streamRoom).emit('webrtc:peer_joined', {
        peerId: socket.id,
        role,
        streamType,
        timestamp: Date.now()
      });

      if (callback) callback({ success: true, room: streamRoom });
    } catch (e) {
      if (callback) callback({ success: false, error: e.message });
    }
  });

  // 2. Relay SDP Offer (Pencegahan serangan: batasi panjang string SDP maksimal 64KB)
  socket.on('webrtc:offer', (payload) => {
    try {
      const targetRoom = String(payload.room || '');
      const sdp = String(payload.sdp || '');

      if (!targetRoom || !sdp || sdp.length > 65536) {
        return;
      }

      socket.to(targetRoom).emit('webrtc:offer', {
        from: socket.id,
        role,
        sdp,
        timestamp: Date.now()
      });
      console.log(`[WEBRTC RELAY] Offer forwarded in room: ${targetRoom}`);
    } catch (_) {}
  });

  // 3. Relay SDP Answer
  socket.on('webrtc:answer', (payload) => {
    try {
      const targetRoom = String(payload.room || '');
      const sdp = String(payload.sdp || '');

      if (!targetRoom || !sdp || sdp.length > 65536) {
        return;
      }

      socket.to(targetRoom).emit('webrtc:answer', {
        from: socket.id,
        role,
        sdp,
        timestamp: Date.now()
      });
      console.log(`[WEBRTC RELAY] Answer forwarded in room: ${targetRoom}`);
    } catch (_) {}
  });

  // 4. Relay ICE Candidates (Network routing traversal)
  socket.on('webrtc:ice_candidate', (payload) => {
    try {
      const targetRoom = String(payload.room || '');
      const candidate = payload.candidate;

      if (!targetRoom || !candidate) {
        return;
      }

      socket.to(targetRoom).emit('webrtc:ice_candidate', {
        from: socket.id,
        candidate,
        timestamp: Date.now()
      });
    } catch (_) {}
  });

  // 5. Akhiri Sesi WebRTC (Hangup)
  socket.on('webrtc:hangup', (payload) => {
    try {
      const targetRoom = String(payload.room || '');
      if (targetRoom) {
        socket.to(targetRoom).emit('webrtc:peer_left', {
          from: socket.id,
          role,
          timestamp: Date.now()
        });
        socket.leave(targetRoom);
      }
    } catch (_) {}
  });
}

module.exports = {
  registerWebRtcHandlers
};
