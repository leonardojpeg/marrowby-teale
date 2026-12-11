// Lesson play (design §8.4): shows the run's current challenge, sends the player's choice in the positions the
// view showed, and shows the server's grading. The page never knows the answer before the server says it.
import { api, ApiError, showError } from '../lib/api.js';
import { requireRole } from '../lib/auth.js';
import { codeBlock, el, renderInline, renderParagraphs } from '../lib/inline.js';
import { challengeType } from '../lib/format.js';

const main = document.getElementById('main');
const runId = Number(main.dataset.runId);
const errorEl = document.getElementById('page-error');
const challengeEl = document.getElementById('challenge');
const area = document.getElementById('answer-area');
const form = document.getElementById('answer-form');
const answerError = document.getElementById('answer-error');
const resultEl = document.getElementById('result');
const summaryEl = document.getElementById('summary');
const mentorEl = document.getElementById('mentor');
const mentorForm = document.getElementById('mentor-form');
const mentorText = document.getElementById('mentor-text');
const mentorLog = document.getElementById('mentor-log');
const mentorError = document.getElementById('mentor-error');
const LETTERS = 'ABCDEFGHIJ';

let current = null;   // the ChallengeView being answered
let collect = null;   // returns the answer object, or throws a message
let lastResult = null;
let lessonId = null;  // the run's lesson: the mentor keeps one conversation per lesson (design §17.2)

function setText(id, value) {
  document.getElementById(id).textContent = value;
}

function choiceList(name, options, hint) {
  const list = el('ol', 'choices');
  options.forEach((option, i) => {
    const li = el('li');
    li.dataset.optionId = String(option.optionId);
    const label = el('label');
    const input = document.createElement('input');
    input.type = 'radio';
    input.name = name;
    input.value = String(option.optionId);
    label.appendChild(input);
    label.appendChild(el('span', 'letter', `${LETTERS[i]}.`));
    label.appendChild(renderInline(el('span'), option.text));
    li.appendChild(label);
    list.appendChild(li);
  });
  if (hint) list.setAttribute('aria-label', hint);
  return list;
}

function checked(name) {
  const input = form.querySelector(`input[name="${name}"]:checked`);
  if (!input) throw new Error('Pick an answer first.');
  return Number(input.value);
}

function renderMultipleChoice(view) {
  if (view.code) area.appendChild(codeBlock(view.code));
  area.appendChild(choiceList('option', view.options, 'Options'));
  collect = () => ({ optionId: checked('option') });
}

function renderText(view, multiline) {
  if (view.code) area.appendChild(codeBlock(view.code));
  const label = el('label', null, multiline ? 'What does it print?' : 'Your answer');
  const input = document.createElement(multiline ? 'textarea' : 'input');
  if (!multiline) input.type = 'text';
  input.name = 'text';
  input.maxLength = 2000;
  input.spellcheck = false;
  label.appendChild(input);
  area.appendChild(label);
  collect = () => {
    if (!input.value.trim()) throw new Error('Type your answer first.');
    return { text: input.value };
  };
}

function renderBlank(view) {
  const pre = el('pre', 'blank-template');
  const code = el('code');
  const [before, after] = view.codeTemplate.split('{{blank}}');
  code.appendChild(document.createTextNode(before));
  const input = document.createElement('input');
  input.type = 'text';
  input.maxLength = 200;
  input.spellcheck = false;
  input.setAttribute('aria-label', 'The missing part');
  code.appendChild(input);
  code.appendChild(document.createTextNode(after || ''));
  pre.appendChild(code);
  area.appendChild(pre);
  collect = () => {
    if (!input.value.trim()) throw new Error('Fill in the blank first.');
    return { text: input.value };
  };
}

function renderSpotTheBug(view) {
  area.appendChild(el('p', 'muted', 'Click the line with the bug, then pick the fix.'));
  const lines = el('ol', 'code-lines');
  let chosenLine = null;
  view.code.split('\n').forEach((line, i) => {
    const li = el('li');
    li.appendChild(el('span', 'number', String(i + 1)));
    const button = el('button', null, line || ' ');
    button.type = 'button';
    button.setAttribute('aria-pressed', 'false');
    button.setAttribute('aria-label', `Line ${i + 1}: ${line}`);
    button.addEventListener('click', () => {
      lines.querySelectorAll('button').forEach((b) => b.setAttribute('aria-pressed', 'false'));
      button.setAttribute('aria-pressed', 'true');
      chosenLine = i + 1;
    });
    li.appendChild(button);
    lines.appendChild(li);
  });
  area.appendChild(lines);
  area.appendChild(el('h3', null, 'The fix'));
  area.appendChild(choiceList('fix', view.fixOptions, 'Fixes'));
  collect = () => {
    if (!chosenLine) throw new Error('Click the line with the bug first.');
    return { lineNumber: chosenLine, fixOptionId: checked('fix') };
  };
}

