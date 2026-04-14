package edu.csc3374.translator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class BasicAuthFilter implements ContainerRequestFilter {
    private static final String USERNAME = "student";
    private static final String PASSWORD = "translator123";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();
        if ("health".equals(path)) {
            return;
        }

        List<String> headers = requestContext.getHeaders().get(HttpHeaders.AUTHORIZATION);
        if (headers == null || headers.isEmpty() || !isValid(headers.get(0))) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"translator-service\"")
                    .entity("{\"error\":\"Unauthorized\"}")
                    .build());
        }
    }

    private boolean isValid(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return false;
        }
        try {
            String base64 = authHeader.substring("Basic ".length()).trim();
            String credentials = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
            String[] parts = credentials.split(":", 2);
            return parts.length == 2 && USERNAME.equals(parts[0]) && PASSWORD.equals(parts[1]);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
