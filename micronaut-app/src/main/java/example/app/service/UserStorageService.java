package example.app.service;

import example.app.model.UserResponse;
import jakarta.inject.Singleton;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory storage service for users.
 */
@Singleton
public class UserStorageService {
    private final Map<String, UserResponse> users = new ConcurrentHashMap<>();

    public void save(UserResponse user) {
        users.put(user.getId(), user);
    }

    public UserResponse findById(String userId) {
        return users.get(userId);
    }

    public UserResponse findByEmail(String email) {
        return users.values().stream()
            .filter(user -> email.equalsIgnoreCase(user.getEmail()))
            .findFirst()
            .orElse(null);
    }

    public void delete(String userId) {
        users.remove(userId);
    }
}
