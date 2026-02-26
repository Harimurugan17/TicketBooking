/* ============================================================
   API.JS — JWT-aware fetch wrapper + auth helpers
   ============================================================ */

// FIXED: Use relative URLs instead of hardcoded localhost
// This allows the frontend to work in any environment (dev, staging, production)
const API_BASE = window.location.origin;

/* ── Storage helpers ──────────────────────────────────────── */
const Auth = {
  setToken:  (token) => localStorage.setItem('tb_token', token),
  getToken:  ()      => localStorage.getItem('tb_token'),
  setUser:   (user)  => localStorage.setItem('tb_user', JSON.stringify(user)),
  getUser:   ()      => { try { return JSON.parse(localStorage.getItem('tb_user')); } catch { return null; } },
  clear:     ()      => { localStorage.removeItem('tb_token'); localStorage.removeItem('tb_user'); },
  isAdmin:   ()      => Auth.getUser()?.role === 'ADMIN',
  isLoggedIn:()      => !!Auth.getToken(),
};

/* ── Core fetch wrapper ───────────────────────────────────── */
async function apiFetch(path, options = {}) {
  const token   = Auth.getToken();
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  } catch (e) {
    // IMPROVED: Better error messages
    console.error('Network error:', e);
    throw new Error('Network error — is the server running?');
  }

  if (res.status === 401) {
    // Auth endpoints return 401 for bad credentials — don't treat as session expiry
    if (path.startsWith('/api/auth/')) {
      const errData = await res.json().catch(() => ({}));
      throw new Error(errData.message || 'Invalid email or password.');
    }
    // All other protected endpoints — real session expiry
    Auth.clear();
    if (!location.pathname.endsWith('index.html') && !location.pathname.endsWith('/')) {
      location.href = '/index.html';
    }
    throw new Error('Session expired. Please log in again.');
  }

  if (res.status === 204) return null;

  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || `Request failed (${res.status})`);
  return data;
}

