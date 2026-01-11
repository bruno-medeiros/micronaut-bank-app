package example.app.service;

import example.app.service.types.BankAccount;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory storage service for bank accounts.
 */
@Singleton
public class AccountStorageService {
    private final Map<String, BankAccount> accounts = new ConcurrentHashMap<>();

    public void save(BankAccount account) {
        accounts.put(account.getAccountNumber(), account);
    }

    public BankAccount findByAccountNumber(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public List<BankAccount> findByUserId(String userId) {
        return accounts.values().stream()
            .filter(account -> userId.equals(account.getUserId()))
            .collect(Collectors.toList());
    }

    // FIXME: proper index
    public boolean hasAccountsForUser(String userId) {
        return accounts.values().stream()
            .anyMatch(account -> userId.equals(account.getUserId()));
    }

    public void delete(String accountNumber) {
        accounts.remove(accountNumber);
    }

    public boolean exists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }
}
