package ma.ac.translator;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activates JAX-RS and sets the base URI path for all REST endpoints.
 * All resources will be accessible under /api/*
 */
@ApplicationPath("/api")
public class TranslatorApplication extends Application {
    // No additional configuration needed — JAX-RS auto-discovers resources
}
