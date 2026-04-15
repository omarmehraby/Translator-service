package ma.ac.translator;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * CORS (Cross-Origin Resource Sharing) filter.
 *
 * Allows browser-based clients — including the Chrome extension — to call
 * this REST API from a different origin without being blocked by the browser.
 *
 * For production, replace "*" in Access-Control-Allow-Origin with your
 * specific allowed origins (e.g., your Chrome extension's origin).
 */
@WebFilter("/api/*")
public class CORSFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Allow requests from any origin (for development).
        // In production, restrict this to your known clients:
        // e.g., "chrome-extension://YOUR_EXTENSION_ID"
        resp.setHeader("Access-Control-Allow-Origin",  "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers",
            "Content-Type, Authorization, X-Requested-With");
        resp.setHeader("Access-Control-Max-Age", "3600");

        // Handle preflight OPTIONS request — browsers send this before POST
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(request, response);
    }
}
