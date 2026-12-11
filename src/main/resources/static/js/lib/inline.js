// Renders content strings safely: text is always set with textContent, and `backtick` spans become <code>
// elements built through the DOM, so content can never inject markup (design §6.7).
export function renderInline(el, text) {
  el.textContent = '';
  const parts = String(text == null ? '' : text).split('`');
  parts.forEach((part, i) => {
    if (!part) return;
    if (i % 2 === 1) {
      const code = document.createElement('code');
      code.textContent = part;
      el.appendChild(code);
    } else {
      el.appendChild(document.createTextNode(part));
    }
  });
  return el;
}

/** Paragraphs separated by blank lines, each rendered with renderInline. */
export function renderParagraphs(el, text) {
  el.textContent = '';
  String(text == null ? '' : text).split(/\n\s*\n/).forEach((para) => {
    const p = document.createElement('p');
    renderInline(p, para.trim());
    el.appendChild(p);
  });
  return el;
}

/** A code block: <pre><code> with the text as-is. */
export function codeBlock(text) {
  const pre = document.createElement('pre');
  const code = document.createElement('code');
  code.textContent = text;
  pre.appendChild(code);
  return pre;
}

/** Small helper: an element with a class and text. */
export function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text != null) node.textContent = text;
  return node;
}
