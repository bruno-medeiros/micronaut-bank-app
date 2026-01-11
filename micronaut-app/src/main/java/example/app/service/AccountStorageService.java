package example.app.service;

import example.app.service.types.BankAccount;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory storage service for bank accounts.
 */
@Singleton
public class AccountStorageService {
    private final Map<String, BankAccount> accounts = new ConcurrentHashMap<>();
    private static final Random random = new Random();

    public void save(BankAccount account) {
        accounts.put(account.getAccountNumber(), account);
    }

    public BankAccount findByAccountNumber(String accountNumber) {
        return accounts.get(accountNumber);
    }

    /**
     * Finds an account by account number or throws a NOT_FOUND exception if the account doesn't exist.
     * 
     * @param accountNumber the account number to search for
     * @return the BankAccount if found
     * @throws HttpStatusException with NOT_FOUND status if account doesn't exist
     */
    public BankAccount findByAccountNumberOrThrow(String accountNumber) {
        BankAccount account = findByAccountNumber(accountNumber);
        if (account == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            );
        }
        return account;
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


    /**
     * Generates a unique account number following pattern ^01\d{6}$
     * Format: 01 followed by 6 digits
     * 
     * @return a unique account number that doesn't exist in storage
     * @throws RuntimeException if unable to generate a unique account number after 100 attempts
     */
    public String generateUniqueAccountNumber() {
        String accountNumber;
        int attempts = 0;
        do {
            accountNumber = generateAccountNumber();
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Failed to generate unique account number after 100 attempts");
            }
        } while (exists(accountNumber));
        return accountNumber;
    }

    /**
     * Generates a single account number following pattern ^01\d{6}$
     * Format: 01 followed by 6 digits (100000 to 999999)
     * 
     * @return a randomly generated account number (may not be unique)
     */
    private String generateAccountNumber() {
        int randomDigits = 100000 + random.nextInt(900000); // 100000 to 999999
        return "01" + String.format("%06d", randomDigits);
    }
}
