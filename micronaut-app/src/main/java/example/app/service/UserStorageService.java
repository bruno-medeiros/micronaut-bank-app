package example.app.service;

import example.app.service.types.BankUser;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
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

    /**
     * Finds a user by ID or throws a NOT_FOUND exception if the user doesn't exist.
     * 
     * @param userId the user ID to search for
     * @return the BankUser if found
     * @throws HttpStatusException with NOT_FOUND status if user doesn't exist
     */
    public BankUser findByIdOrThrow(String userId) {
        BankUser user = findById(userId);
        if (user == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "User was not found"
            );
        }
        return user;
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
