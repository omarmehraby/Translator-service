// ─────────────────────────────────────────────────────────────────────────────
// sidepanel.js — Side Panel logic
// ─────────────────────────────────────────────────────────────────────────────

const API_URL = "http://localhost:8080/translator/api/translate";

// ── DOM refs ──────────────────────────────────────────────────────────────────
const sourceText  = document.getElementById("sourceText");
const translateBtn = document.getElementById("translateBtn");
const clearBtn    = document.getElementById("clearBtn");
const statusEl    = document.getElementById("status");
const resultCard  = document.getElementById("resultCard");
const resultText  = document.getElementById("resultText");
const copyBtn     = document.getElementById("copyBtn");

// ── On panel load: check for text queued by the context menu ──────────────────
document.addEventListener("DOMContentLoaded", async () => {
  const { pendingText } = await chrome.storage.session.get("pendingText");
  if (pendingText) {
    await chrome.storage.session.remove("pendingText");
    sourceText.value = pendingText;
    translate(pendingText);
  }
});

// ── Message from background (panel already open when menu was clicked) ─────────
chrome.runtime.onMessage.addListener((msg) => {
  if (msg.type === "TRANSLATE" && msg.text) {
    sourceText.value = msg.text;
    translate(msg.text);
  }
});

// ── Button handlers ───────────────────────────────────────────────────────────
translateBtn.addEventListener("click", () => {
  const text = sourceText.value.trim();
  if (text) translate(text);
});

clearBtn.addEventListener("click", () => {
  sourceText.value = "";
  hideResult();
  hideStatus();
  sourceText.focus();
});

copyBtn.addEventListener("click", async () => {
  const text = resultText.textContent;
  if (!text) return;
  await navigator.clipboard.writeText(text);
  copyBtn.textContent = "✅ Copied!";
  setTimeout(() => { copyBtn.textContent = "📋 Copy translation"; }, 2000);
});

// Allow Ctrl+Enter to trigger translation
sourceText.addEventListener("keydown", (e) => {
  if (e.key === "Enter" && (e.ctrlKey || e.metaKey)) {
    e.preventDefault();
    const text = sourceText.value.trim();
    if (text) translate(text);
  }
});

// ── Core translation function ─────────────────────────────────────────────────
async function translate(text) {
  setLoading(true);
  hideResult();

  try {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: { 
        "Content-Type": "application/json",
        "Authorization": "Basic YXBpdXNlcjpzZWNyZXQxMjM="
      },
      body: JSON.stringify({ text, sourceLanguage: "English" })
    });

    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.error || `Server error ${response.status}`);
    }

    showResult(data.translatedText);

  } catch (err) {
    let msg = err.message;
    if (err instanceof TypeError && err.message.includes("fetch")) {
      msg = "Cannot reach the translation server. Make sure TomEE is running on localhost:8080.";
    }
    showError(msg);
  } finally {
    setLoading(false);
  }
}

// ── UI helpers ────────────────────────────────────────────────────────────────
function setLoading(on) {
  translateBtn.disabled = on;
  if (on) {
    showStatus(
      `<div class="spinner"></div><span>Translating…</span>`,
      "loading"
    );
  } else {
    hideStatus();
  }
}

function showStatus(html, type) {
  statusEl.innerHTML = html;
  statusEl.className = `status ${type}`;
}

function hideStatus() {
  statusEl.className = "status hidden";
  statusEl.innerHTML = "";
}

function showResult(translation) {
  resultText.textContent = translation;
  resultCard.classList.remove("hidden");
}

function hideResult() {
  resultCard.classList.add("hidden");
  resultText.textContent = "";
}

function showError(message) {
  showStatus(`<span>⚠️ ${message}</span>`, "error");
}
