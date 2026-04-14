const sourceText = document.getElementById('sourceText');
const translatedText = document.getElementById('translatedText');
const modeText = document.getElementById('mode');
const translateBtn = document.getElementById('translateBtn');

async function translateCurrentText() {
  const text = sourceText.value.trim();
  if (!text) {
    translatedText.textContent = '';
    modeText.textContent = 'Mode: idle';
    return;
  }

  translatedText.textContent = 'Translating...';
  modeText.textContent = 'Mode: pending';

  const response = await fetch('http://localhost:8080/api/translate', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': 'Basic ' + btoa('student:translator123')
    },
    body: JSON.stringify({
      text,
      sourceLanguage: 'English',
      targetLanguage: 'Moroccan Darija'
    })
  });

  const data = await response.json();
  translatedText.textContent = data.translatedText || 'No response';
  modeText.textContent = `Mode: ${data.mode || 'unknown'}`;
}

async function loadAndTranslateStoredText() {
  const result = await chrome.storage.local.get(['selectedText']);
  sourceText.value = result.selectedText || '';
  await translateCurrentText();
}

chrome.storage.onChanged.addListener((changes, areaName) => {
  if (areaName !== 'local' || !changes.selectedText) {
    return;
  }

  sourceText.value = changes.selectedText.newValue || '';
  translateCurrentText();
});

chrome.runtime.onMessage.addListener((message) => {
  if (message?.type !== 'selected-text') {
    return;
  }

  sourceText.value = message.text || '';
  translateCurrentText();
});

translateBtn.addEventListener('click', translateCurrentText);
document.addEventListener('DOMContentLoaded', loadAndTranslateStoredText);
