package example.app.service;

import example.app.service.types.BankUser;
import jakarta.inject.Singleton;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory storage service for users.
 */
@Singleton
public class UserStorageService {
    private final Map<String, BankUser> users = new ConcurrentHashMap<>();

    public void save(BankUser user) {
        users.put(user.getId(), user);
    }

    public BankUser findById(String userId) {
        return users.get(userId);
    }

    public BankUser findByEmail(String email) {
        return users.values().stream()
            .filter(user -> email.equalsIgnoreCase(user.getEmail()))
            .findFirst()
            .orElse(null);
    }

    public void delete(String userId) {
        users.remove(userId);
    }
}
