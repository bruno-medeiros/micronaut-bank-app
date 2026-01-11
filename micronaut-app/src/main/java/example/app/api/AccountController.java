package example.app.api;

import example.app.model.*;
import example.app.service.AccountStorageService;
import example.app.service.types.BankAccount;
import example.app.service.types.SerdeUtils;
import example.app.util.SecurityUtils;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Implementation of the Account API.
 * This class implements the generated AccountApi interface and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class AccountController implements AccountApi {

    @Inject
    private AccountStorageService accountStorageService;

    @Inject
    private SecurityUtils securityUtils;

    @Override
    public BankAccountResponse createAccount(CreateBankAccountRequest body) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Validate request
        if (body.getName() == null || body.getName().isEmpty()) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Account name is required"
            );
        }
        if (body.getAccountType() == null) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Account type is required"
            );
        }

        // Generate unique account number
        String accountNumber;
        try {
            accountNumber = accountStorageService.generateUniqueAccountNumber();
        } catch (RuntimeException e) {
            throw new HttpStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to generate unique account number"
            );
        }

        // Get current timestamp
        OffsetDateTime now = OffsetDateTime.now();

        // Create BankAccount from CreateBankAccountRequest after validation
        BankAccount account = BankAccount.builder()
                .accountNumber(accountNumber)
                .sortCode("10-10-10")
                .name(body.getName())
                .accountType(body.getAccountType().getValue())
                .balance(0.00)
                .currency("GBP")
                .userId(userId)
                .createdTimestamp(now)
                .updatedTimestamp(now)
                .build();

        // Save account
        accountStorageService.save(account);

        // Convert to response model
        return SerdeUtils.toBankAccountResponse(account);
    }

    @Override
    public ListBankAccountsResponse listAccounts() {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch all accounts for the user
        List<BankAccount> userAccounts = accountStorageService.findByUserId(userId);

        // Convert to response models and create response
        BankAccountResponse[] accountResponses = userAccounts.stream()
            .map(SerdeUtils::toBankAccountResponse)
            .toArray(BankAccountResponse[]::new);
        
        ListBankAccountsResponse response = new ListBankAccountsResponse();
        response.setAccounts(accountResponses);

        return response;
    }

    @Override
    public BankAccountResponse fetchAccountByAccountNumber(String accountNumber) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch account
        BankAccount account = accountStorageService.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            );
        }

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            throw new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to access the bank account details"
            );
        }

        // Convert to response model
        return SerdeUtils.toBankAccountResponse(account);
    }

    @Override
    public BankAccountResponse updateAccountByAccountNumber(
            String accountNumber, 
            UpdateBankAccountRequest body) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch existing account
        BankAccount existingAccount = accountStorageService.findByAccountNumber(accountNumber);
        if (existingAccount == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            );
        }

        // Verify account belongs to the user
        if (!userId.equals(existingAccount.getUserId())) {
            throw new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to update the bank account details"
            );
        }

        // Update fields if provided - create new immutable instance
        BankAccount.BankAccountBuilder builder = existingAccount.toBuilder();
        if (body.getName() != null) {
            builder.name(body.getName());
        }
        if (body.getAccountType() != null) {
            builder.accountType(body.getAccountType().getValue());
        }

        // Update timestamp
        builder.updatedTimestamp(OffsetDateTime.now());

        // Create new immutable instance and save
        BankAccount updatedAccount = builder.build();
        accountStorageService.save(updatedAccount);

        // Convert to response model
        return SerdeUtils.toBankAccountResponse(updatedAccount);
    }

    @Override
    public void deleteAccountByAccountNumber(String accountNumber) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch account
        BankAccount account = accountStorageService.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            );
        }

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            throw new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to delete the bank account details"
            );
        }

        // Delete account
        accountStorageService.delete(accountNumber);
    }
}
