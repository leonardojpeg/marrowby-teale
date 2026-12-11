// Shows the navigation links that fit the visitor (anonymous, player or admin) and wires "Log out".
import { clearSession, session } from './auth.js';

function init() {
  const s = session();
  const role = s ? s.role : null;
  document.querySelectorAll('[data-show]').forEach((el) => {
    const want = el.dataset.show;
    const visible = (want === 'anon' && !s) || (want === 'user' && !!s)
      || (want === 'player' && role === 'PLAYER') || (want === 'admin' && role === 'ADMIN');
    el.hidden = !visible;
  });
  const user = document.getElementById('nav-user');
  if (user && s) user.textContent = s.username;
  const logout = document.getElementById('nav-logout');
  if (logout) {
    logout.addEventListener('click', () => {
      clearSession();
      location.assign('/');
    });
  }
  document.querySelectorAll('.site-nav a').forEach((a) => {
    if (a.getAttribute('href') === location.pathname) a.setAttribute('aria-current', 'page');
  });
}

if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
else init();
