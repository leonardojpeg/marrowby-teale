import { api, clearProblem, showProblem } from '../lib/api.js';
import { saveSession } from '../lib/auth.js';

const form = document.getElementById('register-form');
const alertEl = document.getElementById('form-error');

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  clearProblem(form, alertEl);
  const button = form.querySelector('button[type=submit]');
  button.disabled = true;
  try {
    const session = await api('/api/players', {
      method: 'POST',
      body: {
        username: form.username.value.trim(),
        email: form.email.value.trim(),
        password: form.password.value,
        characterSprite: form.characterSprite.value,
        ageConfirmed: form.ageConfirmed.checked,
        termsAccepted: form.termsAccepted.checked,
      },
    });
    saveSession(session);
    location.assign('/play');
  } catch (error) {
    showProblem(form, error, alertEl);
    button.disabled = false;
  }
});
