<?php
$translation = null;
$error = null;

if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $text = $_POST["text"] ?? "";

    $payload = json_encode([
        "text" => $text,
        "sourceLanguage" => "English",
        "targetLanguage" => "Moroccan Darija"
    ]);

    $context = stream_context_create([
        "http" => [
            "method" => "POST",
            "header" => implode("\r\n", [
                "Content-Type: application/json",
                "Authorization: Basic " . base64_encode("student:translator123")
            ]),
            "content" => $payload,
            "ignore_errors" => true,
            "timeout" => 20
        ]
    ]);

    $response = @file_get_contents("http://localhost:8080/api/translate", false, $context);
    if ($response === false) {
        $error = "Could not connect to the translator API. Make sure the Java backend is running on localhost:8080.";
    } else {
        $translation = json_decode($response, true);
        if (!is_array($translation)) {
            $error = "Received an invalid response from the translator API.";
        }
    }
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Darija Translator PHP Client</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 720px; margin: 40px auto; }
        textarea { width: 100%; min-height: 140px; }
        .card { padding: 16px; border: 1px solid #ccc; border-radius: 8px; margin-top: 16px; }
    </style>
</head>
<body>
    <h1>Darija Translator PHP Client</h1>
    <form method="post">
        <label for="text">Text to translate</label><br>
        <textarea id="text" name="text" required><?php echo htmlspecialchars($_POST["text"] ?? ""); ?></textarea><br><br>
        <button type="submit">Translate</button>
    </form>

    <?php if ($translation): ?>
        <div class="card">
            <h2>Result</h2>
            <p><strong>Translation:</strong> <?php echo htmlspecialchars($translation["translatedText"] ?? ""); ?></p>
            <p><strong>Mode:</strong> <?php echo htmlspecialchars($translation["mode"] ?? ""); ?></p>
        </div>
    <?php endif; ?>

    <?php if ($error): ?>
        <div class="card">
            <h2>Error</h2>
            <p><?php echo htmlspecialchars($error); ?></p>
        </div>
    <?php endif; ?>
</body>
</html>
