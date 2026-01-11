package example.app.api;

import example.app.model.*;
import example.app.service.AccountStorageService;
import example.app.service.TransactionStorageService;
import example.app.service.types.BankAccount;
import example.app.service.types.SerdeUtils;
import example.app.service.types.Transaction;
import example.app.util.SecurityUtils;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Implementation of the Transaction API.
 * This class implements the generated TransactionApi interface and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class TransactionController implements TransactionApi {

    @Inject
    private AccountStorageService accountStorageService;

    @Inject
    private TransactionStorageService transactionStorageService;

    @Inject
    private SecurityUtils securityUtils;

    @Override
    public TransactionResponse createTransaction(
            String accountNumber, 
            CreateTransactionRequest body) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Validate request body
        if (body.getAmount() == null) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Amount is required"
            );
        }
        if (body.getAmount() < 0.00 || body.getAmount() > 10000.00) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Amount must be between 0.00 and 10000.00"
            );
        }
        if (body.getCurrency() == null) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Currency is required"
            );
        }
        if (body.getType() == null) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Transaction type is required"
            );
        }

        // Fetch account and verify it exists
        BankAccount account = accountStorageService.findByAccountNumberOrThrow(accountNumber);

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            throw new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to access the transactions"
            );
        }

        // Validate currency matches account currency
        if (!account.getCurrency().equals(body.getCurrency().getValue())) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Transaction currency must match account currency"
            );
        }

        // For withdrawals, check account balance
        if (body.getType() == CreateTransactionRequestType.WITHDRAWAL) {
            if (account.getBalance() < body.getAmount()) {
                throw new HttpStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Insufficient funds to process transaction"
                );
            }
        }

        // Generate unique transaction ID
        String transactionId;
        try {
            transactionId = transactionStorageService.generateUniqueTransactionId();
        } catch (RuntimeException e) {
            throw new HttpStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to generate unique transaction ID"
            );
        }

        // Get current timestamp
        OffsetDateTime now = OffsetDateTime.now();

        // Create Transaction from CreateTransactionRequest
        Transaction transaction = Transaction.builder()
                .id(transactionId)
                .accountNumber(accountNumber)
                .amount(body.getAmount())
                .currency(body.getCurrency().getValue())
                .type(body.getType().getValue())
                .reference(body.getReference())
                .userId(userId)
                .createdTimestamp(now)
                .build();

        // Save transaction
        transactionStorageService.save(transaction);

        // Update account balance
        double newBalance;
        if (body.getType() == CreateTransactionRequestType.DEPOSIT) {
            newBalance = account.getBalance() + body.getAmount();
        } else { // WITHDRAWAL
            newBalance = account.getBalance() - body.getAmount();
        }

        // Update account with new balance
        BankAccount updatedAccount = account.toBuilder()
                .balance(newBalance)
                .updatedTimestamp(now)
                .build();
        accountStorageService.save(updatedAccount);

        // Convert to response model
        return SerdeUtils.toTransactionResponse(transaction);
    }

    @Override
    public ListTransactionsResponse listAccountTransaction(String accountNumber) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch account and verify it exists
        BankAccount account = accountStorageService.findByAccountNumberOrThrow(accountNumber);

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            throw new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to access the transactions"
            );
        }

        // Fetch all transactions for the account
        List<Transaction> accountTransactions = transactionStorageService.findByAccountNumber(accountNumber);

        // Convert to response models and create response
        TransactionResponse[] transactionResponses = accountTransactions.stream()
            .map(SerdeUtils::toTransactionResponse)
            .toArray(TransactionResponse[]::new);
        
        ListTransactionsResponse response = new ListTransactionsResponse();
        response.setTransactions(transactionResponses);

        return response;
    }

    @Override
    public TransactionResponse fetchAccountTransactionById(
            String accountNumber, 
            String transactionId) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch account and verify it exists
        BankAccount account = accountStorageService.findByAccountNumberOrThrow(accountNumber);

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            throw new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to access the transaction"
            );
        }

        // Fetch transaction and verify it exists
        Transaction transaction = transactionStorageService.findByIdOrThrow(transactionId);

        // Verify transaction belongs to the account
        if (!accountNumber.equals(transaction.getAccountNumber())) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Transaction was not found"
            );
        }

        // Convert to response model
        return SerdeUtils.toTransactionResponse(transaction);
    }
}
