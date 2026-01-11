package example.app.service;

import jakarta.inject.Singleton;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service to store user credentials (hashed passwords).
 * This is separate from UserStorageService to keep credentials secure.
 */
@Singleton
public class UserCredentialsService {
    private final Map<String, String> userPasswords = new ConcurrentHashMap<>();

    /**
     * Store a hashed password for a user.
     * @param userId The user ID
     * @param hashedPassword The BCrypt hashed password
     */
    public void savePassword(String userId, String hashedPassword) {
        userPasswords.put(userId, hashedPassword);
    }

    /**
     * Get the hashed password for a user.
     * @param userId The user ID
     * @return The hashed password, or null if not found
     */
    public String getHashedPassword(String userId) {
        return userPasswords.get(userId);
    }

    /**
     * Delete the password for a user.
     * @param userId The user ID
     */
    public void deletePassword(String userId) {
        userPasswords.remove(userId);
    }
}
