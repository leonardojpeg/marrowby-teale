// The Bearer token and who it belongs to, kept in sessionStorage (design §6.2 reduced to the slice: no cookie,
// no refresh). sessionStorage is per tab and is cleared when the tab closes; nothing here is a secret beyond the
// token itself, and the server checks the token and the role on every API call.
const KEY = 'marrowbyteale.session';

export function session() {
  try {
    const raw = sessionStorage.getItem(KEY);
    if (!raw) return null;
    const s = JSON.parse(raw);
    if (!s || !s.token || (s.expiresAt && Date.parse(s.expiresAt) <= Date.now())) {
      sessionStorage.removeItem(KEY);
      return null;
    }
    return s;
  } catch (e) {
    return null;
  }
}

export function token() {
  const s = session();
  return s ? s.token : null;
}

/** Stores the answer of POST /api/players or POST /api/sessions. */
export function saveSession(sessionResponse) {
  const me = sessionResponse.me;
  sessionStorage.setItem(KEY, JSON.stringify({
    token: sessionResponse.accessToken,
    expiresAt: sessionResponse.expiresAt,
    role: me.role,
    username: me.username,
  }));
}

export function clearSession() {
  try { sessionStorage.removeItem(KEY); } catch (e) { /* storage unavailable */ }
}

/**
 * A same-origin path to go back to after logging in; anything else falls back. The value is resolved by the URL
 * parser itself, so tricks it would normalise to another host (//host, /\host, a tab or newline) are refused.
 */
export function safeNext(value, fallback) {
  if (typeof value !== 'string' || !value.startsWith('/')) return fallback;
  try {
    const url = new URL(value, location.origin);
    if (url.origin === location.origin) return url.pathname + url.search + url.hash;
  } catch (e) { /* not a URL */ }
  return fallback;
}

/**
 * Sends a visitor without a token to /login, and a caller of the wrong role to their own start page.
 * Returns the session when the page may continue.
 */
export function requireRole(role) {
  const s = session();
  if (!s) {
    location.assign('/login?next=' + encodeURIComponent(location.pathname));
    return null;
  }
  if (role && s.role !== role) {
    location.assign(s.role === 'ADMIN' ? '/admin' : '/play');
    return null;
  }
  return s;
}
