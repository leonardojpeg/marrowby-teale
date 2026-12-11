// The one way pages call the JSON API. It sends Authorization: Bearer only on routes that need it, turns RFC 9457
// problem bodies into an ApiError, and sends the visitor back to /login when the token is rejected (401).
import { clearSession, token } from './auth.js';

export class ApiError extends Error {
  constructor(status, problem) {
    super((problem && (problem.detail || problem.title)) || `HTTP ${status}`);
    this.status = status;
    this.problem = problem || {};
    this.code = this.problem.code || null;
  }
}

function isAnonymousRoute(method, path) {
  return (method === 'POST' && (path === '/api/players' || path === '/api/sessions'))
    || (method === 'GET' && /^\/api\/players\/[^/]+$/.test(path));
}

/** Calls the API and returns the parsed JSON body (or null for 204). Throws ApiError on any other status. */
export async function api(path, options = {}) {
  const method = options.method || 'GET';
  const headers = { Accept: 'application/json, application/problem+json' };
  const anonymous = isAnonymousRoute(method, path.split('?')[0]);
  const bearer = token();
  if (!anonymous && bearer) headers.Authorization = `Bearer ${bearer}`;
  let body;
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json';
    body = JSON.stringify(options.body);
  }
  let response;
  try {
    response = await fetch(path, { method, headers, body, credentials: 'omit', cache: 'no-store' });
  } catch (e) {
    throw new ApiError(0, { title: 'Network error', detail: 'The server could not be reached. Try again.' });
  }
  const text = await response.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch (e) { data = null; }
  }
  if (response.status === 401 && !anonymous) {
    clearSession();
    location.assign('/login?next=' + encodeURIComponent(location.pathname));
    throw new ApiError(401, data);
  }
  if (!response.ok) throw new ApiError(response.status, data);
  return data;
}

/** Shows a problem's field messages next to the inputs (data-field) and its detail in the form's alert. */
export function showProblem(form, error, alertEl) {
  form.querySelectorAll('.field-error[data-field]').forEach((el) => { el.textContent = ''; });
  const errors = (error && error.problem && error.problem.errors) || [];
  const unplaced = [];
  errors.forEach((fe) => {
    const slot = form.querySelector(`.field-error[data-field="${CSS.escape(fe.field)}"]`);
    if (slot) slot.textContent = fe.message;
    else unplaced.push(`${fe.field}: ${fe.message}`);
  });
  if (alertEl) {
    const detail = error instanceof ApiError ? error.message : 'Something went wrong.';
    alertEl.textContent = unplaced.length ? `${detail} ${unplaced.join(' ')}` : detail;
    alertEl.hidden = false;
  }
}

export function clearProblem(form, alertEl) {
  form.querySelectorAll('.field-error[data-field]').forEach((el) => { el.textContent = ''; });
  if (alertEl) { alertEl.textContent = ''; alertEl.hidden = true; }
}

/** Shows an error in a page-level alert element. */
export function showError(alertEl, error) {
  alertEl.textContent = error instanceof ApiError ? error.message : String(error && error.message ? error.message : error);
  alertEl.hidden = false;
}
