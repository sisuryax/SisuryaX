const state = {
  devices: [],
  users: [],
  config: {},
  stats: {},
  page: 'dashboard',
  deviceFilter: 'all',
  deviceSearch: '',
  accountSearch: '',
};

const $ = (id) => document.getElementById(id);
const rupiah = (n) => 'Rp ' + Number(n || 0).toLocaleString('id-ID');
const timeAgo = (ts) => {
  if (!ts) return '—';
  const s = Math.max(0, Math.floor((Date.now() - ts) / 1000));
  if (s < 60) return `${s}s ago`;
  if (s < 3600) return `${Math.floor(s / 60)}m ago`;
  if (s < 86400) return `${Math.floor(s / 3600)}h ago`;
  return `${Math.floor(s / 86400)}d ago`;
};
const dateStr = (ts) => ts ? new Date(ts).toLocaleDateString('id-ID', { day: '2-digit', month: 'short', year: 'numeric' }) : '—';

let toastTimer;
function toast(message, isError = false) {
  const el = $('toast');
  el.textContent = message;
  el.className = 'toast show' + (isError ? ' err' : '');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { el.className = 'toast'; }, 2600);
}

async function api(path, options) {
  const res = await fetch(path, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
  return data;
}

function setConn(ok) {
  $('connDot').className = 'dot ' + (ok ? 'ok' : 'bad');
  $('connText').textContent = ok ? 'terhubung' : 'terputus';
}

async function load() {
  try {
    const data = await api('/api/overview');
    state.devices = data.devices || [];
    state.users = data.users || [];
    state.config = data.config || {};
    state.stats = data.stats || {};
    setConn(true);
    $('lastSync').textContent = 'tersinkron ' + new Date().toLocaleTimeString('id-ID');
    $('navDevices').textContent = state.devices.length;
    $('navAccounts').textContent = state.users.length;
    renderDashboard();
    renderDevices();
    renderAccounts();
    renderLicenses();
    renderSettings();
  } catch (e) {
    setConn(false);
    toast('Gagal memuat data: ' + e.message, true);
  }
}

function renderDashboard() {
  const s = state.stats;
  $('stDevices').textContent = s.devices || 0;
  $('stDevicesSub').textContent = `${s.online || 0} aktif · ${s.offline || 0} nonaktif`;
  $('stAccounts').textContent = s.accounts || 0;
  $('stAccountsSub').textContent = `${s.licensed || 0} berlisensi`;
  $('stRevenue').textContent = rupiah(s.revenue);
  $('stPrice').textContent = rupiah(state.config.licensePrice || 70000);

  renderRevenueChart(s.byMonth || {});
  renderDeviceChart(s.online || 0, s.offline || 0);

  const rows = state.devices.slice(0, 6).map((d) => `
    <tr>
      <td>${escapeHtml(d.name)}</td>
      <td class="muted">${escapeHtml(d.model)}</td>
      <td>${d.battery != null ? d.battery + '%' : '—'}</td>
      <td>${badgeOnline(d.online)}</td>
      <td class="muted">${timeAgo(d.lastSeen)}</td>
    </tr>`).join('');
  $('recentTable').querySelector('tbody').innerHTML = rows || emptyRow(5, 'Belum ada perangkat');
}

function renderRevenueChart(byMonth) {
  const keys = Object.keys(byMonth).sort().slice(-6);
  const host = $('revenueChart');
  if (!keys.length) {
    host.innerHTML = '<p class="muted">Belum ada lisensi terjual.</p>';
    $('chartRevenueLabel').textContent = '—';
    return;
  }
  const values = keys.map((k) => byMonth[k]);
  const max = Math.max(...values, 1);
  const w = 560, h = 190, pad = 26, barW = (w - pad * 2) / keys.length - 12;
  const bars = keys.map((k, i) => {
    const v = byMonth[k];
    const bh = Math.max(4, (v / max) * (h - 50));
    const x = pad + i * ((w - pad * 2) / keys.length) + 6;
    const y = h - 28 - bh;
    return `<rect class="bar" x="${x}" y="${y}" width="${barW}" height="${bh}" rx="4"></rect>
      <text x="${x + barW / 2}" y="${h - 10}" text-anchor="middle">${k.slice(2)}</text>`;
  }).join('');
  host.innerHTML = `<svg viewBox="0 0 ${w} ${h}" role="img" aria-label="Pendapatan per bulan">
    <defs>
      <linearGradient id="barGrad" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#9cc2ff"/>
        <stop offset="100%" stop-color="#7d7bff"/>
      </linearGradient>
    </defs>${bars}</svg>`;
  $('chartRevenueLabel').textContent = rupiah(values.reduce((a, b) => a + b, 0)) + ' total';
}

function renderDeviceChart(onlineCount, offlineCount) {
  const total = onlineCount + offlineCount;
  const host = $('deviceChart');
  if (!total) {
    host.innerHTML = '<p class="muted">Belum ada perangkat.</p>';
    $('chartDeviceLabel').textContent = '—';
    return;
  }
  const r = 62, c = 2 * Math.PI * r;
  const onPart = (onlineCount / total) * c;
  host.innerHTML = `
    <svg viewBox="0 0 180 180" width="180" height="180" role="img" aria-label="Status perangkat">
      <circle cx="90" cy="90" r="${r}" fill="none" stroke="rgba(255,255,255,0.08)" stroke-width="14"></circle>
      <defs>
        <linearGradient id="donutGrad" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#22d3ee"/>
          <stop offset="100%" stop-color="#7c5cff"/>
        </linearGradient>
      </defs>
      <circle cx="90" cy="90" r="${r}" fill="none" stroke="url(#donutGrad)" stroke-width="14"
        stroke-dasharray="${onPart} ${c - onPart}" stroke-linecap="round"
        transform="rotate(-90 90 90)"></circle>
      <text x="90" y="86" text-anchor="middle" fill="#e7ebf3" font-size="22" font-weight="600">${onlineCount}</text>
      <text x="90" y="106" text-anchor="middle" fill="#8b94a7" font-size="11">aktif</text>
    </svg>`;
  $('chartDeviceLabel').textContent = `${total} perangkat`;
}

function badgeOnline(isOnline) {
  return isOnline
    ? '<span class="badge on">aktif</span>'
    : '<span class="badge off">nonaktif</span>';
}

function badgeLicense(status) {
  if (status === 'active') return '<span class="badge lic">active</span>';
  if (status === 'suspended') return '<span class="badge off">suspended</span>';
  return '<span class="badge none">none</span>';
}

function emptyRow(cols, text) {
  return `<tr><td colspan="${cols}" class="muted">${text}</td></tr>`;
}

function escapeHtml(value) {
  return String(value == null ? '' : value).replace(/[&<>"']/g, (ch) => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch]
  ));
}

function renderDevices() {
  const q = state.deviceSearch.toLowerCase();
  const rows = state.devices
    .filter((d) => {
      const matchQ = !q || `${d.name} ${d.model} ${d.ip} ${d.deviceId}`.toLowerCase().includes(q);
      const matchF = state.deviceFilter === 'all'
        || (state.deviceFilter === 'online' && d.online)
        || (state.deviceFilter === 'offline' && !d.online);
      return matchQ && matchF;
    })
    .map((d) => `
      <tr>
        <td>
          <strong>${escapeHtml(d.name)}</strong>
          <div class="muted">${escapeHtml(d.deviceId)}</div>
        </td>
        <td class="muted">${escapeHtml(d.model)}<div>${escapeHtml(d.android)}</div></td>
        <td>${d.battery != null ? d.battery + '%' : '—'}${d.charging ? ' <span class="muted">charging</span>' : ''}</td>
        <td class="muted">${escapeHtml(d.ip || '—')}</td>
        <td>${badgeOnline(d.online)}<div class="muted">${timeAgo(d.lastSeen)}</div></td>
        <td class="row" style="justify-content:flex-end">
          <button class="btn small ghost" data-torch="${d.adminUid}|${d.deviceId}">Senter</button>
          <button class="btn small danger" data-del="${d.adminUid}|${d.deviceId}">Hapus</button>
        </td>
      </tr>`).join('');
  $('deviceTable').querySelector('tbody').innerHTML = rows || emptyRow(6, 'Tidak ada perangkat cocok');
}

function renderAccounts() {
  const q = state.accountSearch.toLowerCase();
  const rows = state.users
    .filter((u) => !q || u.email.toLowerCase().includes(q))
    .map((u) => `
      <tr>
        <td><strong>${escapeHtml(u.email || u.uid)}</strong><div class="muted">${escapeHtml(u.uid.slice(0, 14))}…</div></td>
        <td class="muted">${dateStr(u.created)}</td>
        <td>${badgeLicense(u.license.status)}</td>
        <td>${u.license.price ? rupiah(u.license.price) : '—'}</td>
        <td class="row" style="justify-content:flex-end">
          <button class="btn small" data-lic="${u.uid}">Aktifkan</button>
          <button class="btn small ghost" data-suspend="${u.uid}">Nonaktifkan</button>
        </td>
      </tr>`).join('');
  $('accountTable').querySelector('tbody').innerHTML = rows || emptyRow(5, 'Belum ada akun');
}

function renderLicenses() {
  $('defaultPrice').value = state.config.licensePrice || 70000;
  const rows = state.users
    .filter((u) => u.license.status === 'active')
    .map((u) => `
      <tr>
        <td>${escapeHtml(u.email)}</td>
        <td>${badgeLicense(u.license.status)}</td>
        <td>${u.license.price ? rupiah(u.license.price) : '—'}</td>
        <td class="muted">${dateStr(u.license.issuedAt)}</td>
      </tr>`).join('');
  $('licenseTable').querySelector('tbody').innerHTML = rows || emptyRow(4, 'Belum ada lisensi aktif');
}

function renderSettings() {
  const mt = state.config.maintenance || {};
  const btn = mt.button || {};
  const up = state.config.update || {};
  const upBtn = up.button || {};
  const tg = state.config.telegram || {};

  $('mtEnabled').checked = !!mt.enabled;
  $('mtMedia').value = mt.media || '-';
  $('mtTitle').value = mt.title || '';
  $('mtDesc').value = mt.description || '';
  $('mtBtnEnabled').checked = !!btn.enabled;
  $('mtBtnName').value = btn.name || '';
  $('mtBtnUrl').value = btn.url || '';

  $('upEnabled').checked = !!up.enabled;
  $('upTitle').value = up.title || '';
  $('upDesc').value = up.description || '';
  $('upBtnName').value = upBtn.name || '';
  $('upBtnUrl').value = upBtn.url || '';
  $('tgUsername').value = tg.username || '@sisuryaofficialkuu';
}

async function saveConfig(partial) {
  await api('/api/config', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(partial),
  });
  toast('Tersimpan');
  load();
}

