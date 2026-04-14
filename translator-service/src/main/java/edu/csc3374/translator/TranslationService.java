package edu.csc3374.translator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import edu.csc3374.translator.model.TranslationRequest;
import edu.csc3374.translator.model.TranslationResponse;

public class TranslationService {
    private static final String DEFAULT_SOURCE_LANGUAGE = "English";
    private static final String DEFAULT_TARGET_LANGUAGE = "Moroccan Darija";
    private static final String DEFAULT_GEMINI_MODEL = "gemini-2.0-flash";
    private static final Map<String, String> DEMO_TRANSLATIONS = Map.ofEntries(
            Map.entry("good morning", "\u0635\u0628\u0627\u062d \u0627\u0644\u062e\u064a\u0631"),
            Map.entry("good evening", "\u0645\u0633\u0627 \u0627\u0644\u062e\u064a\u0631"),
            Map.entry("good night", "\u062a\u0635\u0628\u062d \u0639\u0644\u0649 \u062e\u064a\u0631"),
            Map.entry("hello", "\u0633\u0644\u0627\u0645"),
            Map.entry("hi", "\u0633\u0644\u0627\u0645"),
            Map.entry("how are you?", "\u0644\u0628\u0627\u0633 \u0639\u0644\u064a\u0643\u061f"),
            Map.entry("how are you", "\u0644\u0628\u0627\u0633 \u0639\u0644\u064a\u0643\u061f"),
            Map.entry("i am fine", "\u0623\u0646\u0627 \u0628\u062e\u064a\u0631"),
            Map.entry("thank you", "\u0634\u0643\u0631\u0627"),
            Map.entry("thanks", "\u0634\u0643\u0631\u0627"),
            Map.entry("you are welcome", "\u0644\u0627 \u0634\u0643\u0631 \u0639\u0644\u0649 \u0648\u0627\u062c\u0628"),
            Map.entry("please", "\u0639\u0627\u0641\u0627\u0643"),
            Map.entry("yes", "\u0625\u064a\u064a\u0647"),
            Map.entry("no", "\u0644\u0627"),
            Map.entry("what is your name?", "\u0634\u0646\u0648 \u0633\u0645\u064a\u062a\u0643\u061f"),
            Map.entry("what is your name", "\u0634\u0646\u0648 \u0633\u0645\u064a\u062a\u0643\u061f"),
            Map.entry("my name is", "\u0633\u0645\u064a\u062a\u064a \u0647\u064a"),
            Map.entry("where are you from?", "\u0645\u0646\u064a\u0646 \u0646\u062a\u0627\u061f"),
            Map.entry("where are you from", "\u0645\u0646\u064a\u0646 \u0646\u062a\u0627\u061f"),
            Map.entry("i love morocco", "\u0643\u0646\u0628\u063a\u064a \u0644\u0645\u063a\u0631\u0628"),
            Map.entry("welcome", "\u0645\u0631\u062d\u0628\u0627"),
            Map.entry("see you later", "\u0646\u0634\u0648\u0641\u0643 \u0645\u0646 \u0628\u0639\u062f"),
            Map.entry("goodbye", "\u0628\u0633\u0644\u0627\u0645\u0629"));

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public TranslationResponse translate(TranslationRequest request) {
        String inputText = request != null && request.getText() != null ? request.getText().trim() : "";
        String sourceLanguage = request != null && request.getSourceLanguage() != null && !request.getSourceLanguage().isBlank()
                ? request.getSourceLanguage() : DEFAULT_SOURCE_LANGUAGE;
        String targetLanguage = request != null && request.getTargetLanguage() != null && !request.getTargetLanguage().isBlank()
                ? request.getTargetLanguage() : DEFAULT_TARGET_LANGUAGE;

        if (inputText.isEmpty()) {
            return new TranslationResponse(sourceLanguage, targetLanguage, "", "Please provide text to translate.", "validation");
        }

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                String translatedText = callGemini(apiKey, inputText, sourceLanguage, targetLanguage);
                return new TranslationResponse(sourceLanguage, targetLanguage, inputText, translatedText, "gemini");
            } catch (Exception ex) {
                String demoTranslation = translateCommonPhrase(inputText);
                if (demoTranslation != null) {
                    return new TranslationResponse(sourceLanguage, targetLanguage, inputText, demoTranslation, "demo-darija", ex.getMessage());
                }
                return new TranslationResponse(sourceLanguage, targetLanguage, inputText, mockTranslate(inputText), "fallback", ex.getMessage());
            }
        }

        String demoTranslation = translateCommonPhrase(inputText);
        if (demoTranslation != null) {
            return new TranslationResponse(sourceLanguage, targetLanguage, inputText, demoTranslation, "demo-darija");
        }

        return new TranslationResponse(sourceLanguage, targetLanguage, inputText, mockTranslate(inputText), "mock");
    }

    private String callGemini(String apiKey, String inputText, String sourceLanguage, String targetLanguage)
            throws IOException, InterruptedException {
        String model = System.getenv("GEMINI_MODEL");
        if (model == null || model.isBlank()) {
            model = DEFAULT_GEMINI_MODEL;
        }

        String prompt = "Translate the following text from " + sourceLanguage + " to " + targetLanguage
                + ". Use natural Moroccan Darija written in Arabic script. Return only the translation with no explanation: "
                + inputText;

        ObjectNode requestRoot = objectMapper.createObjectNode();
        ArrayNode contents = requestRoot.putArray("contents");
        ObjectNode content = contents.addObject();
        ArrayNode parts = content.putArray("parts");
        parts.addObject().put("text", prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestRoot)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Gemini API error " + response.statusCode() + ": " + response.body());
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode() || textNode.asText().isBlank()) {
            throw new IOException("No translation text returned by Gemini");
        }
        return textNode.asText().trim();
    }

    private String mockTranslate(String inputText) {
        return "Darija (demo): " + inputText;
    }

    private String translateCommonPhrase(String inputText) {
        return DEMO_TRANSLATIONS.get(inputText.trim().toLowerCase(Locale.ROOT));
    }
}
