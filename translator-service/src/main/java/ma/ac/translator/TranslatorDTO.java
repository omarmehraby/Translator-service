package ma.ac.translator;

/**
 * Data Transfer Objects for the translator REST endpoint.
 *
 * Using inner static classes for simplicity — feel free to split
 * into separate files in a larger project.
 */
public class TranslatorDTO {

    // ---------------------------------------------------------------
    // REQUEST
    // ---------------------------------------------------------------

    /**
     * Request body sent by the client.
     * Example JSON:
     * {
     *   "text": "Hello, how are you?",
     *   "sourceLanguage": "English"
     * }
     */
    public static class TranslationRequest {
        private String text;
        private String sourceLanguage = "English"; // default source language

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public String getSourceLanguage() { return sourceLanguage; }
        public void setSourceLanguage(String sourceLanguage) {
            this.sourceLanguage = sourceLanguage;
        }
    }

    // ---------------------------------------------------------------
    // RESPONSE
    // ---------------------------------------------------------------

    /**
     * Response body returned to the client.
     * Example JSON:
     * {
     *   "originalText": "Hello, how are you?",
     *   "translatedText": "أهلا، كيداير؟",
     *   "sourceLanguage": "English",
     *   "targetLanguage": "Darija"
     * }
     */
    public static class TranslationResponse {
        private String originalText;
        private String translatedText;
        private String sourceLanguage;
        private String targetLanguage = "Darija (Moroccan Arabic)";

        public TranslationResponse() {}

        public TranslationResponse(String originalText, String translatedText, String sourceLanguage) {
            this.originalText = originalText;
            this.translatedText = translatedText;
            this.sourceLanguage = sourceLanguage;
        }

        public String getOriginalText() { return originalText; }
        public void setOriginalText(String originalText) { this.originalText = originalText; }

        public String getTranslatedText() { return translatedText; }
        public void setTranslatedText(String translatedText) { this.translatedText = translatedText; }

        public String getSourceLanguage() { return sourceLanguage; }
        public void setSourceLanguage(String sourceLanguage) { this.sourceLanguage = sourceLanguage; }

        public String getTargetLanguage() { return targetLanguage; }
        public void setTargetLanguage(String targetLanguage) { this.targetLanguage = targetLanguage; }
    }

    // ---------------------------------------------------------------
    // ERROR RESPONSE
    // ---------------------------------------------------------------

    /**
     * Returned when an error occurs.
     * Example JSON:
     * {
     *   "error": "GEMINI_API_KEY environment variable is not set.",
     *   "status": 500
     * }
     */
    public static class ErrorResponse {
        private String error;
        private int status;

        public ErrorResponse(String error, int status) {
            this.error = error;
            this.status = status;
        }

        public String getError() { return error; }
        public int getStatus() { return status; }
    }
}