function renderOrderLines(view) {
  area.appendChild(el('p', 'muted', 'Put the lines in order with the arrows.'));
  const list = el('ol', 'order-list');
  const draw = (lines) => {
    list.textContent = '';
    lines.forEach((line, i) => {
      const li = el('li');
      li.dataset.key = line.lineKey;
      li.appendChild(el('code', null, line.text));
      const up = el('button', null, '↑');
      up.type = 'button';
      up.disabled = i === 0;
      up.setAttribute('aria-label', `Move up: ${line.text}`);
      up.addEventListener('click', () => { const next = lines.slice(); [next[i - 1], next[i]] = [next[i], next[i - 1]]; draw(next); });
      const down = el('button', null, '↓');
      down.type = 'button';
      down.disabled = i === lines.length - 1;
      down.setAttribute('aria-label', `Move down: ${line.text}`);
      down.addEventListener('click', () => { const next = lines.slice(); [next[i + 1], next[i]] = [next[i], next[i + 1]]; draw(next); });
      li.appendChild(up);
      li.appendChild(down);
      list.appendChild(li);
    });
    collect = () => ({ lineKeys: lines.map((l) => l.lineKey) });
  };
  draw(view.lines.slice());
  area.appendChild(list);
}

function showChallenge(run) {
  current = run.current;
  resultEl.hidden = true;
  summaryEl.hidden = true;
  challengeEl.hidden = false;
  mentorEl.hidden = false;
  mentorLog.textContent = '';
  mentorError.textContent = '';
  answerError.textContent = '';
  area.textContent = '';
  setText('challenge-type', challengeType(current.type));
  setText('challenge-difficulty', `Difficulty ${current.difficulty} of 3`);
  renderParagraphs(document.getElementById('challenge-prompt'), current.prompt);
  switch (current.type) {
    case 'MULTIPLE_CHOICE':
    case 'WORKPLACE_SCENARIO': renderMultipleChoice(current); break;
    case 'PREDICT_OUTPUT': renderText(current, true); break;
    case 'FILL_IN_THE_BLANK': renderBlank(current); break;
    case 'SPOT_THE_BUG': renderSpotTheBug(current); break;
    case 'ORDER_LINES': renderOrderLines(current); break;
    default: area.appendChild(el('p', null, `Unknown challenge type ${current.type}.`));
  }
  document.getElementById('submit-answer').disabled = false;
  const first = area.querySelector('input, textarea, button');
  if (first) first.focus();
}

function showSummary(run) {
  challengeEl.hidden = true;
  mentorEl.hidden = true;
  resultEl.hidden = true;
  summaryEl.hidden = false;
  const passed = run.passed === true;
  setText('summary-title', passed ? `Lesson passed: ${run.scorePercent}%` : `Not passed yet: ${run.scorePercent}%`);
  let text = passed
    ? 'Well done. The next lesson is open on your desk.'
    : 'You need 80% of the graded challenges right on the first try. Have another go from your desk.';
  if (lastResult && lastResult.storyPoints && lastResult.storyPoints.sources.includes('LESSON_PASSED')) {
    text += ` You earned the pass reward: ${lastResult.storyPoints.awarded} Story Points and ${lastResult.materials.coffeeBeans} Coffee Beans.`;
    document.getElementById('summary-alchemy').hidden = false;
  }
  setText('summary-text', text);
  summaryEl.focus();
}

function render(run) {
  setText('lesson-title', run.lessonTitle);
  lessonId = run.lessonId;
  setText('run-progress', `${run.mode === 'REPLAY' ? 'Replay · ' : ''}Challenge ${Math.min(run.answered + 1, run.total)} of ${run.total}`);
  if (run.current) showChallenge(run);
  else showSummary(run);
}

function describeCorrectAnswer(result) {
  const answer = result.correctAnswer;
  if (!answer) return '';
  if (answer.optionId != null && current.options) {
    const i = current.options.findIndex((o) => o.optionId === answer.optionId);
    return `${current.type === 'WORKPLACE_SCENARIO' ? 'Best choice' : 'Answer'}: ${LETTERS[i]}. ${current.options[i].text}`;
  }
  if (answer.lineNumber != null) {
    const i = current.fixOptions.findIndex((o) => o.optionId === answer.fixOptionId);
    return `The bug is on line ${answer.lineNumber}. Fix: ${current.fixOptions[i].text}`;
  }
  if (answer.text != null) return `Answer: ${answer.text}`;
  if (answer.lineKeys) {
    const byKey = new Map(current.lines.map((l) => [l.lineKey, l.text]));
    return `Order: ${answer.lineKeys.map((k) => byKey.get(k)).join(' / ')}`;
  }
  return '';
}

