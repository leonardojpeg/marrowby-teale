// The player panel: level, XP, wallet, the roadmap as an HTML list (the Phaser campus is Future Work), desk items.
import { api, showError } from '../lib/api.js';
import { requireRole } from '../lib/auth.js';
import { el, renderInline } from '../lib/inline.js';
import { glow, number, plus, slot, xpThreshold } from '../lib/format.js';

const errorEl = document.getElementById('page-error');
const STATE_LABEL = { LOCKED: 'Locked', AVAILABLE: 'Available', IN_PROGRESS: 'In progress', COMPLETED: 'Passed' };

function text(id, value) {
  document.getElementById(id).textContent = value;
}

function renderMe(me, profile) {
  const p = me.player;
  text('me-name', me.username);
  text('me-title-line', profile ? `· ${profile.levelLabel} · ${profile.titleLine}` : '');
  text('me-level', String(p.level));
  text('me-xp', number(p.totalXp));
  text('me-sp', number(p.wallet.storyPoints));
  text('me-beans', number(p.wallet.coffeeBeans));
  text('me-lucky', number(p.wallet.luckyCommits));
  text('me-ducks', number(p.wallet.rubberDucks));
  if (p.level < 35) {
    const from = xpThreshold(p.level);
    const to = xpThreshold(p.level + 1);
    text('me-next-level', `${number(to - p.totalXp)} XP to level ${p.level + 1}`);
    document.getElementById('me-progress').style.width = `${Math.round((100 * (p.totalXp - from)) / (to - from))}%`;
  } else {
    text('me-next-level', 'Top level reached.');
    document.getElementById('me-progress').style.width = '100%';
  }
  document.getElementById('alchemy-link').hidden = !p.alchemyUnlocked;
  document.getElementById('alchemy-locked').hidden = p.alchemyUnlocked;
}

async function play(lessonId, button) {
  button.disabled = true;
  try {
    const run = await api('/api/me/runs', { method: 'POST', body: { lessonId } });
    location.assign(`/play/runs/${run.id}`);
  } catch (error) {
    showError(errorEl, error);
    button.disabled = false;
  }
}

function renderRoadmap(roadmap) {
  const list = document.getElementById('roadmap');
  list.textContent = '';
  roadmap.chapters.forEach((chapter, ci) => {
    const item = el('li');
    item.appendChild(el('h3', null, `Chapter ${ci + 1}: ${chapter.title}`));
    const lessons = el('ol', 'lessons');
    chapter.lessons.forEach((lesson) => {
      const row = el('li', 'lesson');
      const title = el('span');
      renderInline(title, lesson.kind === 'PERFORMANCE_REVIEW' ? `${lesson.title} (Performance Review)` : lesson.title);
      row.appendChild(title);
      const right = el('span', 'actions');
      right.appendChild(el('span', `state state-${lesson.state}`, STATE_LABEL[lesson.state] || lesson.state));
      if (lesson.state !== 'LOCKED') {
        const label = { AVAILABLE: 'Play', IN_PROGRESS: 'Continue', COMPLETED: 'Replay' }[lesson.state];
        const button = el('button', lesson.state === 'COMPLETED' ? '' : 'primary', label);
        button.type = 'button';
        button.setAttribute('aria-label', `${label}: ${lesson.title}`);
        button.addEventListener('click', () => play(lesson.id, button));
        right.appendChild(button);
      }
      row.appendChild(right);
      lessons.appendChild(row);
    });
    item.appendChild(lessons);
    list.appendChild(item);
  });
}

function renderItems(inventory) {
  const body = document.getElementById('items');
  body.textContent = '';
  inventory.items.forEach((item) => {
    const row = el('tr');
    row.appendChild(el('td', null, item.name + (item.equipped ? ' (on the desk)' : '')));
    row.appendChild(el('td', null, slot(item.slot)));
    row.appendChild(el('td', null, plus(item.level)));
    row.appendChild(el('td', null, glow(item.glowTier)));
    body.appendChild(row);
  });
}

async function load() {
  if (!requireRole('PLAYER')) return;
  try {
    const [me, roadmap, inventory] = await Promise.all([
      api('/api/me'), api('/api/me/roadmap'), api('/api/me/inventory'),
    ]);
    let profile = null;
    try { profile = await api(`/api/players/${encodeURIComponent(me.username)}`); } catch (e) { profile = null; }
    renderMe(me, profile);
    renderRoadmap(roadmap);
    renderItems(inventory);
  } catch (error) {
    showError(errorEl, error);
  }
}

load();
