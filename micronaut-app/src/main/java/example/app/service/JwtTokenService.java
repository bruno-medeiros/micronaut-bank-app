package example.app.service;

import io.micronaut.context.annotation.Property;
import io.micronaut.security.token.jwt.generator.JwtTokenGenerator;
import jakarta.inject.Singleton;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service for generating JWT access tokens.
 */
@Singleton
public class JwtTokenService {

    private final JwtTokenGenerator jwtTokenGenerator;
    private final int expirationInSeconds;

    public JwtTokenService(JwtTokenGenerator jwtTokenGenerator,
                          @Property(name = "micronaut.security.token.jwt.generator.access-token.expiration", defaultValue = "3600") int expirationInSeconds) {
        this.jwtTokenGenerator = jwtTokenGenerator;
        this.expirationInSeconds = expirationInSeconds;
    }

    /**
     * Generate a JWT access token for a user.
     * @param userId The user ID
     * @param email The user's email
     * @return The JWT token string
     */
    public String generateToken(String userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("userId", userId);

        Optional<String> token = jwtTokenGenerator.generateToken(claims);
        return token.orElseThrow(() -> new RuntimeException("Failed to generate JWT token"));
    }

    /**
     * Get the token expiration time in seconds.
     * @return The expiration time in seconds
     */
    public int getExpirationInSeconds() {
        return expirationInSeconds;
    }
}
