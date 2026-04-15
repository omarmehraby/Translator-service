package ma.ac.translator;

/**
 * Thrown when translation via the Gemini API fails for any reason
 * (network error, bad API key, unexpected response format, etc.).
 */
public class TranslationException extends RuntimeException {

    public TranslationException(String message) {
        super(message);
    }

    public TranslationException(String message, Throwable cause) {
        super(message, cause);
    }
}
