const SAMPLE = 'الأَسْئِلَةُ المُتَكَرِّرَة عَنِ المُحَاسَبَة المَالِيَّة ١٢٣';

const state = {
  options: {},
};

const $ = (selector) => document.querySelector(selector);

// The browser reports a network failure in English ("Failed to fetch"), and a
// Latin run inside an Arabic sentence reorders the line. Show an Arabic
// sentence, and isolate any other Latin detail with a right-to-left mark.
function errorDetail(error) {
  const message = String(error && error.message ? error.message : '');
  if (!message || /failed to fetch|load failed|networkerror/i.test(message)) {
    return 'تعذر الاتصال بالخادم.';
  }
  return '‏' + message + '‏';
}

function setStatus(element, message, isError = false) {
  element.textContent = message;
  element.classList.toggle('is-error', isError);
}

async function callApi(path, options = {}) {
  const response = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const text = await response.text();
  const body = text ? JSON.parse(text) : null;
  if (!response.ok) {
    const detail = body && body.detail ? body.detail : `HTTP ${response.status}`;
    throw new Error(detail);
  }
  return body;
}

function readOptions() {
  const options = {};
  document.querySelectorAll('[data-option]').forEach((input) => {
    options[input.dataset.option] = input.checked;
  });
  return options;
}

async function normalize() {
  const status = $('#normalize-status');
  const input = $('#normalize-input').value;
  setStatus(status, 'جارٍ التطبيع...');
  try {
    const result = await callApi('/api/v1/normalize', {
      method: 'POST',
      body: JSON.stringify({ text: input, options: readOptions() }),
    });
    $('#normalize-output').textContent = result.normalized;
    $('#normalize-stats').textContent =
      `الحروف قبل: ${result.inputLength} · بعد: ${result.outputLength} · ` +
      (result.changed ? 'تغيّر النص' : 'لم يتغيّر النص');
    setStatus(status, 'تم التطبيع.');

    const tokens = await callApi('/api/v1/tokenize', {
      method: 'POST',
      body: JSON.stringify({ text: result.normalized }),
    });
    renderTokens(tokens.tokens);
  } catch (error) {
    setStatus(status, `تعذر التطبيع. ${errorDetail(error)}`, true);
  }
}

function renderTokens(tokens) {
  const list = $('#token-list');
  list.textContent = '';
  $('#token-count').textContent = String(tokens.length);
  if (tokens.length === 0) {
    const empty = document.createElement('span');
    empty.className = 'empty';
    empty.textContent = 'لا توجد كلمات.';
    list.append(empty);
    return;
  }
  tokens.forEach((token) => {
    const chip = document.createElement('span');
    chip.className = 'chip';
    chip.textContent = token.text;
    chip.title = `${token.start}..${token.end}`;
    list.append(chip);
  });
}

async function refreshDocuments() {
  const page = await callApi('/api/v1/documents?limit=20');
  const list = $('#document-list');
  list.textContent = '';
  $('#index-count').textContent = String(page.total);
  if (page.items.length === 0) {
    const empty = document.createElement('li');
    empty.className = 'empty';
    empty.textContent = 'الفهرس فارغ. أضف مستنداً لتجربة البحث.';
    list.append(empty);
    return;
  }
  page.items.forEach((doc) => {
    const item = document.createElement('li');
    const text = document.createElement('div');
    const title = document.createElement('div');
    title.className = 'doc-title';
    title.textContent = doc.title;
    const meta = document.createElement('div');
    meta.className = 'doc-meta';
    meta.textContent = `${doc.characterCount} حرفاً`;
    text.append(title, meta);

    const remove = document.createElement('button');
    remove.type = 'button';
    remove.textContent = 'حذف';
    remove.addEventListener('click', async () => {
      await callApi(`/api/v1/documents/${encodeURIComponent(doc.id)}`, { method: 'DELETE' });
      await refreshDocuments();
    });

    item.append(text, remove);
    list.append(item);
  });
}

async function addDocument(event) {
  event.preventDefault();
  const status = $('#document-status');
  setStatus(status, 'جارٍ الإضافة...');
  try {
    const title = $('#document-title').value.trim();
    const text = $('#document-text').value.trim();
    const created = await callApi('/api/v1/documents', {
      method: 'POST',
      body: JSON.stringify({ title, text }),
    });
    setStatus(status, `أُضيف المستند ${created.id}.`);
    $('#document-title').value = '';
    $('#document-text').value = '';
    await refreshDocuments();
  } catch (error) {
    setStatus(status, `تعذر الإضافة. ${errorDetail(error)}`, true);
  }
}

async function search(event) {
  event.preventDefault();
  const query = $('#search-input').value.trim();
  const meta = $('#search-meta');
  const results = $('#search-results');
  results.textContent = '';
  meta.textContent = 'جارٍ البحث...';
  try {
    const result = await callApi('/api/v1/search', {
      method: 'POST',
      body: JSON.stringify({ query, limit: 20 }),
    });
    meta.textContent = result.totalMatched === 0
      ? 'لا نتائج مطابقة.'
      : `${result.totalMatched} نتيجة، تُعرض ${result.returned}.`;
    result.hits.forEach((hit) => results.append(renderHit(hit)));
  } catch (error) {
    meta.textContent = `تعذر البحث. ${errorDetail(error)}`;
  }
}

function renderHit(hit) {
  const item = document.createElement('li');

  const head = document.createElement('div');
  head.className = 'result-head';
  const title = document.createElement('span');
  title.className = 'result-title';
  title.textContent = hit.title;
  const score = document.createElement('span');
  score.className = 'score';
  score.textContent = `الدرجة ${hit.score}`;
  head.append(title, score);

  const snippet = document.createElement('p');
  snippet.className = 'snippet';
  appendHighlighted(snippet, hit.snippet);

  item.append(head, snippet);
  return item;
}

function appendHighlighted(container, snippet) {
  const text = snippet.text;
  let cursor = 0;
  snippet.highlights.forEach((highlight) => {
    if (highlight.start > cursor) {
      container.append(document.createTextNode(text.slice(cursor, highlight.start)));
    }
    const mark = document.createElement('mark');
    mark.textContent = text.slice(highlight.start, highlight.end);
    container.append(mark);
    cursor = highlight.end;
  });
  if (cursor < text.length) {
    container.append(document.createTextNode(text.slice(cursor)));
  }
}

function switchPanel(name) {
  document.querySelectorAll('.tab').forEach((tab) => {
    const active = tab.dataset.panel === name;
    tab.classList.toggle('is-active', active);
    tab.setAttribute('aria-selected', String(active));
  });
  document.querySelectorAll('.panel').forEach((panel) => {
    panel.classList.toggle('is-active', panel.id === `panel-${name}`);
  });
}

document.addEventListener('DOMContentLoaded', () => {
  $('#normalize-input').value = SAMPLE;

  document.querySelectorAll('.tab').forEach((tab) => {
    tab.addEventListener('click', () => switchPanel(tab.dataset.panel));
  });
  $('#normalize-button').addEventListener('click', normalize);
  $('#sample-button').addEventListener('click', () => {
    $('#normalize-input').value = SAMPLE;
  });
  $('#document-form').addEventListener('submit', addDocument);
  $('#search-form').addEventListener('submit', search);

  normalize();
  refreshDocuments().catch(() => {
    $('#document-list').textContent = 'تعذر تحميل الفهرس.';
  });
});
