<?php
/**
 * Darija Translator — PHP Client
 * Calls the local REST endpoint to translate text into Moroccan Arabic Dialect (Darija).
 *
 * Usage: serve this file with the built-in PHP server:
 *   php -S localhost:9090 C:\translator-service\php-client\translator.php
 * Then open http://localhost:9090 in your browser.
 */

define('API_URL', 'http://localhost:8080/translator/api/translate');

$originalText   = '';
$translatedText = '';
$errorMessage   = '';

// ── Handle form submission ────────────────────────────────────────────────────
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $originalText = trim($_POST['text'] ?? '');

    if ($originalText === '') {
        $errorMessage = 'Please enter some text to translate.';
    } else {
        $payload = json_encode([
            'text'           => $originalText,
            'sourceLanguage' => 'English',
        ]);

        $ch = curl_init(API_URL);
        curl_setopt_array($ch, [
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_POST           => true,
            CURLOPT_POSTFIELDS     => $payload,
            CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
            CURLOPT_TIMEOUT        => 30,
        ]);

        $response = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $curlError = curl_error($ch);
        curl_close($ch);

        if ($curlError) {
            $errorMessage = 'Cannot connect to the translation server. Make sure TomEE is running on localhost:8080.';
        } elseif ($httpCode !== 200) {
            $data = json_decode($response, true);
            $errorMessage = $data['error'] ?? "Server returned HTTP $httpCode.";
        } else {
            $data = json_decode($response, true);
            $translatedText = $data['translatedText'] ?? '';
        }
    }
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Darija Translator — PHP Client</title>
  <style>
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

    body {
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      background: #f0fdf4;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 40px 16px;
      color: #1f2937;
    }

    .card {
      background: #fff;
      border-radius: 12px;
      box-shadow: 0 4px 16px rgba(0,0,0,.08);
      padding: 32px;
      width: 100%;
      max-width: 620px;
    }

    header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 28px;
    }

    .logo { font-size: 36px; }

    header h1 { font-size: 22px; font-weight: 700; color: #15803d; }
    header p  { font-size: 13px; color: #6b7280; margin-top: 2px; }

    label {
      display: block;
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: .05em;
      color: #4b5563;
      margin-bottom: 6px;
    }

    textarea {
      width: 100%;
      border: 1px solid #d1d5db;
      border-radius: 8px;
      padding: 12px;
      font-size: 15px;
      line-height: 1.5;
      resize: vertical;
      outline: none;
      transition: border-color .15s;
      font-family: inherit;
      min-height: 110px;
    }
    textarea:focus { border-color: #16a34a; box-shadow: 0 0 0 3px rgba(22,163,74,.12); }

    .actions {
      display: flex;
      justify-content: flex-end;
      gap: 10px;
      margin-top: 12px;
    }

    button[type="submit"] {
      background: #16a34a;
      color: #fff;
      border: none;
      border-radius: 8px;
      padding: 10px 24px;
      font-size: 14px;
      font-weight: 600;
      cursor: pointer;
      transition: background .15s;
    }
    button[type="submit"]:hover { background: #15803d; }

    button[type="reset"] {
      background: #f3f4f6;
      color: #4b5563;
      border: none;
      border-radius: 8px;
      padding: 10px 16px;
      font-size: 14px;
      font-weight: 500;
      cursor: pointer;
      transition: background .15s;
    }
    button[type="reset"]:hover { background: #e5e7eb; }

    .divider { border: none; border-top: 1px solid #e5e7eb; margin: 24px 0; }

    /* Error */
    .alert-error {
      background: #fef2f2;
      border: 1px solid #fecaca;
      color: #b91c1c;
      border-radius: 8px;
      padding: 12px 16px;
      font-size: 14px;
      margin-top: 20px;
    }

    /* Result */
    .result-section { margin-top: 24px; }

    .result-label {
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: .05em;
      color: #4b5563;
      margin-bottom: 6px;
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .lang-badge {
      background: #dcfce7;
      color: #15803d;
      font-size: 11px;
      padding: 2px 8px;
      border-radius: 20px;
      text-transform: none;
      letter-spacing: 0;
      font-weight: 500;
    }

    .original-box {
      background: #f9fafb;
      border: 1px solid #e5e7eb;
      border-radius: 8px;
      padding: 12px;
      font-size: 15px;
      line-height: 1.5;
      color: #374151;
      margin-bottom: 16px;
    }

    .translation-box {
      background: #f0fdf4;
      border: 1px solid #bbf7d0;
      border-radius: 8px;
      padding: 16px;
      font-size: 20px;
      line-height: 1.7;
      color: #1f2937;
      direction: rtl;
      font-family: "Amiri", "Scheherazade New", "Traditional Arabic", "Arial", serif;
      word-break: break-word;
    }

    footer {
      margin-top: 32px;
      font-size: 12px;
      color: #9ca3af;
      text-align: center;
    }
  </style>
</head>
<body>

<div class="card">

  <header>
    <div class="logo">🌍</div>
    <div>
      <h1>Darija Translator</h1>
      <p>English → Moroccan Arabic Dialect &nbsp;|&nbsp; PHP Client</p>
    </div>
  </header>

  <form method="POST" action="">

    <label for="text">Source Text</label>
    <textarea
      id="text"
      name="text"
      placeholder="Type or paste your text here…"
    ><?= htmlspecialchars($originalText) ?></textarea>

    <div class="actions">
      <button type="reset">Clear</button>
      <button type="submit">Translate →</button>
    </div>

  </form>

  <?php if ($errorMessage): ?>
    <div class="alert-error">⚠️ <?= htmlspecialchars($errorMessage) ?></div>
  <?php endif; ?>

  <?php if ($translatedText): ?>
    <hr class="divider" />
    <div class="result-section">

      <div class="result-label">Original Text</div>
      <div class="original-box"><?= htmlspecialchars($originalText) ?></div>

      <div class="result-label">
        Darija Translation
        <span class="lang-badge">العربية المغربية</span>
      </div>
      <div class="translation-box"><?= htmlspecialchars($translatedText) ?></div>

    </div>
  <?php endif; ?>

</div>

<footer>Powered by Google Gemini &nbsp;·&nbsp; Jakarta RESTful Web Services</footer>

</body>
</html>
