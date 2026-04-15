// ─────────────────────────────────────────────────────────────────────────────
// background.js — Service Worker (Manifest V3)
// Responsibilities:
//   1. Create the "Translate to Darija" context menu item
//   2. On context menu click: save selected text, open the side panel
//   3. On toolbar icon click: open the side panel
// ─────────────────────────────────────────────────────────────────────────────

const MENU_ID = "translate-to-darija";

// Create context menu and configure side panel on install
chrome.runtime.onInstalled.addListener(() => {
  chrome.contextMenus.create({
    id: MENU_ID,
    title: "Translate to Darija",
    contexts: ["selection"]   // only appears when text is selected
  });

  // Toolbar icon click opens the side panel automatically
  chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true });
});

// Also set panel behavior on startup (in case service worker was restarted)
chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true }).catch(() => {});

// ── Context menu click ────────────────────────────────────────────────────────
chrome.contextMenus.onClicked.addListener((info, tab) => {
  if (info.menuItemId !== MENU_ID) return;

  const selectedText = info.selectionText?.trim();
  if (!selectedText) return;

  // 1. Open the side panel immediately to preserve the "user gesture"
  chrome.sidePanel.open({ windowId: tab.windowId }).catch(() => {});

  // 2. Persist the text so the panel can read it when it loads
  chrome.storage.session.set({ pendingText: selectedText }).then(() => {
    // 3. Also try to message the panel in case it is already open and loaded
    chrome.runtime.sendMessage({ type: "TRANSLATE", text: selectedText }).catch(() => {});
  });
});

// ── Toolbar icon click → open side panel ─────────────────────────────────────
chrome.action.onClicked.addListener((tab) => {
  chrome.sidePanel.open({ windowId: tab.windowId });
});
