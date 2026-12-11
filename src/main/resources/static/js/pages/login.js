import { api, clearProblem, showProblem } from '../lib/api.js';
import { safeNext, saveSession } from '../lib/auth.js';

const form = document.getElementById('login-form');
const alertEl = document.getElementById('form-error');

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  clearProblem(form, alertEl);
  const button = form.querySelector('button[type=submit]');
  button.disabled = true;
  try {
    const session = await api('/api/sessions', {
      method: 'POST',
      body: { email: form.email.value.trim(), password: form.password.value },
    });
    saveSession(session);
    const start = session.me.role === 'ADMIN' ? '/admin' : '/play';
    location.assign(safeNext(new URLSearchParams(location.search).get('next'), start));
  } catch (error) {
    showProblem(form, error, alertEl);
    button.disabled = false;
  }
});
