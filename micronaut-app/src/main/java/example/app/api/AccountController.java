package example.app.api;

import example.app.model.*;
import example.app.service.AccountStorageService;
import example.app.service.types.BankAccount;
import example.app.util.SecurityUtils;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import reactor.core.publisher.Mono;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Random;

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

    private static final Random random = new Random();

    // FIXME: proper id generation (atomic id?)
    private String generateAccountNumber() {
        // Generate account number following pattern ^01\d{6}$
        // Format: 01 followed by 6 digits
        int randomDigits = 100000 + random.nextInt(900000); // 100000 to 999999
        return "01" + String.format("%06d", randomDigits);
    }


    @Override
    public Mono<BankAccountResponse> createAccount(Mono<CreateBankAccountRequest> body) {
        return body.flatMap(createRequest -> {
            // Get current user ID from JWT token
            String userId = securityUtils.getCurrentUserId();

            // Validate request
            if (createRequest.getName() == null || createRequest.getName().isEmpty()) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account name is required"
                ));
            }
            if (createRequest.getAccountType() == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account type is required"
                ));
            }

            // Generate unique account number
            String accountNumber;
            int attempts = 0;
            do {
                accountNumber = generateAccountNumber();
                attempts++;
                if (attempts > 100) {
                    return Mono.error(new HttpStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to generate unique account number"
                    ));
                }
            } while (accountStorageService.exists(accountNumber));

            // Get current timestamp
            OffsetDateTime now = OffsetDateTime.now();

            // Create BankAccount from CreateBankAccountRequest after validation
            BankAccount account = BankAccount.builder()
                    .accountNumber(accountNumber)
                    .sortCode("10-10-10")
                    .name(createRequest.getName())
                    .accountType(createRequest.getAccountType().getValue())
                    .balance(0.00)
                    .currency("GBP")
                    .userId(userId)
                    .createdTimestamp(now)
                    .updatedTimestamp(now)
                    .build();

            // Save account
            accountStorageService.save(account);

            // Convert to response model
            return Mono.just(account.toBankAccountResponse());
        });
    }

    @Override
    public Mono<ListBankAccountsResponse> listAccounts() {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch all accounts for the user
        List<BankAccount> userAccounts = accountStorageService.findByUserId(userId);

        // Convert to response models and create response
        BankAccountResponse[] accountResponses = userAccounts.stream()
            .map(BankAccount::toBankAccountResponse)
            .toArray(BankAccountResponse[]::new);
        
        ListBankAccountsResponse response = new ListBankAccountsResponse();
        response.setAccounts(accountResponses);

        return Mono.just(response);
    }

    @Override
    public Mono<BankAccountResponse> fetchAccountByAccountNumber(String accountNumber) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch account
        BankAccount account = accountStorageService.findByAccountNumber(accountNumber);
        if (account == null) {
            return Mono.error(new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            ));
        }

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            return Mono.error(new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to access the bank account details"
            ));
        }

        // Convert to response model
        return Mono.just(account.toBankAccountResponse());
    }

    @Override
    public Mono<BankAccountResponse> updateAccountByAccountNumber(
            String accountNumber, 
            Mono<UpdateBankAccountRequest> body) {
        return body.flatMap(updateRequest -> {
            // Get current user ID from JWT token
            String userId = securityUtils.getCurrentUserId();

            // Fetch existing account
            BankAccount existingAccount = accountStorageService.findByAccountNumber(accountNumber);
            if (existingAccount == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.NOT_FOUND,
                    "Bank account was not found"
                ));
            }

            // Verify account belongs to the user
            if (!userId.equals(existingAccount.getUserId())) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.FORBIDDEN,
                    "The user is not allowed to update the bank account details"
                ));
            }

            // Update fields if provided - create new immutable instance
            BankAccount.BankAccountBuilder builder = existingAccount.toBuilder();
            if (updateRequest.getName() != null) {
                builder.name(updateRequest.getName());
            }
            if (updateRequest.getAccountType() != null) {
                builder.accountType(updateRequest.getAccountType().getValue());
            }

            // Update timestamp
            builder.updatedTimestamp(OffsetDateTime.now());

            // Create new immutable instance and save
            BankAccount updatedAccount = builder.build();
            accountStorageService.save(updatedAccount);

            // Convert to response model
            return Mono.just(updatedAccount.toBankAccountResponse());
        });
    }

    @Override
    public Mono<Void> deleteAccountByAccountNumber(String accountNumber) {
        // Get current user ID from JWT token
        String userId = securityUtils.getCurrentUserId();

        // Fetch account
        BankAccount account = accountStorageService.findByAccountNumber(accountNumber);
        if (account == null) {
            return Mono.error(new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            ));
        }

        // Verify account belongs to the user
        if (!userId.equals(account.getUserId())) {
            return Mono.error(new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to delete the bank account details"
            ));
        }

        // Delete account
        accountStorageService.delete(accountNumber);

        return Mono.empty();
    }
}
