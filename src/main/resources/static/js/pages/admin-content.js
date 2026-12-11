// Admin content (P7-05, partial): chapters and their lessons through /api/admin/**. Rename sends the full record
// back with PUT; delete is DELETE, which the server turns into an archive when players have progress.
import { api, clearProblem, showError, showProblem } from '../lib/api.js';
import { requireRole } from '../lib/auth.js';
import { el } from '../lib/inline.js';

const errorEl = document.getElementById('page-error');
const successEl = document.getElementById('page-success');
const form = document.getElementById('chapter-form');

function done(message) {
  errorEl.hidden = true;
  successEl.textContent = message;
  successEl.hidden = false;
}

function chapterBody(chapter, title) {
  return { title, slug: chapter.slug, summary: chapter.summary, buildingKey: chapter.buildingKey,
    position: chapter.position, status: chapter.status };
}

function lessonBody(lesson, title) {
  return { chapterId: lesson.chapterId, title, slug: lesson.slug, conceptMarkdown: lesson.conceptMarkdown,
    metaDescription: lesson.metaDescription, position: lesson.position, kind: lesson.kind, status: lesson.status };
}

function actionButton(label, handler) {
  const button = el('button', null, label);
  button.type = 'button';
  button.addEventListener('click', async () => {
    button.disabled = true;
    try { await handler(); } catch (error) { showError(errorEl, error); } finally { button.disabled = false; }
  });
  return button;
}

function row(kind, entity, base, bodyOf, indent) {
  const tr = el('tr');
  tr.appendChild(el('td', null, entity.position == null ? '–' : String(entity.position)));
  tr.appendChild(el('td', null, `${indent ? '↳ ' : ''}${entity.title}`));
  tr.appendChild(el('td', 'muted', entity.slug));
  tr.appendChild(el('td', null, entity.status));
  const actions = el('td', 'actions');
  if (entity.status !== 'ARCHIVED') {
    actions.appendChild(actionButton('Rename', async () => {
      const title = window.prompt(`New title for the ${kind} "${entity.title}"`, entity.title);
      if (title == null || title.trim() === '' || title.trim() === entity.title) return;
      await api(`${base}/${entity.id}`, { method: 'PUT', body: bodyOf(entity, title.trim()) });
      done(`Renamed the ${kind} to "${title.trim()}".`);
      await load();
    }));
  }
  const del = actionButton('Delete', async () => {
    if (!window.confirm(`Delete the ${kind} "${entity.title}"? If players have played it, it is archived instead.`)) return;
    await api(`${base}/${entity.id}`, { method: 'DELETE' });
    done(`Deleted (or archived) the ${kind} "${entity.title}".`);
    await load();
  });
  del.className = 'danger';
  actions.appendChild(del);
  tr.appendChild(actions);
  return tr;
}

async function load() {
  const [chapters, lessons] = await Promise.all([api('/api/admin/chapters'), api('/api/admin/lessons')]);
  const body = document.getElementById('chapters');
  body.textContent = '';
  chapters.forEach((chapter) => {
    body.appendChild(row('chapter', chapter, '/api/admin/chapters', chapterBody, false));
    lessons.filter((l) => l.chapterId === chapter.id)
      .forEach((lesson) => body.appendChild(row('lesson', lesson, '/api/admin/lessons', lessonBody, true)));
  });
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  clearProblem(form, errorEl);
  try {
    const chapter = await api('/api/admin/chapters', {
      method: 'POST',
      body: {
        title: form.title.value, slug: form.slug.value, summary: form.summary.value,
        buildingKey: form.buildingKey.value, position: Number(form.position.value), status: 'DRAFT',
      },
    });
    form.reset();
    done(`Created the draft chapter "${chapter.title}".`);
    await load();
  } catch (error) {
    showProblem(form, error, errorEl);
  }
});

if (requireRole('ADMIN')) load().catch((error) => showError(errorEl, error));
