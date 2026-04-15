package ma.ac.translator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * CDI bean responsible for calling the Google Gemini API.
 * Uses Java 17's built-in HttpClient — no external HTTP library needed.
 *
 * Free model: gemini-1.5-flash
 * API key:    set via environment variable GEMINI_API_KEY
 */
@ApplicationScoped
public class GeminiService {

    // ---------------------------------------------------------------
    // CONFIGURATION
    // ---------------------------------------------------------------

    /** Read API key from environment variable (never hardcode keys!) */
    private static final String API_KEY = System.getenv("GEMINI_API_KEY");

    private static final String GEMINI_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    /** System prompt that instructs Gemini to translate to Darija */
    private static final String SYSTEM_PROMPT = """
        You are a professional translator specializing in Moroccan Arabic Dialect (Darija).
        Your task is to translate the given text into natural, authentic Darija as spoken in Morocco.
        - Output ONLY the Darija translation, nothing else.
        - Do not add explanations, notes, or transliterations unless explicitly asked.
        - Use Arabic script for the output.
        - Preserve the tone and register of the original text.
        """;

    // ---------------------------------------------------------------
    // DEPENDENCIES
    // ---------------------------------------------------------------

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    private final ObjectMapper mapper = new ObjectMapper();

    // ---------------------------------------------------------------
    // PUBLIC API
    // ---------------------------------------------------------------

    /**
     * Translates the given text to Moroccan Darija using Gemini.
     *
     * @param text the source text (e.g., English)
     * @return the Darija translation
     * @throws TranslationException if the API call fails or the key is missing
     */
    public String translateToDarija(String text) throws TranslationException {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new TranslationException(
                "GEMINI_API_KEY environment variable is not set. " +
                "Get a free key at https://ai.google.dev/pricing#1_5flash"
            );
        }

        String requestBody = buildRequestBody(text);
        String responseBody = callGeminiApi(requestBody);
        return extractTranslation(responseBody);
    }

    // ---------------------------------------------------------------
    // PRIVATE HELPERS
    // ---------------------------------------------------------------

    /**
     * Builds the JSON request body for the Gemini generateContent endpoint.
     * Structure:
     * {
     *   "system_instruction": { "parts": [{ "text": "..." }] },
     *   "contents": [{ "parts": [{ "text": "..." }] }]
     * }
     */
    private String buildRequestBody(String userText) {
        try {
            ObjectNode root = mapper.createObjectNode();

            // System instruction
            ObjectNode systemInstruction = mapper.createObjectNode();
            ArrayNode sysParts = mapper.createArrayNode();
            sysParts.add(mapper.createObjectNode().put("text", SYSTEM_PROMPT));
            systemInstruction.set("parts", sysParts);
            root.set("system_instruction", systemInstruction);

            // User message
            ArrayNode contents = mapper.createArrayNode();
            ObjectNode contentItem = mapper.createObjectNode();
            ArrayNode userParts = mapper.createArrayNode();
            userParts.add(mapper.createObjectNode().put("text", userText));
            contentItem.set("parts", userParts);
            contents.add(contentItem);
            root.set("contents", contents);

            // Safety / generation config (optional)
            ObjectNode genConfig = mapper.createObjectNode();
            genConfig.put("temperature", 0.3);       // lower = more deterministic translation
            genConfig.put("maxOutputTokens", 1024);
            root.set("generationConfig", genConfig);

            return mapper.writeValueAsString(root);

        } catch (Exception e) {
            throw new TranslationException("Failed to build Gemini request: " + e.getMessage());
        }
    }

    /** Sends the HTTP POST request to Gemini and returns the raw response body. */
    private String callGeminiApi(String requestBody) throws TranslationException {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GEMINI_URL + API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(30))
                .build();

            HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new TranslationException(
                    "Gemini API returned HTTP " + response.statusCode() +
                    ": " + response.body()
                );
            }

            return response.body();

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TranslationException("Network error calling Gemini: " + e.getMessage());
        }
    }

    /**
     * Parses the Gemini response JSON and extracts the translated text.
     * Response structure:
     * { "candidates": [{ "content": { "parts": [{ "text": "..." }] } }] }
     */
    private String extractTranslation(String responseBody) throws TranslationException {
        try {
            JsonNode root = mapper.readTree(responseBody);
            JsonNode text = root
                .path("candidates").get(0)
                .path("content")
                .path("parts").get(0)
                .path("text");

            if (text.isMissingNode()) {
                throw new TranslationException("Unexpected Gemini response structure: " + responseBody);
            }

            return text.asText().trim();

        } catch (Exception e) {
            throw new TranslationException("Failed to parse Gemini response: " + e.getMessage());
        }
    }
}