/* ── API calls ────────────────────────────────────────────── */
const API = {
  // Auth
  register: (body)    => apiFetch('/api/auth/register',  { method: 'POST', body: JSON.stringify(body) }),
  login:    (body)    => apiFetch('/api/auth/login',     { method: 'POST', body: JSON.stringify(body) }),

  // Events
  getEvents:  (keyword = '', city = '') =>
    apiFetch(`/api/events?keyword=${encodeURIComponent(keyword)}&city=${encodeURIComponent(city)}`),
  getEvent:   (id)    => apiFetch(`/api/events/${id}`),
  getSeats:   (id)    => apiFetch(`/api/events/${id}/seats`),

  // Bookings
  createBooking: (body)   => apiFetch('/api/bookings', { method: 'POST', body: JSON.stringify(body) }),
  getBooking:    (id)     => apiFetch(`/api/bookings/${id}`),
  cancelBooking: (id)     => apiFetch(`/api/bookings/${id}`, { method: 'DELETE' }),
  getMyBookings: ()       => apiFetch('/api/users/me/bookings'),

  // Profile
  getProfile: ()          => apiFetch('/api/users/me'),

  // Admin
  adminGetEvents: ()              => apiFetch('/api/admin/events'),
  adminCreateEvent: (body)        => apiFetch('/api/admin/events',    { method: 'POST',   body: JSON.stringify(body) }),
  adminUpdateEvent: (id, body)    => apiFetch(`/api/admin/events/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  adminDeleteEvent: (id)          => apiFetch(`/api/admin/events/${id}`, { method: 'DELETE' }),
  adminGetVenues:   ()            => apiFetch('/api/admin/venues'),
  adminGenSeats:    (id)          => apiFetch(`/api/admin/events/${id}/generate-seats`, { method: 'POST' }),
  adminHealth:      ()            => apiFetch('/api/admin/health'),
  adminStats:       ()            => apiFetch('/api/admin/stats'),

  // Profile
  updateProfile: (body)           => apiFetch('/api/users/me', { method: 'PATCH', body: JSON.stringify(body) }),
};

/* ── Toast notifications ──────────────────────────────────── */
const Toast = {
  container: null,
  init() {
    this.container = document.getElementById('toast-container') ||
      (() => { const el = document.createElement('div'); el.id = 'toast-container'; document.body.appendChild(el); return el; })();
  },
  show(message, type = 'success', dur = 4000) {
    if (!this.container) this.init();
    const icons = { success: '✅', error: '❌', warning: '⚠️', info: 'ℹ️' };
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    t.innerHTML = `<span class="toast-icon">${icons[type] || '🔔'}</span>
                   <span>${message}</span>
                   <button class="toast-close" onclick="this.parentElement.remove()">✕</button>`;
    this.container.appendChild(t);
    setTimeout(() => t.style.opacity = '0', dur - 400);
    setTimeout(() => t.remove(), dur);
  },
  success: (msg) => Toast.show(msg, 'success'),
  error:   (msg) => Toast.show(msg, 'error', 5000),
  warning: (msg) => Toast.show(msg, 'warning'),
};

/* ── Loading overlay ──────────────────────────────────────── */
const Loading = {
  show: () => { const el = document.getElementById('loading-overlay'); if (el) el.classList.add('open'); },
  hide: () => { const el = document.getElementById('loading-overlay'); if (el) el.classList.remove('open'); },
};

/* ── Guard — redirect non-auth users ────────────────────────  */
function requireAuth() { if (!Auth.isLoggedIn()) { location.href = '/index.html'; return false; } return true; }
function requireAdmin()  { if (!Auth.isAdmin())  { location.href = '/events.html'; return false; } return true; }

/* ── Format helpers ───────────────────────────────────────── */
const fmt = {
  currency: (n) => '₹' + Number(n).toLocaleString('en-IN', { minimumFractionDigits: 2 }),
  date: (d)     => new Date(d).toLocaleDateString('en-IN', { weekday:'short', year:'numeric', month:'short', day:'numeric', hour:'2-digit', minute:'2-digit' }),
  initials: (n) => n?.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2) || '??',
};

/* ── Navbar builder ───────────────────────────────────────── */
function buildNav(activePage) {
  const user = Auth.getUser();
  const navEl = document.getElementById('navbar');
  if (!navEl) return;

  const links = [
    { href: '/events.html',    label: 'Events',      key: 'events' },
    ...(user ? [{ href: '/dashboard.html', label: 'My Bookings', key: 'dashboard' }] : []),
    ...(Auth.isAdmin() ? [{ href: '/admin.html', label: 'Admin', key: 'admin' }] : []),
  ];

  const desktopLinks = links.map(l =>
    `<a href="${l.href}" class="nav-link ${activePage===l.key?'active':''}">${l.label}</a>`
  ).join('');

  const mobileLinks = links.map(l =>
    `<a href="${l.href}" class="nav-link ${activePage===l.key?'active':''}" onclick="closeMobileMenu()">${l.label}</a>`
  ).join('');

  const authDesktop = user
    ? `<div class="nav-avatar" title="${user.email}">${fmt.initials(user.name || user.email)}</div>
       <button class="btn btn-secondary btn-sm" onclick="logout()">Logout</button>`
    : `<a href="/index.html" class="btn btn-primary btn-sm">Login</a>`;

  const authMobile = user
    ? `<button class="btn btn-danger" onclick="logout()" style="margin-top:8px">Sign Out</button>`
    : `<a href="/index.html" class="btn btn-primary" style="margin-top:8px">Login</a>`;

  navEl.innerHTML = `
    <div class="container flex-between" style="height:100%">
      <a href="/events.html" class="nav-logo">&#127915; TicketBook</a>
      <nav class="nav-links">${desktopLinks}</nav>
      <div class="flex gap-12 nav-desktop-actions" style="align-items:center">
        ${authDesktop}
      </div>
      <button class="hamburger" id="hamburger" aria-label="Open menu" onclick="toggleMobileMenu()">
        <span></span><span></span><span></span>
      </button>
    </div>
    <div class="mobile-drawer" id="mobile-drawer">
      ${mobileLinks}
      ${authMobile}
    </div>`;
}

function toggleMobileMenu() {
  const btn    = document.getElementById('hamburger');
  const drawer = document.getElementById('mobile-drawer');
  if (!btn || !drawer) return;
  btn.classList.toggle('open');
  drawer.classList.toggle('open');
}

function closeMobileMenu() {
  const btn    = document.getElementById('hamburger');
  const drawer = document.getElementById('mobile-drawer');
  if (btn)    btn.classList.remove('open');
  if (drawer) drawer.classList.remove('open');
}

function logout() {
  Auth.clear();
  Toast.success('Logged out successfully');
  setTimeout(() => location.href = '/index.html', 800);
}

/* ── Auto-init Toast ──────────────────────────────────────── */
document.addEventListener('DOMContentLoaded', () => Toast.init());

// ADDED: Global error handler for better debugging
window.addEventListener('error', function(e) {
  console.error('Global error:', e.error);
});

window.addEventListener('unhandledrejection', function(e) {
  console.error('Unhandled promise rejection:', e.reason);
  // Skip ReferenceErrors (usually a stale-cache / script-load issue)
  if (e.reason instanceof ReferenceError) return;
  Toast.error('An unexpected error occurred. Please try again.');
});

/* ── Scroll Reveal (global) ───────────────────────────────── */
function initScrollReveal() {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(e => { if (e.isIntersecting) { e.target.classList.add('visible'); observer.unobserve(e.target); } });
  }, { threshold: 0.12 });
  document.querySelectorAll('.reveal').forEach(el => observer.observe(el));
}

/* ── Navbar shrink on scroll (global) ────────────────────── */
function initNavbarShrink() {
  const navbar = document.getElementById('navbar');
  if (!navbar) return;
  const onScroll = () => navbar.classList.toggle('scrolled', window.scrollY > 40);
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();
}

/* ── Animated counter ────────────────────────────────────── */
function animateCountUp(el, target, duration = 900, prefix = '', suffix = '') {
  const start = performance.now();
  const isFloat = String(target).includes('.');
  const step = (now) => {
    const p = Math.min((now - start) / duration, 1);
    const ease = 1 - Math.pow(1 - p, 3);
    const val = target * ease;
    el.textContent = prefix + (isFloat ? val.toFixed(0) : Math.floor(val)) + suffix;
    if (p < 1) requestAnimationFrame(step);
    else el.textContent = prefix + target + suffix;
  };
  requestAnimationFrame(step);
}

document.addEventListener('DOMContentLoaded', () => {
  Toast.init();
  initScrollReveal();
  initNavbarShrink();
});
