package example.app.util;

import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.utils.SecurityService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * Utility class for security-related operations.
 * Provides helper methods for authentication and authorization.
 */
@Singleton
public class SecurityUtils {

    @Inject
    private SecurityService securityService;

    /**
     * Get the current authenticated user ID from the security context.
     * Extracts the user ID from JWT token attributes (checks both "userId" and "sub" claims).
     * 
     * @return The current user ID as a string
     * @throws HttpStatusException with UNAUTHORIZED status if user is not authenticated
     */
    public String getCurrentUserId() {
        return securityService.getAuthentication()
            .map(auth -> {
                Object userId = auth.getAttributes().get("userId");
                if (userId == null) {
                    userId = auth.getAttributes().get("sub");
                }
                return userId != null ? userId.toString() : null;
            })
            .orElseThrow(() -> new HttpStatusException(
                HttpStatus.UNAUTHORIZED,
                "User not authenticated"
            ));
    }
}
