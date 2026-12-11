// The Alchemy leaderboard (design §14.1). Any logged-in user may read it.
import { api, showError } from '../lib/api.js';
import { requireRole } from '../lib/auth.js';
import { el } from '../lib/inline.js';
import { plus } from '../lib/format.js';

async function load() {
  const s = requireRole(null);
  if (!s) return;
  try {
    const board = await api('/api/leaderboards/alchemy');
    const body = document.getElementById('board');
    body.textContent = '';
    board.entries.forEach((entry) => {
      const row = el('tr', entry.display.username === s.username ? 'me' : '');
      row.appendChild(el('td', null, `#${entry.rank}`));
      row.appendChild(el('td', null, `${entry.display.username} (${entry.display.levelLabel})`));
      row.appendChild(el('td', null, entry.itemName));
      row.appendChild(el('td', null, plus(entry.level)));
      body.appendChild(row);
    });
    document.getElementById('board-empty').hidden = board.entries.length > 0;
    const mine = document.getElementById('my-rank');
    if (board.me) {
      mine.textContent = `Your rank: #${board.me.rank} with a ${plus(board.me.level)} item.`;
      mine.hidden = false;
    }
  } catch (error) {
    showError(document.getElementById('page-error'), error);
  }
}

load();