function bindEvents() {
  $('nav').addEventListener('click', (e) => {
    const btn = e.target.closest('.nav-item');
    if (!btn) return;
    document.querySelectorAll('.nav-item').forEach((el) => el.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('.page').forEach((el) => el.classList.remove('active'));
    const page = btn.dataset.page;
    $('page-' + page).classList.add('active');
    $('pageTitle').textContent = btn.querySelector('span').textContent;
    state.page = page;
    $('side')?.classList.remove('open');
    document.querySelector('.side').classList.remove('open');
  });

  document.querySelectorAll('[data-goto]').forEach((el) => {
    el.addEventListener('click', () => {
      document.querySelector(`.nav-item[data-page="${el.dataset.goto}"]`)?.click();
    });
  });

  $('menuBtn').addEventListener('click', () => {
    document.querySelector('.side').classList.toggle('open');
  });

  $('refreshBtn').addEventListener('click', load);

  $('deviceSearch').addEventListener('input', (e) => {
    state.deviceSearch = e.target.value;
    renderDevices();
  });
  $('deviceFilter').addEventListener('change', (e) => {
    state.deviceFilter = e.target.value;
    renderDevices();
  });
  $('accountSearch').addEventListener('input', (e) => {
    state.accountSearch = e.target.value;
    renderAccounts();
  });

  document.addEventListener('click', async (e) => {
    const del = e.target.closest('[data-del]');
    if (del) {
      const [adminUid, deviceId] = del.dataset.del.split('|');
      if (!confirm('Hapus perangkat ini?')) return;
      try {
        await api(`/api/devices/${adminUid}/${deviceId}`, { method: 'DELETE' });
        toast('Perangkat dihapus');
        load();
      } catch (err) { toast(err.message, true); }
      return;
    }

    const torch = e.target.closest('[data-torch]');
    if (torch) {
      const [adminUid, deviceId] = torch.dataset.torch.split('|');
      try {
        await api(`/api/devices/${adminUid}/${deviceId}/control`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ action: 'TORCH_ON' }),
        });
        toast('Perintah senter dikirim');
      } catch (err) { toast(err.message, true); }
      return;
    }

    const act = e.target.closest('[data-lic]');
    if (act) {
      const uid = act.dataset.lic;
      const price = Number(state.config.licensePrice || 70000);
      try {
        await api(`/api/licenses/${uid}`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ status: 'active', plan: 'lifetime', price }),
        });
        toast('Lisensi diaktifkan');
        load();
      } catch (err) { toast(err.message, true); }
      return;
    }

    const sus = e.target.closest('[data-suspend]');
    if (sus) {
      try {
        await api(`/api/licenses/${sus.dataset.suspend}`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ status: 'suspended' }),
        });
        toast('Lisensi dinonaktifkan');
        load();
      } catch (err) { toast(err.message, true); }
    }
  });

  $('savePriceBtn').addEventListener('click', () => {
    const price = Number($('defaultPrice').value || 0);
    saveConfig({ licensePrice: price });
  });

  $('saveMaintenance').addEventListener('click', () => {
    saveConfig({
      maintenance: {
        enabled: $('mtEnabled').checked,
        media: $('mtMedia').value.trim() || '-',
        title: $('mtTitle').value.trim(),
        description: $('mtDesc').value.trim(),
        button: {
          enabled: $('mtBtnEnabled').checked,
          name: $('mtBtnName').value.trim(),
          url: $('mtBtnUrl').value.trim(),
        },
      },
    });
  });

  $('saveUpdate').addEventListener('click', () => {
    saveConfig({
      update: {
        enabled: $('upEnabled').checked,
        title: $('upTitle').value.trim(),
        description: $('upDesc').value.trim(),
        button: {
          enabled: true,
          name: $('upBtnName').value.trim(),
          url: $('upBtnUrl').value.trim(),
        },
      },
      telegram: { username: $('tgUsername').value.trim() || '@sisuryaofficialkuu' },
    });
  });

}

bindEvents();
load();
setInterval(load, 15000);
