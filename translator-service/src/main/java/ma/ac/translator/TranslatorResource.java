package ma.ac.translator;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * RESTful resource for English → Darija translation.
 *
 * Base path (from TranslatorApplication): /api
 * This resource path:                     /api/translate
 *
 * Secured by Basic Authentication (configured in web.xml).
 * Only users in the "api-users" role can access these endpoints.
 *
 * ─────────────────────────────────────────────────────────────────
 * ENDPOINTS:
 *
 *  POST /api/translate
 *    Body: { "text": "Hello", "sourceLanguage": "English" }
 *    Returns: { "originalText": "...", "translatedText": "...", ... }
 *
 *  GET /api/translate?text=Hello
 *    Returns: same as POST (convenient for quick testing)
 *
 *  GET /api/translate/health
 *    Returns: 200 OK with service status (no auth required for monitoring)
 * ─────────────────────────────────────────────────────────────────
 */
@Path("/translate")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TranslatorResource {

    @Inject
    private GeminiService geminiService;

    // ---------------------------------------------------------------
    // POST /api/translate
    // ---------------------------------------------------------------

    /**
     * Primary endpoint — accepts a JSON body with the text to translate.
     *
     * Example request (Postman / cURL):
     *   POST http://localhost:8080/translator/api/translate
     *   Authorization: Basic YXBpdXNlcjpzZWNyZXQxMjM=
     *   Content-Type: application/json
     *   Body: { "text": "Good morning, how are you?" }
     *
     * cURL:
     *   curl -X POST http://localhost:8080/translator/api/translate \
     *        -u apiuser:secret123 \
     *        -H "Content-Type: application/json" \
     *        -d '{"text":"Good morning, how are you?"}'
     */
    @POST
    public Response translate(TranslatorDTO.TranslationRequest request) {

        // --- Validate input ---
        if (request == null || request.getText() == null || request.getText().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new TranslatorDTO.ErrorResponse("'text' field is required and cannot be blank.", 400))
                .build();
        }

        try {
            String translation = geminiService.translateToDarija(request.getText());

            TranslatorDTO.TranslationResponse body = new TranslatorDTO.TranslationResponse(
                request.getText(),
                translation,
                request.getSourceLanguage()
            );

            return Response.ok(body).build();

        } catch (TranslationException e) {
            return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new TranslatorDTO.ErrorResponse(e.getMessage(), 500))
                .build();
        }
    }

    // ---------------------------------------------------------------
    // GET /api/translate?text=...
    // ---------------------------------------------------------------

    /**
     * Convenience GET endpoint — useful for quick browser/cURL tests.
     *
     * Example:
     *   curl -u apiuser:secret123 \
     *        "http://localhost:8080/translator/api/translate?text=Hello"
     */
    @GET
    public Response translateGet(@QueryParam("text") String text,
                                  @QueryParam("lang") @DefaultValue("English") String lang) {

        if (text == null || text.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new TranslatorDTO.ErrorResponse("Query parameter 'text' is required.", 400))
                .build();
        }

        try {
            String translation = geminiService.translateToDarija(text);

            TranslatorDTO.TranslationResponse body = new TranslatorDTO.TranslationResponse(
                text, translation, lang
            );

            return Response.ok(body).build();

        } catch (TranslationException e) {
            return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new TranslatorDTO.ErrorResponse(e.getMessage(), 500))
                .build();
        }
    }

    // ---------------------------------------------------------------
    // GET /api/translate/health  (no auth — for monitoring tools)
    // ---------------------------------------------------------------

    /**
     * Health check endpoint — returns 200 if the service is running.
     * Not secured so load balancers / monitors can ping it freely.
     *
     * Example:
     *   curl http://localhost:8080/translator/api/translate/health
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"status\":\"UP\",\"service\":\"Darija Translator\"}").build();
    }
}
