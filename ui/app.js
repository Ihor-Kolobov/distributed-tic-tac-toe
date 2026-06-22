'use strict';

const GATEWAY = 'http://localhost:8080';

const startBtn        = document.getElementById('startBtn');
const statusMsg       = document.getElementById('statusMsg');
const errorBox        = document.getElementById('errorBox');
const resultSection   = document.getElementById('result');
const boardEl         = document.getElementById('board');
const historyBody     = document.getElementById('historyBody');
const moveCount       = document.getElementById('moveCount');

// ── entry point ────────────────────────────────────────────────────────────

startBtn.addEventListener('click', async () => {
  setLoading(true);
  clearError();
  hideResult();

  try {
    setStatus('Creating session…');
    const session = await postJson(`${GATEWAY}/sessions`);
    const { sessionId } = session;

    setStatus(`Running simulation for ${sessionId.slice(0, 8)}…`);
    const finalState = await postJson(`${GATEWAY}/sessions/${sessionId}/simulate`);

    setStatus('Done.');
    renderResult(finalState);
  } catch (err) {
    showError(err.message);
    setStatus('');
  } finally {
    setLoading(false);
  }
});

// ── network ────────────────────────────────────────────────────────────────

async function postJson(url) {
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
  });
  if (!res.ok) {
    const body = await res.text();
    throw new Error(`HTTP ${res.status} from ${url}\n${body}`);
  }
  return res.json();
}

// ── render ─────────────────────────────────────────────────────────────────

function renderResult(s) {
  // meta fields
  setText('metaSessionId',      s.sessionId ?? '—');
  setTag ('metaSessionStatus',  s.status,      statusTagClass(s.status));
  setTag ('metaGameStatus',     s.gameStatus,  gameStatusTagClass(s.gameStatus));
  setTag ('metaWinner',         s.winner ?? '—', s.winner ? playerTagClass(s.winner) : 'tag-none');
  setTag ('metaCurrentPlayer',  s.currentPlayer ?? '—',
          s.currentPlayer ? playerTagClass(s.currentPlayer) : 'tag-none');

  renderBoard(s.board);
  renderHistory(s.moveHistory ?? []);
  showResult();
}

function renderBoard(board) {
  boardEl.innerHTML = '';
  for (let row = 0; row < 3; row++) {
    for (let col = 0; col < 3; col++) {
      const symbol = board?.[row]?.[col] ?? null;
      const cell = document.createElement('div');
      cell.className = 'cell ' + (symbol ? symbol.toLowerCase() : 'empty');
      cell.textContent = symbol ?? '·';
      boardEl.appendChild(cell);
    }
  }
}

function renderHistory(moves) {
  moveCount.textContent = `(${moves.length} move${moves.length !== 1 ? 's' : ''})`;
  historyBody.innerHTML = '';
  moves.forEach((m, i) => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>${i + 1}</td>
      <td><span class="tag ${playerTagClass(m.player)}">${m.player}</span></td>
      <td>${m.row}</td>
      <td>${m.column}</td>
      <td><span class="tag ${gameStatusTagClass(m.resultingStatus)}">${m.resultingStatus}</span></td>
    `;
    historyBody.appendChild(tr);
  });
}

// ── tag class helpers ──────────────────────────────────────────────────────

function statusTagClass(s) {
  const map = { FINISHED: 'tag-finished', SIMULATING: 'tag-in-progress',
                CREATED: 'tag-in-progress', FAILED: 'tag-draw' };
  return map[s] ?? '';
}

function gameStatusTagClass(s) {
  const map = { IN_PROGRESS: 'tag-in-progress', X_WON: 'tag-x-won',
                O_WON: 'tag-o-won', DRAW: 'tag-draw' };
  return map[s] ?? '';
}

function playerTagClass(p) {
  return p === 'X' ? 'tag-x' : 'tag-o';
}

// ── UI state helpers ───────────────────────────────────────────────────────

function setLoading(loading) {
  startBtn.disabled = loading;
  startBtn.textContent = loading ? '⏳ Running…' : '▶ Start Simulation';
}

function setStatus(msg) { statusMsg.textContent = msg; }

function showError(msg) {
  errorBox.textContent = msg;
  errorBox.classList.remove('hidden');
}

function clearError() { errorBox.classList.add('hidden'); }

function showResult()  { resultSection.classList.remove('hidden'); }
function hideResult()  { resultSection.classList.add('hidden'); }

function setText(id, text) { document.getElementById(id).textContent = text; }

function setTag(id, text, cls) {
  const el = document.getElementById(id);
  el.textContent = text;
  el.className = `meta-value tag ${cls}`;
}