function showResult(result) {
  lastResult = result;
  challengeEl.hidden = true;
  mentorEl.hidden = true;
  resultEl.hidden = false;
  const scenario = result.correct === null;
  resultEl.className = `card result ${scenario || result.correct ? 'correct' : 'wrong'}`;
  setText('result-title', scenario ? 'Decision recorded' : result.correct ? 'Correct!' : 'Not quite');
  renderInline(document.getElementById('result-correct-answer'), describeCorrectAnswer(result));
  renderParagraphs(document.getElementById('result-explanation'), result.explanation);
  const stats = document.getElementById('result-stats');
  stats.textContent = '';
  const stat = (value, label) => {
    const li = el('li');
    li.appendChild(el('strong', null, value));
    li.appendChild(document.createTextNode(label));
    stats.appendChild(li);
  };
  stat(`+${result.xp.awarded}`, result.xp.firstTryBonus ? 'XP (first-try bonus)' : result.xp.replayFactorApplied ? 'XP (replay rate)' : 'XP');
  if (result.level.after > result.level.before) stat(`Level ${result.level.after}`, `${result.level.title}, +${result.level.storyPoints} Story Points`);
  if (result.storyPoints.awarded > 0) stat(`+${result.storyPoints.awarded}`, 'Story Points');
  if (result.reputation) stat(`${result.reputation.security >= 0 ? '+' : ''}${result.reputation.security} / ${result.reputation.operations >= 0 ? '+' : ''}${result.reputation.operations} / ${result.reputation.management >= 0 ? '+' : ''}${result.reputation.management}`, 'Reputation: security / operations / management');
  document.getElementById('next-challenge').textContent = result.run.status === 'COMPLETED' ? 'See the result' : 'Next challenge';
  document.getElementById('next-challenge').focus();
}

async function reload() {
  try {
    render(await api(`/api/me/runs/${runId}`));
  } catch (error) {
    showError(errorEl, error);
  }
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (!current) return;
  let answer;
  try {
    answer = collect();
  } catch (message) {
    answerError.textContent = message.message;
    return;
  }
  const button = document.getElementById('submit-answer');
  button.disabled = true;
  answerError.textContent = '';
  try {
    const result = await api(`/api/me/runs/${runId}/answers`, {
      method: 'POST',
      body: { challengeId: current.challengeId, contentVersion: current.contentVersion, answer },
    });
    showResult(result);
  } catch (error) {
    if (error instanceof ApiError && error.code === 'CHALLENGE_CHANGED' && error.problem.current) {
      answerError.textContent = 'This challenge was just updated. Read it again and answer.';
      showChallenge({ current: error.problem.current });
      answerError.textContent = 'This challenge was just updated. Read it again and answer.';
    } else if (error instanceof ApiError && (error.code === 'ALREADY_ANSWERED' || error.code === 'NOT_CURRENT_CHALLENGE')) {
      await reload();
    } else {
      answerError.textContent = error.message;
      button.disabled = false;
    }
  }
});

// One entry of the mentor conversation, always as text (design §17.2 "Output handling").
function mentorEntry(who, text, note) {
  const li = el('li', who === 'You' ? 'you' : null);
  li.appendChild(el('span', 'who', who));
  li.appendChild(document.createTextNode(text));
  if (note) li.appendChild(el('span', 'note', note));
  mentorLog.appendChild(li);
}

mentorForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (!current || lessonId == null) return;
  const text = mentorText.value.trim();
  if (!text) {
    mentorError.textContent = 'Type a question first.';
    return;
  }
  const button = document.getElementById('mentor-send');
  button.disabled = true;
  mentorError.textContent = '';
  mentorEntry('You', text);
  mentorText.value = '';
  try {
    const result = await api(`/api/me/mentor/conversations/${lessonId}/messages`, {
      method: 'POST',
      body: { challengeId: current.challengeId, text },
    });
    mentorEntry('Ruth', result.reply);
  } catch (error) {
    if (error instanceof ApiError && error.code === 'AI_UNAVAILABLE') {
      // D196: Ruth's in-character line, with the plain note so testers can tell the AI is down.
      mentorEntry('Ruth', error.problem.detail, error.problem.note);
    } else if (error instanceof ApiError && error.problem.errors && error.problem.errors.length) {
      mentorError.textContent = error.problem.errors.map((e) => e.message).join(' ');
    } else {
      mentorError.textContent = error.message;
    }
  } finally {
    button.disabled = false;
  }
});

document.getElementById('next-challenge').addEventListener('click', reload);

if (requireRole('PLAYER')) reload();
