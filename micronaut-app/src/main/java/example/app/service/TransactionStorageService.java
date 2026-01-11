package example.app.service;

import example.app.service.types.Transaction;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory storage service for transactions.
 */
@Singleton
public class TransactionStorageService {
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();
    private static final Random random = new Random();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public void save(Transaction transaction) {
        transactions.put(transaction.getId(), transaction);
    }

    public Transaction findById(String transactionId) {
        return transactions.get(transactionId);
    }

    /**
     * Finds a transaction by ID or throws a NOT_FOUND exception if the transaction doesn't exist.
     * 
     * @param transactionId the transaction ID to search for
     * @return the Transaction if found
     * @throws HttpStatusException with NOT_FOUND status if transaction doesn't exist
     */
    public Transaction findByIdOrThrow(String transactionId) {
        Transaction transaction = findById(transactionId);
        if (transaction == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Transaction was not found"
            );
        }
        return transaction;
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        return transactions.values().stream()
            .filter(transaction -> accountNumber.equals(transaction.getAccountNumber()))
            .collect(Collectors.toList());
    }

    public boolean exists(String transactionId) {
        return transactions.containsKey(transactionId);
    }

    /**
     * Generates a unique transaction ID following pattern ^tan-[A-Za-z0-9]+$
     * Format: tan- followed by alphanumeric characters
     * 
     * @return a unique transaction ID that doesn't exist in storage
     * @throws RuntimeException if unable to generate a unique transaction ID after 100 attempts
     */
    public String generateUniqueTransactionId() {
        String transactionId;
        int attempts = 0;
        do {
            transactionId = generateTransactionId();
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Failed to generate unique transaction ID after 100 attempts");
            }
        } while (exists(transactionId));
        return transactionId;
    }

    /**
     * Generates a single transaction ID following pattern ^tan-[A-Za-z0-9]+$
     * Format: tan- followed by 6-12 alphanumeric characters
     * 
     * @return a randomly generated transaction ID (may not be unique)
     */
    private String generateTransactionId() {
        int length = 6 + random.nextInt(7); // 6 to 12 characters
        StringBuilder sb = new StringBuilder("tan-");
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
}
